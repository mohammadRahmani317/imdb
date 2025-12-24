package com.lobox.imdb.metrics.control;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class HttpRequestCountingFilter extends OncePerRequestFilter {

    private final MetricServiceImpl metricsService;

    public HttpRequestCountingFilter(MetricServiceImpl metricsService) {
        this.metricsService = metricsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        ContentCachingRequestWrapper requestWrapper =
                new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper =
                new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        try {
            metricsService.incrementHttpRequests();
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            logRequest(requestWrapper);
            logResponse(responseWrapper, System.currentTimeMillis() - startTime);
            responseWrapper.copyBodyToResponse(); // very important!
        }
    }

    private void logRequest(ContentCachingRequestWrapper request) {
        String body = new String(
                request.getContentAsByteArray(),
                StandardCharsets.UTF_8
        );

        log.info("""
                        HTTP REQUEST
                        Method: {}
                        URI: {}
                        Query: {}
                        Body: {}
                        """,
                request.getMethod(),
                request.getRequestURI(),
                request.getQueryString(),
                body
        );
    }

    private void logResponse(ContentCachingResponseWrapper response, long durationMs) {
        String body = new String(
                response.getContentAsByteArray(),
                StandardCharsets.UTF_8
        );

        log.info("""
                        HTTP RESPONSE
                        Status: {}
                        Duration: {} ms
                        Body: {}
                        """,
                response.getStatus(),
                durationMs,
                body
        );
    }

}
