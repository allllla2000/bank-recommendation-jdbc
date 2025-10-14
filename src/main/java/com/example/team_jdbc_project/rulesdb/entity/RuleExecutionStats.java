package com.example.team_jdbc_project.rulesdb.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rule_execution_stats")
public class RuleExecutionStats {

    @Id
    @Column(name = "rule_id")
    private String ruleId;

    @Column(name = "execution_count")
    private Long executionCount = 0L;

    public RuleExecutionStats() {
    }

    public RuleExecutionStats(String ruleId) {
        this.ruleId = ruleId;
        this.executionCount = 0L;
    }

    public RuleExecutionStats(String ruleId, Long executionCount) {
        this.ruleId = ruleId;
        this.executionCount = executionCount;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public Long getExecutionCount() {
        return executionCount;
    }

    public void setExecutionCount(Long executionCount) {
        this.executionCount = executionCount;
    }

    public void incrementCount() {
        if (this.executionCount == null) {
            this.executionCount = 1L;
        } else {
            this.executionCount++;
        }
    }

    public void addCount(Long count) {
        if (this.executionCount == null) {
            this.executionCount = count;
        } else {
            this.executionCount += count;
        }
    }

    @Override
    public String toString() {
        return "RuleExecutionStats{" +
                "ruleId='" + ruleId + '\'' +
                ", executionCount=" + executionCount +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        RuleExecutionStats that = (RuleExecutionStats) o;

        return ruleId != null ? ruleId.equals(that.ruleId) : that.ruleId == null;
    }

    @Override
    public int hashCode() {
        return ruleId != null ? ruleId.hashCode() : 0;
    }
}