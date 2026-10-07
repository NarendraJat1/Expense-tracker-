# Personal Expense Tracker — Mini Project (July–Dec 2026)

A full-stack web application for tracking personal income, expenses, and monthly budgets.

**Backend:** Java, Spring Boot 3, Spring Data JPA, Spring Security, MySQL
**Frontend:** HTML, CSS, JavaScript, Bootstrap 5, Chart.js

---

## 1. Features

- Secure user registration & login (session-based, passwords hashed with BCrypt)
- **Strong password rules** — min 8 characters, upper + lower case, number, special character (enforced both client- and server-side, with a live checklist on the registration/profile forms)
- **Profile page** — view account details, edit your name, change your password
- Add / edit / delete income records
- Add / edit / delete expenses, categorized (Food, Transportation, Shopping, etc.)
- Set monthly budgets per category, with automatic spent/remaining tracking and over-budget alerts
- Dashboard with total income, total expense, balance, and a category-wise expense pie chart
- Reports page with a 6-month income vs. expense trend chart and category breakdown

## 2. Project Structure

```
expense-tracker/
├── pom.xml
├── src/main/java/com/expensetracker/
│   ├── ExpenseTrackerApplication.java
│   ├── config/          # Security config, auth helpers, data seeding, exception handling
│   ├── entity/           # User, Category, Income, Expense, Budget (JPA entities)
│   ├── repository/       # Spring Data JPA repositories
│   ├── service/          # Business logic
│   ├── controller/       # REST controllers (/api/...)
│   └── dto/              # Request/response objects
└── src/main/resources/
    ├── application.properties
    └── static/            # Frontend: HTML, CSS, JS
        ├── index.html     # Login page
        ├── register.html
        ├── css/style.css
        ├── js/api.js       # fetch() wrapper
        ├── js/layout.js    # shared navbar/sidebar
        └── pages/
            ├── dashboard.html
            ├── income.html
            ├── expense.html
            ├── budget.html
            └── reports.html
```

## 3. Prerequisites

- JDK 17+
- Maven 3.8+ (or use an IDE like IntelliJ IDEA / VS Code that bundles Maven)
- MySQL 8.x running locally

## 4. Setup

### Step 1 — Create the database
The app can auto-create the schema, but you still need the database itself:
```sql
CREATE DATABASE expense_tracker_db;
```

### Step 2 — Configure credentials
Edit `src/main/resources/application.properties` and set your MySQL username/password:
```properties
spring.datasource.username=root
spring.datasource.password=your_password_here
```

### Step 3 — Run the application
From the project root:
```bash
mvn spring-boot:run
```
Or build a jar and run it:
```bash
mvn clean package
java -jar target/expense-tracker-1.0.0.jar
```

Tables are created automatically on first run (`spring.jpa.hibernate.ddl-auto=update`), and default categories (Food, Transportation, Shopping, Utilities, Education, Healthcare, Entertainment, Miscellaneous) are seeded automatically.

### Step 4 — Open the app
Visit **http://localhost:8080** in your browser. Register a new account, then log in.

## 5. API Overview

| Method | Endpoint                        | Description                          |
|--------|----------------------------------|---------------------------------------|
| POST   | `/api/auth/register`            | Create a new account                  |
| POST   | `/api/auth/login`                | Log in (creates a session)            |
| POST   | `/api/auth/logout`               | Log out                               |
| GET    | `/api/auth/me`                   | Get current logged-in user            |
| PUT    | `/api/auth/profile`              | Update your name                      |
| PUT    | `/api/auth/password`             | Change your password                  |
| GET    | `/api/categories`                | List all expense categories           |
| GET/POST/PUT/DELETE | `/api/income`, `/api/income/{id}` | Manage income records     |
| GET/POST/PUT/DELETE | `/api/expenses`, `/api/expenses/{id}` | Manage expenses       |
| GET/POST/DELETE | `/api/budgets?month=YYYY-MM`, `/api/budgets/{id}` | Manage budgets |
| GET    | `/api/dashboard/summary?month=YYYY-MM` | Dashboard totals & breakdown    |

**Password rule (registration & password change):** minimum 8 characters, at least one uppercase
letter, one lowercase letter, one number, and one special character — enforced both in the browser
(live checklist) and on the server (so the rule can't be bypassed by calling the API directly).

All endpoints except register/login require an authenticated session (a browser cookie set on login).

## 6. Notes for the Synopsis / Viva

- **Architecture:** 3-tier — HTML/JS frontend (presentation), Spring Boot REST API (business logic), MySQL (data).
- **Security:** Passwords are never stored in plain text (BCrypt hashing). Each user can only see/edit their own records — enforced in the service layer by checking the record's `user_id` against the logged-in user's ID.
- **Database:** See the ER diagram in the synopsis document (Chapter 2) — tables map directly to the `User`, `Category`, `Income`, `Expense`, and `Budget` entities here.
- **Possible future enhancements** (mentioned in the synopsis's Chapter 2 solution domain): OCR-based receipt scanning, AI-based spend prediction, mobile app, cloud sync.

## 7. Troubleshooting

- **"Communications link failure" / can't connect to MySQL** — make sure MySQL is running and the port (default 3306) and credentials in `application.properties` are correct.
- **Port 8080 already in use** — change `server.port` in `application.properties`.
- **401 errors in the browser console right after login** — make sure cookies aren't blocked; the frontend relies on the `JSESSIONID` session cookie.
