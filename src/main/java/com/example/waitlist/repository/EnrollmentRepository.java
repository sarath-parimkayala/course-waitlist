package com.example.waitlist.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * Stores the data for one course in memory. It contains no enrollment rules.
 * It has no locking of its own, so it must only be used through EnrollmentService.
 */
@Repository
public class EnrollmentRepository {

    private final List<String> enrolled = new ArrayList<>();
    private final List<String> waitlist = new ArrayList<>(); // first in line is at index 0
    private final List<String> prerequisiteCompleted = new ArrayList<>();

    public List<String> findEnrolled() {
        return new ArrayList<>(enrolled);
    }

    public boolean isEnrolled(String learner) {
        return enrolled.contains(learner);
    }

    public void addEnrolled(String learner) {
        enrolled.add(learner);
    }

    /** Returns false if the learner was not enrolled. */
    public boolean removeEnrolled(String learner) {
        return enrolled.remove(learner);
    }

    /** Waiting learners in arrival order. */
    public List<String> findWaitlist() {
        return new ArrayList<>(waitlist);
    }

    public boolean isWaiting(String learner) {
        return waitlist.contains(learner);
    }

    public void addToWaitlist(String learner) {
        waitlist.add(learner);
    }

    /** Returns false if the learner was not waiting. */
    public boolean removeFromWaitlist(String learner) {
        return waitlist.remove(learner);
    }

    public boolean hasPrerequisite(String learner) {
        return prerequisiteCompleted.contains(learner);
    }

    public void addPrerequisite(String learner) {
        if (!prerequisiteCompleted.contains(learner)) {
            prerequisiteCompleted.add(learner);
        }
    }

    public void removePrerequisite(String learner) {
        prerequisiteCompleted.remove(learner);
    }
}
