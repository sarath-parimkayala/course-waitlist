package com.example.waitlist.model;

import java.util.List;

/** The JSON returned when asking for the state of the course. */
public record CourseStatus(int capacity, List<String> enrolled, List<String> waitlist) {
}
