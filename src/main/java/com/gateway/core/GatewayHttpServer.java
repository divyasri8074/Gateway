package com.gateway.core;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class GatewayHttpServer {
    private final int port;
    private final Router router;
    private HttpServer server;

    public GatewayHttpServer(int port, Router router) {
        this.port = port;
        this.router = router;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/gateway", new GatewayHandler(router));
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
    }

    static class GatewayHandler implements HttpHandler {
        private final Router router;

        GatewayHandler(Router router) { this.router = router; }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    write(exchange, 405, "Use POST\n");
                    return;
                }
                Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
                String target = query.getOrDefault("target", "").trim();
                String client = query.getOrDefault("client", "web").trim().toLowerCase();

                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> form = parseQuery(body);
                String payload = form.getOrDefault("payload", "");

                if (target.isEmpty()) { write(exchange, 400, "Missing 'target'\n"); return; }
                if (payload.isEmpty()) { write(exchange, 400, "Missing 'payload'\n"); return; }

                String formatted = ClientFormatter.forClient(client).format(payload);
                String resp = router.forward(target, formatted);
                write(exchange, 200, resp + "\n");
            } catch (Exception e) {
                e.printStackTrace();
                write(exchange, 500, "Gateway error: " + e.getMessage() + "\n");
            }
        }

        private static Map<String, String> parseQuery(String q) throws IOException {
            Map<String, String> map = new HashMap<>();
            if (q == null || q.isEmpty()) return map;
            for (String pair : q.split("&")) {
                int idx = pair.indexOf('=');
                if (idx > 0) {
                    String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                    String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                    map.put(k, v);
                } else {
                    map.put(URLDecoder.decode(pair, StandardCharsets.UTF_8), "");
                }
            }
            return map;
        }

        private static void write(HttpExchange ex, int code, String msg) throws IOException {
            byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
            ex.sendResponseHeaders(code, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        }
    }
}
