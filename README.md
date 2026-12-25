# Course Waitlist

A small Spring Boot REST API that handles enrollment, drops and a first-come, first-served waitlist for one course. Data is kept in memory. No starter project was supplied, so this is a small in-memory service, as the brief allows.

- [DESIGN.md](DESIGN.md): rules and design choices
- [AI_USAGE.md](AI_USAGE.md): how AI was used and what was checked

## Requirements

JDK 17 or newer and Maven 3.6.3 or newer. The first build needs internet access.

## Test

```bash
mvn clean test
```

## Run

```bash
mvn clean package
java -jar target/course-waitlist.jar
```

The API starts at `http://localhost:8080`. Press Ctrl+C to stop it.

The course has 2 seats. To change that, edit `course.capacity` in `application.properties`, or start it with `java -jar target/course-waitlist.jar --course.capacity=1`.

## API

| Request | What it does |
|---|---|
| `POST /api/prerequisites/{learner}` | Records that the learner completed the prerequisite |
| `DELETE /api/prerequisites/{learner}` | Removes that record |
| `POST /api/enrollments/{learner}` | Asks for a seat |
| `DELETE /api/enrollments/{learner}` | Gives up a seat or a waitlist place |
| `GET /api/course` | Shows capacity, enrolled learners and the waitlist |

No request needs a body. Enroll and drop return JSON such as `{"learner":"ana","status":"ENROLLED"}`.

| HTTP code | Status |
|---|---|
| 200 | `ENROLLED`, `WAITLISTED`, `ALREADY_ENROLLED`, `ALREADY_WAITLISTED`, `DROPPED`, `LEFT_WAITLIST` |
| 400 | `INVALID_REQUEST` |
| 404 | `NOT_REGISTERED` |
| 409 | `PREREQUISITE_NOT_MET` |

## Example with 2 seats

Use a second terminal while the program is running. In Windows PowerShell, type `curl.exe` instead of `curl`.

```bash
curl -X POST http://localhost:8080/api/prerequisites/ana
curl -X POST http://localhost:8080/api/prerequisites/ben
curl -X POST http://localhost:8080/api/prerequisites/cy

curl -X POST http://localhost:8080/api/enrollments/ana
curl -X POST http://localhost:8080/api/enrollments/ben
curl -X POST http://localhost:8080/api/enrollments/cy
```

Ana and Ben are `ENROLLED`, and Cy is `WAITLISTED`. Now Ana drops:

```bash
curl -X DELETE http://localhost:8080/api/enrollments/ana
curl http://localhost:8080/api/course
```

Cy has the open seat:

```json
{"capacity":2,"enrolled":["ben","cy"],"waitlist":[]}
```

## Assumptions

- The course has one prerequisite.
- A learner without it is rejected and does not join the waitlist.
- A learner who loses it while waiting is skipped but keeps their place.
- A learner who loses it after getting a seat keeps the seat.

## Limitations and risks

- Data is lost when the program stops.
- The locking works inside one running program. Several servers would need a database with transactions.
- A skipped learner can stay on the waitlist forever, because there is no expiry.
- Learner names are case-sensitive: `Ana` and `ana` are different people.
- There is no sign-in, by scope. Anyone who can reach the API can enroll or drop anyone.
- Spring Boot 3.5.16 is the last free release of the 3.5 line. A long-lived project should move to 4.x.
