package com.gateway.core.demo;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

public class DemoBackends {
    public static void main(String[] args) throws Exception {
        startHttp(9001);
        startTcp(9002);
        startUdp(9003);
        System.out.println("Demo backends running: HTTP 9001, TCP 9002, UDP 9003");
        System.out.println("Press Ctrl+C to stop.");
    }

    private static void startHttp(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/inventory", new EchoHandler("[HTTP/" + port + "] Received: "));
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
    }

    private static void startTcp(int port) {
        Thread t = new Thread(() -> {
            try (ServerSocket ss = new ServerSocket(port)) {
                while (true) {
                    Socket s = ss.accept();
                    try (BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                         OutputStreamWriter out = new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8)) {
                        String line = in.readLine();
                        out.write("[TCP/" + port + "] Received: " + line + "\n");
                        out.flush();
                    } catch (IOException ignored) {}
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, "TCP-Backend-" + port);
        t.setDaemon(true);
        t.start();
    }

    private static void startUdp(int port) {
        Thread t = new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(port)) {
                byte[] buf = new byte[4096];
                while (true) {
                    DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                    socket.receive(pkt);
                    String msg = new String(pkt.getData(), 0, pkt.getLength(), StandardCharsets.UTF_8);
                    byte[] resp = ("[UDP/" + port + "] Received: " + msg).getBytes(StandardCharsets.UTF_8);
                    DatagramPacket reply = new DatagramPacket(resp, resp.length, pkt.getAddress(), pkt.getPort());
                    socket.send(reply);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, "UDP-Backend-" + port);
        t.setDaemon(true);
        t.start();
    }

    static class EchoHandler implements HttpHandler {
        private final String prefix;
        EchoHandler(String prefix) { this.prefix = prefix; }
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] resp = (prefix + body).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(resp); }
        }
    }
}
