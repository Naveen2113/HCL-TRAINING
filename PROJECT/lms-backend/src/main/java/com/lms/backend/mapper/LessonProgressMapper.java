package com.lms.backend.mapper;

import com.lms.backend.dto.progress.ProgressResponse;
import com.lms.backend.entity.LessonProgress;
import org.springframework.stereotype.Component;

@Component
public class LessonProgressMapper {

    public ProgressResponse toResponse(LessonProgress progress) {
        return new ProgressResponse(
                progress.getId(),
                progress.getLearner().getId(),
                progress.getLearner().getName(),
                progress.getCourse().getId(),
                progress.getCourse().getTitle(),
                progress.getLesson().getId(),
                progress.getLesson().getTitle(),
                progress.isCompleted(),
                progress.getCompletedAt()
        );
    }
}
