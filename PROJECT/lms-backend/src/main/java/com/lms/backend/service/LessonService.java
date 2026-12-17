package com.lms.backend.service;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.lesson.CreateLessonRequest;
import com.lms.backend.dto.lesson.LessonResponse;
import com.lms.backend.dto.lesson.PatchLessonRequest;
import com.lms.backend.dto.lesson.UpdateLessonRequest;
import com.lms.backend.entity.CourseModule;
import com.lms.backend.entity.Lesson;
import com.lms.backend.exception.InvalidOperationException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.LessonMapper;
import com.lms.backend.repository.LessonRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class LessonService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "lessonOrder", "duration", "lessonType");

    private final LessonRepository lessonRepository;
    private final CourseModuleService courseModuleService;
    private final LessonMapper lessonMapper;
    private final PaginationUtils paginationUtils;

    public LessonService(LessonRepository lessonRepository,
                         CourseModuleService courseModuleService,
                         LessonMapper lessonMapper,
                         PaginationUtils paginationUtils) {
        this.lessonRepository = lessonRepository;
        this.courseModuleService = courseModuleService;
        this.lessonMapper = lessonMapper;
        this.paginationUtils = paginationUtils;
    }

    @Transactional
    public LessonResponse createLesson(CreateLessonRequest request) {
        CourseModule module = courseModuleService.findModuleEntity(request.moduleId());
        Lesson saved = lessonRepository.save(lessonMapper.toEntity(request, module));
        return lessonMapper.toResponse(saved);
    }

    public LessonResponse getLessonById(Long id) {
        return lessonMapper.toResponse(findLessonEntity(id));
    }

    public PagedResponse<LessonResponse> getLessons(Long moduleId, int page, int size, String sortBy, String direction) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);
        Page<Lesson> lessonPage;
        if (moduleId != null) {
            courseModuleService.findModuleEntity(moduleId);
            lessonPage = lessonRepository.findByModuleId(moduleId, pageable);
        } else {
            lessonPage = lessonRepository.findAll(pageable);
        }
        return PagedResponse.from(lessonPage.map(lessonMapper::toResponse), sortBy, direction);
    }

    @Transactional
    public LessonResponse updateLesson(Long id, UpdateLessonRequest request) {
        Lesson lesson = findLessonEntity(id);
        lesson.setTitle(request.title().trim());
        lesson.setDescription(request.description());
        lesson.setContent(request.content());
        lesson.setLessonType(request.lessonType());
        lesson.setLessonOrder(request.lessonOrder());
        lesson.setDuration(request.duration());
        return lessonMapper.toResponse(lessonRepository.save(lesson));
    }

    @Transactional
    public LessonResponse patchLesson(Long id, PatchLessonRequest request) {
        Lesson lesson = findLessonEntity(id);
        if (request.title() != null) {
            if (request.title().isBlank()) {
                throw new InvalidOperationException("Lesson title cannot be blank");
            }
            lesson.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            lesson.setDescription(request.description());
        }
        if (request.content() != null) {
            if (request.content().isBlank()) {
                throw new InvalidOperationException("Lesson content cannot be blank");
            }
            lesson.setContent(request.content());
        }
        if (request.lessonType() != null) {
            lesson.setLessonType(request.lessonType());
        }
        if (request.lessonOrder() != null) {
            lesson.setLessonOrder(request.lessonOrder());
        }
        if (request.duration() != null) {
            lesson.setDuration(request.duration());
        }
        return lessonMapper.toResponse(lessonRepository.save(lesson));
    }

    @Transactional
    public void deleteLesson(Long id) {
        Lesson lesson = findLessonEntity(id);
        lessonRepository.delete(lesson);
    }

    public Lesson findLessonEntity(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson", "id", id));
    }

    public long countLessonsByCourseId(Long courseId) {
        return lessonRepository.countLessonsByCourseId(courseId);
    }
}
