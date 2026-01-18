# Spring Boot 4.x Patterns for Nova Plus

## HTTP Interface

**Required for**: All external API calls (carrier APIs, payment gateways)

**Nova Plus pattern**:
```java
@HttpExchange(url = "https://api.carrier.com")
public interface CarrierTrackingApi {
    @GetExchange("/tracking/{trackingNumber}")
    TrackingInfo getTracking(@PathVariable String number);
}

@Configuration
public class CarrierApiConfig {
    @Bean
    public CarrierTrackingApi carrierTrackingApi(WebClient.Builder builder) {
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builder(
            WebClientAdapter.forClient(builder.build())
        ).build();
        return factory.createClient(CarrierTrackingApi.class);
    }
}
```

**Prohibited**: Manual `WebClient` or `RestTemplate` calls in service methods

---

## Exception Handling

**Required for**: All error responses return `BaseResponse<T>`

**Nova Plus pattern**:
```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    public BaseResponse<Void> handleValidation(ValidationException ex) {
        return BaseResponse.fail(ErrorCode.VALIDATION_ERROR, ex.getMessage());
    }

    @ExceptionHandler(ApprovalRequiredException.class)
    public BaseResponse<Map<String, String>> handleApprovalRequired(ApprovalRequiredException ex) {
        Map<String, String> data = Map.of("approvalId", ex.getApprovalId());
        return BaseResponse.success(data, "Operation requires approval");
    }

    @ExceptionHandler(Exception.class)
    public BaseResponse<Void> handleGeneric(Exception ex) {
        log.error("Unexpected error", ex);
        return BaseResponse.fail(ErrorCode.INTERNAL_ERROR, "Internal server error");
    }
}
```

**Required**:
- All exceptions return `BaseResponse<T>`
- User-facing messages are i18n-friendly
- Sensitive details not exposed in production

---

## Configuration Properties

**Required pattern**:
```java
@ConfigurationProperties(prefix = "app.tracking")
@Validated
public record TrackingProperties(
    @NotBlank String carrierApiUrl,
    @Min(100) @Max(10000) int cacheTtlSeconds,
    @Valid CircuitBreaker circuitBreaker
) {
    public record CircuitBreaker(
        @Min(1) @Max(100) int failureThreshold,
        @Min(1) @Max(60) int timeoutSeconds
    ) {}
}
```

**Prohibited**: `@Value` for multiple properties

---

## Jakarta EE 10 Migration

**Required**:
- All `javax.*` imports replaced with `jakarta.*`
- No exceptions

**Critical imports**:
```java
import jakarta.persistence.*;        // Not javax.persistence
import jakarta.servlet.*;           // Not javax.servlet
import jakarta.validation.*;        // Not javax.validation
import jakarta.annotation.*;        // Not javax.annotation
import jakarta.transaction.Transactional; // Not javax.transaction
```

---

## AOT Compilation (GraalVM)

**Required**:
- Avoid reflection in bean definitions
- Constructor injection only
- Register hints for JSON serialization

**Nova Plus pattern**:
```java
@Configuration
public class ServiceConfig {
    @Bean
    public TrackingService trackingService(TrackingRepository repository) {
        return new TrackingService(repository); // Constructor injection
    }

    @RuntimeReflection
    public List<Class<?>> registerReflectiveClasses() {
        return List.of(BusinessSession.class, AgentContext.class);
    }
}
```

**Prohibited**: Reflection-based bean instantiation, dynamic proxies

---

## Spring Security 6

**Required configuration** (simplified):
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/send-code").permitAll()
                .requestMatchers("/api/auth/login").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.decoder(jwtDecoder()))
            )
            .build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKey key = new SecretKeySpec(
            Base64.getDecoder().decode(jwtSecret),
            "HmacSHA256"
        );
        return NimbusJwtDecoder.withSecretKey(key).build();
    }
}
```

**Rules**:
- Login endpoints: `/api/auth/send-code`, `/api/auth/login` - no auth required
- All other endpoints: require valid JWT
- No role-based authorization (all authenticated users have same access)

**Prohibited**:
- `@PreAuthorize` with role checks
- Role-based access control (not implemented yet)

---

## Async with Virtual Threads

**Required pattern**:
```java
@Configuration
public class AsyncConfig {
    @Bean(name = "virtualTaskExecutor")
    public Executor virtualTaskExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}

@Service
public class TrackingService {
    @Async("virtualTaskExecutor")
    public CompletableFuture<TrackingInfo> getTrackingAsync(String number) {
        // I/O-bound operation
    }
}
```

---

## Migration Checklist

- [ ] Replace `javax.*` with `jakarta.*`
- [ ] Use `@HttpExchange` for external APIs
- [ ] All exceptions return `BaseResponse<T>`
- [ ] Use `@ConfigurationProperties` with validation
- [ ] Security: only 2 public endpoints (send-code, login), all others require JWT
- [ ] No role-based authorization
- [ ] Constructor injection only
- [ ] Test with GraalVM native image (if applicable)
