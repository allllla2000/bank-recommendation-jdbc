package com.example.team_jdbc_project.rulesapi.web;

import com.example.team_jdbc_project.rulesapi.dto.*;
import com.example.team_jdbc_project.rulesdb.entity.*;
import com.example.team_jdbc_project.rulesdb.model.QueryType;
import com.example.team_jdbc_project.rulesdb.repo.RuleJpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class RulesController {

    private final RuleJpaRepository repo;

    public RulesController(RuleJpaRepository repo) { this.repo = repo; }

    @PostMapping("/rule")
    @Transactional("rulesTransactionManager")
    public ResponseEntity<RuleResponse> create(@RequestBody CreateRuleRequest req) {
        var rule = new RuleEntity();
        rule.setProductId(req.productId);
        rule.setProductName(req.productName);
        rule.setProductText(req.productText);

        var list = new ArrayList<ConditionEntity>();
        for (int i = 0; i < req.rule.size(); i++) {
            var dto = req.rule.get(i);
            var c = new ConditionEntity();
            c.setRule(rule);
            c.setPosition(i);
            c.setNegate(dto.negate);
            c.setQuery(QueryType.valueOf(dto.query)); // USER_OF / ACTIVE_USER_OF / ...
            c.setArguments(dto.arguments == null ? List.of() : dto.arguments);
            list.add(c);
        }
        rule.getConditions().addAll(list);
        var saved = repo.save(rule);

        return ResponseEntity.ok(toResponse(saved));
    }

    @GetMapping("/rule")
    public RulesListResponse list() {
        var list = repo.findAllByActiveTrueOrderByProductNameAsc().stream()
                .map(this::toResponse)
                .toList();
        return new RulesListResponse(list);
    }

    @DeleteMapping("/rule/{productId}")
    @Transactional("rulesTransactionManager")
    public ResponseEntity<Void> deleteByProductId(@PathVariable UUID productId) {
        repo.findAll().stream()
                .filter(r -> productId.equals(r.getProductId()))
                .findFirst()
                .ifPresent(repo::delete);
        return ResponseEntity.noContent().build();
    }

    private RuleResponse toResponse(RuleEntity r) {
        var s = new RuleResponse();
        s.id = r.getId();
        s.productId = r.getProductId();
        s.productName = r.getProductName();
        s.productText = r.getProductText();
        s.rule = r.getConditions().stream().map(c -> {
            var d = new RuleConditionDto();
            d.query = c.getQuery().name();
            d.arguments = c.getArguments();
            d.negate = c.isNegate();
            return d;
        }).toList();
        return s;
    }
}
