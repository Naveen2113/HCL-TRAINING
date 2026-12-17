package com.lms.backend.mapper;

import com.lms.backend.dto.user.CreateUserRequest;
import com.lms.backend.dto.user.UserResponse;
import com.lms.backend.entity.AppUser;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public AppUser toEntity(CreateUserRequest request) {
        return new AppUser(
                request.name().trim(),
                request.email().trim().toLowerCase(),
                request.password(),
                request.role()
        );
    }

    public UserResponse toResponse(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
