# BankResolve - testing documentation
**Automated (JUnit 5, `mvn test`):** priority rules, SLA hours, status-workflow transitions (`WorkflowTest`, `SlaPriorityTest`, 15 tests).

**Manual test cases** (use the demo data; tick Pass/Fail when you run them)
| # | Area | Steps | Expected |
|---|------|-------|----------|
| 1 | Registration | Register with valid data | Redirect to login with success message |
| 2 | Registration | Register same email again | "That email is already registered" |
| 3 | Registration | Password under 8 chars / bad email | Validation message, nothing saved |
| 4 | Login | Correct credentials per role | Lands on that role's dashboard |
| 5 | Login | Wrong password | "Invalid email or password"; LOGIN_FAILED in audit log |
| 6 | Logout | Click Log out, press Back, open a dashboard URL | Redirected to login |
| 7 | Role access | Customer opens `/admin/dashboard` | 403 |
| 8 | Role access | Logged out, open `/customer/dashboard` | Redirect to login |
| 9 | Transaction check | Customer verifies `UPI2026000002` | Shows PENDING details |
| 10 | Transaction check | Verify a reference of another customer or unknown | "No transaction found" |
| 11 | Complaint | Submit valid complaint | Reference `BNK-YYYY-000001` style, status OPEN, history + notification created |
| 12 | Complaint | Submit with short title / future date | Validation message |
| 13 | Duplicate | Same category + txn ref again | Warning with link; "Submit anyway" allows it |
| 14 | Upload | Upload `.exe` or file over 2 MB | Rejected with message |
| 15 | Priority | Category Unauthorized Transactions | CRITICAL, 2 h SLA |
| 16 | Isolation | Customer opens another customer's complaint id | 404 |
| 17 | Assignment | Admin assigns complaint to officer | Status ASSIGNED; officer + customer notified; history row |
| 18 | Officer access | Officer opens unassigned complaint id | 404 |
| 19 | Workflow | Officer sets OPEN-state complaint directly to RESOLVED | "Cannot move..." message |
| 20 | Notes | Officer adds investigation note | Note listed with name and time |
| 21 | Info request | Officer sets WAITING_FOR_CUSTOMER with question | Customer notification contains the question |
| 22 | Resolve | Officer resolves without resolution text | Rejected |
| 23 | Escalation | Officer or admin escalates | ESCALATED, escalated_at set, admins notified |
| 24 | Close | Admin closes RESOLVED complaint | CLOSED; customer sees feedback form |
| 25 | Reopen | Customer reopens a RESOLVED complaint | REOPENED, history row |
| 26 | Feedback | Submit feedback twice | Second attempt refused |
| 27 | SLA | Set `sla_records.deadline` to the past | Within ~1 min: breached flag, admin notification, Overdue in monitor |
| 28 | Incident | Create incident, link 2 complaints, resolve | Affected = 2; customers notified; complaint statuses unchanged |
| 29 | Users CRUD | Create officer, suspend, log in as suspended user | Login refused |
| 30 | Delete | Delete account with complaints | Refused; delete a fresh unused officer succeeds |
| 31 | Catalog | Delete category with complaints | Refused |
| 32 | Reports | Open dashboard and reports | Numbers match SQL counts |
| 33 | DB failure | Stop MySQL, open login/dashboard | Friendly error, no stack trace |
| 34 | CSRF | Submit a form with an edited/missing csrf field | 403 |

## Version 2 test cases
| # | Area | Steps | Expected |
|---|------|-------|----------|
| 35 | Customer reply | Officer sets WAITING_FOR_CUSTOMER; customer opens complaint | Reply box shows officer's question; sending moves status to IN_PROGRESS, officer notified, reply in history |
| 36 | Reply guard | POST a reply on a complaint that is not waiting | "not waiting for your reply" |
| 37 | Profile | Change name/phone/address | Saved; invalid phone rejected |
| 38 | Password change | Wrong current password / short / mismatch | Rejected; correct change allows login with new password |
| 39 | Document | Upload PDF; owner, assigned officer, admin click View attachment | Opens; another customer or unassigned officer gets 404 |
| 40 | Password reset | Forgot password for a real account | Same message for unknown emails; link in Tomcat log (or e-mail); link works once, expires after 30 min |
| 41 | Unread badge | Create notifications, open Notifications, mark read | Badge count drops accordingly |
| 42 | PDF export | Reports > Download PDF | PDF with summary, charts' data tables, complaint list |
| 43 | Excel export | Reports > Export Excel | .xlsx with 7 sheets matching the database |
| 44 | SLA warning | Set deadline to ~10 min ahead for a young complaint | "SLA due soon" to officer and admins (once) |
| 45 | Auto-escalation | Set deadline in the past on an ASSIGNED complaint | Within ~2 min status ESCALATED, history "Auto-escalated", 3 parties notified |
| 46 | Level 2 | Leave an auto-escalated complaint overdue by a further full SLA window | Admins notified "Second-level escalation" |
| 47 | E-mail | Configure SMTP, create a notification for a real address | Email arrives within ~30 s; not re-sent |

## Version 3 test cases
| # | Area | Steps | Expected |
|---|------|-------|----------|
| 48 | SLA settings | Admin changes Critical to 1 hour, saves; customer raises a CRITICAL complaint | New complaint deadline is about 1 hour after creation |
| 49 | SLA settings | Save with recalculate ticked | Deadlines of open complaints move (see SLA monitor) |
| 50 | SLA settings | Enter 0 or 9999 hours | Rejected with message |
| 51 | Department | Admin sets demo officer to Digital Payments | Saved; shown selected on Users page |
| 52 | Assign dropdown | Open a UPI complaint in Manage | Digital Payments officers listed under "Same department" |
| 53 | Senior | Create an officer with Senior ticked | Officer created; flag visible and editable |
| 54 | Auto-escalation | Put a deadline in the past on an ASSIGNED complaint | ESCALATED and reassigned to the senior officer, who is notified; original officer notified |
| 55 | Manual escalation | Officer escalates | Seniors of that department and admins are notified |
