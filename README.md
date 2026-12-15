# LMS Assignments: Repository Pattern (Java) and CRUD Web App (Node.js)

Domain object: **Assignment** (id, title, description, course, due date, max points).

| Folder | Content |
|---|---|
| `java-app/` | Java 17 + Maven console app. `AssignmentRepository` interface with PostgreSQL, MongoDB and in-memory implementations |
| `web-app/` | Node.js + Express REST API (`/items`) and HTML/CSS/JS frontend, PostgreSQL |
| `database/` | `postgres_schema.sql` (table + demo data), `mongo_seed.js` (collection + demo data) |
| `docs/` | UML class diagram and UML deployment diagram |

## 1. Databases
```sql
CREATE DATABASE lms;          -- in PostgreSQL (psql / pgAdmin)
```
- PostgreSQL: run `database/postgres_schema.sql` in the `lms` database (or `npm run db:init` in `web-app`).
- MongoDB (optional, for the Java app): `mongosh --file database/mongo_seed.js`.

## 2. Java application (IntelliJ IDEA)
1. File -> Open -> select `java-app/pom.xml` -> Open as Project (Maven downloads the drivers).
2. Set the passwords in `java-app/src/main/resources/config.properties`.
3. Run `com.lms.Main`. Choose the storage with `db.type=postgres|mongo|memory`, or pass `mongo` as a program argument, or use menu item 9 at runtime.
4. Tests: right-click `src/test/java` -> Run Tests.

## 3. Web application
```
cd web-app
copy .env.example .env      (set DATABASE_URL)
npm install
npm run db:init
npm start                   -> http://localhost:3000
```
REST API: `GET /items`, `GET /items/:id`, `POST /items`, `PUT /items/:id`, `PATCH /items/:id`, `DELETE /items/:id`.
Request examples: `web-app/api-tests.http`.
