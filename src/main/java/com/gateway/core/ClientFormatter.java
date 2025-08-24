package com.gateway.core;

public interface ClientFormatter {
    String format(String payload);

    static ClientFormatter forClient(String name) {
        return switch (name.toLowerCase()) {
            case "mobile" -> new MobileFormatter();
            case "partner" -> new PartnerFormatter();
            case "web" -> new WebFormatter();
            default -> new WebFormatter();
        };
    }
}
