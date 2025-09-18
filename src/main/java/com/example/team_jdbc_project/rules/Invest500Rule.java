package com.example.team_jdbc_project.rules;

import com.example.team_jdbc_project.dto.RecommendationDto;
import com.example.team_jdbc_project.repository.RecommendationsRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static com.example.team_jdbc_project.rules.RecommendationProducts.INVEST_500;

@Component
public class Invest500Rule implements RecommendationRuleSet {

    private final RecommendationsRepository repo;

    public Invest500Rule(RecommendationsRepository repo) { this.repo = repo; }

    @Override
    public Optional<RecommendationDto> evaluate(UUID userId) {
        var a = repo.loadAggregates(userId);
        boolean ok = a.hasDebit && !a.hasInvest
                && a.savingDeposits.compareTo(new BigDecimal("1000")) > 0;
        return ok ? Optional.of(INVEST_500) : Optional.empty();
    }
}
