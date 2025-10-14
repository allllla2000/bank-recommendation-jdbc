package com.example.team_jdbc_project.web;

import com.example.team_jdbc_project.rulesapi.dto.RecommendationResponse;
import com.example.team_jdbc_project.service.RecommendationService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/recommendation")
public class RecommendationController {

    private final RecommendationService service;

    public RecommendationController(RecommendationService service) {
        this.service = service;
    }

    @GetMapping("/{userId}")
    public RecommendationResponse get(@PathVariable UUID userId) {
        return service.getForUser(userId);
    }
}

