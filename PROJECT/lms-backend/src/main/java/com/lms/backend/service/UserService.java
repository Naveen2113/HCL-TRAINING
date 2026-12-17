package com.lms.backend.service;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.user.CreateUserRequest;
import com.lms.backend.dto.user.PatchUserRequest;
import com.lms.backend.dto.user.UpdateUserRequest;
import com.lms.backend.dto.user.UserResponse;
import com.lms.backend.entity.AppUser;
import com.lms.backend.entity.enums.UserRole;
import com.lms.backend.exception.DuplicateResourceException;
import com.lms.backend.exception.InvalidOperationException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.UserMapper;
import com.lms.backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "email", "role", "createdAt");

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PaginationUtils paginationUtils;

    public UserService(UserRepository userRepository, UserMapper userMapper, PaginationUtils paginationUtils) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.paginationUtils = paginationUtils;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("A user with email '" + normalizedEmail + "' already exists");
        }
        AppUser savedUser = userRepository.save(userMapper.toEntity(request));
        return userMapper.toResponse(savedUser);
    }

    public UserResponse getUserById(Long id) {
        AppUser user = findUserEntity(id);
        return userMapper.toResponse(user);
    }

    public PagedResponse<UserResponse> getUsers(UserRole role, int page, int size, String sortBy, String direction) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);
        Page<AppUser> userPage = (role != null)
                ? userRepository.findByRole(role, pageable)
                : userRepository.findAll(pageable);
        return PagedResponse.from(userPage.map(userMapper::toResponse), sortBy, direction);
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        AppUser user = findUserEntity(id);
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
            throw new DuplicateResourceException("A user with email '" + normalizedEmail + "' already exists");
        }
        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);
        user.setRole(request.role());
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse patchUser(Long id, PatchUserRequest request) {
        AppUser user = findUserEntity(id);
        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new InvalidOperationException("User name cannot be blank");
            }
            user.setName(request.name().trim());
        }
        if (request.email() != null) {
            if (request.email().isBlank()) {
                throw new InvalidOperationException("Email cannot be blank");
            }
            String normalizedEmail = request.email().trim().toLowerCase();
            if (userRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
                throw new DuplicateResourceException("A user with email '" + normalizedEmail + "' already exists");
            }
            user.setEmail(normalizedEmail);
        }
        if (request.role() != null) {
            user.setRole(request.role());
        }
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        AppUser user = findUserEntity(id);
        userRepository.delete(user);
    }

    public AppUser findUserEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }
}
