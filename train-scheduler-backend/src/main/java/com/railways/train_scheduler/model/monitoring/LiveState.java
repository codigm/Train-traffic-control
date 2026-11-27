package com.railways.train_scheduler.model.monitoring;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

@Data
@Document(collection = "liveState")
public class LiveState {
    @Id
    private String id;
    
    @Indexed
    private String trainId;
    private String currentSectionId;
    
    @Indexed(expireAfter = "86400s")
    private LocalDateTime expectedArrival;
    
    private LocalDateTime expectedDeparture;
    private int delayInMinutes;
}
