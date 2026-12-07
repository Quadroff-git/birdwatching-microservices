package org.pileka.birdwatching_logging_commons.config;

import org.junit.jupiter.api.Test;
import org.pileka.birdwatching_logging_commons.correlation.CorrelationIdFilter;
import org.pileka.birdwatching_logging_commons.correlation.CorrelationIdRequestInitializer;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.core.Ordered;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdAutoConfigurationTest {

    private final WebApplicationContextRunner servletRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CorrelationIdServletAutoConfiguration.class));

    private final ApplicationContextRunner restClientRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CorrelationIdRestClientAutoConfiguration.class));

    @Test
    void registersCorrelationIdFilterForServletApplications() {
        servletRunner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdFilter.class);
            assertThat(context.getBean(CorrelationIdFilter.class).getOrder())
                    .isEqualTo(Ordered.HIGHEST_PRECEDENCE);
        });
    }

    @Test
    void backsOffWhenApplicationDefinesItsOwnFilter() {
        servletRunner.withBean(CorrelationIdFilter.class, CorrelationIdFilter::new)
                .run(context -> assertThat(context).hasSingleBean(CorrelationIdFilter.class));
    }

    @Test
    void registersInitializerAndRestClientCustomizer() {
        restClientRunner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdRequestInitializer.class);
            assertThat(context).hasSingleBean(RestClientCustomizer.class);
        });
    }

    @Test
    void keepsApplicationRestClientCustomizers() {
        restClientRunner
                .withBean("applicationCustomizer", RestClientCustomizer.class, () -> builder -> {
                })
                .run(context -> assertThat(context.getBeansOfType(RestClientCustomizer.class)).hasSize(2));
    }
}
