package com.railways.train_scheduler.service;

import com.railways.train_scheduler.model.planning.Plan;
import com.railways.train_scheduler.model.scheduling.RouteSegment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConflictResolutionService {

    private static final Logger log = LoggerFactory.getLogger(ConflictResolutionService.class);

    /**
     * Detects and resolves scheduling conflicts across all plans.
     * Higher-priority trains keep their routes; lower-priority conflicting trains are held at source.
     */
    public List<Plan> resolveConflicts(List<Plan> plans) {
        // Sort by priority (highest first)
        plans.sort((p1, p2) -> getPriority(p2) - getPriority(p1));

        List<Plan> resolved = new ArrayList<>();

        for (int i = 0; i < plans.size(); i++) {
            Plan current = plans.get(i);
            if (current.getRoute() == null || current.getRoute().isEmpty()) {
                resolved.add(current);
                continue;
            }

            boolean hasConflict = false;

            // Check against all higher-priority plans already resolved
            for (Plan higher : resolved) {
                if (higher.getRoute() == null || higher.getRoute().isEmpty()) continue;
                if (getPriority(higher) <= getPriority(current)) continue;

                // Check for overlapping segments on the same track
                for (RouteSegment seg1 : current.getRoute()) {
                    for (RouteSegment seg2 : higher.getRoute()) {
                        if (seg1.getSectionId().equals(seg2.getSectionId())) {
                            // Time overlap check
                            if (seg1.getStartTime().isBefore(seg2.getEndTime()) &&
                                seg1.getEndTime().isAfter(seg2.getStartTime())) {
                                hasConflict = true;
                                log.warn("Conflict detected: Train {} (priority {}) conflicts with Train {} (priority {}) on track {}",
                                        current.getTrainId(), getPriority(current),
                                        higher.getTrainId(), getPriority(higher),
                                        seg1.getSectionId());
                                break;
                            }
                        }
                    }
                    if (hasConflict) break;
                }
            }

            if (hasConflict) {
                // Hold lower-priority train at source
                log.info("Holding train {} at source due to conflict with higher-priority train", current.getTrainId());
                current.setRoute(new ArrayList<>());
            }

            resolved.add(current);
        }

        return resolved;
    }

    private int getPriority(Plan plan) {
        if (plan.getTrainType() == null) return 0;
        switch (plan.getTrainType()) {
            case "EXPRESS": return 3;
            case "LOCAL": return 2;
            case "FREIGHT": return 1;
            default: return 0;
        }
    }
}
