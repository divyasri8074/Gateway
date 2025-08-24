package com.gateway.core;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TcpAdapter implements ProtocolAdapter {
    @Override
    public String forward(Route route, String payload) throws Exception {
        String[] hp = route.address().split(":", 2);
        if (hp.length != 2) throw new IllegalArgumentException("TCP address must be host:port");
        String host = hp[0];
        int port = Integer.parseInt(hp[1]);
        try (Socket socket = new Socket(host, port);
             OutputStreamWriter out = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            out.write(payload + "\n");
            out.flush();
            return in.readLine();
        }
    }
}
