package com.example.team_jdbc_project.rulesapi.web;

import com.example.team_jdbc_project.rulesapi.dto.*;
import com.example.team_jdbc_project.rulesdb.entity.*;
import com.example.team_jdbc_project.rulesdb.model.QueryType;
import com.example.team_jdbc_project.rulesdb.repo.RuleJpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;

@RestController
@RequestMapping("/admin/rules")
public class RulesAdminController {

    private final RuleJpaRepository repo;

    public RulesAdminController(RuleJpaRepository repo) { this.repo = repo; }

    @PostMapping
    @Transactional("rulesTransactionManager")
    public ResponseEntity<?> create(@RequestBody CreateRuleRequest req) {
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
            c.setQuery(QueryType.valueOf(dto.query));
            c.setArguments(dto.arguments == null ? List.of() : dto.arguments);
            list.add(c);
        }
        rule.getConditions().addAll(list);

        var saved = repo.save(rule);
        return ResponseEntity.created(URI.create("/admin/rules/" + saved.getId())).build();
    }

    @DeleteMapping("/{id}")
    @Transactional("rulesTransactionManager")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<RuleSummary> list() {
        var out = new ArrayList<RuleSummary>();
        for (var r : repo.findAllByActiveTrueOrderByProductNameAsc()) {
            var s = new RuleSummary();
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
            out.add(s);
        }
        return out;
    }
}
