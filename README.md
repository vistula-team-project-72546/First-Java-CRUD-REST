# First Java CRUD – REST API Extension

Rana Betül Karahan · Student ID **72546**

A Java 21 / Spring Boot 3.5.16 customer application with a browser interface and a JSON REST API. This is a separate advanced assignment repository; the original First Java CRUD project is unchanged.

## Run

Install Java 21 and Maven 3.6.3 or later. Run `mvn spring-boot:run` from this directory, or use `run.bat` on Windows and `sh run.sh` on Linux/macOS. Open http://localhost:8080/.

Build with `mvn clean verify`. Run the built application with `java -jar target/first-java-crud-rest-1.0.0.jar`.

Customers persist in `data/customers.mv.db` across application restarts. The application listens on loopback only. `PORT` changes the port; `DB_URL` can override the H2 JDBC URL. The data directory is excluded from Git. Only fictional demonstration customers should be used.

## Architecture

`CustomerController` maps HTTP requests to operations on `CustomerRepository`. Spring Data JPA and Hibernate store `Customer` entities in the file-backed H2 database. `CustomerInput` validates required names, maximum lengths and email format. `ApiErrors` produces JSON errors. `InfoController` provides application metadata; `StatisticsController` reads the live repository count.

The HTML/CSS/JavaScript interface calls these same REST endpoints, so its customer list and the API operate on exactly the same database. All user text is rendered with `textContent`.

## API

| Method | Path | Success |
| --- | --- | --- |
| GET | `/api/customers` | 200, customer array |
| GET | `/api/customers/{id}` | 200, one customer |
| POST | `/api/customers` | 201, customer and Location header |
| PUT | `/api/customers/{id}` | 200, updated customer |
| DELETE | `/api/customers/{id}` | 204, empty body |
| GET | `/api/customers?name=John` | 200, case-insensitive first/last name substring matches |
| GET | `/api/info` | 200, studentId/applicationName/version |
| GET | `/api/customers/statistics` | 200, live totalCustomers/contributorStudentId |

Unknown IDs return 404 for GET, PUT and DELETE. Invalid JSON, invalid IDs, blank required fields and invalid email addresses return 400. API responses use JSON; DELETE 204 has no body. Metadata requires no authentication.

### Examples

```sh
curl -i http://localhost:8080/api/info
curl -i -H 'Content-Type: application/json' -d '{"firstName":"John","lastName":"Smith","email":"john@example.com"}' http://localhost:8080/api/customers
curl -i 'http://localhost:8080/api/customers?name=John'
curl -i -X PUT -H 'Content-Type: application/json' -d '{"firstName":"Jane","lastName":"Smith","email":"jane@example.com"}' http://localhost:8080/api/customers/1
curl -i -X DELETE http://localhost:8080/api/customers/1
curl -i http://localhost:8080/api/customers/999999
```

Replace `1` with the actual ID returned by POST. Additional executable requests are in `doc/requests.http`.

## Validation and evidence

`mvn test` exercises the complete CRUD lifecycle, filtering, invalid JSON and customer validation, missing records, dynamic statistics and public metadata/GUI access against an isolated H2 test database. Local run evidence is kept in `doc/`. The running application also provides `/api-checks.html`, an interactive console that sends real requests, checks nine HTTP responses and cleans up its temporary customer. Screenshots show the GUI and successful/error REST responses. A separate runtime check confirmed persistence across a full application restart.

## Team collaboration status

The current implementation, including the initial statistics endpoint, was prepared by student **72546**. It must not be presented as partner-authored work.

The assignment additionally requires a genuine incoming partner PR implementing the statistics feature and an equivalent outgoing contribution to the partner's new repository. These advanced-assignment PRs are **pending**. Earlier basic-assignment PRs do not satisfy this requirement. Replace these entries with actual merged PR links after the collaboration is completed:

- Incoming advanced statistics PR: pending.
- Outgoing advanced statistics PR: pending.

The final `contributorStudentId` must identify the person who actually implements the feature. Do not change it just to imply collaboration.

## Platon submission

After both required PRs are merged and the checks pass, use **Online text submission** and submit only the public GitHub repository URL. A public deployment is not required for this Java assignment. Keep all documentation and screenshots in this repository.

AI was used during development. The student must understand the implementation and be able to explain and modify it independently during the individual oral/practical assessment.
