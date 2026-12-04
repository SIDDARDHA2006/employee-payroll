# Employee Payroll Management System

An Object-Oriented Java desktop application built with **Java 21**, **JavaFX 21.0.5**, and **MySQL 8.0 via JDBC**.

Developed for the External Practical Project in Computer Science and Engineering at SRM University, AP.

> **Educational use only:** Payroll and tax calculations are simplified examples based on stated assumptions, not professional or current tax advice. Do not use this application to calculate or pay real employee wages or taxes.

---

## 1. Project Overview

The **Employee Payroll Management System** automates the computation of monthly payroll, generation of payslips, and comprehensive departmental and category reporting for organizations. It models five distinct employee categories with specialized salary structures, allowances, and statutory tax deductions, utilizing core Object-Oriented Programming (OOP) principles with zero third-party enterprise frameworks.

### Key Capabilities
* **Full CRUD Operations**: Search, add, update, and remove employee records dynamically.
* **Category-Adaptive Forms**: Interactive form that dynamically toggles relevant pay inputs based on the selected employee type.
* **Salary Breakdown Inspection**: View itemized earnings, allowances, and deductions before committing payroll.
* **Monthly Payroll Processing**: Batch-computes payslips for all eligible employees joined prior to the target pay period.
* **Transactional Persistence**: Atomically persists monthly payslips using MySQL transactions and batch updates (`addBatch`/`executeBatch`).
* **Multi-Format Reporting**:
  * Formatted text payslips (`.txt`)
  * Organization payroll summary reports (`.txt`)
  * Excel-compatible monthly payroll spreadsheets (`.csv`)
* **Responsive Background Execution**: Database operations execute on dedicated background worker threads (`Async.java`), ensuring the JavaFX UI remains fluid and responsive.

---

## 2. Technology Stack

| Component | Specification | Description |
| :--- | :--- | :--- |
| **Language** | Core Java 21 (LTS) | Records, Pattern Matching for `instanceof`, Switch Expressions |
| **GUI Framework** | OpenJFX 21.0.5 (`javafx-controls`) | Desktop GUI, custom CSS styling (`styles.css`) |
| **Database** | MySQL Server 8.0+ | Relational storage with foreign key constraints and `ON DELETE CASCADE` |
| **Connectivity** | MySQL Connector/J 8.4.0 (JDBC) | `PreparedStatement`, transactional commits, batch operations |
| **Build System** | Apache Maven 3.9+ | Build lifecycle, dependency resolution, `javafx-maven-plugin` |
| **Architecture** | Layered / Program to Interface | Abstraction (`EmployeeDAO`), Factory (`EmployeeFactory`), Template Method |

---

## 3. Object-Oriented Architecture

```
                  +---------------------------+
                  |         Employee          |  (abstract)
                  |---------------------------|
                  | # calculateBasicPay()     |
                  | # allowanceComponents()   |
                  | # deductionComponents()   |
                  | + calculateGrossSalary()  |  (final template method)
                  | + calculateNetSalary()    |  (final template method)
                  +-------------+-------------+
                                |
        +-----------------------+-----------------------+
        |                       |                       |
+-------v----------+  +---------v--------+  +-----------v----------+  +--------v-------+
| FullTimeEmployee |  | PartTimeEmployee |  |   ContractEmployee   |  |     Intern     |
+-------+----------+  +------------------+  +----------------------+  +----------------+
        |
+-------v----------+
|     Manager      | (multilevel inheritance)
+------------------+
```

### OOP Principles Applied
1. **Abstraction**:
   * `Employee` is an abstract base class enforcing the contract for salary calculation and input validation without exposing implementation specifics.
   * `EmployeeDAO` interface abstracts data access logic from service and presentation layers.
2. **Inheritance & Multilevel Inheritance**:
   * Direct inheritance: `FullTimeEmployee`, `PartTimeEmployee`, `ContractEmployee`, and `Intern` extend `Employee`.
   * Multilevel inheritance: `Manager` extends `FullTimeEmployee`, inheriting salary, PF, and tax calculation rules while augmenting management and team allowances.
3. **Encapsulation**:
   * Private attributes with immutable final semantics where applicable.
   * Validation logic is encapsulated inside model entities (`validate()` and `validateSpecific()`).
4. **Runtime Polymorphism (Dynamic Dispatch)**:
   * Polymorphic collections: `List<Employee>` instances are processed uniformly in `PayrollService.runPayroll()`, where each subclass dynamically dispatches its own salary formulas without conditionals (`if`/`switch`).
5. **Design Patterns**:
   * **Template Method**: `calculateGrossSalary()`, `calculateNetSalary()`, and `validate()` are marked `final` in `Employee` to fix core algorithms while delegating specific steps to subclasses.
   * **Factory Pattern**: `EmployeeFactory` instantiates the appropriate concrete `Employee` subclass using clean switch expressions.
   * **Data Access Object (DAO)**: Separates relational SQL persistence from domain logic.

---

## 4. Salary & Statutory Deduction Rules

### Base Calculation Formulas
$$\text{Gross Salary} = \text{Basic Pay} + \text{Allowances}$$
$$\text{Net Salary} = \text{Gross Salary} - \text{Deductions}$$

### Employee Categories

| Category | Basic Pay | Allowances | Deductions |
| :--- | :--- | :--- | :--- |
| **Full-Time** | Monthly Salary | • HRA (20% of basic)<br>• DA (10% of basic)<br>• Medical: ₹1,250 | • Provident Fund (12% capped at ₹15,000 ceiling = max ₹1,800)<br>• AP Professional Tax (₹0 / ₹150 / ₹200)<br>• Income Tax (New Regime FY 2025-26) |
| **Manager** | Monthly Salary | • Full-Time allowances<br>• Management Allowance (15% of basic)<br>• Team Allowance (₹500 per team member) | Same statutory deductions as Full-Time |
| **Part-Time** | Hourly Rate × Hours Worked | None | Professional Tax (AP slabs on gross) |
| **Contract** | Contract Amount | None | TDS at flat 10% |
| **Intern** | Monthly Stipend | None | None |

### Statutory Deduction Rules
* **Provident Fund (PF)**: $12\%$ of basic pay, subject to a statutory wage ceiling of ₹15,000 (maximum ₹1,800/month).
* **Professional Tax (Andhra Pradesh Slabs)**:
  * Gross $\le ₹15,000 \rightarrow ₹0$
  * $₹15,001 \le \text{Gross} \le ₹20,000 \rightarrow ₹150$
  * $\text{Gross} > ₹20,000 \rightarrow ₹200$
* **Income Tax (New Regime FY 2025-26)**:
  * Annual Gross Salary less standard deduction of ₹75,000.
  * Section 87A rebate exempts taxable incomes up to ₹12,00,000 ($₹0$ tax).
  * Applicable Slabs above ₹12 Lakh: 0–4L (0%), 4–8L (5%), 8–12L (10%), 12–16L (15%), 16–20L (20%), 20–24L (25%), >24L (30%).
  * 4% Health & Education Cess applied to annual tax liability, divided by 12 for monthly deduction.

---

## 5. Project Directory Structure

```
employee-payroll/
├── pom.xml
├── README.md
├── .gitignore
│
├── database/
│   └── schema.sql
│
└── src/
    ├── main/
    │   ├── resources/
    │   │   ├── db.properties.example
    │   │   └── styles.css
    │   └── java/
    │       └── com/
    │           └── payroll/
    │               ├── App.java
    │               ├── Launcher.java
    │               ├── PayrollTest.java
    │               ├── model/
    │               │   ├── Employee.java
    │               │   ├── EmployeeType.java
    │               │   ├── FullTimeEmployee.java
    │               │   ├── Manager.java
    │               │   ├── PartTimeEmployee.java
    │               │   ├── ContractEmployee.java
    │               │   ├── Intern.java
    │               │   ├── Payslip.java
    │               │   ├── PayDetails.java
    │               │   └── EmployeeFactory.java
    │               ├── dao/
    │               │   ├── DBConnection.java
    │               │   ├── EmployeeDAO.java
    │               │   ├── EmployeeDAOImpl.java
    │               │   └── PayslipDAO.java
    │               ├── service/
    │               │   └── PayrollService.java
    │               ├── report/
    │               │   └── ReportGenerator.java
    │               ├── exception/
    │               │   ├── PayrollException.java
    │               │   ├── ValidationException.java
    │               │   ├── EmployeeNotFoundException.java
    │               │   └── DataAccessException.java
    │               ├── util/
    │               │   ├── Money.java
    │               │   ├── TaxRules.java
    │               │   └── InputValidator.java
    │               └── ui/
    │                   ├── Alerts.java
    │                   ├── Async.java
    │                   ├── EmployeeFormDialog.java
    │                   ├── EmployeeTab.java
    │                   ├── PayrollTab.java
    │                   └── ReportsTab.java
    └── test/
        └── java/
            └── com/
                └── payroll/
                    └── PayrollTest.java
```

---

## 6. Setup and Execution Guide (macOS / Apple Silicon & Intel)

### Step 1: Install JDK 21+
Verify Java 21 or newer is installed:
```bash
java -version
javac -version
```
If not installed, install OpenJDK via Homebrew:
```bash
brew install openjdk@21
```

### Step 2: Install Apache Maven
Verify Maven is installed:
```bash
mvn -version
```
If not installed:
```bash
brew install maven
```

### Step 3: MySQL Server Setup
1. Start the MySQL service:
```bash
brew services start mysql
```
2. Initialize database schema and sample records:
```bash
mysql -u root -p < database/schema.sql
```
*(If prompted, enter your MySQL root password).*

3. Verify the database tables and sample records:
```bash
mysql -u root -p -e "SELECT emp_code, name, emp_type, monthly_salary FROM payroll_db.employees;"
```

### Step 4: Configure Database Credentials
Copy the example configuration, then edit the local copy with your MySQL settings:
```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```
`db.properties` is ignored by Git. Keep your real credentials in that local file only; never commit or share it.

### Step 5: Build the Project
Compile the complete codebase:
```bash
mvn clean compile
```

### Step 6: Run the 16 Manual Verification Checks
These are standalone console checks, not JUnit tests. The command below runs them:
```bash
mvn compile exec:java -Dexec.mainClass="com.payroll.PayrollTest"
```
Or directly using `java`:
```bash
java -cp target/classes com.payroll.PayrollTest
```
The current project has no automatically discovered Maven tests, so `mvn test` reports zero tests.

### Step 7: Launch the JavaFX Application
Launch the GUI:
```bash
mvn clean javafx:run
```
*(Alternatively, run `com.payroll.Launcher` from your preferred IDE like IntelliJ IDEA, Eclipse, or VS Code).*

---

## 7. Manual Verification Checks (16 / 16 PASS)

| Test ID | Type | Input Scenario | Expected Output | Status |
| :--- | :--- | :--- | :--- | :---: |
| **TC01** | Normal | Full-Time (₹85,000 basic) | Gross = ₹1,11,750.00, Deductions = ₹8,058.00, Net = ₹1,03,692.00 | **PASS** |
| **TC02** | Normal | Manager (₹1,50,000 basic, team 8) | Gross = ₹2,22,750.00, Deductions = ₹33,148.00, Net = ₹1,89,602.00 | **PASS** |
| **TC03** | Normal | Part-Time (₹350/hr × 80 hrs) | Gross = ₹28,000.00, Deductions = ₹200.00, Net = ₹27,800.00 | **PASS** |
| **TC04** | Normal | Contract (₹60,000 fee) | Gross = ₹60,000.00, Deductions = ₹6,000.00, Net = ₹54,000.00 | **PASS** |
| **TC05** | Normal | Intern (₹20,000 stipend) | Gross = ₹20,000.00, Deductions = ₹0.00, Net = ₹20,000.00 | **PASS** |
| **TC06** | Boundary | Full-Time (₹50,000 basic) | Gross = ₹66,250.00, Deductions = ₹2,000.00, Net = ₹64,250.00 (Tax = 0) | **PASS** |
| **TC07** | Boundary | Part-Time (₹200/hr × 90 hrs) | Gross = ₹18,000.00, Deductions = ₹150.00 (AP PT slab 2), Net = ₹17,850.00 | **PASS** |
| **TC08** | Boundary | Part-Time (0 hrs) | Gross = ₹0.00, Deductions = ₹0.00, Net = ₹0.00 | **PASS** |
| **TC09** | Invalid | Empty name | REJECTED: Name must be 2-100 characters: letters, spaces, . ' - only. | **PASS** |
| **TC10** | Invalid | Invalid email format (`ravi@`) | REJECTED: Email address is not valid. | **PASS** |
| **TC11** | Invalid | Invalid phone format (`12345`) | REJECTED: Phone must be a 10-digit Indian mobile number starting with 6-9. | **PASS** |
| **TC12** | Invalid | Negative monthly salary (`-5000`) | REJECTED: Monthly salary must be greater than 0 and at most 1,00,00,000. | **PASS** |
| **TC13** | Invalid | Manager team size `0` | REJECTED: Team size must be between 1 and 500. | **PASS** |
| **TC14** | Invalid | Part-Time hours `400` | REJECTED: Hours worked must be between 0 and 300 for the month. | **PASS** |
| **TC15** | Invalid | Future join date (+10 days) | REJECTED: Join date cannot be in the future. | **PASS** |
| **TC16** | Invalid | Malformed employee code (`E1`) | REJECTED: Employee code must be 2-4 capital letters followed by 3-6 digits. | **PASS** |

---

## 8. Troubleshooting

| Error | Root Cause | Solution |
| :--- | :--- | :--- |
| `Cannot connect to MySQL ... Access denied` | MySQL password in `db.properties` does not match local server password. | Update `src/main/resources/db.properties` with the correct password, then run `mvn clean javafx:run`. |
| `Unknown database 'payroll_db'` | Database was not initialized prior to application launch. | Execute `mysql -u root -p < database/schema.sql`. |
| `JavaFX runtime components are missing` | Application was executed without modular JavaFX runtime on classpath. | Run via `mvn clean javafx:run` or execute `Launcher.java` instead of `App.java`. |
| `Communications link failure` | MySQL service is stopped. | Run `brew services start mysql` (macOS) or start via system service manager. |
