package com.railways.train_scheduler.service;

import com.railways.train_scheduler.model.core.Station;
import com.railways.train_scheduler.model.core.Train;
import com.railways.train_scheduler.model.core.Track;
import com.railways.train_scheduler.model.core.User;
import com.railways.train_scheduler.repository.StationRepository;
import com.railways.train_scheduler.repository.TrackRepository;
import com.railways.train_scheduler.repository.TrainRepository;
import com.railways.train_scheduler.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    private final TrackRepository trackRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(StationRepository stationRepository, TrainRepository trainRepository, TrackRepository trackRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.stationRepository = stationRepository;
        this.trainRepository = trainRepository;
        this.trackRepository = trackRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @SuppressWarnings("null")
    public void run(String... args) throws Exception {
        if (stationRepository.count() == 0) {
            System.out.println("Seeding Stations...");
            List<Station> stations = Arrays.asList(
                    new Station("STN-NDLS", "New Delhi", 16),
                    new Station("STN-HWH", "Howrah", 23),
                    new Station("STN-CSMT", "Mumbai CSMT", 18),
                    new Station("STN-MAS", "Chennai Central", 15),
                    new Station("STN-SBC", "KSR Bengaluru", 10),
                    new Station("STN-LKO", "Lucknow NR", 9)
            );
            stationRepository.saveAll(stations);
        }

        if (trainRepository.count() == 0) {
            System.out.println("Seeding Trains...");
            Train t1 = new Train();
            t1.setTrainName("Shatabdi Express");
            t1.setSource("STN-NDLS");
            t1.setDestination("STN-LKO");
            t1.setDepartureTime("06:15");
            t1.setArrivalTime("12:30");
            t1.setType(Train.TrainType.EXPRESS);
            t1.setPriority(Train.TrainType.EXPRESS.getPriority());

            Train t2 = new Train();
            t2.setTrainName("Rajdhani Express");
            t2.setSource("STN-CSMT");
            t2.setDestination("STN-NDLS");
            t2.setDepartureTime("17:00");
            t2.setArrivalTime("08:35");
            t2.setType(Train.TrainType.EXPRESS);
            t2.setPriority(Train.TrainType.EXPRESS.getPriority());

            Train t3 = new Train();
            t3.setTrainName("Coromandel Express");
            t3.setSource("STN-HWH");
            t3.setDestination("STN-MAS");
            t3.setDepartureTime("15:20");
            t3.setArrivalTime("16:50");
            t3.setType(Train.TrainType.EXPRESS);
            t3.setPriority(Train.TrainType.EXPRESS.getPriority());

            trainRepository.saveAll(Arrays.asList(t1, t2, t3));
        }

        if (trackRepository.count() == 0) {
            System.out.println("Seeding Tracks...");
            List<Track> tracks = Arrays.asList(
                    new Track("TRK-1", "STN-NDLS", "STN-LKO", 5, 450, 240, 130, Track.TrackType.DOUBLE),
                    new Track("TRK-2", "STN-LKO", "STN-NDLS", 5, 450, 240, 130, Track.TrackType.DOUBLE),
                    new Track("TRK-3", "STN-NDLS", "STN-CSMT", 8, 1400, 960, 130, Track.TrackType.DOUBLE),
                    new Track("TRK-4", "STN-CSMT", "STN-NDLS", 8, 1400, 960, 130, Track.TrackType.DOUBLE),
                    new Track("TRK-5", "STN-HWH", "STN-MAS", 7, 1600, 1100, 110, Track.TrackType.DOUBLE),
                    new Track("TRK-6", "STN-MAS", "STN-HWH", 7, 1600, 1100, 110, Track.TrackType.DOUBLE),
                    new Track("TRK-7", "STN-CSMT", "STN-SBC", 3, 1000, 1200, 90, Track.TrackType.SINGLE),
                    new Track("TRK-8", "STN-SBC", "STN-CSMT", 3, 1000, 1200, 90, Track.TrackType.SINGLE)
            );
            trackRepository.saveAll(tracks);
        }

        if (userRepository.count() == 0) {
            System.out.println("Seeding Admin User...");
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            userRepository.save(admin);
        }
    }
}
