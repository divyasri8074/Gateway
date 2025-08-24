package com.gateway.core;

public class MobileFormatter implements ClientFormatter {
    @Override public String format(String payload) { return "MOBILE|" + payload; }
}
