

https://github.com/user-attachments/assets/b7f13731-4cd0-4edd-8224-3832b572c352

# Dog Shelter API

Final project for Advanced Server Programming (2026 Fall), Rokas Praninskas, 20268490.

## About

A small dog shelter shows the dogs it has for adoption. Logged-in users browse the dogs and send an
adoption request for a dog they want to meet, with a visit date and a short message. The shelter
admin manages the list of dogs.

- **Dog** (parent, managed by an admin): id, name, breed, ageYears, arrivedOn
- **AdoptionRequest** (child, created by a logged-in user): id, dog, owner, createdAt, visitDate, message
- **AppUser** (account): id, username, password hash (BCrypt), role (USER or ADMIN)

Spring Boot 4, Java 21, MySQL 8 with Spring Data JPA (`ddl-auto=validate`), Spring Security with JWT.

## Setup

Needs Java 21 and MySQL 8 running on `localhost:3306`.

```
git clone https://github.com/elerokles/shelter-api
cd shelter-api
```

1. As the MySQL root user, run `setup.sql` once. It creates the database `shelterdb` and the account
   `shelterapp` that the API logs in with.
2. Run `reset.sql` inside `shelterdb`. It creates the three tables and the sample data. Run it again
   any time to go back to the starting state (before `api.http` and before the tests).

In **cmd** (not PowerShell, which has no `<`), from the project folder:

```
mysql -u root -p < setup.sql
mysql -u root -p shelterdb < reset.sql
```

If `mysql` is not on the PATH, use its full path, for example
`"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"`. Or, in MySQL Workbench: File → Open SQL
Script → `setup.sql` → Execute, then select `shelterdb` and do the same with `reset.sql`.

Sample data after `reset.sql` (class-only passwords):

| Account | Password  | Role  |
|---------|-----------|-------|
| admin   | admin1234 | ADMIN |
| anna    | anna1234  | USER  |
| ben     | ben1234   | USER  |

Dogs: 1 Max, 2 Bella, 3 Rocky, 4 Luna. Six adoption requests: anna owns 1 to 3 (Max, Bella,
Rocky), ben owns 4 to 6 (Max, Bella, Rocky). Luna has no requests. Visit dates are counted from the
day of the reset, so they are always 1 to 14 days ahead.

### Settings (environment variables)

Every setting has a class-only default in `application.properties`, so nothing has to be set to run
the project in class.

| Variable                | Default                                        | What it is |
|-------------------------|------------------------------------------------|------------|
| `DB_PASSWORD`           | `shelterapp1234`                               | password of the MySQL account `shelterapp` |
| `JWT_SECRET`            | a class-only value                             | the key that signs tokens (at least 32 characters) |
| `CORS_ORIGINS`          | `http://localhost:5500,http://127.0.0.1:5500,http://localhost:63342` | browser pages allowed to call the API |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/shelterdb`        | only if MySQL is on another port, e.g. `jdbc:mysql://localhost:3305/shelterdb` |

## Run

```
gradlew.bat bootRun        (Windows)
./gradlew bootRun          (macOS / Linux)
```

Or start `ShelterApiApplication` in IntelliJ. The API listens on http://localhost:8080.

- **Swagger UI:** http://localhost:8080/swagger-ui.html lists all 13 endpoints. Log in with A2,
  click **Authorize** and paste the `accessToken` to try the protected ones.
- **api.http:** after `reset.sql`, open `api.http` in IntelliJ and run it top to bottom ("Run All
  Requests in File"). Requests 1 to 3 log in and keep the tokens. Each title says the expected answer.

## API

| #  | Method | Path                       | Who may call it     | Success        | Also answers |
|----|--------|----------------------------|---------------------|----------------|--------------|
| A1 | POST   | `/api/auth/signup`         | anyone              | 201            | 400, 409 |
| A2 | POST   | `/api/auth/login`          | anyone              | 200 + token    | 400, 401 |
| P1 | POST   | `/api/dogs`                | admin               | 201 + Location | 400, 401, 403 |
| P2 | GET    | `/api/dogs?maxAge=`        | anyone              | 200            | 400 (bad filter) |
| P3 | GET    | `/api/dogs/{id}`           | anyone              | 200            | 404 |
| P4 | PUT    | `/api/dogs/{id}`           | admin               | 200            | 400, 401, 403, 404 |
| P5 | DELETE | `/api/dogs/{id}`           | admin               | 204            | 401, 403, 404, 409 (has requests) |
| C1 | POST   | `/api/dogs/{id}/requests`  | logged in, becomes owner | 201 + Location | 400, 401, 404, 409 (A), 400 (B) |
| C2 | GET    | `/api/dogs/{id}/requests`  | anyone              | 200            | 404 |
| C3 | GET    | `/api/requests/mine`       | logged in, own only | 200            | 401 |
| C4 | GET    | `/api/requests/{id}`       | the owner or an admin | 200          | 401, 403, 404 |
| C5 | PUT    | `/api/requests/{id}`       | the owner only      | 200            | 400, 401, 403, 404, A, B |
| C6 | DELETE | `/api/requests/{id}`       | the owner or an admin | 204          | 401, 403, 404 |

Bodies:

```
P1, P4:  { "name": "Daisy", "breed": "Poodle", "ageYears": 2, "arrivedOn": "2026-11-30" }
C1, C5:  { "visitDate": "2026-12-05", "message": "I have a garden and walk every morning." }
```

Requests and responses are records (`DogCreateRequest`, `DogResponse`, `AdoptionCreateRequest`,
`AdoptionResponse`, ...). No entity is ever returned or accepted. A response never contains a
password hash: the owner is shown as a username.

## Rules

| Rule | What it checks | Endpoints | Answer | Where in the code |
|------|----------------|-----------|--------|-------------------|
| A | A user cannot send a second adoption request for a dog they already have a request for. | C1, C5 | 409 `you already have an adoption request for dog 1` | `AdoptionService.create` and `update`, with `existsByDogIdAndOwnerUsername` / `...AndIdNot` in `AdoptionRequestRepository` |
| B | visitDate must be 1 to 14 days after today. | C1, C5 | 400 `visitDate must be 1 to 14 days after today` | `AdoptionService.checkVisitDate` |
| C | Only the owner may change a request. | C5 | 403 `adoption request 1 belongs to another user` | `AdoptionService.requireOwner` |
| D | Only an admin may create, change or delete dogs. | P1, P4, P5 | 403 `admin role required` | `SecurityConfig` (`hasRole("ADMIN")`) |
| P5 | A dog that still has requests cannot be deleted. | P5 | 409 `dog 1 has adoption requests` | `DogService.delete` |

- Rule A on C5 does not count the request being edited (`existsByDogIdAndOwnerUsernameAndIdNot`),
  otherwise every edit would be refused. The UNIQUE key `(dog_id, owner_id)` in `reset.sql` is the
  last guard.
- C4 and C6 also allow an admin. C5 does not, not even for an admin.
- The owner of a new request is always the logged-in caller (from the token), never a field in the body.

## Authentication

- Passwords are stored as BCrypt hashes only (`reset.sql` holds `$2a$` hashes). A1 signup hashes the
  password; every new account is a USER.
- A2 login checks the password and returns a JWT (HS256, valid 30 minutes):
  `{ "accessToken": "...", "tokenType": "Bearer", "expiresIn": 1800 }`
- Every protected request sends `Authorization: Bearer <accessToken>`. The token holds the username
  (`sub`) and the role (`role`), which becomes `ROLE_USER` or `ROLE_ADMIN`.
- The signing key comes from the `JWT_SECRET` environment variable.
- Open without a token: A1, A2, P2, P3, C2. Everything else needs a token.

## Errors

Every failure answers with one body, `ApiError`, made in `ApiExceptionHandler`:

```
{ "status": 400, "error": "Bad Request", "message": "request has invalid fields",
  "path": "/api/dogs/4/requests",
  "fieldErrors": [ { "field": "visitDate", "message": "visitDate is required" } ] }
```

| Status | When |
|--------|------|
| 400 | Bean Validation failed (with `fieldErrors`), rule B, a bad `maxAge`, broken JSON, a wrong type in the path (`/api/dogs/abc`) |
| 401 | no token (`login required`), a bad or expired token, wrong username or password |
| 403 | rule C (`belongs to another user`), rule D (`admin role required`) |
| 404 | no such dog or request, an unknown path |
| 409 | rule A, P5 on a dog with requests, a username that is taken |

401 and 403 from the security filters reach the same handler through `ApiAuthenticationEntryPoint`
and `ApiAccessDeniedHandler`. A client mistake never answers 500.

## Client

One HTML page with JavaScript (`fetch`) in `client/index.html`. It does the five things of R10:

1. Log in (A2) and keep the token.
2. Show the list of dogs (P2), with the max age filter.
3. Ask to meet a dog (C1).
4. Show the logged-in user's requests (C3).
5. When the server refuses (400, 401, 403, 409), show the message from the ApiError.

Run it with the API running. The page must come from port 5500 or IntelliJ's port 63342, because
the API only allows those origins (CORS). Opening the file directly (`file://`) does not work.

- **IntelliJ:** open `client/index.html`, then use the browser icon in the top right of the editor
  (or right-click → **Open In** → **Browser**).

- **VS Code:** open the `client` folder, right-click `index.html` → **Open with Live Server** (Live
  Server extension, port 5500 by default).
- **Or, if Python is installed:**

  ```
  cd client
  python -m http.server 5500
  ```

  Then open http://localhost:5500.

## Tests

Run `reset.sql` first, with MySQL running, then:

```
gradlew.bat test           (Windows)
./gradlew test             (macOS / Linux)
```

- `AdoptionServiceTest` and `DogServiceTest`: the services alone, with Mockito fakes (11 tests).
- `ApiTest`: the whole application through MockMvc and MySQL, logging in with real tokens (11 tests).
  Each test is rolled back, so the data stays as `reset.sql` left it.

The seven required failures: rule A (409), rule B (400), rule C (403), rule D (403), no token (401),
P5 with requests (409), validation (400). The report is in `build/reports/tests/test/index.html`.

## AI use

An AI assistant recorded the demo video (`docs/demo.mp4`).
