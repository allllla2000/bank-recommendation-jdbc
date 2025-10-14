package com.example.team_jdbc_project.service;

import com.example.team_jdbc_project.repository.RecommendationsRepository;
import com.example.team_jdbc_project.rulesdb.entity.ConditionEntity;
import com.example.team_jdbc_project.rulesdb.model.QueryType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class DynamicRuleEvaluator {

    private final RecommendationsRepository repo;

    public DynamicRuleEvaluator(RecommendationsRepository repo) { this.repo = repo; }

    public boolean evaluate(List<ConditionEntity> conditions, UUID userId) {
        for (var c : conditions) {
            boolean q = switch (c.getQuery()) {
                case USER_OF -> userOf(c.getArguments(), userId);
                case ACTIVE_USER_OF -> activeUserOf(c.getArguments(), userId);
                case TRANSACTION_SUM_COMPARE -> sumCompare(c.getArguments(), userId);
                case TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW -> sumDepositVsWithdraw(c.getArguments(), userId);
            };
            if (c.isNegate()) q = !q;
            if (!q) return false;
        }
        return true;
    }

    private boolean userOf(List<String> args, UUID userId) {
        return repo.userOf(userId, args.get(0));
    }

    private boolean activeUserOf(List<String> args, UUID userId) {
        String productType = args.get(0);
        int cnt = repo.txCountByProductType(userId, productType);
        return cnt >= 5;
    }

    private boolean sumCompare(List<String> args, UUID userId) {
        String productType = args.get(0);
        String txType      = args.get(1);
        String op          = args.get(2);
        BigDecimal right   = new BigDecimal(args.get(3));
        BigDecimal left    = repo.sumBy(userId, productType, txType);
        return compare(left, right, op);
    }

    private boolean sumDepositVsWithdraw(List<String> args, UUID userId) {
        String productType = args.get(0);
        String op          = args.get(1);
        BigDecimal dep     = repo.sumBy(userId, productType, "DEPOSIT");
        BigDecimal wdr     = repo.sumBy(userId, productType, "WITHDRAW");
        return compare(dep, wdr, op);
    }

    private boolean compare(BigDecimal l, BigDecimal r, String op) {
        int cmp = l.compareTo(r);
        return switch (op) {
            case ">"  -> cmp > 0;
            case "<"  -> cmp < 0;
            case ">=" -> cmp >= 0;
            case "<=" -> cmp <= 0;
            case "="  -> cmp == 0;
            default -> false;
        };
    }
}
