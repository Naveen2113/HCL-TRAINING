package com.lms.backend.service;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.course.CourseResponse;
import com.lms.backend.dto.course.CreateCourseRequest;
import com.lms.backend.dto.course.PatchCourseRequest;
import com.lms.backend.dto.course.UpdateCourseRequest;
import com.lms.backend.entity.AppUser;
import com.lms.backend.entity.Course;
import com.lms.backend.entity.enums.UserRole;
import com.lms.backend.exception.InvalidOperationException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.CourseMapper;
import com.lms.backend.repository.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "category", "published", "createdAt");

    private final CourseRepository courseRepository;
    private final UserService userService;
    private final CourseMapper courseMapper;
    private final PaginationUtils paginationUtils;

    public CourseService(CourseRepository courseRepository,
                         UserService userService,
                         CourseMapper courseMapper,
                         PaginationUtils paginationUtils) {
        this.courseRepository = courseRepository;
        this.userService = userService;
        this.courseMapper = courseMapper;
        this.paginationUtils = paginationUtils;
    }

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {
        AppUser instructor = userService.findUserEntity(request.instructorId());
        if (instructor.getRole() != UserRole.INSTRUCTOR && instructor.getRole() != UserRole.ADMIN) {
            throw new InvalidOperationException("Only INSTRUCTOR or ADMIN users can create courses");
        }
        Course saved = courseRepository.save(courseMapper.toEntity(request, instructor));
        return courseMapper.toResponse(saved);
    }

    public CourseResponse getCourseById(Long id) {
        return courseMapper.toResponse(findCourseEntity(id));
    }

    public PagedResponse<CourseResponse> getCourses(Boolean publishedOnly, Long instructorId, String category,
                                                    int page, int size, String sortBy, String direction) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);
        Specification<Course> spec = (root, query, cb) -> cb.conjunction();

        if (instructorId != null) {
            userService.findUserEntity(instructorId);
            spec = spec.and((root, query, cb) -> cb.equal(root.get("instructor").get("id"), instructorId));
        }
        if (Boolean.TRUE.equals(publishedOnly)) {
            spec = spec.and((root, query, cb) -> cb.isTrue(root.get("published")));
        }
        if (category != null && !category.isBlank()) {
            String normalizedCategory = category.trim().toLowerCase();
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("category")), normalizedCategory));
        }

        Page<Course> coursePage = courseRepository.findAll(spec, pageable);
        return PagedResponse.from(coursePage.map(courseMapper::toResponse), sortBy, direction);
    }

    @Transactional
    public CourseResponse updateCourse(Long id, UpdateCourseRequest request) {
        Course course = findCourseEntity(id);
        course.setTitle(request.title().trim());
        course.setDescription(request.description());
        course.setCategory(request.category().trim());
        course.setPublished(request.published());
        return courseMapper.toResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse patchCourse(Long id, PatchCourseRequest request) {
        Course course = findCourseEntity(id);
        if (request.title() != null) {
            if (request.title().isBlank()) {
                throw new InvalidOperationException("Course title cannot be blank");
            }
            course.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            course.setDescription(request.description());
        }
        if (request.category() != null) {
            if (request.category().isBlank()) {
                throw new InvalidOperationException("Course category cannot be blank");
            }
            course.setCategory(request.category().trim());
        }
        if (request.published() != null) {
            course.setPublished(request.published());
        }
        return courseMapper.toResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse publishCourse(Long id) {
        Course course = findCourseEntity(id);
        course.setPublished(true);
        return courseMapper.toResponse(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourseEntity(id);
        courseRepository.delete(course);
    }

    public Course findCourseEntity(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", id));
    }
}
