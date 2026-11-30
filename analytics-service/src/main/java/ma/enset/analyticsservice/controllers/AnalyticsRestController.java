package ma.enset.analyticsservice.controllers;

import lombok.AllArgsConstructor;
import ma.enset.analyticsservice.models.OrderAnalytics;
import ma.enset.analyticsservice.services.OrderKafkaStreamsService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/analytics")
@AllArgsConstructor
@CrossOrigin("*")
public class AnalyticsRestController {

    private final OrderKafkaStreamsService streamsService;

    @GetMapping("/latest")
    public OrderAnalytics getLatestAnalytics() {
        return streamsService.getLatestAnalytics().getOrDefault("LATEST", OrderAnalytics.builder()
                .timestamp(Instant.now())
                .orderCount(0)
                .totalAmount(0.0)
                .averageAmount(0.0)
                .windowDuration("5 seconds")
                .build());
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamRealTimeAnalytics() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            try {
                OrderAnalytics data = getLatestAnalytics();
                emitter.send(data);
            } catch (IOException e) {
                emitter.complete();
            }
        }, 0, 1, java.util.concurrent.TimeUnit.SECONDS);
        return emitter;
    }
}
