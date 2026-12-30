package com.hcl.assignment09.config;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    void generatesCorrelationIdWhenHeaderIsMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            assertNotNull(MDC.get(CorrelationIdFilter.MDC_KEY));
        });

        assertTrue(response.getHeader(CorrelationIdFilter.HEADER_NAME) != null);
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY));
    }

    @Test
    void reusesValidSuppliedCorrelationIdAndCleansMdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CorrelationIdFilter.HEADER_NAME, "valid-correlation-123");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            assertEquals("valid-correlation-123", MDC.get(CorrelationIdFilter.MDC_KEY));
        });

        assertEquals("valid-correlation-123",
                response.getHeader(CorrelationIdFilter.HEADER_NAME));
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY));
    }

    @Test
    void replacesInvalidCorrelationIdAndSetsResponseHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CorrelationIdFilter.HEADER_NAME, "bad id\nwith newline");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                assertNotNull(MDC.get(CorrelationIdFilter.MDC_KEY)));

        String correlationId = response.getHeader(CorrelationIdFilter.HEADER_NAME);
        assertNotNull(correlationId);
        assertTrue(CorrelationIdFilter.isValid(correlationId));
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY));
    }
}
