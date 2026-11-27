package com.railways.train_scheduler.service;

import com.railways.train_scheduler.model.core.Track;
import com.railways.train_scheduler.model.monitoring.Event;
import com.railways.train_scheduler.repository.EventRepository;
import com.railways.train_scheduler.repository.TrackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EmergencyHandlingService {

    private static final Logger log = LoggerFactory.getLogger(EmergencyHandlingService.class);

    private final TrackRepository trackRepository;
    private final EventRepository eventRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final com.railways.train_scheduler.service.ai.DynamicRescheduler dynamicRescheduler;

    public EmergencyHandlingService(TrackRepository trackRepository, EventRepository eventRepository, SimpMessagingTemplate messagingTemplate, com.railways.train_scheduler.service.ai.DynamicRescheduler dynamicRescheduler) {
        this.trackRepository = trackRepository;
        this.eventRepository = eventRepository;
        this.messagingTemplate = messagingTemplate;
        this.dynamicRescheduler = dynamicRescheduler;
    }

    public Event reportEmergency(@NonNull String trackId, String eventType, String description) {
        // Handle system-wide halt
        if ("SYSTEM_HALT".equals(eventType)) {
            return haltAllTraffic(description);
        }

        Optional<Track> optionalTrack = trackRepository.findById(trackId);
        
        if (optionalTrack.isPresent()) {
            Track track = optionalTrack.get();
            // Don't shut down the track completely if it's just weather, speed restrictions are handled by AI
            if (!"SEVERE_WEATHER".equals(eventType)) {
                track.setOperational(false);
            }
            trackRepository.save(Objects.requireNonNull(track));
            log.warn("Emergency reported on track {}: {} - {}", trackId, eventType, description);
        }

        Event event = new Event();
        event.setSectionId(trackId);
        event.setEventType(eventType);
        event.setDescription(description);
        event.setTimestamp(LocalDateTime.now());
        
        Event savedEvent = eventRepository.save(event);
        messagingTemplate.convertAndSend("/topic/emergencies", savedEvent);
        
        // Trigger AI dynamic recalculation for any trains scheduled to pass this broken track
        dynamicRescheduler.recalculateAffectedTrains(trackId);
        
        return savedEvent;
    }

    /**
     * Halts ALL traffic system-wide by marking every track as non-operational.
     */
    public Event haltAllTraffic(String description) {
        List<Track> allTracks = trackRepository.findAll();
        for (Track track : allTracks) {
            track.setOperational(false);
            trackRepository.save(track);
        }
        log.error("SYSTEM HALT: All {} tracks marked non-operational. Reason: {}", allTracks.size(), description);

        Event event = new Event();
        event.setSectionId("ALL_TRACKS");
        event.setEventType("SYSTEM_HALT");
        event.setDescription(description != null ? description : "Critical: All traffic halted by manual override.");
        event.setTimestamp(LocalDateTime.now());

        Event savedEvent = eventRepository.save(event);
        messagingTemplate.convertAndSend("/topic/emergencies", savedEvent);
        return savedEvent;
    }

    /**
     * Resumes ALL traffic system-wide by marking every track as operational.
     */
    public Event resumeAllTraffic() {
        List<Track> allTracks = trackRepository.findAll();
        for (Track track : allTracks) {
            track.setOperational(true);
            trackRepository.save(track);
        }
        log.info("SYSTEM RESUME: All {} tracks restored to operational.", allTracks.size());

        Event event = new Event();
        event.setSectionId("ALL_TRACKS");
        event.setEventType("SYSTEM_RESUME");
        event.setDescription("All traffic resumed. System operational.");
        event.setTimestamp(LocalDateTime.now());

        Event savedEvent = eventRepository.save(event);
        messagingTemplate.convertAndSend("/topic/emergencies", savedEvent);
        return savedEvent;
    }

    public Event resolveEmergency(@NonNull String trackId) {
        Optional<Track> optionalTrack = trackRepository.findById(trackId);
        
        if (optionalTrack.isPresent()) {
            Track track = optionalTrack.get();
            track.setOperational(true);
            trackRepository.save(track);
        }

        Event event = new Event();
        event.setSectionId(trackId);
        event.setEventType("EMERGENCY_RESOLVED");
        event.setDescription("Emergency resolved on track " + trackId);
        event.setTimestamp(LocalDateTime.now());
        
        Event savedEvent = eventRepository.save(event);
        messagingTemplate.convertAndSend("/topic/emergencies", savedEvent);
        log.info("Emergency resolved on track {}", trackId);
        return savedEvent;
    }
}
