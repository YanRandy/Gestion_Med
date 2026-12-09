package com.hopital.service;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

public class EvenementService {
    public static final String EXCHANGE = "hopital"; // entree
    public static final String DLX = "hopital.dlx"; // dead letter exchange, messages refusés
    public static final String QUEUE_QRCODE = "qrcode.patients"; // entree message qrcode
    public static final String QUEUE_QRCODE_ER = "qrcode.erreurs"; // boites a messages erreurs

    private final ConnectionFactory factory = new ConnectionFactory();
    private Connection con; // au premier envoie

    public EvenementService(@Value("${rabbitmq.host}") String host,
            @Value("${rabbitmq.port}") int port,
            @Value("${rabbitmq.vhost}") String vhost,
            @Value("${rabbitmq.username}") String username,
            @Value("${rabbitmq.password}") String password) {
        factory.setHost(host);
        factory.setPort(port);
        factory.setVirtualHost(vhost);
        factory.setUsername(username);
        factory.setPassword(password);
    }

    public void publier(String cle, String json) {
        try (Channel ch = con.createChannel()) {
            ch.confirmSelect();
            AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
                    .contentType("application/json")
                    .deliveryMode(2) // persistant
                    .build();
            ch.basicPublish(EXCHANGE, cle, props, json.getBytes(StandardCharsets.UTF_8));
            ch.waitForConfirmsOrDie(5000);
        } catch (Exception e) {
            System.err.println("[RABBITMQ] " + cle + " " + json + " non envoyé : " + e);
        }
    }

    public synchronized Connection conn() throws Exception {
        if (con == null || !con.isOpen()) {
            con = factory.newConnection("gestion-med");
            declarer();
        }
        return con;
    }

    private void declarer() throws Exception {
        try (Channel ch = con.createChannel()) {
            ch.exchangeDeclare(EXCHANGE, BuiltinExchangeType.TOPIC, true);
            ch.exchangeDeclare(DLX, BuiltinExchangeType.FANOUT, true);

            ch.queueDeclare(QUEUE_QRCODE_ER, true, false, false, null);
            ch.queueBind(QUEUE_QRCODE_ER, DLX, "");

            ch.queueDeclare(QUEUE_QRCODE, true, false, false, Map.of("x-dead-letter-exchange", DLX));
            ch.queueBind(QUEUE_QRCODE, EXCHANGE, "patient.cree");
        }
    }

    // @Override
    public void destroy() throws Exception {
        if (con != null && con.isOpen()) {
            con.close();
        }
    }
}
