package com.lms.backend.service;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.module.CreateModuleRequest;
import com.lms.backend.dto.module.ModuleResponse;
import com.lms.backend.dto.module.PatchModuleRequest;
import com.lms.backend.dto.module.UpdateModuleRequest;
import com.lms.backend.entity.Course;
import com.lms.backend.entity.CourseModule;
import com.lms.backend.exception.InvalidOperationException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.CourseModuleMapper;
import com.lms.backend.repository.CourseModuleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class CourseModuleService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "moduleOrder");

    private final CourseModuleRepository courseModuleRepository;
    private final CourseService courseService;
    private final CourseModuleMapper courseModuleMapper;
    private final PaginationUtils paginationUtils;

    public CourseModuleService(CourseModuleRepository courseModuleRepository,
                               CourseService courseService,
                               CourseModuleMapper courseModuleMapper,
                               PaginationUtils paginationUtils) {
        this.courseModuleRepository = courseModuleRepository;
        this.courseService = courseService;
        this.courseModuleMapper = courseModuleMapper;
        this.paginationUtils = paginationUtils;
    }

    @Transactional
    public ModuleResponse createModule(CreateModuleRequest request) {
        Course course = courseService.findCourseEntity(request.courseId());
        CourseModule saved = courseModuleRepository.save(courseModuleMapper.toEntity(request, course));
        return courseModuleMapper.toResponse(saved);
    }

    public ModuleResponse getModuleById(Long id) {
        return courseModuleMapper.toResponse(findModuleEntity(id));
    }

    public PagedResponse<ModuleResponse> getModules(Long courseId, int page, int size, String sortBy, String direction) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);
        Page<CourseModule> modulePage;
        if (courseId != null) {
            courseService.findCourseEntity(courseId);
            modulePage = courseModuleRepository.findByCourseId(courseId, pageable);
        } else {
            modulePage = courseModuleRepository.findAll(pageable);
        }
        return PagedResponse.from(modulePage.map(courseModuleMapper::toResponse), sortBy, direction);
    }

    @Transactional
    public ModuleResponse updateModule(Long id, UpdateModuleRequest request) {
        CourseModule module = findModuleEntity(id);
        module.setTitle(request.title().trim());
        module.setDescription(request.description());
        module.setModuleOrder(request.moduleOrder());
        return courseModuleMapper.toResponse(courseModuleRepository.save(module));
    }

    @Transactional
    public ModuleResponse patchModule(Long id, PatchModuleRequest request) {
        CourseModule module = findModuleEntity(id);
        if (request.title() != null) {
            if (request.title().isBlank()) {
                throw new InvalidOperationException("Module title cannot be blank");
            }
            module.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            module.setDescription(request.description());
        }
        if (request.moduleOrder() != null) {
            module.setModuleOrder(request.moduleOrder());
        }
        return courseModuleMapper.toResponse(courseModuleRepository.save(module));
    }

    @Transactional
    public void deleteModule(Long id) {
        CourseModule module = findModuleEntity(id);
        courseModuleRepository.delete(module);
    }

    public CourseModule findModuleEntity(Long id) {
        return courseModuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CourseModule", "id", id));
    }
}
