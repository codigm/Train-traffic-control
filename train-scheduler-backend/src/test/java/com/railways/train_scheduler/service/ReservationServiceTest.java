package com.railways.train_scheduler.service;

import com.railways.train_scheduler.model.core.Track;
import com.railways.train_scheduler.model.core.Train;
import com.railways.train_scheduler.model.scheduling.Reservation;
import com.railways.train_scheduler.repository.ReservationRepository;
import com.railways.train_scheduler.repository.TrackRepository;
import com.railways.train_scheduler.repository.TrainRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private TrackRepository trackRepository;

    @Mock
    private TrainRepository trainRepository;

    @InjectMocks
    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        reservationService.loadCache();
    }

    @Test
    void testCanReserve_Success() {
        String trackId = "TRK-1";
        LocalDateTime start = LocalDateTime.parse("2023-10-10T10:00:00");
        LocalDateTime end = LocalDateTime.parse("2023-10-10T10:30:00");

        Train train = new Train();
        train.setId("T1");
        train.setType(Train.TrainType.EXPRESS);

        Track track = new Track();
        track.setId(trackId);
        track.setCapacity(1);
        track.setTrackType(Track.TrackType.DOUBLE);

        when(reservationRepository.findAll()).thenReturn(Collections.emptyList());
        reservationService.loadCache(); // clear/reload

        boolean success = reservationService.canReserve(train, track, start, end);

        assertTrue(success, "Should be able to reserve empty track");
    }

    @Test
    void testCanReserve_OverlapFail() {
        String trackId = "TRK-1";
        LocalDateTime start = LocalDateTime.parse("2023-10-10T10:00:00");
        LocalDateTime end = LocalDateTime.parse("2023-10-10T10:30:00");

        Train requestingTrain = new Train();
        requestingTrain.setId("T1");
        requestingTrain.setType(Train.TrainType.FREIGHT);

        Track track = new Track();
        track.setId(trackId);
        track.setCapacity(1);
        track.setTrackType(Track.TrackType.DOUBLE);

        Reservation existing = new Reservation();
        existing.setTrackSectionId(trackId);
        existing.setTrainId("T2");
        existing.setStartTime(LocalDateTime.parse("2023-10-10T09:45:00"));
        existing.setEndTime(LocalDateTime.parse("2023-10-10T10:15:00"));

        Train existingTrain = new Train();
        existingTrain.setId("T2");
        existingTrain.setType(Train.TrainType.EXPRESS);

        when(reservationRepository.findAll()).thenReturn(Arrays.asList(existing));
        reservationService.loadCache(); 

        when(trainRepository.findById("T2")).thenReturn(Optional.of(existingTrain));

        boolean success = reservationService.canReserve(requestingTrain, track, start, end);

        assertFalse(success, "Freight train should fail to reserve due to Express train overlap");
    }
}
