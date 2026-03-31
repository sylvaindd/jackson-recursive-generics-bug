package com.example;

import java.util.List;

public class ConcreteRuleSetRevisionDTO
    extends RuleSetRevisionDTO<ConcreteRuleSetDTO, ConcreteRuleSetRuleDTO> {

    private List<ConcreteRuleSetRuleDTO> ruleSetRules;

    public ConcreteRuleSetRevisionDTO() {
        this.setScope("VALIDATION");
    }

    public List<ConcreteRuleSetRuleDTO> getRuleSetRules() { return ruleSetRules; }
    public void setRuleSetRules(List<ConcreteRuleSetRuleDTO> ruleSetRules) { this.ruleSetRules = ruleSetRules; }
}
