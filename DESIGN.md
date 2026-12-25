# Design

## Structure

| Package | Class | Purpose |
|---|---|---|
| `controller` | `EnrollmentController` | The REST API. Chooses HTTP codes, contains no enrollment rules |
| `service` | `EnrollmentService` | All the enrollment rules, and the locking |
| `repository` | `EnrollmentRepository` | Stores and finds the data in memory, contains no rules |
| `model` | `Status`, `EnrollmentResponse`, `CourseStatus` | Results and the JSON that is returned |
| (root) | `WaitlistApplication` | Starts Spring Boot |

Each layer calls only the one below it: controller, then service, then repository. Spring creates one object of each and passes it to the next through the constructor.

The endpoints and HTTP codes are listed in [README.md](README.md).

Not included, as the brief says: frontend, catalog, payments, sign-in, multiple terms, database, deployment.

## Data

`EnrollmentRepository` keeps three lists: `enrolled`, `waitlist` and `prerequisiteCompleted`. New learners go to the end of `waitlist`, so index 0 is always first in line.

## Rules that must always hold

1. The number enrolled is never more than the capacity.
2. A learner appears only once, either enrolled or waiting.
3. The waitlist stays in arrival order.
4. Nobody gets a seat or joins the waitlist unless they have the prerequisite at that moment.
5. A seat is never left open while an eligible learner is waiting.
6. Invalid and repeated requests change nothing.

## Prerequisite rule

It is checked twice: when a learner enrolls, and again before they are promoted.

- **When enrolling:** a learner without the prerequisite is rejected.
- **When promoting:** a learner who has lost it is **skipped but kept in place**, and the next eligible learner gets the seat. One person cannot block the line, and nobody loses their place because of a temporary record problem.

## Promotion

`fillOpenSeats()` goes through the waitlist in order and gives open seats to eligible learners. It runs when a seat opens (`drop`) and when someone becomes eligible (`addPrerequisite`). This keeps rule 5 true, so `enroll` can safely give an open seat to a new learner.

## Concurrency

Spring creates one `EnrollmentService` and handles requests on several threads. Every public method is `synchronized`, so one request finishes before the next starts. The lock is in the service because checking for a seat and taking it are separate repository calls that must happen as one step. Without this, two learners could both see the last seat as free. A database version would need a transaction that locks the course row.

## Tradeoffs

| Choice | Alternative | Why |
|---|---|---|
| Spring Boot REST API | Command-line program | Easy to test with curl or Postman, and closer to a real service. It adds a framework dependency |
| Separate repository class | Lists inside the service | Rules and storage stay separate, so a database could replace the lists later |
| Learner name in the URL | JSON request body | Simple requests. A real system would use a learner ID |
| Skip and keep place | Remove from waitlist | Fairer if the problem is temporary |
| `ArrayList` | `LinkedHashSet` or a queue | Easy to read. Searching is slower, but fine for one course |
| Return a `Status` | Throw exceptions | A repeated request is normal, not an error |

## Tests for each acceptance criterion

| Criterion | Test |
|---|---|
| 1. Seat available | `enrollsWhenSeatIsFree` |
| 2. Full course, no duplicates | `addsToWaitlistWhenFull`, `enrollingTwiceDoesNotTakeTwoSeats`, `joiningWaitlistTwiceKeepsOriginalPlace` |
| 3. First in line is promoted | `dropGivesSeatToFirstPersonWaiting` |
| 4. Prerequisite rule | `rejectsLearnerWithoutPrerequisiteWhenSeatIsFree`, `rejectsLearnerWithoutPrerequisiteWhenFull`, `skipsIneligibleLearnerButKeepsTheirPlace`, `openSeatIsFilledWhenWaitingLearnerBecomesEligibleAgain` |
| 5. Invalid and repeated requests | `rejectsEmptyLearnerId`, `droppingTwiceChangesNothing` |
| 6. Concurrency | `ConcurrencyTest` |
| API codes and JSON | `EnrollmentControllerTest` |
| 7. AI use record | [AI_USAGE.md](AI_USAGE.md) |
