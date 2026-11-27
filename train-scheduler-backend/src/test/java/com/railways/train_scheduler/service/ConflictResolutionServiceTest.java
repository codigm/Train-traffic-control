package com.railways.train_scheduler.service;

import com.railways.train_scheduler.model.planning.Plan;
import com.railways.train_scheduler.model.scheduling.RouteSegment;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConflictResolutionServiceTest {

    private final ConflictResolutionService conflictResolutionService = new ConflictResolutionService();

    @Test
    void testResolveConflicts_HasOverlap() {
        Plan p1 = new Plan();
        p1.setTrainId("T1");
        p1.setTrainType("EXPRESS");
        RouteSegment rs1 = new RouteSegment();
        rs1.setSectionId("TRK-1");
        rs1.setStartTime(LocalDateTime.parse("2023-10-10T10:00:00"));
        rs1.setEndTime(LocalDateTime.parse("2023-10-10T11:00:00"));
        p1.setRoute(Arrays.asList(rs1));

        Plan p2 = new Plan();
        p2.setTrainId("T2");
        p2.setTrainType("FREIGHT");
        RouteSegment rs2 = new RouteSegment();
        rs2.setSectionId("TRK-1");
        rs2.setStartTime(LocalDateTime.parse("2023-10-10T10:30:00"));
        rs2.setEndTime(LocalDateTime.parse("2023-10-10T11:30:00"));
        p2.setRoute(Arrays.asList(rs2));

        List<Plan> plans = Arrays.asList(p1, p2);

        List<Plan> resolved = conflictResolutionService.resolveConflicts(plans);
        
        // P1 should keep its route, P2 should have empty route
        assertEquals(2, resolved.size());
        assertEquals("T1", resolved.get(0).getTrainId());
        assertEquals(1, resolved.get(0).getRoute().size());
        
        assertEquals("T2", resolved.get(1).getTrainId());
        assertTrue(resolved.get(1).getRoute().isEmpty(), "Freight train should be held at source due to conflict");
    }
}
