package com.huzma.sndr.autoconfigure;

import com.huzma.sndr.client.SndrClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;

/**
 * Registers a {@link SndrClient} bean when {@code huzma.sndr.api-key} is set and the
 * integration is enabled (the default).
 *
 * <p>Define your own {@code SndrClient} bean to override the auto-configured one.
 */
@AutoConfiguration
@EnableConfigurationProperties(SndrProperties.class)
@ConditionalOnProperty(prefix = "huzma.sndr", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SndrAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @Conditional(OnSndrApiKeyCondition.class)
    public SndrClient sndrClient(SndrProperties properties) {
        return SndrClient.builder()
                .apiKey(properties.getApiKey())
                .baseUrl(properties.getBaseUrl())
                .timeout(properties.getTimeout())
                .connectTimeout(properties.getConnectTimeout())
                .build();
    }
}
