# BankResolve - project report (outline)
**Title:** BankResolve - Enterprise Banking Complaint, Transaction Dispute and Incident Management System (educational simulation; fictional data only, no real banking APIs).

**Objective:** a central platform where customers raise banking complaints and officers/administrators investigate, assign, escalate and resolve them with SLA tracking, incidents, notifications, audit logs and analytics.

**Technology:** Java 17, Servlets/JSP (Jakarta, Tomcat 10.1), JDBC, MySQL 8, Bootstrap 5, Chart.js, jBCrypt, Maven, NetBeans.

**Modules:** authentication and roles; complaint management (reference IDs, duplicate check, upload); rule-based priority; transaction verification; assignment; status workflow; SLA scheduler and monitor; major incidents; notifications; investigation notes and history; feedback; admin dashboard and reports; user, department and category management; audit log.

**Suggested split for three members**
1. *Customer and security:* registration/login, filters, CSRF, complaint form, duplicate check, transaction verification, feedback.
2. *Officer and workflow:* officer dashboard, assigned complaints, investigation, `StatusWorkflow`, notifications, JUnit tests.
3. *Admin and data:* schema, DAOs, admin dashboard and reports, assignment, SLA scheduler, incidents, users/catalog, audit log.

**Priority rules (demo values):** unauthorized/fraud wording -> CRITICAL; amount >= 50,000 -> HIGH; pending/debited wording or any amount -> MEDIUM; otherwise LOW. SLA: 2 / 8 / 24 / 48 hours. These are project settings, not regulatory deadlines, and the rule engine is deterministic, not AI.

**Limitations / future work:** SLA hours are constants in code; officers are not tied to departments; no customer reply form for information requests; no profile page, document download or unread-count badge; no email notifications; passwords have no reset flow.

**Conclusion:** the system covers the full complaint lifecycle from registration to feedback with role-based access, auditability and database-driven reporting.
