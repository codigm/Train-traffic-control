package com.railways.train_scheduler.model.core;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "trains")
@CompoundIndex(name = "source_destination_idx", def = "{'source': 1, 'destination': 1}")
public class Train {

    /**
     * Enum for train types with built-in priority values.
     * Single source of truth — eliminates duplicated switch statements across services.
     */
    public enum TrainType {
        EXPRESS(3),
        LOCAL(2),
        FREIGHT(1);

        private final int priority;

        TrainType(int priority) {
            this.priority = priority;
        }

        public int getPriority() {
            return priority;
        }

        @JsonValue
        public String toValue() {
            return name();
        }

        @JsonCreator
        public static TrainType fromValue(String value) {
            if (value == null) return null;
            try {
                return TrainType.valueOf(value.toUpperCase());
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
    }

    @Id
    private String id;

    @NotBlank(message = "Train name is required")
    private String trainName;

    @NotBlank(message = "Source station is required")
    @Indexed
    private String source;

    @NotBlank(message = "Destination station is required")
    @Indexed
    private String destination;

    private String departureTime;
    private String arrivalTime;
    private int priority;
    private List<String> mustStopStations;

    @NotNull(message = "Train type is required (EXPRESS, LOCAL, FREIGHT)")
    private TrainType type;

    private String earliestDeparture;

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public List<String> getMustStopStations() { return mustStopStations; }
    public void setMustStopStations(List<String> mustStopStations) { this.mustStopStations = mustStopStations; }

    public TrainType getType() { return type; }
    public void setType(TrainType type) { this.type = type; }

    public String getEarliestDeparture() { return earliestDeparture; }
    public void setEarliestDeparture(String earliestDeparture) { this.earliestDeparture = earliestDeparture; }
}
