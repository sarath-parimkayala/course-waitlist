package com.example.waitlist.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.waitlist.model.Status;
import com.example.waitlist.repository.EnrollmentRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EnrollmentServiceTest {

    private EnrollmentService service;

    /** Most tests use a course with one seat and three eligible learners. */
    @BeforeEach
    public void setUp() {
        service = new EnrollmentService(new EnrollmentRepository(), 1);
        service.addPrerequisite("ana");
        service.addPrerequisite("ben");
        service.addPrerequisite("cy");
    }

    @Test
    public void enrollsWhenSeatIsFree() {
        assertEquals(Status.ENROLLED, service.enroll("ana"));

        assertEquals(List.of("ana"), service.getEnrolled());
        assertEquals(List.of(), service.getWaitlist());
    }

    @Test
    public void addsToWaitlistWhenFull() {
        service.enroll("ana");

        assertEquals(Status.WAITLISTED, service.enroll("ben"));

        assertEquals(List.of("ana"), service.getEnrolled());
        assertEquals(List.of("ben"), service.getWaitlist());
    }

    @Test
    public void enrollingTwiceDoesNotTakeTwoSeats() {
        service = new EnrollmentService(new EnrollmentRepository(), 2);
        service.addPrerequisite("ana");
        service.enroll("ana");

        assertEquals(Status.ALREADY_ENROLLED, service.enroll("ana"));

        assertEquals(List.of("ana"), service.getEnrolled());
    }

    @Test
    public void joiningWaitlistTwiceKeepsOriginalPlace() {
        service.enroll("ana");
        service.enroll("ben");
        service.enroll("cy");

        assertEquals(Status.ALREADY_WAITLISTED, service.enroll("ben"));

        assertEquals(List.of("ben", "cy"), service.getWaitlist());
    }

    @Test
    public void dropGivesSeatToFirstPersonWaiting() {
        service.enroll("ana");
        service.enroll("ben");
        service.enroll("cy");

        assertEquals(Status.DROPPED, service.drop("ana"));

        assertEquals(List.of("ben"), service.getEnrolled());
        assertEquals(List.of("cy"), service.getWaitlist());
    }

    @Test
    public void droppingTwiceChangesNothing() {
        service.enroll("ana");
        service.enroll("ben");
        service.enroll("cy");
        service.drop("ana");

        assertEquals(Status.NOT_REGISTERED, service.drop("ana"));

        assertEquals(List.of("ben"), service.getEnrolled());
        assertEquals(List.of("cy"), service.getWaitlist());
    }

    @Test
    public void waitingLearnerCanLeaveTheWaitlist() {
        service.enroll("ana");
        service.enroll("ben");
        service.enroll("cy");

        assertEquals(Status.LEFT_WAITLIST, service.drop("ben"));

        assertEquals(List.of("ana"), service.getEnrolled());
        assertEquals(List.of("cy"), service.getWaitlist());
    }

    @Test
    public void rejectsLearnerWithoutPrerequisiteWhenSeatIsFree() {
        assertEquals(Status.PREREQUISITE_NOT_MET, service.enroll("zed"));

        assertEquals(List.of(), service.getEnrolled());
    }

    @Test
    public void rejectsLearnerWithoutPrerequisiteWhenFull() {
        service.enroll("ana");

        assertEquals(Status.PREREQUISITE_NOT_MET, service.enroll("zed"));

        assertEquals(List.of(), service.getWaitlist());
    }

    @Test
    public void skipsIneligibleLearnerButKeepsTheirPlace() {
        service.enroll("ana");
        service.enroll("ben");
        service.enroll("cy");
        service.removePrerequisite("ben");

        service.drop("ana");

        assertEquals(List.of("cy"), service.getEnrolled());
        assertEquals(List.of("ben"), service.getWaitlist());
    }

    @Test
    public void openSeatIsFilledWhenWaitingLearnerBecomesEligibleAgain() {
        service.enroll("ana");
        service.enroll("ben");
        service.removePrerequisite("ben");
        service.drop("ana");
        assertEquals(List.of(), service.getEnrolled());

        service.addPrerequisite("ben");

        assertEquals(List.of("ben"), service.getEnrolled());
        assertEquals(List.of(), service.getWaitlist());
    }

    @Test
    public void rejectsEmptyLearnerId() {
        service.enroll("ana");

        assertEquals(Status.INVALID_REQUEST, service.enroll(null));
        assertEquals(Status.INVALID_REQUEST, service.enroll("  "));
        assertEquals(Status.INVALID_REQUEST, service.drop(null));
        assertEquals(Status.INVALID_REQUEST, service.drop(""));

        assertEquals(List.of("ana"), service.getEnrolled());
        assertEquals(List.of(), service.getWaitlist());
    }

    @Test
    public void capacityMustBeAtLeastOne() {
        assertThrows(IllegalArgumentException.class, () -> new EnrollmentService(new EnrollmentRepository(), 0));
    }
}
