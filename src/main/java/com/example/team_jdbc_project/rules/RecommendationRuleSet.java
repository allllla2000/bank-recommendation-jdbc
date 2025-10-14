package com.example.team_jdbc_project.rules;

import com.example.team_jdbc_project.dto.RecommendationDto;

import java.util.Optional;
import java.util.UUID;

public interface RecommendationRuleSet {
    Optional<RecommendationDto> evaluate(UUID userId);
}
