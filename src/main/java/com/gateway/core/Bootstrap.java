package com.gateway.core;

import java.io.InputStream;
import java.util.Properties;

public class Bootstrap {
    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        try (InputStream is = Bootstrap.class.getClassLoader().getResourceAsStream("routes.properties")) {
            if (is == null) throw new IllegalStateException("routes.properties not found on classpath");
            props.load(is);
        }
        Router router = Router.fromProperties(props);
        GatewayHttpServer server = new GatewayHttpServer(8080, router);
        server.start();
        System.out.println("Gateway listening on http://localhost:8080/gateway");
        System.out.println("Press Ctrl+C to stop.");
    }
}
