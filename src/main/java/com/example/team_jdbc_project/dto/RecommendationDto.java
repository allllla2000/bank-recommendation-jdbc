package com.example.team_jdbc_project.dto;

import java.util.UUID;

public class RecommendationDto {
    private final UUID id;
    private final String name;
    private final String text;

    public RecommendationDto(UUID id, String name, String text) {
        this.id = id; this.name = name; this.text = text;
    }
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getText() { return text; }
}