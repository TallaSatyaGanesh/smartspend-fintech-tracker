# SmartSpend — FinTech Expense & Cashflow Tracker (Java 21 · Maven POM · OOP)

A full-stack **Spring Boot 3 + Embedded H2 + Tailwind/Chart.js** FinTech Expense Tracker structured as a clean root **Maven POM** project using **Object-Oriented Programming (OOP)** principles, running on **port 8081**, with automated **Email Alerts** when expenses exceed budget limits.

## Project Structure (Maven POM)
- `pom.xml` — Root Maven POM configured for Java 21, Spring Boot Web, Data JPA, Validation, Mail (`spring-boot-starter-mail`), H2, and JUnit/Spring Boot Test.
- `src/main/java/com/fintech/smartspend/`
  - `model/` — **Inheritance, Abstraction & Encapsulation**: `BaseEntity`, abstract `FinancialRecord`, `Transaction`, `Budget`, `AlertConfig`, `AlertLog`, plus behavioral enums `TransactionType` and `AlertLevel`.
  - `service/categorizer/` — **Strategy Pattern (Polymorphism)**: `CategoryClassifier` interface and `RuleBasedCategoryClassifier`.
  - `service/alert/` — **Observer/Channel Polymorphism**: `BudgetAlertNotifier` interface, `EmailBudgetAlertNotifier` (JavaMailSender SMTP + graceful simulated audit fallback), `AlertEvaluationService`, `AlertConfigService`, `BudgetAlertEvent`.
  - `service/` — **Interface-driven Services**: `TransactionService`, `BudgetService`, `AnalyticsService`, `StatementExportService` and their implementations.
  - `dto/` — Typed DTO records (`DashboardResponse`, `BudgetStatusDto`, `TransactionResponse`, `AlertConfigDto`).
  - `controller/` — `FinTechController` & `AlertController`.
 
    



## Running the App (Port 8081)
```bash
mvn spring-boot:run
```
- Web UI: **http://localhost:8081**
- H2 Console: **http://localhost:8081/h2-console**

## Email Alerts for Exceeded Expense Limits
Whenever a recorded expense causes a category's monthly spend (or the optional Global Monthly Limit) to exceed its limit:
1. `AlertEvaluationService` raises a `BudgetAlertEvent`.
2. `EmailBudgetAlertNotifier` sends an HTML + plain-text email via SMTP and records an `AlertLog`.
3. Configure SMTP credentials either via `src/main/resources/application.properties` (or environment variables `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `ALERT_RECIPIENT`) or directly in the **Email Alert Automation** panel on the dashboard.


