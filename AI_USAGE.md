# AI Usage

I used Claude as a coding assistant. It wrote the code, tests and documents from my prompts. I chose the direction, ran the application and tested the API.

## Main prompts

Shortened, with spelling corrected.

1. Implement the course waitlist assessment and explain it.
2. Use Maven as the build tool.
3. Make the code simpler and easier to understand.
4. Use Spring Boot so the project can be tested through APIs.
5. Split the code into controller, service and repository layers, using Spring dependency injection.
6. Write test cases for prerequisites, enrollment, waitlisting, dropping a learner, getting the course, and a missing prerequisite returning 409.

## Decisions

| AI suggestion                                           | Decision                                 | Files |
|---------------------------------------------------------|------------------------------------------|---|
| Gradle build                                            | Rejected, used Maven                     | `pom.xml` |
| First design the layout                                 | Rejected, asked for layered architecture | `EnrollmentService` |
| Command-line program                                    | Rejected, used a Spring Boot REST API    | `EnrollmentController` |
| All classes in one package                              | Changed to separate layers               | `controller`, `service`, `repository`, `model` |
| Skip an ineligible learner but keep their place in line | Accepted                                 | `EnrollmentService` |
| `synchronized` methods to protect the last seat         | Accepted                                 | `EnrollmentService`, `ConcurrencyTest` |
| API test cases                                          | Accepted                                 | `EnrollmentControllerTest` |

## Verification

**By the AI:** ran 24 of the 25 tests on an older Spring version, and all passed. It also broke the code on purpose to confirm that the tests fail when the logic is wrong.

**By me:**

- Ran the application with Java 17 and Spring Boot 3.5.16.
- Tested enrolling, waitlisting and dropping learners through the API.
- Found an extra case to check: adding a prerequisite after a learner drops must not put them back on the waitlist. This is now an automated test.
- Result of running all 25 tests: TODO
- Why I agree with the skip rule: TODO