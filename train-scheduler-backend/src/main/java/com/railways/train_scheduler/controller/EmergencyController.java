package com.railways.train_scheduler.controller;

import com.railways.train_scheduler.model.monitoring.Event;
import com.railways.train_scheduler.repository.EventRepository;
import com.railways.train_scheduler.service.EmergencyHandlingService;
import com.railways.train_scheduler.security.AuditLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/emergency")
@Tag(name = "Emergency Controller", description = "Handles emergency halting, resuming, and tracking of traffic incidents.")
public class EmergencyController {
    
    private final EmergencyHandlingService emergencyHandlingService;
    private final EventRepository eventRepository;

    public EmergencyController(EmergencyHandlingService emergencyHandlingService, EventRepository eventRepository) {
        this.emergencyHandlingService = emergencyHandlingService;
        this.eventRepository = eventRepository;
    }

    @PostMapping("/report")
    @Operation(summary = "Report an emergency", description = "Report a new emergency on a specific track.")
    public ResponseEntity<Event> reportEmergency(@RequestBody Map<String, String> payload) {
        String trackId = payload.get("trackId");
        String eventType = payload.get("eventType");
        String description = payload.get("description");

        if (trackId == null || eventType == null) {
            return ResponseEntity.badRequest().build();
        }

        Event event = emergencyHandlingService.reportEmergency(trackId, eventType, description);
        return ResponseEntity.ok(event);
    }

    @PostMapping("/halt-all")
    @AuditLog(action = "HALT_ALL_TRAFFIC")
    @Operation(summary = "Halt all traffic", description = "Triggers an immediate system-wide halt. Requires ADMIN role.")
    public ResponseEntity<Event> haltAllTraffic(@RequestBody(required = false) Map<String, String> payload) {
        String description = payload != null ? payload.get("description") : "Critical: All traffic halted by manual override.";
        Event event = emergencyHandlingService.haltAllTraffic(description);
        return ResponseEntity.ok(event);
    }

    @PostMapping("/resume-all")
    @AuditLog(action = "RESUME_ALL_TRAFFIC")
    @Operation(summary = "Resume all traffic", description = "Lifts a system-wide halt and resumes traffic flow. Requires ADMIN role.")
    public ResponseEntity<Event> resumeAllTraffic() {
        Event event = emergencyHandlingService.resumeAllTraffic();
        return ResponseEntity.ok(event);
    }

    @PostMapping("/resolve/{trackId}")
    @Operation(summary = "Resolve an emergency", description = "Marks a specific emergency on a track as resolved.")
    public ResponseEntity<Event> resolveEmergency(@PathVariable @NonNull String trackId) {
        Event event = emergencyHandlingService.resolveEmergency(trackId);
        return ResponseEntity.ok(event);
    }

    @GetMapping("/events")
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventRepository.findAll());
    }
}
