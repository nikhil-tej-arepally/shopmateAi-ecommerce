package com.shopmate.service;

import com.shopmate.dto.*;
import com.shopmate.entity.*;
import com.shopmate.exception.ApiException;
import com.shopmate.mapper.UserMapper;
import com.shopmate.repository.*;
import com.shopmate.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
@Transactional
public class AuthService {

    private final UserRepository users;
    private final CartRepository carts;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final UserMapper mapper;

    public AuthService(UserRepository users, CartRepository carts, PasswordEncoder encoder,
                       JwtService jwt, UserMapper mapper) {
        this.users = users;
        this.carts = carts;
        this.encoder = encoder;
        this.jwt = jwt;
        this.mapper = mapper;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Email already registered");
        }
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(request.password()));
        users.save(user);
        Cart cart = new Cart();
        cart.setUser(user);
        carts.save(cart);
        return token(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email().trim())
                .filter(u -> u.isEnabled() && encoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));
        return token(user);
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        return mapper.toResponse(find(userId));
    }

    public UserResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = find(userId);
        user.setName(request.name().trim());
        user.setPhone(request.phone());
        user.setAddress(request.address());
        return mapper.toResponse(user);
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
    }

    private AuthResponse token(User user) {
        return new AuthResponse(jwt.create(user.getId()), "Bearer", jwt.expiresInSeconds(), mapper.toResponse(user));
    }
}
