package com.shopmate.dto;

import com.shopmate.entity.*;
import java.time.Instant;

public record UserResponse(Long id, String name, String email, Role role, String phone, String address, Instant createdAt) {
}
