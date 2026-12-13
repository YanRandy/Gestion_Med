import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";

// npm run dev : la page sur http://localhost:5173/patient?code=... ;
// /api part vers le serveur Node (npm start, port 3000), qui a la clé.
export default defineConfig({
    plugins: [vue()],
    server: { proxy: { "/api": "http://localhost:3000" } }
});
