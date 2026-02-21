package com.example.team_jdbc_project.service;

import com.example.team_jdbc_project.dto.RecommendationDto;
import com.example.team_jdbc_project.dto.RecommendationResponse;
import com.example.team_jdbc_project.rules.RecommendationRuleSet;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RecommendationService {

    private final List<RecommendationRuleSet> rules;

    public RecommendationService(List<RecommendationRuleSet> rules) {
        this.rules = rules;
    }

    public RecommendationResponse getForUser(UUID userId) {
        var out = new ArrayList<RecommendationDto>();
        for (var r : rules) r.evaluate(userId).ifPresent(out::add);
        return new RecommendationResponse(userId, out);
    }
}
