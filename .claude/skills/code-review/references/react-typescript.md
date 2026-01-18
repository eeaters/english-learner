# React 18 + TypeScript Patterns for Nova Plus

## React 18 Features

**Required usage**:
- `useTransition` for slow state updates (filtering, searching)
- `Suspense` for lazy-loaded components
- Error boundaries for major feature sections
- `useId` (not manual ID generation with counters)
- `useDeferredValue` for expensive list filtering

**Nova Plus examples**:
```typescript
// useTransition for filtering
function BookingList({ bookings }: { bookings: Booking[] }) {
  const [filter, setFilter] = useState('');
  const [isPending, startTransition] = useTransition();

  const handleFilterChange = (value: string) => {
    setFilter(value); // Immediate
    startTransition(() => setFilter(value)); // Defer filtering
  };
}

// Error boundaries for agent sections
<ErrorBoundary>
  <BookingAgent />
</ErrorBoundary>
```

---

## TypeScript Strict Mode

**Required**:
- No `any` types (use proper types or `unknown`)
- Type-only imports: `import type { Type }`
- Discriminated unions for domain modeling (AgentType, ApprovalStatus, etc.)
- Minimize type assertions (`as`)

**Nova Plus patterns**:
```typescript
// Discriminated union for agent responses
type AgentResponse =
  | { type: 'BOOKING'; data: BookingInfo }
  | { type: 'CUSTOMS'; data: CustomsInfo }
  | { type: 'TRACKING'; data: TrackingInfo }
  | { type: 'LASTMILE'; data: LastMileInfo };

function handleResponse(response: AgentResponse): string {
  switch (response.type) {
    case 'BOOKING': return response.data.bookingId;
    case 'TRACKING': return response.data.trackingNumber;
    // Exhaustive - TypeScript verifies all cases
  }
}

// Type guard for API responses
function isResult<T>(obj: unknown): obj is Result<T> {
  return (
    typeof obj === 'object' &&
    obj !== null &&
    'success' in obj &&
    ('data' in obj || 'error' in obj)
  );
}
```

**Prohibited**: `any` except with type guards

---

## Custom Hooks

**Required**: Extract reusable logic into custom hooks

**Nova Plus patterns**:
```typescript
// Agent communication hook
function useAgentChat(agentType: AgentType) {
  const [messages, setMessages] = useState<Message[]>([]);
  const [isLoading, setIsLoading] = useState(false);

  const sendMessage = useCallback(async (content: string) => {
    setIsLoading(true);
    try {
      const response = await agentService.sendMessage(agentType, content);
      setMessages(prev => [...prev, { role: 'assistant', content: response.content }]);
    } finally {
      setIsLoading(false);
    }
  }, [agentType]);

  return { messages, sendMessage, isLoading };
}

// WebSocket hook with cleanup
function useApprovalNotifications(sessionId: string) {
  const [approvals, setApprovals] = useState<Approval[]>([]);

  useEffect(() => {
    const ws = new WebSocket(`${WS_URL}/approvals/${sessionId}`);

    ws.onmessage = (event) => {
      setApprovals(prev => [...prev, JSON.parse(event.data)]);
    };

    return () => ws.close(); // Required cleanup
  }, [sessionId]);

  return approvals;
}
```

**Required**: `useEffect` cleanup for WebSocket, subscriptions, timers

---

## Performance Patterns

**Required for**:
- `React.memo` for expensive components
- `useMemo` for expensive computations
- Code splitting with `lazy()` for routes
- Virtual scrolling for long lists (> 100 items)

**Nova Plus examples**:
```typescript
// Memoized tracking item
const TrackingItem = React.memo(function TrackingItem({
  tracking
}: {
  tracking: TrackingInfo
}) {
  return <div>{tracking.number}</div>;
});

// Virtual scrolling
import { useVirtualizer } from '@tanstack/react-virtual';

function TrackingList({ trackings }: { trackings: TrackingInfo[] }) {
  const parentRef = useRef<HTMLDivElement>(null);

  const virtualizer = useVirtualizer({
    count: trackings.length,
    getScrollElement: () => parentRef.current,
    estimateSize: () => 50,
  });
}
```

---

## Mock Mode Compliance

**Required checks**:
```typescript
// Environment variables
const MOCK_MODE = import.meta.env.VITE_MOCK_MODE === 'true';
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

class ApiService {
  async get<T>(endpoint: string): Promise<T> {
    if (MOCK_MODE) {
      return mockService.get(endpoint);
    }
    const response = await fetch(`${API_BASE_URL}${endpoint}`);
    return response.json();
  }
}
```

**Required**:
- All API calls check `VITE_MOCK_MODE`
- Mock data matches backend `Result<T>` structure
- Hardcoded `123456` replaced with `VITE_UNIVERSAL_CODE`
- Toggle works without code changes

**Prohibited**:
```typescript
// Wrong: No mock mode check
const data = await fetch('/api/tracking/123');

// Wrong: Hardcoded universal code
if (code === '123456') { /* bypass */ }

// Correct:
const MOCK_CODE = import.meta.env.VITE_UNIVERSAL_CODE;
if (import.meta.env.DEV && code === MOCK_CODE) { /* bypass */ }
```

---

## WebSocket Discipline

**Required usage**:
- Subscribe to approval status changes only
- One-way: server → client
- Cleanup in `useEffect` return

**Prohibited**:
- Chat conversations over WebSocket
- Client → server messages
- Real-time message streaming via WebSocket

**Nova Plus pattern**:
```typescript
function useApprovalSubscription(sessionId: string) {
  useEffect(() => {
    const ws = new WebSocket(`wss://api.novaplus.com/approvals/${sessionId}`);

    ws.onmessage = (event) => {
      const approval: Approval = JSON.parse(event.data);
      // Update approval status
    };

    return () => ws.close(); // Required cleanup
  }, [sessionId]);
}
```

---

## Security

**Required**:
- `dangerouslySetInnerHTML` only with DOMPurify
- JWT in httpOnly cookies (not localStorage)
- Content Security Policy meta tag
- Validate form data before API calls

**Nova Plus examples**:
```typescript
// Sanitization
import DOMPurify from 'dompurify';

function HtmlContent({ html }: { html: string }) {
  const sanitized = DOMPurify.sanitize(html);
  return <div dangerouslySetInnerHTML={{ __html: sanitized }} />;
}

// CSP meta tag
<meta httpEquiv="Content-Security-Policy"
      content="default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline';" />
```

---

## Code Quality

**Required**:
- Components < 300 lines (split if larger)
- All props have TypeScript interfaces
- Enums for constants (AgentStatus, ApprovalStatus, etc.)
- CSS Modules or Tailwind (no inline styles)
- No console.logs in committed code
- Clean unused imports

**Nova Plus patterns**:
```typescript
// Props interface
interface BookingFormProps {
  onSubmit: (booking: BookingRequest) => void;
  onCancel: () => void;
  initialData?: Partial<BookingRequest>;
}

// Enum for constants
enum AgentStatus {
  IDLE = 'IDLE',
  PROCESSING = 'PROCESSING',
  AWAITING_APPROVAL = 'AWAITING_APPROVAL',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED'
}
```

---

## Testing

**Required coverage**:
- Custom hooks with `@testing-library/react-hooks`
- Components with `@testing-library/react`
- Mock mode toggle functionality
- WebSocket subscription and cleanup

---

## Frontend Checklist

- [ ] `useTransition` for slow state updates
- [ ] `Suspense` for lazy loading
- [ ] Error boundaries for major sections
- [ ] `useId` for ID generation
- [ ] No `any` types (use `unknown` with guards)
- [ ] Type-only imports: `import type { Type }`
- [ ] Discriminated unions for domain modeling
- [ ] Complete dependency arrays
- [ ] Custom hooks extract reusable logic
- [ ] Context for feature state, Redux for global
- [ ] `React.memo` for expensive components
- [ ] `useMemo` for expensive computations
- [ ] Code splitting with `lazy()`
- [ ] Check bundle size after build
- [ ] Virtual scrolling for long lists
- [ ] Check `VITE_MOCK_MODE` in all API calls
- [ ] Mock data matches `Result<T>` structure
- [ ] No hardcoded `123456`
- [ ] No chat over WebSocket
- [ ] WS only for approval status
- [ ] WebSocket cleanup in useEffect
- [ ] `dangerouslySetInnerHTML` with sanitization
- [ ] JWT in httpOnly cookies
- [ ] CSP meta tag present
- [ ] Components < 300 lines
- [ ] All props typed
- [ ] No inline styles
- [ ] No console.logs
- [ ] Clean imports
