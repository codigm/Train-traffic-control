package com.railways.train_scheduler.service;

import com.railways.train_scheduler.model.scheduling.Reservation;
import com.railways.train_scheduler.model.scheduling.RouteSegment;
import com.railways.train_scheduler.model.core.Track;
import com.railways.train_scheduler.model.core.Train;
import com.railways.train_scheduler.repository.ReservationRepository;
import com.railways.train_scheduler.repository.TrackRepository;
import com.railways.train_scheduler.repository.TrainRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import jakarta.annotation.PostConstruct;

@Service
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final TrackRepository trackRepository;
    private final TrainRepository trainRepository;

    // Thread-safe: ConcurrentHashMap + CopyOnWriteArrayList for safe concurrent reads/writes
    private final Map<String, CopyOnWriteArrayList<Reservation>> reservationCache = new ConcurrentHashMap<>();

    public ReservationService(ReservationRepository reservationRepository,
                              TrackRepository trackRepository,
                              TrainRepository trainRepository) {
        this.reservationRepository = reservationRepository;
        this.trackRepository = trackRepository;
        this.trainRepository = trainRepository;
    }

    @PostConstruct
    public void loadCache() {
        reservationCache.clear();
        for (Reservation r : reservationRepository.findAll()) {
            reservationCache.computeIfAbsent(r.getTrackSectionId(), k -> new CopyOnWriteArrayList<>()).add(r);
        }
        log.info("Reservation cache loaded with {} track sections", reservationCache.size());
    }

    public List<Reservation> findOverlapping(String trackId, LocalDateTime start, LocalDateTime end) {
        List<Reservation> all = reservationCache.getOrDefault(trackId, new CopyOnWriteArrayList<>());
        List<Reservation> overlaps = new ArrayList<>();
        for (Reservation r : all) {
            if (r.getStartTime().isBefore(end) && r.getEndTime().isAfter(start)) {
                overlaps.add(r);
            }
        }
        return overlaps;
    }

    public int getCapacity(@NonNull String trackId) {
        Track sec = trackRepository.findById(trackId).orElse(null);
        return sec != null ? Math.max(1, sec.getCapacity()) : 1;
    }

    public boolean canReserve(Train train, Track track, LocalDateTime start, LocalDateTime end) {
        List<Reservation> overlaps = findOverlapping(track.getId(), start, end);

        // Pre-load overlapping trains in a batch to avoid N+1 queries
        Map<String, Train> trainCache = new java.util.HashMap<>();
        for (Reservation r : overlaps) {
            if (r.getTrainId() != null && !trainCache.containsKey(r.getTrainId())) {
                trainRepository.findById(Objects.requireNonNull(r.getTrainId())).ifPresent(t -> trainCache.put(t.getId(), t));
            }
        }

        for (Reservation r : overlaps) {
            Train other = trainCache.get(r.getTrainId());
            if (other != null && isHigherPriority(other, train)) {
                return false;
            }
        }

        // Check reverse track for SINGLE tracks (head-on collision prevention)
        if (track.getTrackType() == Track.TrackType.SINGLE) {
            Track reverseTrack = trackRepository.findByFromStationAndToStation(track.getToStation(), track.getFromStation()).orElse(null);
            if (reverseTrack != null) {
                List<Reservation> reverseOverlaps = findOverlapping(reverseTrack.getId(), start, end);
                if (!reverseOverlaps.isEmpty()) {
                    return false;
                }
            }
        }

        return overlaps.size() < track.getCapacity();
    }

    private boolean isHigherPriority(Train t1, Train t2) {
        int p1 = t1.getType() != null ? t1.getType().getPriority() : 0;
        int p2 = t2.getType() != null ? t2.getType().getPriority() : 0;
        return p1 > p2;
    }

    /**
     * Reserves tracks for a train's route segments.
     * Synchronized to prevent race conditions during concurrent reservation attempts.
     */
    public synchronized void reserveMany(String planId, String trainId, List<RouteSegment> segments) {
        Train train = trainRepository.findById(Objects.requireNonNull(trainId)).orElse(null);
        if (train == null) {
            throw new RuntimeException("Train not found: " + trainId);
        }

        int accumulatedDelayMinutes = 0;

        for (RouteSegment seg : segments) {
            Track track = trackRepository.findById(Objects.requireNonNull(seg.getSectionId())).orElse(null);
            if (track == null) continue;

            LocalDateTime start = seg.getStartTime().plusMinutes(accumulatedDelayMinutes);
            LocalDateTime end = seg.getEndTime().plusMinutes(accumulatedDelayMinutes).plusMinutes(track.getSafeGapTimeMinutes());

            boolean reserved = false;
            int maxRetries = 5;

            for (int attempt = 0; attempt < maxRetries; attempt++) {
                if (canReserve(train, track, start, end)) {
                    Reservation r = new Reservation();
                    r.setTrackSectionId(track.getId());
                    r.setTrainId(trainId);
                    r.setStartTime(start);
                    r.setEndTime(end);
                    r.setPlanId(planId);
                    Reservation saved = reservationRepository.save(r);
                    reservationCache.computeIfAbsent(track.getId(), k -> new CopyOnWriteArrayList<>()).add(saved);

                    // Add reverse lock for SINGLE track
                    if (track.getTrackType() == Track.TrackType.SINGLE) {
                        Track reverseTrack = trackRepository.findByFromStationAndToStation(track.getToStation(), track.getFromStation()).orElse(null);
                        if (reverseTrack != null) {
                            Reservation rr = new Reservation();
                            rr.setTrackSectionId(reverseTrack.getId());
                            rr.setTrainId(trainId);
                            rr.setStartTime(start);
                            rr.setEndTime(end);
                            rr.setPlanId(planId);
                            Reservation savedRev = reservationRepository.save(rr);
                            reservationCache.computeIfAbsent(reverseTrack.getId(), k -> new CopyOnWriteArrayList<>()).add(savedRev);
                        }
                    }
                    
                    seg.setStartTime(start);
                    seg.setEndTime(end.minusMinutes(track.getSafeGapTimeMinutes()));
                    
                    reserved = true;
                    break;
                } else {
                    start = start.plusMinutes(5);
                    end = end.plusMinutes(5);
                    accumulatedDelayMinutes += 5;
                }
            }

            if (!reserved) {
                log.warn("Train {} holding before section {}", trainId, track.getId());
                throw new RuntimeException("Track capacity full. Train " + trainId + " cannot reserve track " + track.getId());
            }
        }
    }

    public void cancelReservationsForPlan(String planId) {
        List<Reservation> list = reservationRepository.findByPlanId(planId);
        reservationRepository.deleteAll(Objects.requireNonNull(list));
        loadCache();
        log.info("Cancelled reservations for plan {}", planId);
    }

    public void holdTrainAt(Track track, Train train, LocalDateTime holdUntil) {
        train.setEarliestDeparture(holdUntil.toString());
    }
}
