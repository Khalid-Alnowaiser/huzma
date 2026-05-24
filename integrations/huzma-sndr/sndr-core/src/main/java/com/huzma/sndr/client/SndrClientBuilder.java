package com.huzma.sndr.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.huzma.sndr.internal.SndrJson;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.JdkClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Objects;

/**
 * Fluent builder for {@link SndrClient}. Obtain one via {@link SndrClient#builder()}.
 *
 * <p>The simplest usage only needs an API key; everything else has sensible defaults:
 *
 * <pre>{@code
 * SndrClient client = SndrClient.builder().apiKey("sndr_live_...").build();
 * }</pre>
 *
 * <p>Advanced callers can supply a fully-configured {@link WebClient} (e.g. with custom
 * connection pooling or interceptors), in which case base URL, auth, and timeouts are the
 * responsibility of that {@code WebClient}.
 */
public final class SndrClientBuilder {

    private static final String DEFAULT_BASE_URL = "https://api.sndr.sh";

    private String apiKey;
    private String baseUrl = DEFAULT_BASE_URL;
    private Duration timeout = Duration.ofSeconds(10);
    private Duration connectTimeout = Duration.ofSeconds(5);
    private WebClient webClient;
    private ObjectMapper objectMapper;

    SndrClientBuilder() {
    }

    public SndrClientBuilder apiKey(String apiKey) {
        this.apiKey = apiKey;
        return this;
    }

    public SndrClientBuilder baseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        return this;
    }

    /** Read timeout for each request. Defaults to 10s. */
    public SndrClientBuilder timeout(Duration timeout) {
        this.timeout = timeout;
        return this;
    }

    /** Connection timeout. Defaults to 5s. */
    public SndrClientBuilder connectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
        return this;
    }

    /** Supply a pre-configured {@link WebClient}; base URL, auth, and timeouts are then up to you. */
    public SndrClientBuilder webClient(WebClient webClient) {
        this.webClient = webClient;
        return this;
    }

    /** Override the JSON mapper. Most callers should leave the default. */
    public SndrClientBuilder objectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        return this;
    }

    public SndrClient build() {
        ObjectMapper mapper = objectMapper != null ? objectMapper : SndrJson.newObjectMapper();
        WebClient client = webClient != null ? webClient : buildDefaultWebClient();
        return new DefaultSndrClient(client, mapper, timeout);
    }

    private WebClient buildDefaultWebClient() {
        Objects.requireNonNull(apiKey, "apiKey is required (or supply your own WebClient)");
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();
        // Read timeout is enforced per-request by the blocking call in DefaultSndrClient;
        // JdkClientHttpConnector#setReadTimeout only exists from Spring 6.2.
        JdkClientHttpConnector connector = new JdkClientHttpConnector(httpClient);
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(connector)
                .build();
    }
}
