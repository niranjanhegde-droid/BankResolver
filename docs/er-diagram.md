# BankResolve - ER diagram
Render this in GitHub, VS Code (Markdown Preview Mermaid) or https://mermaid.live.

```mermaid
erDiagram
    users ||--o| customers : "has profile"
    customers ||--o{ transactions : owns
    customers ||--o{ complaints : raises
    departments ||--o{ complaint_categories : handles
    departments ||--o{ incidents : "assigned to"
    complaint_categories ||--o{ complaints : classifies
    complaints ||--o{ assignments : "assigned via"
    users ||--o{ assignments : "officer / assigned_by"
    complaints ||--o{ investigation_notes : has
    users ||--o{ investigation_notes : writes
    complaints ||--o{ complaint_history : logs
    users ||--o{ complaint_history : changes
    complaints ||--|| sla_records : "has deadline"
    incidents ||--o{ incident_complaints : links
    complaints ||--o{ incident_complaints : "linked in"
    users ||--o{ notifications : receives
    complaints ||--o| feedback : "rated by"
    users ||--o{ audit_logs : performs
    users { int user_id PK
        string email UK
        string password_hash
        enum role
        enum status }
    customers { int customer_id PK
        int user_id FK
        string account_no UK }
    transactions { int txn_id PK
        string txn_ref UK
        int customer_id FK
        decimal amount
        enum status }
    complaints { int complaint_id PK
        string reference_no UK
        int customer_id FK
        int category_id FK
        enum priority
        enum status }
    sla_records { int sla_id PK
        int complaint_id FK
        datetime deadline
        boolean breached }
    incidents { int incident_id PK
        string title
        enum severity
        enum status }
```
Key rules: money columns are `DECIMAL(12,2)`; complaint-related foreign keys use `RESTRICT`, so complaint, history and audit data cannot be deleted by accident; `feedback.complaint_id` and `sla_records.complaint_id` are UNIQUE (one each per complaint).
