package com.emna.demo.dto;

import java.time.LocalDateTime;
import java.util.List;

public class CoachingHistoryItemDTO {
    private String headline;
    private List<String> observations;
    private List<String> drills;
    private String encouragement;
    private LocalDateTime createdAt;

    public CoachingHistoryItemDTO(String headline, List<String> observations, List<String> drills,
                                   String encouragement, LocalDateTime createdAt) {
        this.headline = headline;
        this.observations = observations;
        this.drills = drills;
        this.encouragement = encouragement;
        this.createdAt = createdAt;
    }

    public String getHeadline() { return headline; }
    public List<String> getObservations() { return observations; }
    public List<String> getDrills() { return drills; }
    public String getEncouragement() { return encouragement; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}