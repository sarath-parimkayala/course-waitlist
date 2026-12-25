package com.example.waitlist.controller;

import com.example.waitlist.model.CourseStatus;
import com.example.waitlist.model.EnrollmentResponse;
import com.example.waitlist.model.Status;
import com.example.waitlist.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The REST API. It only handles HTTP. All enrollment rules are in EnrollmentService. */
@RestController
@RequestMapping("/api")
public class EnrollmentController {

    private final EnrollmentService service;

    /** Spring passes in the service (constructor injection). */
    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @GetMapping("/course")
    public CourseStatus getCourse() {
        return service.getCourseStatus();
    }

    @PostMapping("/enrollments/{learner}")
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable("learner") String learner) {
        return toResponse(learner, service.enroll(learner));
    }

    @DeleteMapping("/enrollments/{learner}")
    public ResponseEntity<EnrollmentResponse> drop(@PathVariable("learner") String learner) {
        return toResponse(learner, service.drop(learner));
    }

    @PostMapping("/prerequisites/{learner}")
    public ResponseEntity<Void> addPrerequisite(@PathVariable("learner") String learner) {
        service.addPrerequisite(learner);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/prerequisites/{learner}")
    public ResponseEntity<Void> removePrerequisite(@PathVariable("learner") String learner) {
        service.removePrerequisite(learner);
        return ResponseEntity.noContent().build();
    }

    /** Chooses the HTTP code for each result. */
    private ResponseEntity<EnrollmentResponse> toResponse(String learner, Status status) {
        HttpStatus code = HttpStatus.OK;
        if (status == Status.INVALID_REQUEST) {
            code = HttpStatus.BAD_REQUEST;
        } else if (status == Status.NOT_REGISTERED) {
            code = HttpStatus.NOT_FOUND;
        } else if (status == Status.PREREQUISITE_NOT_MET) {
            code = HttpStatus.CONFLICT;
        }
        return ResponseEntity.status(code).body(new EnrollmentResponse(learner, status));
    }
}
