package com.example.waitlist.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.waitlist.repository.EnrollmentRepository;
import com.example.waitlist.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Checks the URLs, HTTP codes and JSON. The enrollment rules are tested in EnrollmentServiceTest. */
public class EnrollmentControllerTest {

    private MockMvc api;

    /** A course with one seat. Ana and Ben have the prerequisite. */
    @BeforeEach
    public void setUp() throws Exception {
        EnrollmentService service = new EnrollmentService(new EnrollmentRepository(), 1);
        api = MockMvcBuilders.standaloneSetup(new EnrollmentController(service)).build();
        api.perform(post("/api/prerequisites/ana")).andExpect(status().isNoContent());
        api.perform(post("/api/prerequisites/ben")).andExpect(status().isNoContent());
    }

    @Test
    public void enrollsThenWaitlists() throws Exception {
        api.perform(post("/api/enrollments/ana"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"learner\":\"ana\",\"status\":\"ENROLLED\"}"));
        api.perform(post("/api/enrollments/ben"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"learner\":\"ben\",\"status\":\"WAITLISTED\"}"));

        expectCourse("{\"capacity\":1,\"enrolled\":[\"ana\"],\"waitlist\":[\"ben\"]}");
    }

    @Test
    public void dropPromotesTheNextLearner() throws Exception {
        api.perform(post("/api/enrollments/ana"));
        api.perform(post("/api/enrollments/ben"));

        api.perform(delete("/api/enrollments/ana"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"learner\":\"ana\",\"status\":\"DROPPED\"}"));

        expectCourse("{\"capacity\":1,\"enrolled\":[\"ben\"],\"waitlist\":[]}");
    }

    @Test
    public void missingPrerequisiteReturns409() throws Exception {
        api.perform(delete("/api/prerequisites/ana")).andExpect(status().isNoContent());

        api.perform(post("/api/enrollments/ana"))
                .andExpect(status().isConflict())
                .andExpect(content().string("{\"learner\":\"ana\",\"status\":\"PREREQUISITE_NOT_MET\"}"));
    }

    @Test
    public void droppingUnknownLearnerReturns404() throws Exception {
        api.perform(delete("/api/enrollments/zed"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("{\"learner\":\"zed\",\"status\":\"NOT_REGISTERED\"}"));
    }

    @Test
    public void blankNameReturns400() throws Exception {
        api.perform(post("/api/enrollments/{learner}", " ")).andExpect(status().isBadRequest());
        api.perform(delete("/api/enrollments/{learner}", " ")).andExpect(status().isBadRequest());
    }

    private void expectCourse(String json) throws Exception {
        api.perform(get("/api/course"))
                .andExpect(status().isOk())
                .andExpect(content().string(json));
    }
}
