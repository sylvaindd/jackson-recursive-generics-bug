package com.example;

/**
 * Also references RuleSetRevisionDTO via its type parameter RS,
 * completing the mutual recursion cycle.
 */
public abstract class RuleSetRuleDTO<RR, RS extends RuleSetRevisionDTO<?, ?>> {

    private String id;
    private RR ruleRevision;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public RR getRuleRevision() { return ruleRevision; }
    public void setRuleRevision(RR ruleRevision) { this.ruleRevision = ruleRevision; }
}
