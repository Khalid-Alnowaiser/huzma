package com.huzma.sndr.autoconfigure;

import com.huzma.sndr.client.SndrClient;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class SndrAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SndrAutoConfiguration.class));

    @Test
    void createsClientWhenApiKeyPresent() {
        runner.withPropertyValues("huzma.sndr.api-key=sndr_test_key")
                .run(context -> assertThat(context).hasSingleBean(SndrClient.class));
    }

    @Test
    void noClientWhenApiKeyMissing() {
        runner.run(context -> assertThat(context).doesNotHaveBean(SndrClient.class));
    }

    @Test
    void noClientWhenDisabled() {
        runner.withPropertyValues(
                        "huzma.sndr.enabled=false",
                        "huzma.sndr.api-key=sndr_test_key")
                .run(context -> assertThat(context).doesNotHaveBean(SndrClient.class));
    }

    @Test
    void bindsProperties() {
        runner.withPropertyValues(
                        "huzma.sndr.api-key=sndr_test_key",
                        "huzma.sndr.base-url=https://example.test",
                        "huzma.sndr.timeout=3s")
                .run(context -> {
                    SndrProperties properties = context.getBean(SndrProperties.class);
                    assertThat(properties.getBaseUrl()).isEqualTo("https://example.test");
                    assertThat(properties.getTimeout()).isEqualTo(Duration.ofSeconds(3));
                });
    }

    @Test
    void backsOffWhenUserDefinesClient() {
        SndrClient custom = Mockito.mock(SndrClient.class);
        runner.withPropertyValues("huzma.sndr.api-key=sndr_test_key")
                .withBean("customSndrClient", SndrClient.class, () -> custom)
                .run(context -> assertThat(context).getBean(SndrClient.class).isSameAs(custom));
    }
}
