package com.huzma.sndr.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuration for the SNDR client, bound from {@code huzma.sndr.*}.
 *
 * <pre>{@code
 * huzma:
 *   sndr:
 *     enabled: true
 *     api-key: ${SNDR_API_KEY}
 *     base-url: https://api.sndr.sh
 *     timeout: 10s
 * }</pre>
 */
@ConfigurationProperties(prefix = "huzma.sndr")
public class SndrProperties {

    /** Whether the SNDR integration is enabled. */
    private boolean enabled = true;

    /** Bearer API key. Required for the client bean to be created. */
    private String apiKey;

    /** Base URL of the SNDR API. */
    private String baseUrl = "https://api.sndr.sh";

    /** Per-request read timeout. */
    private Duration timeout = Duration.ofSeconds(10);

    /** Connection timeout. */
    private Duration connectTimeout = Duration.ofSeconds(5);

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }
}
