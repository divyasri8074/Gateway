package com.gateway.core;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class UdpAdapter implements ProtocolAdapter {
    @Override
    public String forward(Route route, String payload) throws Exception {
        String[] hp = route.address().split(":", 2);
        if (hp.length != 2) throw new IllegalArgumentException("UDP address must be host:port");
        String host = hp[0];
        int port = Integer.parseInt(hp[1]);
        byte[] data = payload.getBytes(StandardCharsets.UTF_8);
        try (DatagramSocket socket = new DatagramSocket()) {
            DatagramPacket pkt = new DatagramPacket(data, data.length, InetAddress.getByName(host), port);
            socket.send(pkt);
            // receive reply
            byte[] buf = new byte[4096];
            DatagramPacket recv = new DatagramPacket(buf, buf.length);
            socket.setSoTimeout(3000);
            socket.receive(recv);
            return new String(recv.getData(), 0, recv.getLength(), StandardCharsets.UTF_8);
        }
    }
}
