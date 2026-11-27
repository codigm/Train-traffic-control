package com.railways.train_scheduler.service;

import com.railways.train_scheduler.model.monitoring.LiveState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaTelemetryConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaTelemetryConsumer.class);
    private final LiveStateService liveStateService;

    public KafkaTelemetryConsumer(LiveStateService liveStateService) {
        this.liveStateService = liveStateService;
    }

    @KafkaListener(topics = "train-telemetry-stream", groupId = "train-telemetry-group")
    public void consumeTelemetry(LiveState telemetryEvent) {
        log.debug("Received telemetry event for train: {}", telemetryEvent.getTrainId());
        
        // Pass the consumed event to the LiveStateService which will:
        // 1. Save it to MongoDB
        // 2. Broadcast it to the React frontend via WebSockets
        liveStateService.updateLiveState(telemetryEvent);
    }
}
