package com.example.team_jdbc_project.service;

import com.example.team_jdbc_project.dto.RecommendationDto;
import com.example.team_jdbc_project.rulesapi.dto.RecommendationProduct;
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

    public com.example.team_jdbc_project.rulesapi.dto.RecommendationResponse getForUser(UUID userId) {
        var products = new ArrayList<RecommendationProduct>(); // ← ИЗМЕНИТЬ ТИП

        for (var rule : fixedRules) {
            rule.evaluate(userId).ifPresent(dto -> {
                products.add(new RecommendationProduct( // ← ДОБАВИТЬ ПРЕОБРАЗОВАНИЕ
                        dto.getId().toString(),
                        dto.getName(),
                        dto.getText()
                ));
            });
        }

        dynamicRepo.findAllByActiveTrueOrderByProductNameAsc()
                .forEach(r -> {
                    if (evaluator.evaluate(r.getConditions(), userId)) {
                        products.add(new RecommendationProduct( // ← ДОБАВИТЬ ПРЕОБРАЗОВАНИЕ
                                r.getProductId().toString(),
                                r.getProductName(),
                                r.getProductText()
                        ));
                    }
                });
        String fullName = jdbcRepo.findFullNameByUserId(userId).orElse("Пользователь");

        return new com.example.team_jdbc_project.rulesapi.dto.RecommendationResponse(fullName, products);
    }

    public com.example.team_jdbc_project.rulesapi.dto.RecommendationResponse getRecommendations(String username) {
        UUID userId = jdbcRepo.findUserIdByUsername(username).orElse(null);

        if (userId == null) {
            return new com.example.team_jdbc_project.rulesapi.dto.RecommendationResponse(username, List.of());
        }

        var products = new ArrayList<RecommendationProduct>();

        for (var rule : fixedRules) {
            rule.evaluate(userId).ifPresent(dto -> {
                products.add(new RecommendationProduct(
                        dto.getId().toString(),
                        dto.getName(),
                        dto.getText()
                ));
            });
        }

        dynamicRepo.findAllByActiveTrueOrderByProductNameAsc()
                .forEach(r -> {
                    if (evaluator.evaluate(r.getConditions(), userId)) {
                        products.add(new RecommendationProduct(
                                r.getProductId().toString(),
                                r.getProductName(),
                                r.getProductText()
                        ));
                    }
                });

        String fullName = jdbcRepo.findFullNameByUserId(userId).orElse(username);

        return new com.example.team_jdbc_project.rulesapi.dto.RecommendationResponse(fullName, products);
    }
}