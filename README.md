# Emergency SOS and Contact Alert Simulator

A web-based emergency assistance **simulator** built with core Java (backend) and HTML, CSS and
JavaScript (frontend). A user registers, saves emergency contacts, triggers an SOS alert, chooses an
emergency category, records the incident and keeps a history of every alert.
**It is a simulation: no real SMS or call is ever sent.**

Course: Programming in Java (25CSE0202), 3rd semester group project.
<<<<<<< HEAD
Stage 1 (this folder): complete frontend + backend, data saved in CSV files.
Stage 2: the CSV repositories are replaced by JDBC + MySQL repositories.
=======
Final version: complete frontend + backend, data saved in a MySQL database using JDBC.
(Stage 1 used CSV files; the CSV repositories are still in the project but are no longer used.)
>>>>>>> 811bce5 (jdbc added)

## Features
Backend (core Java)
- User registration and login (sessions)
- Emergency contact management: add, edit, delete, priority 1-5, duplicate phone check, max 10
- **Searching contacts** by name, relation or phone (Java search, case-insensitive)
- SOS trigger with emergency category, location and incident details
- **Alert message** generated per category (this is the text "sent" to every contact)
- Contacts are notified in priority order by a background thread: PENDING -> DELIVERED
- **Alert log** with date, time, status (Pending / Delivered / Active / Resolved) and message
- "I am safe": mark an alert as resolved
- Incident history: category filter, keyword search, last N, per-category statistics
<<<<<<< HEAD
- Data saved in CSV files (`data/`), reloaded when the program starts
=======
- Data saved in a MySQL database (JDBC), so it is still there when the program restarts
>>>>>>> 811bce5 (jdbc added)

Frontend (HTML, CSS, JavaScript only)
- Responsive layout (sidebar on desktop, bottom navigation on mobile), light and dark theme
- Dashboard with readiness status, stat cards, category bars and recent alerts
- SOS page: category cards, safety tip, use my location, quick-text chips, who will be notified,
  5-second cancel countdown, live delivery tracker, message preview, copy summary
- Contacts page: search, add/edit popup, priority selector, call button, delete confirmation
- History page: timeline with date and time, filters, search, mark resolved, export CSV
- Helplines page and safety checklist, toasts, loading skeletons, password strength meter

## How to run
<<<<<<< HEAD
Needs only a JDK (version 11 or newer). Check with `javac -version`.
- Windows: double-click `run.bat`
- Linux / Mac: `./run.sh`
Then open http://localhost:8080 in a browser.

Manual way (from this folder):
    javac -d out -sourcepath src src/com/sos/Main.java
    java -cp out com.sos.Main

Always start the program from this project folder (it reads `web/` and writes `data/` there). If the folder
=======
Needs a JDK (version 11 or newer), MySQL Server and the MySQL JDBC driver. Check Java with `javac -version`.

1. Create the database: run `database/schema.sql` in MySQL
       mysql -u root -p < database/schema.sql
   (or open the file in MySQL Workbench and execute it).
2. Download MySQL Connector/J (the platform independent `.jar`) from https://dev.mysql.com/downloads/connector/j/
   and copy the jar into the `lib/` folder.
3. Open `src/com/sos/repository/Database.java` and set `USER` and `PASSWORD` to your MySQL login.
4. Start the program:
   - Windows: double-click `run.bat`
   - Linux / Mac: `./run.sh`
   Then open http://localhost:8080 in a browser.

Manual way (from this folder):
    javac -d out -sourcepath src src/com/sos/Main.java
    java -cp "out;lib/*" com.sos.Main        (Linux / Mac: use "out:lib/*")

Always start the program from this project folder (it reads `web/` from there). If the folder
>>>>>>> 811bce5 (jdbc added)
is wrong the program now stops with a clear message. In an IDE, set the run configuration's
"Working directory" to this folder.

## Architecture
    Browser (HTML / CSS / JS)
            |  form requests (fetch)
            v
    server/      small HTTP bridge: AppServer, BaseHandler, Auth/Contact/Alert/StaticFile handlers
            |
            v
    service/     business rules: AuthService, ContactService, AlertService, SessionManager,
                 SharedQueue<T> + DispatcherThread (background notifications)
            |
            v
<<<<<<< HEAD
    repository/  Repository<T> (generic interface) -> CsvRepository<T> -> File*Repository
                 (Stage 2: Jdbc*Repository implements the same interfaces)
=======
    repository/  Repository<T> (generic interface) -> Jdbc*Repository (MySQL, PreparedStatement)
                 Database = connection settings
                 (old CSV version: CsvRepository<T> -> File*Repository, same interfaces, not used now)
>>>>>>> 811bce5 (jdbc added)
            |
            v
    model/       User, Contact, Alert, Delivery, Emergency (abstract) + 7 subclasses, EmergencyFactory

<<<<<<< HEAD
    util/        Json, CsvUtil, Validator          exception/   AppException + 4 custom exceptions
=======
    util/        Json, CsvUtil (used by the old CSV repositories), Validator
    exception/   AppException + 4 custom exceptions
>>>>>>> 811bce5 (jdbc added)

## Project structure
    src/com/sos/Main.java            creates every object and connects them (manual dependency injection)
    src/com/sos/model|repository|service|server|util|exception
    web/                             index.html, dashboard.html, css/style.css, js/common.js, index.js, dashboard.js
<<<<<<< HEAD
    data/                            CSV files (created automatically)
=======
    database/schema.sql              creates the MySQL database and tables
    lib/                             put the MySQL Connector/J jar here
>>>>>>> 811bce5 (jdbc added)

## API
    POST   /api/auth/register | /api/auth/login | /api/auth/logout
    GET    /api/contacts?q=word     POST /api/contacts
    PUT    /api/contacts/{id}       DELETE /api/contacts/{id}
    GET    /api/alerts?category=X&q=word&limit=N      POST /api/alerts
    PUT    /api/alerts/{id}/resolve
    GET    /api/alerts/categories   GET /api/alerts/stats

<<<<<<< HEAD
## Stage 2 plan (JDBC)
Tables: `users`, `contacts` (user_id -> users), `alerts` (user_id -> users, category),
`alert_deliveries` (alert_id -> alerts). Write `JdbcUserRepository`, `JdbcContactRepository` and
`JdbcAlertRepository` (PreparedStatement CRUD, ResultSet mapping to objects) implementing the same
three interfaces, then change the 3 repository lines in `Main.java`. Services, threads, server and the
whole `web/` folder stay unchanged.

## Resume description
**Emergency SOS and Contact Alert Simulator** | Java, HTML, CSS, JavaScript, CSV file storage (JDBC + MySQL planned for Stage 2)
=======
## Database (JDBC + MySQL)
Database `sos_db`, tables: `users`, `contacts` (user_id -> users), `alerts` (user_id -> users, category),
`alert_deliveries` (alert_id -> alerts, one row per contact notified). Foreign keys use ON DELETE CASCADE.
`JdbcUserRepository`, `JdbcContactRepository` and `JdbcAlertRepository` do the CRUD with `PreparedStatement`
and map each `ResultSet` row to an object. They implement the same three interfaces as the CSV repositories, so
the services, threads, server and the whole `web/` folder did not change; only the 3 repository lines in `Main.java`.

## Resume description
**Emergency SOS and Contact Alert Simulator** | Java, JDBC, MySQL, HTML, CSS, JavaScript
>>>>>>> 811bce5 (jdbc added)
- Built a full-stack emergency alert simulator with a layered architecture (model, repository,
  service, web layer) using core Java and OOP: abstraction, inheritance, polymorphism, interfaces, generics.
- Designed an `Emergency` class hierarchy (7 categories) with category-specific severity, safety advice
  and contact instructions, created through a factory.
- Implemented priority-based alert dispatch with `PriorityQueue`, a producer-consumer buffer using
  `wait()/notifyAll()` and a background daemon thread that updates delivery status in real time.
- Implemented contact search, alert history with Stream API filtering/sorting, per-category statistics
  (`TreeMap`) and date/time handling.
<<<<<<< HEAD
- Persisted data with file handling (CSV, UTF-8) behind a generic repository interface so the storage can be
  swapped to JDBC (Stage 2) without touching business logic.
=======
- Persisted data in MySQL using JDBC (PreparedStatement, ResultSet mapping, transactions, foreign keys) behind a
  generic repository interface; storage was swapped from CSV files to JDBC without touching business logic.
>>>>>>> 811bce5 (jdbc added)
- Created a responsive, accessible dashboard in vanilla JavaScript: live status tracking, dark mode,
  modal dialogs, search, CSV export.

## Note
The browser cannot call Java directly, so the JDK's built-in `com.sun.net.httpserver.HttpServer` is used
<<<<<<< HEAD
inside the `server` package only. No external server, framework or library is used anywhere.
=======
inside the `server` package only. The only external library is the MySQL JDBC driver (jar in `lib/`).
>>>>>>> 811bce5 (jdbc added)
