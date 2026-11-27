package com.railways.train_scheduler.model.core;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "tracks")
@CompoundIndex(name = "from_to_station_idx", def = "{'fromStation': 1, 'toStation': 1}")
public class Track {

    public enum TrackType { SINGLE, DOUBLE, FREIGHT }

    @Id
    private String id;

    @NotBlank(message = "From station is required")
    private String fromStation;

    @NotBlank(message = "To station is required")
    private String toStation;

    @Min(value = 1, message = "Capacity must be at least 1")
    private int capacity;

    @Min(value = 1, message = "Distance must be at least 1 km")
    private int distanceKm;

    private int travelTime;

    @Min(value = 1, message = "Max speed must be at least 1 km/h")
    private int maxSpeedKmph;

    @NotNull(message = "Track type is required (SINGLE, DOUBLE, FREIGHT)")
    private TrackType trackType;

    private boolean isOperational = true;

    @Min(value = 0, message = "Safe gap time cannot be negative")
    private int safeGapTimeMinutes = 2;

    private double baseCongestionLevel = 0.0;

    // Constructors
    public Track() {}
    public Track(String id, String fromStation, String toStation, int capacity, int distanceKm, int travelTime, int maxSpeedKmph, TrackType trackType) {
        this.id = id; this.fromStation = fromStation; this.toStation = toStation;
        this.capacity = capacity; this.distanceKm = distanceKm; this.travelTime = travelTime;
        this.maxSpeedKmph = maxSpeedKmph; this.trackType = trackType;
        this.isOperational = true;
        this.safeGapTimeMinutes = 2;
        this.baseCongestionLevel = 0.0;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFromStation() { return fromStation; }
    public void setFromStation(String fromStation) { this.fromStation = fromStation; }

    public String getToStation() { return toStation; }
    public void setToStation(String toStation) { this.toStation = toStation; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getDistanceKm() { return distanceKm; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }

    public int getTravelTime() { return travelTime; }
    public void setTravelTime(int travelTime) { this.travelTime = travelTime; }

    public int getMaxSpeedKmph() { return maxSpeedKmph; }
    public void setMaxSpeedKmph(int maxSpeedKmph) { this.maxSpeedKmph = maxSpeedKmph; }

    public TrackType getTrackType() { return trackType; }
    public void setTrackType(TrackType trackType) { this.trackType = trackType; }

    public boolean isOperational() { return isOperational; }
    public void setOperational(boolean operational) { isOperational = operational; }

    public int getSafeGapTimeMinutes() { return safeGapTimeMinutes; }
    public void setSafeGapTimeMinutes(int safeGapTimeMinutes) { this.safeGapTimeMinutes = safeGapTimeMinutes; }

    public double getBaseCongestionLevel() { return baseCongestionLevel; }
    public void setBaseCongestionLevel(double baseCongestionLevel) { this.baseCongestionLevel = baseCongestionLevel; }

    @Override
    public String toString() {
        return "Track{" + id + ", " + fromStation + "->" + toStation + ", type=" + trackType + ", operational=" + isOperational + "}";
    }
}
