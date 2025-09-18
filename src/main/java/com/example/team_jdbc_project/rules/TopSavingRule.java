package com.example.team_jdbc_project.rules;

import com.example.team_jdbc_project.dto.RecommendationDto;
import com.example.team_jdbc_project.repository.RecommendationsRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static com.example.team_jdbc_project.rules.RecommendationProducts.TOP_SAVING;

@Component
public class TopSavingRule implements RecommendationRuleSet {

    private final RecommendationsRepository repo;

    public TopSavingRule(RecommendationsRepository repo) { this.repo = repo; }

    @Override
    public Optional<RecommendationDto> evaluate(UUID userId) {
        var a = repo.loadAggregates(userId);
        if (!a.hasDebit) return Optional.empty();

        boolean threshold = a.debitDeposits.compareTo(new BigDecimal("50000")) >= 0
                || a.savingDeposits.compareTo(new BigDecimal("50000")) >= 0;
        boolean inflowMore = a.debitDeposits.compareTo(a.debitSpend) > 0;

        return (threshold && inflowMore) ? Optional.of(TOP_SAVING) : Optional.empty();
    }
}