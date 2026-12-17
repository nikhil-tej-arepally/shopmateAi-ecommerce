package com.shopmate.security;

import com.shopmate.entity.Role;

public record AuthUser(Long id, String email, Role role) {
}
