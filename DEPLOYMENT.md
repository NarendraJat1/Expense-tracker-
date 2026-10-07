# Deployment Guide — Personal Expense Tracker

Pick the option that matches what you need:

| Goal | Best option |
|---|---|
| Demo it in your viva / on your own laptop | **Option A — Run locally** (you already have this) |
| Package it neatly so a teammate/evaluator can run it with one command | **Option B — Docker Compose** |
| Get a real public URL to show off / put in your report | **Option C — Free cloud hosting (Render + Railway MySQL)** |
| Deploy to a college/institute server | **Option D — VPS / Linux server** |

---

## Option A — Run locally (recap)

```bash
mvn spring-boot:run
```
Visit `http://localhost:8080`. Good enough for a viva demo — no deployment needed at all.

---

## Option B — Docker Compose (app + MySQL in containers)

This project now includes a `Dockerfile` and `docker-compose.yml` that spin up **both** the app and a MySQL container together — nobody needs MySQL installed locally.

1. Install [Docker Desktop](https://www.docker.com/products/docker-desktop/).
2. Copy the env file and set a password:
   ```bash
   cp .env.example .env
   ```
3. Build and start everything:
   ```bash
   docker compose up --build
   ```
4. Visit `http://localhost:8080`.
5. Stop with `docker compose down` (add `-v` to also wipe the database volume).

This is the easiest way to hand the project to someone else — they just need Docker, not Java or MySQL.

---

## Option C — Free cloud hosting (public URL)

A common free-tier combo: **Render** (hosts the Spring Boot app) + **Railway** or **Aiven** (hosts MySQL, since Render's free tier doesn't include MySQL).

### C1. Push your project to GitHub
```bash
git init
git add .
git commit -m "Personal Expense Tracker"
```
Create a new repo on GitHub and push (`git remote add origin <your-repo-url>`, `git push -u origin main`).

### C2. Create a free MySQL database
- Go to [Railway.app](https://railway.app) → New Project → **Provision MySQL**.
- Once created, open the MySQL service → **Connect** tab → copy the connection details (host, port, user, password, database name).
- (Alternative: [Aiven.io](https://aiven.io) also offers a free MySQL tier.)

### C3. Deploy the app on Render
- Go to [Render.com](https://render.com) → **New → Web Service** → connect your GitHub repo.
- Environment: **Docker** (Render will automatically detect and use your `Dockerfile`).
- Under **Environment Variables**, add:

  | Key | Value |
  |---|---|
  | `SPRING_DATASOURCE_URL` | `jdbc:mysql://<railway-host>:<port>/<database>?useSSL=true&serverTimezone=UTC` |
  | `SPRING_DATASOURCE_USERNAME` | your Railway MySQL username |
  | `SPRING_DATASOURCE_PASSWORD` | your Railway MySQL password |

  (Spring Boot automatically maps `SPRING_DATASOURCE_URL` → `spring.datasource.url`, etc. — no code changes needed. `server.port` is already wired to Render's `PORT` variable.)

- Click **Create Web Service**. Render builds the Docker image and deploys it — first build takes a few minutes.
- Once live, you'll get a public URL like `https://expense-tracker-xxxx.onrender.com`.

**Note:** Render's free tier "sleeps" the app after ~15 minutes of no traffic, so the first request after a while takes ~30–50 seconds to wake up. Fine for a demo/report link, not for production use.

---

## Option D — Deploy to a Linux server / VPS (e.g., your college server)

1. **Install prerequisites on the server:** JDK 17, MySQL 8.
2. **Build the jar on your machine:**
   ```bash
   mvn clean package
   ```
   This produces `target/expense-tracker-1.0.0.jar`.
3. **Copy it to the server:**
   ```bash
   scp target/expense-tracker-1.0.0.jar user@your-server:/opt/expense-tracker/
   ```
4. **Create the database on the server:**
   ```sql
   CREATE DATABASE expense_tracker_db;
   ```
5. **Run it** (quick way, for testing):
   ```bash
   java -jar expense-tracker-1.0.0.jar \
     --spring.datasource.username=root \
     --spring.datasource.password=your_password
   ```
6. **Run it as a background service** (recommended) — create `/etc/systemd/system/expense-tracker.service`:
   ```ini
   [Unit]
   Description=Personal Expense Tracker
   After=network.target mysql.service

   [Service]
   User=ubuntu
   WorkingDirectory=/opt/expense-tracker
   ExecStart=/usr/bin/java -jar /opt/expense-tracker/expense-tracker-1.0.0.jar
   Environment=SPRING_DATASOURCE_USERNAME=root
   Environment=SPRING_DATASOURCE_PASSWORD=your_password
   Restart=on-failure

   [Install]
   WantedBy=multi-user.target
   ```
   Then:
   ```bash
   sudo systemctl daemon-reload
   sudo systemctl enable --now expense-tracker
   ```
7. **(Optional) Put Nginx in front** to serve on port 80/443 with a domain name and HTTPS (via Certbot/Let's Encrypt), proxying to `localhost:8080`.

---

## Environment variables reference

All of these override the matching line in `application.properties` (Spring Boot's standard relaxed-binding rule: `spring.datasource.url` ↔ `SPRING_DATASOURCE_URL`):

| Variable | Purpose | Example |
|---|---|---|
| `SPRING_DATASOURCE_URL` | JDBC connection string | `jdbc:mysql://host:3306/expense_tracker_db` |
| `SPRING_DATASOURCE_USERNAME` | MySQL username | `root` |
| `SPRING_DATASOURCE_PASSWORD` | MySQL password | `your_password` |
| `PORT` | Port the app listens on (used by most cloud platforms) | `8080` |

---

## Which one should you actually pick?

- **Just presenting in class/viva?** → Option A. Simplest, zero risk.
- **Want a link to put in your synopsis/report appendix?** → Option C. Free, takes ~15 minutes.
- **Want to hand this off as a polished deliverable?** → Option B. One command (`docker compose up`) and it just works anywhere Docker is installed.
