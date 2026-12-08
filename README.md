# BankResolve V3 🏦
### Banking Complaint, Dispute & Incident Management System

BankResolve is a Java-based web application designed to simplify banking complaint handling, transaction dispute resolution, and incident management. It provides dedicated portals for customers, support officers, and administrators, with automated SLA monitoring, escalation workflows, reporting, and audit tracking.

The project demonstrates how a centralized banking support platform can improve complaint transparency, accountability, and operational efficiency.

> **Project Type:** Academic / Educational Simulation  
> **Data:** Fictional demonstration data. Not intended for real banking operations.

---

## ✨ Key Features

### 👤 Customer Portal
- Customer registration and secure login.
- Personalized customer dashboard.
- Submit and track banking complaints.
- View complaint status and investigation history.
- Reply to questions raised by support officers.
- Transaction verification and dispute reporting.
- Upload and access complaint-related documents.
- Receive notifications about complaint updates.
- Manage profile and change password.
- Password recovery using time-limited reset tokens.

### 🧑‍💼 Support Officer Portal
- Officer dashboard with assigned complaints.
- View and investigate customer complaints.
- Add investigation notes and update complaint status.
- Communicate with customers through complaint replies.
- Access complaint history and relevant documents.
- Manage profile and password.
- Receive notifications about assignments and escalations.

### 🛡️ Administrator Portal
- Centralized administrative dashboard.
- Manage customers and support officers.
- Create, suspend, and reactivate user accounts.
- Assign and reassign complaints to officers.
- Manage departments and complaint categories.
- Configure SLA durations based on complaint priority.
- Monitor overdue complaints and escalation activity.
- Designate senior support officers.
- Manage banking incidents.
- View reports, analytics, and audit logs.

### ⚡ SLA Monitoring & Intelligent Escalation
- Automatic SLA deadline calculation.
- Configurable SLA hours for different priority levels.
- Early-warning notifications when 25% of the SLA window remains.
- Automatic escalation when a complaint breaches its SLA.
- Second-level escalation for unresolved complaints.
- Automatic reassignment to the least-loaded eligible senior officer in the complaint's department.
- Notifications to relevant officers and administrators.
- Optional recalculation of deadlines for existing open complaints when SLA settings change.

### 📊 Reports & Analytics
- Complaint statistics and performance summaries.
- Complaint distribution by category, status, and priority.
- Average resolution time analysis.
- Officer performance reports.
- SLA compliance statistics.
- PDF report generation.
- Excel report export.

### 🔐 Security & Access Control
- Role-based access for customers, officers, and administrators.
- Password hashing.
- Single-use password reset tokens with expiry.
- Access-controlled complaint document downloads.
- CSRF protection utilities.
- Authentication and navigation filters.
- Audit logging for administrative activities.

### 🎨 Modern User Interface
- Responsive interface using Bootstrap 5.3.
- Bootstrap Icons.
- Inter and Plus Jakarta Sans typography.
- Custom CSS design system.
- Light and dark themes.
- Automatic status and priority badge styling.
- Active navigation highlighting.
- Password visibility toggle.

---

## 🛠️ Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 17 |
| Backend | Java Servlets |
| Frontend | JSP, HTML, CSS, JavaScript |
| UI Framework | Bootstrap 5.3 |
| Database | MySQL 8 |
| Database Connectivity | JDBC |
| Build Tool | Apache Maven |
| Application Packaging | WAR |
| PDF Reports | OpenPDF |
| Excel Reports | Apache POI |
| Password Security | BCrypt |
| Web Container | Jakarta-compatible servlet container |
| Development IDE | Visual Studio Code / NetBeans |

---

## 🏗️ Project Architecture

BankResolve follows a layered architecture to separate application responsibilities.

```text
BankResolve/
│
├── database/
│   ├── schema.sql
│   ├── sample-data.sql
│   ├── upgrade-v2.sql
│   ├── upgrade-v3.sql
│   └── phase3-demo-assign.sql
│
├── docs/
│   ├── architecture.md
│   ├── er-diagram.md
│   ├── project-report.md
│   ├── setup-guide.md
│   └── testing.md
│
├── src/
│   ├── main/
│   │   ├── java/com/bankresolve/
│   │   │   ├── controller/
│   │   │   ├── dao/
│   │   │   ├── filter/
│   │   │   ├── model/
│   │   │   ├── service/
│   │   │   └── util/
│   │   │
│   │   └── webapp/
│   │       ├── assets/
│   │       ├── WEB-INF/
│   │       │   └── views/
│   │       └── index.jsp
│   │
│   └── test/
│       └── java/com/bankresolve/
│
├── pom.xml
├── README.md
└── .gitignore
```

### Architectural Layers

1. **Controller Layer:** Handles HTTP requests and application workflows through Servlets.
2. **DAO Layer:** Manages database operations using JDBC.
3. **Model Layer:** Represents application entities such as users and complaints.
4. **Service Layer:** Contains business logic, complaint workflows, and SLA processing.
5. **Filter Layer:** Handles authentication and navigation restrictions.
6. **View Layer:** Provides role-specific interfaces using JSP, HTML, CSS, and JavaScript.

---

## 🚀 Installation & Setup

### Prerequisites

Install the following:

- JDK 17
- MySQL 8
- Apache Maven
- Visual Studio Code or NetBeans
- A Jakarta-compatible servlet container, such as GlassFish 8 or Tomcat 10.1

### 1. Clone the repository

```bash
git clone https://github.com/niranjanhegde-droid/BankResolver.git
```

Navigate into the project:

```bash
cd BankResolver
```

### 2. Configure the database

Start MySQL and create the database:

```sql
CREATE DATABASE bankresolve_db;
```

For a fresh installation, execute these scripts in order:

1. `database/schema.sql`
2. `database/sample-data.sql`

**Important for existing installations:**

Do not execute `schema.sql` or `sample-data.sql` over an existing populated database.

Use the appropriate migration sequence:

| Existing database | Required action |
|---|---|
| Original version (before V2) | Run `upgrade-v2.sql`, then `upgrade-v3.sql` |
| Already upgraded to V2 | Run `upgrade-v3.sql` only |
| Already upgraded to V3 | No migration required |

Back up your database before executing migration scripts. Execute each migration only once.

### 3. Configure database credentials

BankResolve reads database configuration from environment variables or Java system properties.

Set the environment variables in your terminal.

**Windows PowerShell:**

```powershell
$env:BR_DB_URL="jdbc:mysql://localhost:3306/bankresolve_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:BR_DB_USER="your_mysql_username"
$env:BR_DB_PASS="your_mysql_password"
```

**Git Bash:**

```bash
export BR_DB_URL="jdbc:mysql://localhost:3306/bankresolve_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export BR_DB_USER="your_mysql_username"
export BR_DB_PASS="your_mysql_password"
```

Replace the username and password with your own MySQL credentials.

Never commit database passwords or private configuration files to GitHub.

### 4. Build the project

From the project root:

```bash
mvn clean package
```

The generated WAR file will be available under:

```text
target/BankResolve.war
```

### 5. Deploy the application

Deploy the generated WAR file to your configured Jakarta-compatible application server.

For local development, configure the server in NetBeans or deploy the WAR through your application server's administration interface.

Open the application using the deployment context path. For example:

```text
http://localhost:8080/BankResolve/
```

The exact URL may differ depending on your server and deployment configuration.

---

## 🔑 Demo Accounts

The sample database provides demonstration accounts.

| Role | Email | Password |
|---|---|---|
| Administrator | admin@bankresolve.demo | Demo@123 |
| Support Officer | officer@bankresolve.demo | Demo@123 |
| Customer | customer@bankresolve.demo | Demo@123 |
| Senior Officer | senior@bankresolve.demo | Demo@123 |

These credentials are for local demonstration purposes only. Change or remove demo accounts before using the application in any non-demo environment.

---

## 📧 Optional Email Configuration

Email notifications can be enabled through SMTP configuration.

Example Java VM options:

```text
-Dbr.mail.host=smtp.gmail.com
-Dbr.mail.port=587
-Dbr.mail.user=your-email@gmail.com
-Dbr.mail.pass=your-app-password
-Dbr.mail.from=your-email@gmail.com
```

Alternatively, configure the corresponding `BR_MAIL_*` environment variables.

Email is optional. The application can operate without SMTP configuration. During local development, password-reset links can be printed in the application server console.

---

## 🧪 Testing

The project includes automated tests for important application logic.

Test classes include:

- `SlaPriorityTest`
- `TokenUtilTest`
- `WorkflowTest`

Run the tests using:

```bash
mvn test
```

Additional manual testing scenarios are documented in:

```text
docs/testing.md
```

---

## 📚 Documentation

| Document | Description |
|---|---|
| `docs/setup-guide.md` | Installation and troubleshooting |
| `docs/architecture.md` | System architecture |
| `docs/er-diagram.md` | Database entity relationship diagram |
| `docs/testing.md` | Testing procedures and test cases |
| `docs/project-report.md` | Project report and limitations |

---

## 🔮 Future Enhancements

Potential improvements include:

- AI-powered complaint classification and prioritization.
- Sentiment analysis for customer complaints.
- Intelligent complaint routing based on officer workload and expertise.
- Real-time notifications using WebSockets.
- Banking API integration for transaction verification.
- Advanced analytics and predictive SLA breach detection.
- Mobile application for customers and support officers.
- Multi-factor authentication.

---

## 👨‍💻 Author

**Niranjan Hegde**  
MCA – MS Ramaiah University of Applied Sciences  
Bengaluru, Karnataka, India

GitHub: [@niranjanhegde-droid](https://github.com/niranjanhegde-droid)

---

## 📄 License

This project is developed for academic and educational purposes. Add an appropriate open-source license before permitting reuse or redistribution.

---
