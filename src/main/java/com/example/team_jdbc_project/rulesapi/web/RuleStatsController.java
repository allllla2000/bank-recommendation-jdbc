package com.example.team_jdbc_project.rulesapi.web;

import com.example.team_jdbc_project.rulesdb.entity.RuleExecutionStats;
import com.example.team_jdbc_project.rulesdb.repo.RuleStatsRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rule")
public class RuleStatsController {

    private final RuleStatsRepository ruleStatsRepository;

    public RuleStatsController(RuleStatsRepository ruleStatsRepository) {
        this.ruleStatsRepository = ruleStatsRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getRuleStats() {
        List<RuleExecutionStats> stats = ruleStatsRepository.findAll();

        List<Map<String, Object>> statsList = new ArrayList<>();

        for (RuleExecutionStats stat : stats) {
            Map<String, Object> statMap = new HashMap<>();
            statMap.put("rule_id", stat.getRuleId());
            statMap.put("count", stat.getExecutionCount());
            statsList.add(statMap);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("stats", statsList);

        return ResponseEntity.ok(response);
    }
}