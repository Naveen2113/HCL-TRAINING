package com.lms.backend;

import com.lms.backend.repository.AssignmentRepository;
import com.lms.backend.repository.CourseModuleRepository;
import com.lms.backend.repository.CourseRepository;
import com.lms.backend.repository.EnrolmentRepository;
import com.lms.backend.repository.GradeRepository;
import com.lms.backend.repository.LessonProgressRepository;
import com.lms.backend.repository.LessonRepository;
import com.lms.backend.repository.SubmissionRepository;
import com.lms.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration"
})
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private CourseRepository courseRepository;
    @MockitoBean
    private CourseModuleRepository courseModuleRepository;
    @MockitoBean
    private LessonRepository lessonRepository;
    @MockitoBean
    private EnrolmentRepository enrolmentRepository;
    @MockitoBean
    private LessonProgressRepository lessonProgressRepository;
    @MockitoBean
    private AssignmentRepository assignmentRepository;
    @MockitoBean
    private SubmissionRepository submissionRepository;
    @MockitoBean
    private GradeRepository gradeRepository;

    @Test
    void openApiJson_containsAllEndpointsAndProblemDetailSchema() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("LMS Backend REST API"))
                .andExpect(jsonPath("$.paths['/api/v1/users'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/users'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/users'].post.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/users'].post.responses['415']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/users'].post.responses['500']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/courses'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/modules'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/lessons'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/enrolments'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/progress'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/progress'].put").exists())
                .andExpect(jsonPath("$.paths['/api/v1/assignments'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/assignments/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/v1/submissions'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/grades'].post").exists())
                .andExpect(jsonPath("$.components.schemas.ProblemDetail").exists());
    }

    @Test
    void swaggerUi_isAccessible() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(contentTypeContainsHtml());
    }

    private org.springframework.test.web.servlet.ResultMatcher contentTypeContainsHtml() {
        return org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(containsString("Swagger UI"));
    }
}
