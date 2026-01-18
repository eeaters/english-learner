---
name: code-review
description: |
  Perform comprehensive code review for Nova Plus project covering security, performance,
  and maintainability. Use when: (1) Reviewing PRs/MRs, (2) Pre-commit validation,
  (3) Post-implementation checks after /speckit.implement. Covers Java 25 + Spring Boot 4.x
  backend and React 18 + TypeScript frontend.
---

# Code Review for Nova Plus

## 语言设置
**重要**: 生成的代码审查报告必须使用**中文**。所有分析、问题说明、建议和总结都必须用中文编写。

## Core Principles
- Java 25 + Spring Boot 4.x + React 18
- WebSocket ONLY for notifications (not chat)
- Mock Mode: `VITE_MOCK_MODE` for frontend standalone

---

## Backend Checklist

### Java 25+ Features
- [ ] Virtual Threads for I/O (not thread pools)
- [ ] Records for immutable DTOs (not Lombok)
- [ ] Pattern matching, switch expressions
- [ ] **No meaningless `of()` methods** - use record constructor directly
- [ ] Use `@Builder` for partial fields, MapStruct for complex mapping

### Spring Boot 4.x
- [ ] `@HttpExchange` for external APIs
- [ ] `BaseResponse<T>` for all responses
- [ ] Jakarta EE 10 (no `javax.*`)
- [ ] Only `/api/auth/*` endpoints are public
- [ ] All other endpoints require JWT

### Database Architecture
- [ ] `snake_case` table/column names
- [ ] Primary key: `id` BIGINT or VARCHAR(36)
- [ ] Date/Time: `LocalDateTime`, `LocalDate`, `LocalTime`
- [ ] No foreign keys (app-level joins)
- [ ] Soft delete: `deleted_at` nullable
- [ ] Indexes: `idx_{table}_{column}`

### Performance
- [ ] No N+1 queries (use `@EntityGraph` or JOIN FETCH)
- [ ] No `EAGER` fetching (LAZY + DTO projections)
- [ ] `Page<T>` for pagination
- [ ] Batch ops use `saveAll()`
- [ ] `@Transactional` at service layer

### Security
- [ ] No SQL injection (JPA only)
- [ ] JWT never logged, httpOnly cookies
- [ ] `@Valid` on request DTOs

### Error Handling
- [ ] `BaseResponse<T>` wrapper
- [ ] **Unified in GlobalExceptionHandler** - no module-specific handlers
- [ ] Use `@ResponseStatus`, not `ResponseEntity`

### Architecture & Quality
- [ ] DDD package structure
- [ ] Methods < 50 lines, reduced nesting
- [ ] No magic numbers, no dead code

### Testing
- [ ] > 80% service layer coverage
- [ ] Integration tests with `@MockBean`

---

## Frontend Checklist

### React 18
- [ ] `useTransition`, `Suspense`, ErrorBoundary
- [ ] `useId`, `useDeferredValue` for performance

### TypeScript
- [ ] No `any` (use proper types or `unknown`)
- [ ] `import type` for type-only imports

### Performance
- [ ] `React.memo` for expensive components
- [ ] `useMemo`, code splitting with `lazy()`

### Mock Mode
- [ ] `VITE_MOCK_MODE` check in all API calls
- [ ] Mock data matches `BaseResponse<T>`

### Security
- [ ] CSP meta tag in `index.html`
- [ ] No `dangerouslySetInnerHTML` without sanitization
- [ ] No console.logs in production

### Quality
- [ ] Components < 300 lines
- [ ] No inline styles, clean imports

---


## Module-Specific Rules

### User
- BCrypt >= 10, JWT ~24h

### Tracking
- Circuit breakers, regex validation, cache TTL

### Booking/Customs/LastMile
- Validations in service layer

---

## Critical Code Review Points

### 1. No Meaningless `of()` Methods in Records
```bash
# Check
grep -r "public static.* of(" --include="*.java" | grep "return new"
```
- ❌ `public static Response of(...) { return new Response(...); }`
- ✅ `new Response(field1, field2)`

### 2. Unified GlobalExceptionHandler
```bash
# Check
grep -r "@RestControllerAdvice" --include="*ExceptionHandler.java" | grep -v "GlobalExceptionHandler"
```
- ❌ Module-specific `AgentExceptionHandler`, `UserExceptionHandler`
- ✅ All exceptions in core `GlobalExceptionHandler`
- ✅ `@ResponseStatus` + `BaseResponse<T>` (not `ResponseEntity`)

### 3. Record Constructor Direct Usage
```bash
# Check
find . -name "*.java" -exec grep -l "public record.*{" {} \; | xargs grep -l "public static.* of("
```
- ❌ Static factory methods without added logic
- ✅ Direct constructor: `new FieldDefinition(key, type)`
- ✅ Compact constructor for validation: `public Record { validatedField }`

---

## References

- **[../../../CLAUDE.md](../../../CLAUDE.md)** - Project structure and DDD architecture rules
- **[references/java25.md](references/java25.md)** - Nova Plus Java 25 usage patterns
- **[references/spring-boot.md](references/spring-boot.md)** - Nova Plus Spring Boot configuration patterns
- **[references/react-typescript.md](references/react-typescript.md)** - Frontend patterns and Mock Mode
