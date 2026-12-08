# BankResolve - setup guide (NetBeans + Tomcat 10.1 + MySQL 8)
1. **Install:** JDK 17, Apache NetBeans, Apache Tomcat 10.1 (not 9), MySQL 8.
2. **Database:** run `database/schema.sql`, then `database/sample-data.sql` (once).
3. **Open project:** NetBeans > File > Open Project > select the `BankResolve` folder. Wait for Maven to download dependencies.
4. **Tomcat:** Services > Servers > Add Server > Apache Tomcat, select your Tomcat 10.1 folder.
5. **DB credentials:** edit `src/main/java/com/bankresolve/util/DBConnection.java` (default user `root`, password `root`), or pass `-Dbr.db.user=... -Dbr.db.pass=...` as VM options.
6. **Run:** Clean and Build, then Run. Open `http://localhost:8080/BankResolve/`.
7. **Tests:** right-click project > Test (JUnit 5 via Maven Surefire).

**Demo logins (fictional, password `Demo@123`):** `admin@bankresolve.demo`, `officer@bankresolve.demo`, `customer@bankresolve.demo`.
Sample transaction references for the demo customer: `UPI2026000001` (success), `UPI2026000002` (pending), `ATM2026000003` (failed), `NEFT2026000004` (75,000, success), `CRD2026000005` (reversed).

**Troubleshooting:** "Database unavailable" = wrong MySQL password or MySQL not running. 404 = use `/BankResolve/`. `javax.servlet` errors = you are on Tomcat 9; use 10.1. Port 8080 busy = change the Tomcat port. Uploaded files go to `~/bankresolve-uploads`.
