package com.example.waitlist;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.waitlist.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the whole application and checks that the capacity setting is read. */
@SpringBootTest(properties = "course.capacity=7")
public class WaitlistApplicationTest {

    @Autowired
    private EnrollmentService service;

    @Test
    public void applicationStartsWithConfiguredCapacity() {
        assertEquals(7, service.getCourseStatus().capacity());
    }
}
