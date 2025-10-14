package com.example.team_jdbc_project.rulesdb.repo;


import com.example.team_jdbc_project.rulesdb.entity.RuleExecutionStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RuleStatsRepository extends JpaRepository<RuleExecutionStats, String> {

    Optional<RuleExecutionStats> findByRuleId(String ruleId);

    @Modifying
    @Query("DELETE FROM RuleExecutionStats s WHERE s.ruleId = :ruleId")
    void deleteByRuleId(String ruleId);

    List<RuleExecutionStats> findAllByOrderByRuleId();
}
