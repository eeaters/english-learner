# Java 25+ Usage Patterns for Nova Plus

## Virtual Threads

**Required usage**:
- I/O-bound tasks (database queries, HTTP calls, file operations)
- `@Async` methods with virtual thread executor

**Prohibited**:
- CPU-bound computations (no performance benefit)
- Replacing traditional executors for non-I/O work

**Configuration**:
```java
@Bean("virtualTaskExecutor")
public Executor virtualTaskExecutor() {
    return Executors.newVirtualThreadPerTaskExecutor();
}
```

---

## Record Classes

**Required for**:
- All DTOs (Request/Response objects)
- Configuration objects
- Multi-tuple returns

**Examples from Nova Plus**:
```java
public record AgentResponse(
    String agentId,
    String confidence,
    String reasoning
) {}

public record TrackingNumber(String value) {
    public TrackingNumber {
        if (value == null || !value.matches("[A-Z0-9]+"))
            throw new IllegalArgumentException("Invalid tracking number");
    }
}
```

**Prohibited**: Lombok `@Data` for simple data carriers

---

## Pattern Matching

**Required**:
- `instanceof` pattern matching (no explicit casting)
- Switch expressions over if-else chains
- Record patterns for destructuring

**Nova Plus examples**:
```java
// Agent response handling
if (response instanceof AgentResponse(var id, var confidence)) {
    // Use id and confidence directly
}

// Agent type routing
String handler = switch (agentType) {
    case "BOOKING", "CUSTOMS" -> "logisticsHandler";
    case "TRACKING" -> "trackingHandler";
    default -> throw new IllegalArgumentException();
};
```

---

## String Templates

**Required for**:
- Multi-line JSON generation
- Complex log messages
- SQL query building (when JPA not suitable)

**Nova Plus examples**:
```java
// Agent context JSON
String context = STR."""
    {
        "agentId": "\{agent.id()}",
        "confidence": \{agent.confidence()},
        "sessionId": "\{sessionId}"
    }
    """;
```

---

## Sealed Classes

**Required for**:
- Exception hierarchies
- Agent type hierarchies
- Domain models with restricted subtypes

**Nova Plus examples**:
```java
public sealed class BusinessException extends RuntimeException
    permits ValidationException, ApprovalException, AgentException {}

public sealed interface AgentType permits
    BookingAgent, CustomsAgent, TrackingAgent, LastMileAgent {}
```

---

## Switch Expressions

**Required**:
- All switch statements that return values
- Replacing if-else chains with 3+ conditions

---

## Scoped Values

**Required for**:
- Request context propagation (userId, sessionId)
- Replacing ThreadLocal for short-lived contexts

**Nova Plus pattern**:
```java
public final class RequestContext {
    private static final ScopedValue<String> USER_ID = ScopedValue.newInstance();

    public static <T> T withContext(String userId, Supplier<T> task) {
        return ScopedValue.where(USER_ID, userId).call(task::get);
    }
}
```

---

## Migration Checklist

When reviewing Java 25+ adoption:

- [ ] Replace `ExecutorService` with virtual threads for I/O
- [ ] Convert mutable DTOs to records
- [ ] Replace `instanceof` + cast with pattern matching
- [ ] Use string templates for multi-line strings
- [ ] Model restricted hierarchies with sealed classes
- [ ] Convert switch statements to expressions
- [ ] Replace `ThreadLocal` with `ScopedValue`
- [ ] Remove explicit casting where patterns apply
- [ ] Add unnamed variables (`_`) for unused parameters
