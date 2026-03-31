package com.example;

import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Demonstrates StackOverflowError in Jackson 3 TypeFactory when resolving
 * mutually recursive generic type bounds.
 *
 * Type recursion cycle:
 *   RuleSetRevisionDTO<RS extends RuleSetDTO<?>, RSR extends RuleSetRuleDTO<?, ?>>
 *                                    ↕
 *   RuleSetDTO<RSRV extends RuleSetRevisionDTO<?, ?>>
 *                                    ↕
 *   RuleSetRuleDTO<RR, RS extends RuleSetRevisionDTO<?, ?>>
 *
 * TypeFactory._fromParamType tries to resolve each wildcard bound,
 * which references back to the original type, causing infinite recursion.
 */
class RecursiveGenericsTest {

    static final String JSON = """
        [{
          "scope": "VALIDATION",
          "id": "e45ea117-6cf5-41d4-8ae9-42433e0ff39a",
          "ruleSet": {
            "scope": "VALIDATION",
            "id": "5f223e6a-1209-4b61-a4da-6e94a57aa690",
            "name": "TECHNICAL_SURFACE_CONTROL"
          },
          "ruleSetRules": [{
            "id": "9c40d51c-df93-4e01-a8e8-0ccb4513b3b4",
            "ruleRevision": {
              "id": "218f7c39-c5fe-4320-ad44-00634f7100ca",
              "script": "workingAsset?.broadcastDate != null"
            }
          }]
        }]
        """;

    /**
     * FAILS with StackOverflowError — TypeReference with wildcards triggers
     * infinite recursion in TypeFactory._fromParamType / _fromAny.
     */
    @Test
    void typeReference_with_wildcards_causes_stackoverflow() {
        JsonMapper mapper = JsonMapper.builder().build();

        assertThrows(StackOverflowError.class, () ->
            mapper.readValue(JSON, new TypeReference<List<RuleSetRevisionDTO<?, ?>>>() {})
        );
    }

    /**
     * FAILS with StackOverflowError — even constructCollectionType with the
     * raw abstract class triggers recursive bound resolution.
     */
    @Test
    void constructCollectionType_with_abstract_class_causes_stackoverflow() {
        JsonMapper mapper = JsonMapper.builder().build();

        assertThrows(StackOverflowError.class, () ->
            mapper.readValue(JSON, mapper.getTypeFactory()
                .constructCollectionType(List.class, RuleSetRevisionDTO.class))
        );
    }

    /**
     * WORKS — using a concrete subclass (no wildcard bounds to resolve)
     * avoids the recursive type resolution entirely.
     */
    @Test
    void concrete_class_works() throws Exception {
        JsonMapper mapper = JsonMapper.builder().build();

        List<ConcreteRuleSetRevisionDTO> result = mapper.readValue(JSON,
            mapper.getTypeFactory().constructCollectionType(List.class, ConcreteRuleSetRevisionDTO.class));

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("e45ea117-6cf5-41d4-8ae9-42433e0ff39a", result.getFirst().getId());
        assertEquals("TECHNICAL_SURFACE_CONTROL", result.getFirst().getRuleSet().getName());
    }
}
