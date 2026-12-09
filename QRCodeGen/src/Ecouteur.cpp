#include "Ecouteur.hpp"

#include <amqp.h>
#include <amqp_tcp_socket.h>
#include <nlohmann/json.hpp>

#include <iostream>
#include <stdexcept>
#include <string>

static void verifier(amqp_rpc_reply_t r, const char *etape)
{
    if (r.reply_type != AMQP_RESPONSE_NORMAL)
    {
        throw std::runtime_error(std::string("Erreur AMQP à l'étape ") + etape);
    }
}

void ecouter(const Config &config, const std::function<void(int)> &traiter)
{
    amqp_connection_state_t conn = amqp_new_connection();
    amqp_socket_t *socket = amqp_tcp_socket_new(conn);
    if (!socket || amqp_socket_open(socket, config.rabbitHost.c_str(), config.rabbitPort) != AMQP_STATUS_OK)
        throw std::runtime_error("RabbitMQ : connexion impossible à " + config.rabbitHost);

    verifier(amqp_login(conn, config.rabbitVhost.c_str(), 0, 131072, 60, AMQP_SASL_METHOD_PLAIN,
                        config.rabbitUser.c_str(), config.rabbitPassword.c_str()),
             "login");
    const amqp_channel_t canal = 1;
    amqp_channel_open(conn, canal);
    verifier(amqp_get_rpc_reply(conn), "ouverture du canal");

    amqp_basic_qos(conn, canal, 0, 1, 0); // un message à la fois
    amqp_basic_consume(conn, canal, amqp_cstring_bytes(config.rabbitQueue.c_str()), amqp_empty_bytes,
                       0, 0 /* no_ack = 0 : on acquitte nous-mêmes */, 0, amqp_empty_table);
    verifier(amqp_get_rpc_reply(conn), "abonnement à la queue");
    std::cout << "En écoute sur " << config.rabbitQueue << std::endl;

    for (;;)
    {
        amqp_maybe_release_buffers(conn);
        amqp_envelope_t message;
        const amqp_rpc_reply_t r = amqp_consume_message(conn, &message, nullptr, 0);
        if (r.reply_type != AMQP_RESPONSE_NORMAL)
            break; // connexion perdue

        const std::string corps(static_cast<const char *>(message.message.body.bytes), message.message.body.len);
        try
        {
            const int id = nlohmann::json::parse(corps).at("id").get<int>();
            traiter(id);
            amqp_basic_ack(conn, canal, message.delivery_tag, 0);
        }
        catch (const std::exception &e)
        {
            std::cerr << "Message " << corps << " refusé : " << e.what() << std::endl;
            amqp_basic_reject(conn, canal, message.delivery_tag, 0 /* requeue = 0 → qrcode.erreurs */);
        }
        amqp_destroy_envelope(&message);
    }

    amqp_channel_close(conn, canal, AMQP_REPLY_SUCCESS);
    amqp_connection_close(conn, AMQP_REPLY_SUCCESS);
    amqp_destroy_connection(conn);
    throw std::runtime_error("RabbitMQ : connexion perdue");
}