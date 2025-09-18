package com.example.team_jdbc_project.repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.UUID;

@Repository
public class RecommendationsRepository {

    private final JdbcTemplate jdbc;

    public RecommendationsRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public UserAgg loadAggregates(UUID userId) {
        return jdbc.queryForObject("""
            SELECT
              MAX(CASE WHEN p.TYPE = 'DEBIT'  THEN 1 ELSE 0 END) AS has_debit,
              MAX(CASE WHEN p.TYPE = 'INVEST' THEN 1 ELSE 0 END) AS has_invest,
              MAX(CASE WHEN p.TYPE = 'CREDIT' THEN 1 ELSE 0 END) AS has_credit,

              COALESCE(SUM(CASE WHEN p.TYPE='DEBIT'
                                 AND t.TYPE='DEPOSIT' THEN t.AMOUNT END), 0) AS debit_dep,

              COALESCE(SUM(CASE WHEN p.TYPE='DEBIT'
                                 AND t.TYPE IN ('WITHDRAW','PAYMENT','OUTCOME')
                                THEN t.AMOUNT END), 0) AS debit_spend,

              COALESCE(SUM(CASE WHEN p.TYPE='SAVING'
                                 AND t.TYPE='DEPOSIT' THEN t.AMOUNT END), 0) AS saving_dep
            FROM TRANSACTIONS t
            JOIN PRODUCTS p ON p.ID = t.PRODUCT_ID
            WHERE t.USER_ID = ?
            """,
                (rs, i) -> new UserAgg(
                        rs.getInt("has_debit")  == 1,
                        rs.getInt("has_invest") == 1,
                        rs.getInt("has_credit") == 1,
                        rs.getBigDecimal("debit_dep"),
                        rs.getBigDecimal("debit_spend"),
                        rs.getBigDecimal("saving_dep")
                ),
                userId
        );
    }

    public static final class UserAgg {
        public final boolean hasDebit, hasInvest, hasCredit;
        public final BigDecimal debitDeposits, debitSpend, savingDeposits;

        public UserAgg(boolean hasDebit, boolean hasInvest, boolean hasCredit,
                       BigDecimal debitDeposits, BigDecimal debitSpend, BigDecimal savingDeposits) {
            this.hasDebit = hasDebit;
            this.hasInvest = hasInvest;
            this.hasCredit = hasCredit;
            this.debitDeposits = debitDeposits;
            this.debitSpend = debitSpend;
            this.savingDeposits = savingDeposits;
        }
    }
}
