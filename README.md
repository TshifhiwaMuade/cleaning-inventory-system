# University Cleaning Inventory & Issuance System — Track A

Java web application (JSP + Servlets + JDBC + PostgreSQL) built for the
Programming 37(8)1 group project. It's a role-based inventory and
stock-issuance management system for a university cleaning department:
storekeepers and supervisors log in, manage suppliers and material
stock, maintain a roster of cleaners, record stock issued to cleaners,
and generate reports on inventory, low stock, issuance history, and
material usage. See the Team Delivery Plan and SDLC documents for the
original phase breakdown — this README covers what the system does and
how to get it running on your machine.

## Team

| Member | Role |
|---|---|
| Shivaan Boodhoo | Team Lead |
| Oratile Nare | Authentication & Access Control |
| Edward Goosen | Materials & Stock Management |
| Tshifhiwa Muade | Cleaners & Stock Issuance |
| Bokang Phalane | Reporting & User Interface / User Experience |

## Features

- **Authentication** — registration, login, logout, session-based
  `AuthFilter` and `RoleFilter` enforcing `STOREKEEPER` / `SUPERVISOR`
  roles, BCrypt password hashing via `PasswordUtil`
- **Materials & Stock** — full CRUD for materials and suppliers, with
  reorder-level tracking and low-stock detection
- **Cleaners & Issuance** — CRUD for the cleaner roster and a
  transactional issuance workflow that records stock issued from
  inventory to a specific cleaner (with validation and issuance history)
- **Reports & UI/UX** — a live dashboard (materials count, low-stock
  count, suppliers, cleaners, recent issuances) plus four reports:
  inventory, low stock, issuance history, and material usage
- Shared CSS, header/nav fragment, and error page across all modules

Every module follows the same layered pattern: `Model → DAO → Service →
Servlet → JSP`.

## Prerequisites

- JDK 17+
- Maven 3.9+
- PostgreSQL 14+ running locally
- Apache Tomcat 10.1.x (Jakarta EE 10 namespace — **not** Tomcat 9)
- An IDE (IntelliJ IDEA Community or Eclipse for Enterprise Java both work)

## Setup — first time only

**1. Create the database**

```bash
createdb cleaninv
psql -d cleaninv -f sql/schema.sql
psql -d cleaninv -f sql/seed.sql
```

**2. Set your DB credentials**

Open `src/main/java/com/bc/cleaninv/util/DBConnection.java` and edit the
`URL`, `USER`, `PASSWORD` constants to match your local PostgreSQL setup.

**3. Build**

```bash
mvn clean package
```

This produces `target/cleaninv.war`.

**4. Deploy to Tomcat**

Copy `target/cleaninv.war` into your Tomcat `webapps/` folder, or if
your IDE has a Tomcat run configuration, point it at this project and
run it directly (usually faster for day-to-day development — you get
auto-redeploy on save).

**5. Open the app**

```
http://localhost:8080/cleaninv/
```

You'll land on the login page. Register a new account first (the seed
data's password hashes are placeholders — see the note in `seed.sql`),
then log in.

## Day-to-day workflow

1. `git pull` main before starting.
2. Create a branch: `git checkout -b feature/your-change`.
3. Test your change locally end-to-end.
4. Push and open a Pull Request. Shivaan reviews and merges.
5. Pull main again before your next session — interfaces may have
   changed (e.g. a new DAO method someone else added that you need).

## Project structure

```
src/main/java/com/bc/cleaninv/
  model/       POJOs — User, Material, Supplier, Cleaner, Issuance, Reports
  dao/         JDBC data access, one class per entity
  service/     Business rules & validation, sits between Servlet and DAO
  controller/  Servlets — one per module (Login/Register/Logout, Material,
               Supplier, Cleaner, Issuance, Report, Dashboard)
  filter/      AuthFilter, RoleFilter
  util/        DBConnection, PasswordUtil, ValidationUtil
src/main/webapp/
  WEB-INF/views/   JSPs (not directly accessible by URL — must go through a servlet)
    reports/       inventory, low-stock, issuance-history, material-usage, dashboard
    fragments/     header.jspf
  css/             shared stylesheet
  index.jsp        redirects to /login or /dashboard
sql/
  schema.sql       run once to create tables
  seed.sql         run once to load demo data
```

## Common gotchas

- **Tomcat 9 vs 10**: this project uses `jakarta.servlet.*` imports
  (Tomcat 10.1+). If your Tomcat is version 9 or older, servlets will
  fail to load — upgrade Tomcat, don't downgrade the imports.
- **JSPs are under `WEB-INF/views/`**: this is intentional — it means
  users can't hit a JSP directly by URL (e.g.
  `/materials.jsp`), they must go through a servlet first, which is
  what enforces `AuthFilter`. Always forward to `/WEB-INF/views/...`
  from a servlet, never link to a JSP directly from HTML.
- **One connection per DAO call**: don't hold a `Connection` open
  across multiple methods — grab it, use it, close it (the
  try-with-resources pattern in `MaterialDAO` handles this
  automatically). The one exception is the Issuance transaction, where
  a single `Connection` is deliberately shared across the material and
  issuance DAO calls so the stock decrement and the issuance record are
  committed together — see `IssuanceService`.
- **Passwords**: never store or log plain-text passwords. Always go
  through `PasswordUtil.hash()` / `PasswordUtil.verify()`.
