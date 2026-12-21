\# AL-AZHAR HRMS — Human Resource Management System



A full-featured Desktop Human Resource Management System built from scratch in \*\*Pure Java \& Swing\*\*, designed around clean \*\*Object-Oriented Programming (OOP)\*\* principles, decoupled UI routing, and full binary data persistence.



\---



\## ✨ Key Features



\### 🔐 Dual Portals \& Authentication

\* \*\*Admin Login:\*\* Credential validation (`char\[]` wiped from memory after verification) with optional \*Remember Me\* support via Java `Preferences`.

\* \*\*Employee Self-Service Portal:\*\* Dedicated login using `Employee ID` and `National ID` to view personal profile, assigned projects, team hierarchy, update contact info (with rollback on invalid input), and toggle salary visibility.



\### 📊 Admin Dashboard (`CardLayout` — 8 Views)

\* \*\*Live Overview \& Analytics:\*\* Real-time KPIs paired with custom `Graphics2D` charts (\*\*Department Distribution Donut Chart\*\* and \*\*Payroll Area Chart\*\*).

\* \*\*Full CRUD Management:\*\* Manage Companies, Departments, Employees (including transfers and manager hierarchy), and Projects (with cross-department team assignment).

\* \*\*Finance \& Payroll:\*\* Adjust individual salaries or apply percentage-based department-wide raises.

\* \*\*Reports \& Export:\*\* Generate system summaries and export them directly to `AL\_AZHAR\_Report.txt`.

\* \*\*Settings:\*\* Update admin credentials and inspect the active data storage path.



\### 💾 Data Persistence \& Integrity

\* \*\*Serialization (`DataManager`):\*\* Saves and loads the entire application state (`HRManager` object graph) to `hrms\_data.ser` using `try-with-resources`, with automatic fallback sample data initialization.

\* \*\*Data Protection:\*\* Prevents deleting companies with active departments or departments with employees/projects, enforces unique IDs and National IDs globally, and automatically clears dangling references (subordinates and project assignments) upon employee deletion.



\---



\## 🏗️ Software Architecture



All source files live in the `src/hrms/` package, organized logically into three layers:



```text

src/hrms/

├── Domain Models

│   ├── Company.java          # 1-to-\* bidirectional relationship with Department

│   ├── Department.java       # 1-to-\* bidirectional with Employee \& Project

│   ├── Employee.java         # Self-Association (Employee–Manager hierarchy)

│   └── Project.java          # \*-to-\* unidirectional assignment with Employee

├── Core \& Persistence

│   ├── HRManager.java        # Central Controller (Facade) — 48 methods for CRUD, stats \& validation

│   ├── DataManager.java      # Serialization \& Deserialization (hrms\_data.ser)

│   └── Main.java             # Entry Point (EDT) \& Decoupled Router via Method References

├── GUI Layer (Java Swing)

│   ├── UIStyle.java          # Unified theme, fonts, colors \& custom Graphics2D components

│   ├── office\_bg.png         # Background image asset used in auth screens and banner

│   ├── LoginSelection.java   # Portal selection screen

│   ├── AdminLogin.java       # Admin authentication frame

│   ├── EmployeeLogin.java    # Employee authentication frame

│   ├── MainDashboard.java    # Admin workspace (8 CardLayout views + live charts)

│   └── EmployeePortal.java   # Employee workspace (5 CardLayout views)

└── Management Panels (JPanel)

&#x20;   ├── CompanyPanel.java     # Companies CRUD with rollback on invalid updates

&#x20;   ├── DepartmentPanel.java  # Departments CRUD \& search

&#x20;   ├── EmployeePanel.java    # Employees CRUD, transfers \& hierarchy

&#x20;   ├── ProjectPanel.java     # Projects CRUD, search \& member assignment

&#x20;   └── FinancePanel.java     # Individual salary edits \& department-wide raises

```



\---



\## 🛠️ Tech Stack

\* \*\*Language:\*\* Java (OOP, Lambdas, Method References, `try-with-resources`)

\* \*\*GUI:\*\* Java Swing \& Custom `Graphics2D`

\* \*\*Persistence:\*\* Java Object Serialization (`Serializable`)

\* \*\*IDE:\*\* Apache NetBeans



\---



\## 🚀 Getting Started



1\. \*\*Clone the repository:\*\*

&#x20;  ```bash

&#x20;  git clone \[https://github.com/gamalnasserr7-lang/AL-AZHAR-HRMS.git](https://github.com/gamalnasserr7-lang/AL-AZHAR-HRMS.git)

&#x20;  ```

2\. \*\*Open the project in NetBeans IDE\*\* (or any Java IDE) and run `hrms.Main`.

3\. \*\*Default Login Credentials:\*\*

&#x20;  \* \*\*Admin:\*\* Username `gamal` | Password `1234`

&#x20;  \* \*\*Employee:\*\* Use any sample Employee ID (e.g., `EMP-001`) with its corresponding National ID from the system.



\---



\## 👤 Author

\*\*Gamal Nasser Gamal\*\*  

Systems \& Computers Engineering Student — Al-Azhar University  

\[LinkedIn](https://www.linkedin.com/in/gamal-nasser-b4609841b/) • \[GitHub](https://github.com/gamalnasserr7-lang)



