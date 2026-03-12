package org.example.utils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class CustomHttpClient {

    private static final String AUTHORIZATION = "Authorization";
    private static final String CONTENT_TYPE = "Content-Type";
    private static final String BEARER = "Bearer ";
    private static final String APPLICATION_JSON = "application/json";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public HttpRequest postWithJson(String apiKey, String json, String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(path))
                .header(AUTHORIZATION, BEARER + apiKey)
                .header(CONTENT_TYPE, APPLICATION_JSON)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    public HttpRequest get(String apiKey, String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(path))
                .header(AUTHORIZATION, BEARER + apiKey)
                .header(CONTENT_TYPE, APPLICATION_JSON)
                .GET()
                .build();
    }

    public HttpResponse<String> useRequest(HttpRequest httpRequest) throws IOException, InterruptedException {
        return this.httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    }

    public HttpClient getHttpClient() {
        return httpClient;
    }
}
