package com.gateway.core;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class HttpAdapter implements ProtocolAdapter {
    private final HttpClient client = HttpClient.newHttpClient();

    @Override
    public String forward(Route route, String payload) throws Exception {
        URI uri = URI.create(route.address());
        HttpRequest req = HttpRequest.newBuilder(uri)
                .header("Content-Type", "text/plain; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return resp.body();
    }
}
