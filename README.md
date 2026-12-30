# Student Management API (backend)

REST API for the [Student Portal](https://github.com/lalitchaudhrry/studentManagementFrontend) website.

**Built with:** Java 17, Spring Boot, Spring Data JPA, MySQL

## Endpoints

| Method | Path | What it does |
| --- | --- | --- |
| GET | `/api/students` | All students |
| GET | `/api/students/search?keyword=&department=&year=` | Search. Every filter is optional |
| GET | `/api/students/admission/{admissionNo}` | One student by admission number |
| POST | `/api/students` | Add a student |
| PUT | `/api/students/id/{id}` | Edit a student |
| DELETE | `/api/students/id/{id}` | Delete a student |

Errors come back as `{ "field": "message" }` with status 400 (wrong details), 404 (not found)
or 409 (admission number or email already used).

## Run it

Create a MySQL database called `DatabaseStudent`, then:

```bash
cd studentManagement
DB_PASSWORD=your-mysql-password ./mvnw spring-boot:run
```

| Variable | Default |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/DatabaseStudent` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | empty |
| `DEMO_MODE` | `false`. If `true`, the table is filled with made-up students and **reset every night** |

Run the tests with `./mvnw test`. They use an in-memory database, so MySQL is not needed.

## Run it on AWS

`deploy/` holds what the live API uses: `docker-compose.yml` starts the jar next to another small app on one server,
with strict memory limits, and `aws.yaml` (CloudFormation) gives it a public HTTPS address through API Gateway.
