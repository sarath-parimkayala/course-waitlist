package com.example.waitlist.model;

/** Every outcome an enroll or drop request can have. */
public enum Status {
    ENROLLED,
    WAITLISTED,
    ALREADY_ENROLLED,
    ALREADY_WAITLISTED,
    PREREQUISITE_NOT_MET,
    DROPPED,
    LEFT_WAITLIST,
    NOT_REGISTERED,
    INVALID_REQUEST
}
