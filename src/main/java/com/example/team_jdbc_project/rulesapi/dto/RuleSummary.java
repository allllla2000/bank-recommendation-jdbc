package com.example.team_jdbc_project.rulesapi.dto;

public class RuleSummary {
    public java.util.UUID id;
    public java.util.UUID productId;
    public String productName;
    public String productText;
    public java.util.List<RuleConditionDto> rule;
}
