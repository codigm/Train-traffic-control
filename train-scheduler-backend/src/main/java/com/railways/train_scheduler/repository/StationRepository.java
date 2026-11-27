package com.railways.train_scheduler.repository;

import com.railways.train_scheduler.model.core.Station;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StationRepository extends MongoRepository<Station, String> {
}
