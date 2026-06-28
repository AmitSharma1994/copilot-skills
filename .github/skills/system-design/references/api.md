# API Design

The API is the contract clients depend on. Make it **consistent, predictable,
and versioned**.

## Choose a Style

| Style    | Best for                                  | Notes                              |
|----------|-------------------------------------------|------------------------------------|
| **REST** | Public APIs, CRUD, broad compatibility    | Simple, cacheable, ubiquitous      |
| **gRPC** | Internal service-to-service, low latency  | Binary (protobuf), streaming, fast |
| **GraphQL** | Flexible client-driven queries         | Avoids over/under-fetching; complex caching |
| **WebSocket/SSE** | Real-time push                   | Chat, live feeds, notifications    |

## REST Conventions

- Nouns, not verbs: `GET /users/123/orders`, not `/getOrders`.
- Use HTTP methods correctly: GET (read), POST (create), PUT/PATCH (update), DELETE.
- Use proper status codes: `200`, `201`, `204`, `400`, `401`, `403`, `404`, `409`, `429`, `500`.

## Must-Have Concerns

- **Versioning** — `/v1/...` or header-based; never break existing clients.
- **Pagination** — cursor-based for large/changing sets; limit + offset for small.
- **Filtering / sorting** — query params: `?status=active&sort=-createdAt`.
- **Idempotency** — `Idempotency-Key` header so retried POSTs don't double-execute.
- **Consistent errors** — standard shape:

  ```json
  {
    "error": {
      "code": "RESOURCE_NOT_FOUND",
      "message": "Order 123 does not exist",
      "requestId": "abc-123"
    }
  }
  ```

- **Auth** — OAuth2 / JWT bearer tokens; short-lived access + refresh.
- **Rate limiting** — return `429` + `Retry-After`; surface limits in headers.
- **Validation** — validate at the boundary; reject malformed input early.

## Performance & Reliability

- Support **caching** via `ETag` / `Cache-Control`.
- Use **compression** (gzip/brotli).
- Keep payloads lean; allow field selection where useful.
- Set **timeouts** and document retry behavior.

## Documentation

- Publish an **OpenAPI/Swagger** (REST) or **.proto** (gRPC) spec.
- Keep examples for every endpoint; treat the spec as the source of truth.

## Security (OWASP API Top 10)

- Enforce authn/authz on every endpoint (no broken object-level auth).
- Validate and sanitize all input; never trust the client.
- Use HTTPS/TLS everywhere; never log secrets or PII.
- Apply rate limiting and quotas to prevent abuse.

## Output of This Stage

A versioned API contract (OpenAPI/proto) with resources, methods, error model,
auth, pagination, and rate-limit policy.
