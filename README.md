# Student Survey Microservice

A Spring Boot REST API that stores campus-visit surveys from prospective students in MySQL. It was built for George Mason University's SWE 645 course (assignment 3) as a containerised microservice: Maven builds it, Jenkins packages it as a Docker image and pushes it to Docker Hub, then rolls it out to a Kubernetes cluster managed with Rancher. The Angular front end lives in [Full-Stack-Student-Survey-Application](https://github.com/ABHI-742/Full-Stack-Student-Survey-Application).

## API

Base path: `/api/survey/test`

| Method | Path | Result |
| --- | --- | --- |
| GET | `/all` | Every survey (`204` when there are none) |
| GET | `/{id}` | One survey, or `404` |
| POST | `/create` | Validates and stores a survey, `201` |
| PUT | `/update/{id}` | Replaces a survey's fields, or `404` |
| DELETE | `/delete/{id}` | Deletes a survey (`204`), or `404` |

Invalid input gets `400` with one message per field, for example `firstName: First name is required`.

A survey holds the student's name, address, phone, email, the survey date, what they liked most about the campus (one or more of `STUDENTS`, `LOCATION`, `CAMPUS`, `ATMOSPHERE`, `DORM_ROOMS`, `SPORTS`), how they heard about the university, and how likely they are to recommend it.

## Tech stack

Java 21, Spring Boot 3.3, Spring Data JPA, Bean Validation, MySQL (Amazon RDS in the course deployment), Docker, Jenkins, Kubernetes with Rancher. Tests use JUnit 5, MockMvc and an in-memory H2 database.

## Run locally

1. Create a MySQL database (the default name is `swe645_hw3_db`).
2. Set the variables in [`.env.example`](.env.example). `DB_PASSWORD` is required; `CORS_ALLOWED_ORIGINS` lists the front-end origins allowed to call the API.
3. Start it:

   ```bash
   cd studentSurveyMicroservice
   ./mvnw spring-boot:run
   ```

The API listens on port 8080. Tables are created on start-up.

## Tests

```bash
cd studentSurveyMicroservice
./mvnw test
```

5 tests, run on every push by GitHub Actions, with H2 instead of MySQL:

- create, read, list, update and delete a survey
- invalid surveys are refused with field-level messages
- unknown IDs return `404`
- only the configured browser origin passes the CORS check

## Deployment (course setup)

- [`studentSurveyMicroservice/Dockerfile`](studentSurveyMicroservice/Dockerfile) runs the packaged jar on OpenJDK 21
- [`Jenkinsfile`](Jenkinsfile) builds the jar and image, pushes `abhi7422/student_microservice:latest`, and updates the `swe645hw3deploy` deployment with `kubectl set image`
- The database credentials are supplied as environment variables (for example from a Kubernetes secret); none are stored in this repository

The written report is in [`docs/assignment-report.pdf`](docs/assignment-report.pdf). A demo video was recorded for the assignment; it was removed from the working tree to keep the repository small and is still available [in the history](https://github.com/ABHI-742/studentmicroservice/blob/652b9e80e43404c78e8198fbdac2e5e6da831f68/video1083405256.mp4).

## Limitations

- The API has no authentication: anyone who can reach it can list, change or delete surveys. It was built as a course demo; a real deployment would put the read, update and delete endpoints behind an admin login
- No pagination on `/all`
