package com.railways.train_scheduler.service;

import com.railways.train_scheduler.config.KafkaConfig;
import com.railways.train_scheduler.model.planning.Plan;
import com.railways.train_scheduler.model.scheduling.RouteSegment;
import com.railways.train_scheduler.model.monitoring.LiveState;
import com.railways.train_scheduler.repository.PlanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Profile("simulation")
public class MockIoTProducer {

    private static final Logger log = LoggerFactory.getLogger(MockIoTProducer.class);

    private final PlanRepository planRepository;
    private final KafkaTemplate<String, LiveState> kafkaTemplate;

    // Simulation clock starts now
    private LocalDateTime currentSimulationTime = LocalDateTime.now();

    public MockIoTProducer(PlanRepository planRepository, KafkaTemplate<String, LiveState> kafkaTemplate) {
        this.planRepository = planRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    // Tick the simulation clock forward 1 minute every 5 real seconds
    @Scheduled(fixedRate = 5000)
    public void generateMockTelemetry() {
        currentSimulationTime = currentSimulationTime.plusMinutes(1);
        
        List<Plan> activePlans = planRepository.findAll();
        log.debug("Mocking IoT telemetry for active plans: {}", activePlans.size());
        
        for (Plan plan : activePlans) {
            if (plan.getRoute() == null || plan.getRoute().isEmpty()) continue;

            // Find where the train is at currentSimulationTime
            RouteSegment currentSegment = null;
            for (RouteSegment seg : plan.getRoute()) {
                if (!currentSimulationTime.isBefore(seg.getStartTime()) && currentSimulationTime.isBefore(seg.getEndTime())) {
                    currentSegment = seg;
                    break;
                }
            }

            if (currentSegment != null) {
                // Generate synthetic IoT ping
                LiveState ping = new LiveState();
                ping.setId(UUID.randomUUID().toString());
                ping.setTrainId(plan.getTrainId());
                ping.setCurrentSectionId(currentSegment.getSectionId());
                ping.setExpectedArrival(currentSegment.getEndTime());
                ping.setExpectedDeparture(currentSegment.getEndTime());
                ping.setDelayInMinutes(0); // If it's matching the plan perfectly

                // Push to Kafka instead of calling LiveStateService directly
                kafkaTemplate.send(KafkaConfig.TELEMETRY_TOPIC, ping.getTrainId(), ping);
            }
        }
    }

    public LocalDateTime getCurrentSimulationTime() {
        return currentSimulationTime;
    }
}
