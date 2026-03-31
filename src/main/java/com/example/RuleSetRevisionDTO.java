package com.example;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Base class with mutually recursive generic bounds.
 * RS references RuleSetDTO which references back to RuleSetRevisionDTO.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "scope", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = ConcreteRuleSetRevisionDTO.class, name = "VALIDATION")
})
public abstract class RuleSetRevisionDTO<RS extends RuleSetDTO<?>, RSR extends RuleSetRuleDTO<?, ?>> {

    private String id;
    private String scope;
    private RS ruleSet;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public RS getRuleSet() { return ruleSet; }
    public void setRuleSet(RS ruleSet) { this.ruleSet = ruleSet; }
}
