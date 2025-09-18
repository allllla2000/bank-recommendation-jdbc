package com.example.team_jdbc_project.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;

public class RecommendationResponse {
    private final UUID userId;
    private final List<RecommendationDto> recommendations;

    public RecommendationResponse(UUID userId, List<RecommendationDto> recommendations) {
        this.userId = userId;
        this.recommendations = (recommendations == null) ? List.of() : recommendations;
    }

    @JsonProperty("user_id")
    public UUID getUserId() { return userId; }

    public List<RecommendationDto> getRecommendations() { return recommendations; }
}
