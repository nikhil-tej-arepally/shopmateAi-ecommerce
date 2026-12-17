package com.shopmate.mapper;

import com.shopmate.dto.*;
import com.shopmate.entity.*;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getPhone(), u.getAddress(), u.getCreatedAt());
    }
}
