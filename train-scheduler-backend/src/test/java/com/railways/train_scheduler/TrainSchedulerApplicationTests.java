package com.railways.train_scheduler;

import com.railways.train_scheduler.repository.EventRepository;
import com.railways.train_scheduler.repository.KPIRepository;
import com.railways.train_scheduler.repository.LiveStateRepository;
import com.railways.train_scheduler.repository.PlanRepository;
import com.railways.train_scheduler.repository.ReservationRepository;
import com.railways.train_scheduler.repository.TrackRepository;
import com.railways.train_scheduler.repository.TrainRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class TrainSchedulerApplicationTests {

	@MockitoBean
	private EventRepository eventRepository;

	@MockitoBean
	private KPIRepository kpiRepository;

	@MockitoBean
	private LiveStateRepository liveStateRepository;

	@MockitoBean
	private PlanRepository planRepository;

	@MockitoBean
	private ReservationRepository reservationRepository;

	@MockitoBean
	private TrackRepository trackRepository;

	@MockitoBean
	private TrainRepository trainRepository;

	@Test
	void contextLoads() {
	}

}
