package de.inasys.download.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${webclient.max-in-memory-size:10485760}") // Default to 10 MB if not set
    private Integer maxInMemorySize;

    @Bean
    public WebClient webClient() {
        var strategies = ExchangeStrategies.builder()
                // Set the maximum in-memory size for buffering responses to 10 MB
                // To avoid DataBufferLimitException, when processing large XML responses
                .codecs(configurer ->
                        configurer.defaultCodecs().maxInMemorySize(maxInMemorySize)
                )
                .build();

        return WebClient.builder()
                .exchangeStrategies(strategies)
                .build();
    }
}
