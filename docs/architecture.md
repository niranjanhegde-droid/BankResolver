# BankResolve - architecture
```mermaid
flowchart LR
    B[Browser: JSP + Bootstrap + Chart.js] --> F[AuthFilter: login + role check]
    F --> S[Servlet controllers]
    S --> V[WEB-INF/views JSP]
    S --> SV[Service layer: ComplaintPriorityService, StatusWorkflow]
    S --> D[DAO layer: JDBC + PreparedStatement]
    D --> DB[(MySQL bankresolve_db)]
    SCH[SlaScheduler: every 60 s] --> D
```
**Layers:** controller (servlets) -> service (business rules, unit-tested) -> dao (all SQL) -> MySQL. JSPs contain no SQL and live in `WEB-INF/views`, so they are reachable only through a servlet.

**Security:** BCrypt hashes, session login with a new session ID after login, `AuthFilter` on `/customer/*`, `/officer/*`, `/admin/*`, a CSRF token on every POST form, `PreparedStatement` everywhere, `c:out` escaping, upload validation (PDF/PNG/JPG, 2 MB, random file name outside the web root), and ownership checks in the SQL (customer sees own complaints, officer sees only active assignments).

**SLA scheduler:** `SlaScheduler` (a `@WebListener`) runs `AdminDAO.markBreaches()` every minute. Deadlines are stored in `sla_records`, so after a restart the next run simply continues from the database.
