# Runtime Validation Report

**Generated**: 2026-12-14T04:20:28-05:00
**Target**: `evaluacion-integral-nrc4622`

## Summary

| Step | Status | Exit Code | Details |
|---|---|---:|---|
| Startup | PASS | n/a | Eureka, Pedidos, Reportes, Gateway, Web and Inventario responded; Inventario deployed on WildFly 41 and connected to SQL Server. |
| Java unit tests | PASS | 0 | Inventario `mvn test`: 2 passed, 0 failed. The existing six-project Maven baseline reports 14 passed, 0 failed. |
| Integration tests | PASS | 0 | Newman: 20 requests, 20 assertions, 0 failed; C1-C5 and C7. |
| Browser E2E | PASS | 0 | Playwright logged in, opened the protected supervision page, submitted a review for a pending laboratory order and verified the persisted reviewed status. Invalid credentials were also rejected. |

**Overall**: PASS — C1-C5 and C7 passed through the APIs, and a successful authenticated review flow passed in the browser. C6 remains the existing H2 automated test.

## Environment

- Docker: UNAVAILABLE — `docker` command not found.
- Node.js: AVAILABLE — `v26.4.0`.
- Playwright: AVAILABLE — `npx --yes playwright install --with-deps chromium` completed successfully; Chromium launched in the integrated browser.
- Infrastructure: MariaDB/MySQL on port 3306 and SQL Server on port 1433 were running locally; SQL Server database `InventarioDB` and table `producto_inventario` were verified.
- Services: Eureka 8761, Gateway 18080, Inventario 8082, Reportes 8083, Pedidos 8085 and Web 8081.
- Credentials: Web login password was read from the local temporary runtime configuration and was not committed. The Postman environment keeps `webPassword` blank.

## Integration Evidence

Command:

```powershell
npx --yes newman run .\postman\EvaluacionIntegral.postman_collection.json -e <temporary-local-environment> --reporters cli
```

- Exit code: `0`
- Requests: `20`
- Assertions: `20 passed`, `0 failed`
- Scope: stock and order creation, stock decrement, review, duplicate review, invalid input, reports and statistics, Gateway route boundary, Eureka and service health.
- Evidence: `evidencias/newman-integracion-20261214.txt`
- Web health is protected by role-based authentication. The collection now fetches the login form, submits the CSRF-protected login using local environment variables, then verifies the health JSON.
- Test data: two successful C1 runs created two laboratory orders and reserved two units in total. The orders remain in the database; no cleanup endpoint was available or used.

## Browser Evidence

- Chromium confirmed the rendered login page contains the username and password fields and the Sign in button.
- A multi-step browser attempt with invalid credentials redirected to `/sistema-pedidos/login?error` and displayed “Invalid credentials”.
- The successful browser flow logged in as `operador`, reviewed the pending `EI Demo / MON-001` laboratory order and verified the updated state.
- Screenshot: `evidencias/web-supervision-success.png`
- Test data: the browser flow changed one seeded pending laboratory order to reviewed; no stock was changed by the review.

## Remaining Work

- Add the video URL after recording at the end, as requested.
