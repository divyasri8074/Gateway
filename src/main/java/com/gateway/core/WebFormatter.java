package com.gateway.core;

public class WebFormatter implements ClientFormatter {
    @Override public String format(String payload) { return "WEB|" + payload; }
}
