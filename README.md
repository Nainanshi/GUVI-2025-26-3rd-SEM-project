```markdown
# Pocket Manager (Student Pocket Money Goal Tracker)

This is a Java Servlet + JSP web application to help college students manage pocket money and reach short-term and long-term savings goals. It supports Goals, Contributions (savings), Monthly Needs (planned monthly purchases) and a Yearly Summary (monthly breakdowns of savings and expenditures).

Tech stack
- Java 11
- Servlets + JSP + JSTL
- JDBC with HikariCP
- MySQL (default) — update `src/main/resources/db.properties`
- Maven build (WAR) — deploy to Tomcat (or any servlet container)

Quick setup
1. Install MySQL and create a user/db or use existing.
2. Edit src/main/resources/db.properties and set jdbc.url, jdbc.username, jdbc.password.
3. Run the schema to create the database and tables:
   - mysql -u root -p < sql/schema.sql
4. Build:
   - mvn clean package
5. Deploy:
   - Copy target/pocket-manager.war to Tomcat's webapps or use your container.
6. Visit:
   - /login.jsp to log in
   - /register.jsp to create an account
   - /goals to manage savings goals
   - /monthly-needs to track monthly required products
   - /yearly-summary to see yearly breakdowns

Notes & security
- Passwords are hashed with SHA-256 in this scaffold for simplicity. Replace with BCrypt/Argon2 for production.
- Add server-side validation, CSRF protection, HTTPS and secure session cookie flags before deploying publicly.

Create a git repository locally
1. Initialize and commit:
   git init
   git add .
   git commit -m "Initial Pocket Manager scaffold"
2. (Optional) Create remote repo on GitHub and push:
   git remote add origin git@github.com:<your-username>/pocket-manager.git
   git branch -M main
   git push -u origin main

If you want, I can:
- Replace SHA-256 with BCrypt and update registration/login code.
- Create unit tests for DAOs.
- Add Chart.js visuals to the year summary.

```