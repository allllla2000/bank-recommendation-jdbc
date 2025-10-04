package com.example.team_jdbc_project.service;

import com.example.team_jdbc_project.dto.RecommendationDto;
import com.example.team_jdbc_project.dto.RecommendationResponse;
import com.example.team_jdbc_project.repository.RecommendationsRepository;
import com.example.team_jdbc_project.rules.RecommendationRuleSet;
import com.example.team_jdbc_project.rulesdb.repo.RuleJpaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RecommendationService {

    private final List<RecommendationRuleSet> fixedRules;
    private final RecommendationsRepository jdbcRepo;
    private final RuleJpaRepository dynamicRepo;
    private final DynamicRuleEvaluator evaluator;

    public RecommendationService(List<RecommendationRuleSet> fixedRules,
                                 RecommendationsRepository jdbcRepo,
                                 RuleJpaRepository dynamicRepo) {
        this.fixedRules = fixedRules;
        this.jdbcRepo = jdbcRepo;
        this.dynamicRepo = dynamicRepo;
        this.evaluator = new DynamicRuleEvaluator(jdbcRepo);
    }

    public RecommendationResponse getForUser(UUID userId) {
        var out = new ArrayList<RecommendationDto>();

        for (var rule : fixedRules) {
            rule.evaluate(userId).ifPresent(out::add);
        }

        dynamicRepo.findAllByActiveTrueOrderByProductNameAsc()
                .forEach(r -> {
                    if (evaluator.evaluate(r.getConditions(), userId)) {
                        out.add(new RecommendationDto(
                                r.getProductId(),
                                r.getProductName(),
                                r.getProductText()
                        ));
                    }
                });

        return new RecommendationResponse(userId, out);
    }
}