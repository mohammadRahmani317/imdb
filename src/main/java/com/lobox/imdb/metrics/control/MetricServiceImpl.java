package com.lobox.imdb.metrics.control;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
public class MetricServiceImpl implements MetricService {
    private final AtomicLong httpRequestCounter = new AtomicLong(0);


    public void incrementHttpRequests() {
        httpRequestCounter.incrementAndGet();
    }

    @Override
    public long getHttpRequestCount() {
        return httpRequestCounter.get();
    }
}
