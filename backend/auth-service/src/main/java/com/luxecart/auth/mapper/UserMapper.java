package com.luxecart.auth.mapper;

import com.luxecart.auth.dto.response.UserResponse;
import com.luxecart.auth.entity.User;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(role -> role.getName())
                .sorted()
                .toList();

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .emailVerified(user.isEmailVerified())
                .roles(roles)
                .createdAt(user.getCreatedAt())
                .build();
    }
}
