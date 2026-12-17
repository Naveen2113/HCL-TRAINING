package com.lms.backend.mapper;

import com.lms.backend.dto.module.CreateModuleRequest;
import com.lms.backend.dto.module.ModuleResponse;
import com.lms.backend.entity.Course;
import com.lms.backend.entity.CourseModule;
import org.springframework.stereotype.Component;

@Component
public class CourseModuleMapper {

    public CourseModule toEntity(CreateModuleRequest request, Course course) {
        return new CourseModule(
                request.title().trim(),
                request.description(),
                request.moduleOrder(),
                course
        );
    }

    public ModuleResponse toResponse(CourseModule module) {
        return new ModuleResponse(
                module.getId(),
                module.getCourse().getId(),
                module.getCourse().getTitle(),
                module.getTitle(),
                module.getDescription(),
                module.getModuleOrder()
        );
    }
}
