package com.example.team_jdbc_project.rulesapi.dto;

public class RecommendationProduct {
    private String ruleId;
    private String productName;
    private String description;

    public RecommendationProduct() {}

    public RecommendationProduct(String ruleId, String productName, String description) {
        this.ruleId = ruleId;
        this.productName = productName;
        this.description = description;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
