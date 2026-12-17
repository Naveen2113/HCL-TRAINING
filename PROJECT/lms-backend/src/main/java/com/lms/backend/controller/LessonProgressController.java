package com.lms.backend.controller;

import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.progress.CourseProgressSummaryResponse;
import com.lms.backend.dto.progress.MarkLessonProgressRequest;
import com.lms.backend.dto.progress.ProgressResponse;
import com.lms.backend.service.LessonProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Validated
@RestController
@RequestMapping(value = "/api/v1/progress", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Lesson Progress", description = "Endpoints for tracking lesson completion and calculating course progress")
public class LessonProgressController {

    private final LessonProgressService lessonProgressService;

    public LessonProgressController(LessonProgressService lessonProgressService) {
        this.lessonProgressService = lessonProgressService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Mark lesson progress", description = "Creates or updates a lesson progress record for an enrolled learner (201 on create, 200 on update)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Existing lesson progress updated successfully"),
            @ApiResponse(responseCode = "201", description = "Lesson progress created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error, non-learner user, or learner not enrolled",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Learner or lesson not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "415", description = "Unsupported media type",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProgressResponse> markLessonProgress(@Valid @RequestBody MarkLessonProgressRequest request) {
        LessonProgressService.MarkProgressResult result = lessonProgressService.markLessonProgressWithOutcome(request);
        if (result.created()) {
            URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                    .queryParam("learnerId", result.response().learnerId())
                    .queryParam("courseId", result.response().courseId())
                    .build()
                    .toUri();
            return ResponseEntity.created(location).body(result.response());
        }
        return ResponseEntity.ok(result.response());
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Record or update lesson progress (idempotent PUT)", description = "Idempotently sets a lesson as completed or incomplete for an enrolled learner")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lesson progress recorded successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error, non-learner user, or learner not enrolled",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Learner or lesson not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "415", description = "Unsupported media type",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProgressResponse> putLessonProgress(@Valid @RequestBody MarkLessonProgressRequest request) {
        return ResponseEntity.ok(lessonProgressService.markLessonProgress(request));
    }

    @GetMapping
    @Operation(summary = "List lesson progress records for a learner with pagination and optional courseId filter")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Progress records retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid learnerId, courseId, pagination, or sort parameter",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Learner or course not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PagedResponse<ProgressResponse>> getProgressRecords(
            @Parameter(description = "Learner user ID", required = true, example = "1")
            @RequestParam @Positive(message = "Learner ID must be positive") Long learnerId,
            @Parameter(description = "Optional filter by course ID")
            @RequestParam(required = false) @Positive(message = "Course ID must be positive") Long courseId,
            @Parameter(description = "Zero-based page index", example = "0")
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page index must be 0 or greater") int page,
            @Parameter(description = "Page size (1-50)", example = "10")
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Page size must be at least 1") @Max(value = 50, message = "Page size cannot exceed 50") int size,
            @Parameter(description = "Sort field (id, completed, completedAt)", example = "id")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction (asc or desc)", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(lessonProgressService.getProgressRecords(learnerId, courseId, page, size, sortBy, direction));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get course progress summary", description = "Calculates completed lessons, total lessons, and progress percentage")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Course progress summary retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid ID or learner is not enrolled in the course",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Learner or course not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseProgressSummaryResponse> getCourseProgressSummary(
            @Parameter(description = "Learner user ID", required = true, example = "1")
            @RequestParam @Positive(message = "Learner ID must be positive") Long learnerId,
            @Parameter(description = "Course ID", required = true, example = "1")
            @RequestParam @Positive(message = "Course ID must be positive") Long courseId) {
        return ResponseEntity.ok(lessonProgressService.getCourseProgressSummary(learnerId, courseId));
    }
}
