package com.lms.backend.dto.module;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to fully update a course module (PUT)")
public record UpdateModuleRequest(
        @NotBlank(message = "Module title cannot be empty")
        @Size(max = 200, message = "Module title cannot exceed 200 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @NotNull(message = "Module order is required")
        @Min(value = 1, message = "Module order must be at least 1")
        @Max(value = 1000, message = "Module order cannot exceed 1000")
        Integer moduleOrder
) {
}
