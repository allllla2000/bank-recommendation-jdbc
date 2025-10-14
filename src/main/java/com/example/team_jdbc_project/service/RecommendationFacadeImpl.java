package com.example.team_jdbc_project.service;

import com.example.team_jdbc_project.rulesapi.dto.RecommendationResponse;
import com.example.team_jdbc_project.rulesapi.dto.RecommendationProduct;
import com.example.team_jdbc_project.rulesdb.entity.RuleExecutionStats;
import com.example.team_jdbc_project.rulesdb.repo.RuleStatsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RecommendationFacadeImpl implements RecommendationFacade {

    private final RecommendationService recommendationService;
    private final RuleStatsRepository ruleStatsRepository;

    public RecommendationFacadeImpl(RecommendationService recommendationService,
                                    RuleStatsRepository ruleStatsRepository) {
        this.recommendationService = recommendationService;
        this.ruleStatsRepository = ruleStatsRepository;
    }

    @Override
    public String handleRecommend(String username) {
        RecommendationResponse response = recommendationService.getRecommendations(username);

        if (response == null || response.getProducts() == null || response.getProducts().isEmpty()) {
            return "Пользователь не найден";
        }

        updateRuleStatistics(response);

        return formatRecommendationResponse(response);
    }

    private void updateRuleStatistics(RecommendationResponse response) {
        List<String> triggeredRuleIds = response.getProducts().stream()
                .map(RecommendationProduct::getRuleId)
                .distinct()
                .toList();

        for (String ruleId : triggeredRuleIds) {
            RuleExecutionStats stats = ruleStatsRepository.findByRuleId(ruleId)
                    .orElse(new RuleExecutionStats(ruleId));
            stats.incrementCount();
            ruleStatsRepository.save(stats);
        }
    }

    private String formatRecommendationResponse(RecommendationResponse response) {
        StringBuilder sb = new StringBuilder();
        sb.append("Здравствуйте ").append(response.getFullName()).append("\n\n");
        sb.append("Новые продукты для вас:\n");

        response.getProducts().forEach(product -> {
            sb.append("• ").append(product.getProductName()).append(": ")
                    .append(product.getDescription()).append("\n");
        });

        return sb.toString();
    }
}
