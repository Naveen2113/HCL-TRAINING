package com.lms.backend.dto.module;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to partially update selected module fields (PATCH)")
public record PatchModuleRequest(
        @Pattern(regexp = ".*\\S.*", message = "Module title cannot be blank")
        @Size(min = 1, max = 200, message = "Module title must be between 1 and 200 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @Min(value = 1, message = "Module order must be at least 1")
        @Max(value = 1000, message = "Module order cannot exceed 1000")
        Integer moduleOrder
) {
}
