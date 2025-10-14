package com.example.team_jdbc_project.rulesdb.entity;

import com.example.team_jdbc_project.rulesdb.model.QueryType;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "rule_conditions")
public class ConditionEntity {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "rule_id")
    private RuleEntity rule;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private QueryType query;

    @Convert(converter = StringListJsonConverter.class)
    @Column(nullable=false, length = 2000)
    private List<String> arguments;

    @Column(nullable=false)
    private boolean negate;

    @Column(nullable=false)
    private int position;

    // getters/setters/constructors
    public void setRule(RuleEntity r){ this.rule = r; }
    public QueryType getQuery(){ return query; }
    public void setQuery(QueryType q){ this.query = q; }
    public List<String> getArguments(){ return arguments; }
    public void setArguments(List<String> a){ this.arguments = a; }
    public boolean isNegate(){ return negate; }
    public void setNegate(boolean n){ this.negate = n; }
    public int getPosition(){ return position; }
    public void setPosition(int p){ this.position = p; }
}
