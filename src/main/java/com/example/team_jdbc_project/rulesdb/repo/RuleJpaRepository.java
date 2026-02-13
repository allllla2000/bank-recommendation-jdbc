package com.example.team_jdbc_project.rulesdb.repo;

import com.example.team_jdbc_project.rulesdb.entity.RuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RuleJpaRepository extends JpaRepository<RuleEntity, UUID> {
    List<RuleEntity> findAllByActiveTrueOrderByProductNameAsc();
}
