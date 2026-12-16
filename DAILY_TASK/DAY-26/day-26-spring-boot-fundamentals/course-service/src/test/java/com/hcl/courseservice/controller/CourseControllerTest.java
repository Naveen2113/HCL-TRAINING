package com.hcl.courseservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllCoursesReturnsOkWithCourses() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Java Fundamentals"));
    }

    @Test
    void getCourseByIdReturnsCourseWhenPresent() throws Exception {
        mockMvc.perform(get("/api/courses/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Spring Core"));
    }

    @Test
    void getCourseByIdReturnsNotFoundWhenMissing() throws Exception {
        mockMvc.perform(get("/api/courses/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getCourseConfigReturnsBoundProperties() throws Exception {
        mockMvc.perform(get("/api/courses/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appName").value("Course Service"))
                .andExpect(jsonPath("$.defaultDuration").value(30))
                .andExpect(jsonPath("$.maxCourses").value(100));
    }

    @Test
    void actuatorHealthAndInfoAreExposed() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app.name").value("course-service"))
                .andExpect(jsonPath("$.app.owner").value("HCL Training Day-26"));
    }

    @Test
    void unexposedActuatorEndpointsReturnNotFound() throws Exception {
        mockMvc.perform(get("/actuator/env"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/actuator/beans"))
                .andExpect(status().isNotFound());
    }
}
