package com.example.team_jdbc_project.rulesdb.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "rules")
public class RuleEntity {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable=false)
    private UUID productId;

    @Column(nullable=false)
    private String productName;

    @Column(nullable=false, length = 4000)
    private String productText;

    @Column(nullable=false)
    private boolean active = true;

    @OneToMany(mappedBy = "rule", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<ConditionEntity> conditions = new ArrayList<>();

    // getters/setters/constructors
    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getProductText() { return productText; }
    public void setProductText(String productText) { this.productText = productText; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<ConditionEntity> getConditions() { return conditions; }
}