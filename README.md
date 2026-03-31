# Jackson 3 TypeFactory StackOverflowError with mutually recursive generic bounds

## Bug

`TypeFactory._fromParamType` enters infinite recursion when resolving types with mutually recursive generic bounds.

### Type hierarchy

```java
abstract class RuleSetRevisionDTO<RS extends RuleSetDTO<?>, RSR extends RuleSetRuleDTO<?, ?>> {}
abstract class RuleSetDTO<RSRV extends RuleSetRevisionDTO<?, ?>> {}
abstract class RuleSetRuleDTO<RR, RS extends RuleSetRevisionDTO<?, ?>> {}
```

The cycle: `RuleSetRevisionDTO` → bound `RuleSetDTO<?>` → bound `RuleSetRevisionDTO<?, ?>` → ∞

### Trigger

Any of these cause `StackOverflowError`:

```java
mapper.readValue(json, new TypeReference<List<RuleSetRevisionDTO<?, ?>>>() {});
mapper.getTypeFactory().constructCollectionType(List.class, RuleSetRevisionDTO.class);
```

### Stack trace

```
tools.jackson.databind.type.TypeFactory._fromParamType(TypeFactory.java:1567)
tools.jackson.databind.type.TypeFactory._fromAny(TypeFactory.java:1278)
tools.jackson.databind.type.TypeFactory._fromParamType(TypeFactory.java:1567)
tools.jackson.databind.type.TypeFactory._fromAny(TypeFactory.java:1278)
... (1024 frames)
```

### Workaround

Use concrete subclasses instead of the abstract base with wildcards:

```java
// StackOverflowError
mapper.readValue(json, new TypeReference<List<RuleSetRevisionDTO<?, ?>>>() {});

// Works
mapper.readValue(json, mapper.getTypeFactory()
    .constructCollectionType(List.class, ConcreteRuleSetRevisionDTO.class));
```

## Reproduce

```bash
mvn test
```

- `typeReference_with_wildcards_causes_stackoverflow` — FAILS (demonstrates the bug)
- `constructCollectionType_with_abstract_class_causes_stackoverflow` — FAILS (demonstrates the bug)
- `concrete_class_works` — PASSES (demonstrates the workaround)

## Environment

- **Regression in Jackson 3.1.0** (`tools.jackson.databind:3.1.0`) — works fine on 3.0.1
- Java 25
- Spring Boot 4.0.5 / Spring Framework 7.0.6 (which pulls Jackson 3.1.0)
