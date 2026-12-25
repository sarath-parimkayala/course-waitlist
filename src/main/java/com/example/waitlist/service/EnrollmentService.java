package com.example.waitlist.service;

import com.example.waitlist.model.CourseStatus;
import com.example.waitlist.model.Status;
import com.example.waitlist.repository.EnrollmentRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * The rules for enrollment, drops and the waitlist for one course.
 * Methods are synchronized so that two learners cannot take the last seat at the same time.
 */
@Service
public class EnrollmentService {

    private final EnrollmentRepository repository;
    private final int capacity;

    /** Spring passes in the repository, and the capacity from application.properties. */
    public EnrollmentService(EnrollmentRepository repository, @Value("${course.capacity}") int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        this.repository = repository;
        this.capacity = capacity;
    }

    public synchronized Status enroll(String learner) {
        if (learner == null || learner.isBlank()) {
            return Status.INVALID_REQUEST;
        }
        if (repository.isEnrolled(learner)) {
            return Status.ALREADY_ENROLLED;
        }
        if (repository.isWaiting(learner)) {
            return Status.ALREADY_WAITLISTED;
        }
        if (!repository.hasPrerequisite(learner)) {
            return Status.PREREQUISITE_NOT_MET;
        }

        if (hasOpenSeat()) {
            repository.addEnrolled(learner);
            return Status.ENROLLED;
        }
        repository.addToWaitlist(learner);
        return Status.WAITLISTED;
    }

    public synchronized Status drop(String learner) {
        if (learner == null || learner.isBlank()) {
            return Status.INVALID_REQUEST;
        }
        if (repository.removeFromWaitlist(learner)) {
            return Status.LEFT_WAITLIST;
        }
        if (repository.removeEnrolled(learner)) {
            fillOpenSeats();
            return Status.DROPPED;
        }
        return Status.NOT_REGISTERED;
    }

    /** Records that the learner completed the prerequisite. They may be waiting for an open seat. */
    public synchronized void addPrerequisite(String learner) {
        repository.addPrerequisite(learner);
        fillOpenSeats();
    }

    /** Affects future requests and promotions. A learner who already has a seat keeps it. */
    public synchronized void removePrerequisite(String learner) {
        repository.removePrerequisite(learner);
    }

    public synchronized CourseStatus getCourseStatus() {
        return new CourseStatus(capacity, getEnrolled(), getWaitlist());
    }

    public synchronized List<String> getEnrolled() {
        return repository.findEnrolled();
    }

    public synchronized List<String> getWaitlist() {
        return repository.findWaitlist();
    }

    private boolean hasOpenSeat() {
        return repository.findEnrolled().size() < capacity;
    }

    /** Gives open seats to waiting learners in order. Ineligible learners are skipped and keep their place. */
    private void fillOpenSeats() {
        for (String learner : repository.findWaitlist()) {
            if (hasOpenSeat() && repository.hasPrerequisite(learner)) {
                repository.removeFromWaitlist(learner);
                repository.addEnrolled(learner);
            }
        }
    }
}
