package org.pileka.birdwatching_logging_commons.config;

import org.pileka.birdwatching_logging_commons.correlation.CorrelationIdRequestInitializer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(RestClientCustomizer.class)
public class CorrelationIdRestClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CorrelationIdRequestInitializer correlationIdRequestInitializer() {
        return new CorrelationIdRequestInitializer();
    }

    @Bean
    public RestClientCustomizer correlationIdRestClientCustomizer(
            CorrelationIdRequestInitializer correlationIdRequestInitializer) {
        return builder -> builder.requestInitializer(correlationIdRequestInitializer);
    }
}
