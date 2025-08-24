package com.gateway.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class Router {
    private final Map<String, Route> routes;
    private final Map<Protocol, ProtocolAdapter> adapters;

    private Router(Map<String, Route> routes) {
        this.routes = routes;
        this.adapters = Map.of(
                Protocol.HTTP, new HttpAdapter(),
                Protocol.TCP,  new TcpAdapter(),
                Protocol.UDP,  new UdpAdapter()
        );
    }

    public static Router fromProperties(Properties p) {
        Map<String, Route> map = new HashMap<>();
        for (String name : p.stringPropertyNames()) {
            String def = p.getProperty(name).trim();
            String[] parts = def.split(":", 2);
            if (parts.length != 2) throw new IllegalArgumentException("Bad route: " + name + "=" + def);
            Protocol proto = Protocol.from(parts[0]);
            String address = parts[1];
            map.put(name, new Route(name, proto, address));
        }
        return new Router(map);
    }

    public String forward(String target, String payload) throws Exception {
        Route r = routes.get(target);
        if (r == null) throw new IllegalArgumentException("Unknown target: " + target);
        ProtocolAdapter adapter = adapters.get(r.protocol());
        return adapter.forward(r, payload);
    }
}
