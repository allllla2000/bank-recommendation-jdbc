package com.example.team_jdbc_project.rulesapi.dto;

public class CreateRuleRequest {
    @com.fasterxml.jackson.annotation.JsonProperty("product_name")
    public String productName;

    @com.fasterxml.jackson.annotation.JsonProperty("product_id")
    public java.util.UUID productId;

    @com.fasterxml.jackson.annotation.JsonProperty("product_text")
    public String productText;

    public java.util.List<RuleConditionDto> rule;
}