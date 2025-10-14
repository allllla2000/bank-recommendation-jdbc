package com.example.team_jdbc_project.repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RecommendationsRepository {

    private final Cache<String, Boolean> userOfCache =
            Caffeine.newBuilder().maximumSize(100_000).expireAfterWrite(Duration.ofMinutes(10)).build();

    private final Cache<String, Integer> txCountCache =
            Caffeine.newBuilder().maximumSize(100_000).expireAfterWrite(Duration.ofMinutes(10)).build();

    private final Cache<String, java.math.BigDecimal> sumCache =
            Caffeine.newBuilder().maximumSize(100_000).expireAfterWrite(Duration.ofMinutes(10)).build();

    private final JdbcTemplate jdbc;

    public RecommendationsRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public boolean userOf(UUID userId, String productType) {
        String key = userId + "|USER_OF|" + productType;
        return userOfCache.get(key, k ->
                Boolean.TRUE.equals(jdbc.queryForObject("""
            SELECT CASE WHEN COUNT(*) > 0 THEN TRUE ELSE FALSE END
            FROM TRANSACTIONS t
            JOIN PRODUCTS p ON p.ID = t.PRODUCT_ID
            WHERE t.USER_ID = ? AND p.TYPE = ?
        """, Boolean.class, userId, productType))
        );
    }

    public int txCountByProductType(UUID userId, String productType) {
        String key = userId + "|COUNT|" + productType;
        return txCountCache.get(key, k ->
                jdbc.queryForObject("""
            SELECT COALESCE(COUNT(*),0)
            FROM TRANSACTIONS t
            JOIN PRODUCTS p ON p.ID = t.PRODUCT_ID
            WHERE t.USER_ID = ? AND p.TYPE = ?
        """, Integer.class, userId, productType)
        );
    }
    public java.math.BigDecimal sumBy(UUID userId, String productType, String txType) {
        String key = userId + "|SUM|" + productType + "|" + txType;
        return sumCache.get(key, k ->
                jdbc.queryForObject("""
            SELECT COALESCE(SUM(t.AMOUNT),0)
            FROM TRANSACTIONS t
            JOIN PRODUCTS p ON p.ID = t.PRODUCT_ID
            WHERE t.USER_ID = ? AND p.TYPE = ? AND t.TYPE = ?
        """, java.math.BigDecimal.class, userId, productType, txType)
        );
    }

    public Optional<UUID> findUserIdByUsername(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";
        try {
            UUID userId = jdbc.queryForObject(sql, UUID.class, username);
            return Optional.ofNullable(userId);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<String> findFullNameByUserId(UUID userId) {
        String sql = "SELECT full_name FROM users WHERE id = ?";
        try {
            String fullName = jdbc.queryForObject(sql, String.class, userId);
            return Optional.ofNullable(fullName);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }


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
