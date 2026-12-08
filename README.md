# BankResolve
Banking complaint, transaction dispute and incident management system (educational simulation, fictional data). Java 17, Servlets/JSP (Jakarta), JDBC, MySQL 8, Tomcat 10.1, Maven WAR, NetBeans.

## Quick start
1. Run `database/schema.sql`, then `database/sample-data.sql` in MySQL.
2. Set your MySQL user/password in `util/DBConnection.java`.
3. Open in NetBeans, Clean and Build, run on Tomcat 10.1, browse to `http://localhost:8080/BankResolve/`.

Demo accounts (password `Demo@123`): `admin@bankresolve.demo`, `officer@bankresolve.demo`, `customer@bankresolve.demo`.

## Docs
`docs/setup-guide.md` (setup and troubleshooting), `docs/architecture.md` and `docs/er-diagram.md` (diagrams), `docs/testing.md` (test cases), `docs/project-report.md` (report outline, limitations).

## Pages (all under `WEB-INF/views`, reached through servlets)
Public: `index`, `register`, `login`. Customer: dashboard, raise-complaint, my-complaints, complaint-details, transaction-verification, notifications. Officer: dashboard, assigned-complaints, investigation, notifications. Admin: dashboard, complaints, complaint management, manage-users, admin-sla, incident-management, incident-details, manage-departments, reports-analytics, audit-logs, notifications.

`database/phase3-demo-assign.sql` is an old helper for early testing; the admin Assign screen replaces it.

## UI / theme
Modern UI: Bootstrap 5.3 + Bootstrap Icons + Inter / Plus Jakarta Sans (CDN), custom design system in `assets/css/style.css`, SVG backgrounds and logo in `assets/img/`, behaviour in `assets/js/app.js` (auto-coloured status/priority badges, active nav link, password show/hide, light/dark theme toggle saved in `localStorage` and defaulting to the OS setting). No servlet, DAO or form-field changes.

## Version 2 additions
Customer reply to officer questions, customer/officer/admin profile + password change, document download (access-checked), password reset (single-use 30-minute token), unread notification badge, optional e-mail notifications (SMTP), PDF and Excel report export, automatic SLA early-warning, auto-escalation and second-level escalation.

**Existing database?** run `database/upgrade-v2.sql` once. Fresh install: `schema.sql` already includes everything.

**E-mail (optional):** add VM options `-Dbr.mail.host=smtp.gmail.com -Dbr.mail.port=587 -Dbr.mail.user=you@gmail.com -Dbr.mail.pass=APP_PASSWORD -Dbr.mail.from=you@gmail.com` (or env `BR_MAIL_HOST` etc.). Without them the app works normally; password-reset links are printed in the Tomcat console. Demo `@bankresolve.demo` addresses are never e-mailed.

**SLA automation (every 60 s):** warning when 25% of the window remains; on breach the complaint is auto-escalated (history entry, customer/officer/admin notified); if still unresolved after a further full SLA window it becomes second-level escalation (admins notified).

## Version 3 additions
SLA hours editable by admins (**Admin > SLA monitor > SLA settings**, optional recalculation of open complaints); officers belong to a department (admin assigns it on **Users**) and the Assign dropdown groups officers into "Same department" / "Other officers"; **senior officers** (flag on Users) receive escalation notices, and an SLA auto-escalation reassigns the complaint to the least-loaded senior officer of its department.

Existing v2 database: run `database/upgrade-v3.sql` once. Fresh install: `schema.sql` + `sample-data.sql` (adds `senior@bankresolve.demo`, password `Demo@123`).



