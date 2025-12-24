package com.lobox.imdb.metrics.boundary;

import com.lobox.imdb.metrics.control.MetricService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/metrics")
@RequiredArgsConstructor
public class MetricResource {

    private final MetricService metricsService;

    @GetMapping("/http-requests/count")
    public long getHttpRequestCount() {
        return metricsService.getHttpRequestCount();
    }
}
