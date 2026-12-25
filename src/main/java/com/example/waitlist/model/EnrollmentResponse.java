package com.example.waitlist.model;

/** The JSON returned after an enroll or drop request. */
public record EnrollmentResponse(String learner, Status status) {
}
