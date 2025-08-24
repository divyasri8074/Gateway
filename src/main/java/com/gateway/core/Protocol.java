package com.gateway.core;

public enum Protocol {
    HTTP, TCP, UDP;

    public static Protocol from(String s) {
        String n = s.trim().toLowerCase();
        return switch (n) {
            case "http" -> HTTP;
            case "tcp"  -> TCP;
            case "udp"  -> UDP;
            default -> throw new IllegalArgumentException("Unsupported protocol: " + s);
        };
    }
}
