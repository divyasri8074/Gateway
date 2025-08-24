package com.gateway.core;

public class PartnerFormatter implements ClientFormatter {
    @Override public String format(String payload) { return "PARTNER|" + payload; }
}
