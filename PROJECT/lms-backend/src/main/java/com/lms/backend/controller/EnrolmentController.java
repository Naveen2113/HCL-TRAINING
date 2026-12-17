package com.lms.backend.controller;

import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.enrolment.CreateEnrolmentRequest;
import com.lms.backend.dto.enrolment.EnrolmentResponse;
import com.lms.backend.dto.enrolment.UpdateEnrolmentStatusRequest;
import com.lms.backend.service.EnrolmentService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Validated
@RestController
@RequestMapping(value = "/api/v1/enrolments", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Enrolments", description = "Endpoints for enrolling learners in courses and viewing enrolments")
public class EnrolmentController {

    private final EnrolmentService enrolmentService;

    public EnrolmentController(EnrolmentService enrolmentService) {
        this.enrolmentService = enrolmentService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Enrol a learner in a published course")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Enrolment created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request, non-learner user, or unpublished course",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Learner or course not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Learner is already enrolled in this course",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "415", description = "Unsupported media type",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EnrolmentResponse> enrolLearner(@Valid @RequestBody CreateEnrolmentRequest request) {
        EnrolmentResponse created = enrolmentService.enrolLearner(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get enrolment by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enrolment found"),
            @ApiResponse(responseCode = "400", description = "Invalid enrolment ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Enrolment not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EnrolmentResponse> getEnrolmentById(
            @Parameter(description = "Enrolment ID", example = "1")
            @PathVariable @Positive(message = "Enrolment ID must be positive") Long id) {
        return ResponseEntity.ok(enrolmentService.getEnrolmentById(id));
    }

    @GetMapping
    @Operation(summary = "List enrolments with pagination, sorting, and combinable learnerId/courseId filters")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enrolments retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination, sort, or filter parameter",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Learner or course not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PagedResponse<EnrolmentResponse>> getEnrolments(
            @Parameter(description = "Optional filter by learner ID")
            @RequestParam(required = false) @Positive(message = "Learner ID must be positive") Long learnerId,
            @Parameter(description = "Optional filter by course ID")
            @RequestParam(required = false) @Positive(message = "Course ID must be positive") Long courseId,
            @Parameter(description = "Zero-based page index", example = "0")
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page index must be 0 or greater") int page,
            @Parameter(description = "Page size (1-50)", example = "10")
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Page size must be at least 1") @Max(value = 50, message = "Page size cannot exceed 50") int size,
            @Parameter(description = "Sort field (id, status, enrolledAt)", example = "enrolledAt")
            @RequestParam(defaultValue = "enrolledAt") String sortBy,
            @Parameter(description = "Sort direction (asc or desc)", example = "desc")
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(enrolmentService.getEnrolments(learnerId, courseId, page, size, sortBy, direction));
    }

    @PatchMapping(value = "/{id}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update enrolment status (ACTIVE, COMPLETED, DROPPED)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enrolment status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error or invalid enrolment ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Enrolment not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "415", description = "Unsupported media type",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EnrolmentResponse> updateEnrolmentStatus(
            @Parameter(description = "Enrolment ID", example = "1")
            @PathVariable @Positive(message = "Enrolment ID must be positive") Long id,
            @Valid @RequestBody UpdateEnrolmentStatusRequest request) {
        return ResponseEntity.ok(enrolmentService.updateEnrolmentStatus(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete enrolment by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Enrolment deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid enrolment ID",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Enrolment not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> deleteEnrolment(
            @Parameter(description = "Enrolment ID", example = "1")
            @PathVariable @Positive(message = "Enrolment ID must be positive") Long id) {
        enrolmentService.deleteEnrolment(id);
        return ResponseEntity.noContent().build();
    }
}
