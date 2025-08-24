package com.gateway.core;

public interface ProtocolAdapter {
    String forward(Route route, String payload) throws Exception;
}
