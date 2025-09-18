package com.example.team_jdbc_project.rules;

import com.example.team_jdbc_project.dto.RecommendationDto;
import com.example.team_jdbc_project.repository.RecommendationsRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static com.example.team_jdbc_project.rules.RecommendationProducts.SIMPLE_CREDIT;

@Component
public class SimpleCreditRule implements RecommendationRuleSet {

    private final RecommendationsRepository repo;

    public SimpleCreditRule(RecommendationsRepository repo) { this.repo = repo; }

    @Override
    public Optional<RecommendationDto> evaluate(UUID userId) {
        var a = repo.loadAggregates(userId);

        boolean ok = !a.hasCredit
                && a.debitDeposits.compareTo(a.debitSpend) > 0
                && a.debitSpend.compareTo(new BigDecimal("100000")) > 0;

        return ok ? Optional.of(SIMPLE_CREDIT) : Optional.empty();
    }
}