package com.example.team_jdbc_project.rulesapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

public class RuleResponse {
    public UUID id;

    @JsonProperty("product_name")
    public String productName;

    @JsonProperty("product_id")
    public UUID productId;

    @JsonProperty("product_text")
    public String productText;
    
    public List<RuleConditionDto> rule;

    public RuleResponse() {}

    public RuleResponse(UUID id, UUID productId, String productName, String productText, List<RuleConditionDto> rule) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.productText = productText;
        this.rule = rule;
    }
}
