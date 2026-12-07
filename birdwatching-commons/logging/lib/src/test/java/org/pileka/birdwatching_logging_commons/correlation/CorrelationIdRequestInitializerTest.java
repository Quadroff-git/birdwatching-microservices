package org.pileka.birdwatching_logging_commons.correlation;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.http.client.MockClientHttpRequest;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdRequestInitializerTest {

    private final CorrelationIdRequestInitializer initializer = new CorrelationIdRequestInitializer();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void copiesCorrelationIdToOutgoingRequestHeader() {
        MDC.put(CorrelationId.MDC_KEY, "correlation-id-42");
        MockClientHttpRequest request = new MockClientHttpRequest();

        initializer.initialize(request);

        assertThat(request.getHeaders().getFirst(CorrelationId.HEADER_NAME))
                .isEqualTo("correlation-id-42");
    }

    @Test
    void omitsHeaderWhenMdcHasNoCorrelationId() {
        MockClientHttpRequest request = new MockClientHttpRequest();

        initializer.initialize(request);

        assertThat(request.getHeaders().getFirst(CorrelationId.HEADER_NAME)).isNull();
    }

    @Test
    void omitsHeaderWhenMdcValueIsBlank() {
        MDC.put(CorrelationId.MDC_KEY, "   ");
        MockClientHttpRequest request = new MockClientHttpRequest();

        initializer.initialize(request);

        assertThat(request.getHeaders().getFirst(CorrelationId.HEADER_NAME)).isNull();
    }
}
