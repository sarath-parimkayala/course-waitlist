package com.example.waitlist.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.waitlist.repository.EnrollmentRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.Test;

/** Many learners act at the same moment. Repeated, because timing problems do not appear every time. */
public class ConcurrencyTest {

    private static final int REPEATS = 200;
    private static final int SEATS = 5;
    private static final int LEARNERS = 30;

    @Test
    public void enrollingTogetherNeverOverfillsTheCourse() throws InterruptedException {
        for (int i = 0; i < REPEATS; i++) {
            EnrollmentService service = serviceWithEligibleLearners();

            runTogether(LEARNERS, service::enroll);

            assertEquals(SEATS, service.getEnrolled().size());
            assertEquals(LEARNERS - SEATS, service.getWaitlist().size());
        }
    }

    @Test
    public void droppingTogetherPromotesOnePersonPerSeat() throws InterruptedException {
        for (int i = 0; i < REPEATS; i++) {
            EnrollmentService service = serviceWithEligibleLearners();
            for (int n = 0; n < LEARNERS; n++) {
                service.enroll("learner" + n);
            }

            runTogether(SEATS, service::drop); // learner0 to learner4 have the seats

            assertEquals(List.of("learner5", "learner6", "learner7", "learner8", "learner9"),
                    service.getEnrolled());
            assertEquals(LEARNERS - SEATS - SEATS, service.getWaitlist().size());
        }
    }

    private EnrollmentService serviceWithEligibleLearners() {
        EnrollmentService service = new EnrollmentService(new EnrollmentRepository(), SEATS);
        for (int n = 0; n < LEARNERS; n++) {
            service.addPrerequisite("learner" + n);
        }
        return service;
    }

    private interface Action {
        void run(String learner);
    }

    /** Starts one thread per learner, releases them all at once, and waits for them to finish. */
    private void runTogether(int learners, Action action) throws InterruptedException {
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        for (int n = 0; n < learners; n++) {
            String learner = "learner" + n;
            Thread thread = new Thread(() -> {
                try {
                    start.await();
                    action.run(learner);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            thread.start();
            threads.add(thread);
        }
        start.countDown();
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
