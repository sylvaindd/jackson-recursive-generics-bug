package com.example;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * References back to RuleSetRevisionDTO via its type parameter,
 * creating a mutual type recursion.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "scope", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = ConcreteRuleSetDTO.class, name = "VALIDATION")
})
public abstract class RuleSetDTO<RSRV extends RuleSetRevisionDTO<?, ?>> {

    private String id;
    private String name;
    private String scope;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
}
