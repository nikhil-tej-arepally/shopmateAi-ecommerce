package com.shopmate.dto;

import jakarta.validation.constraints.*;

public record ProfileUpdateRequest(
        @NotBlank @Size(max = 100) String name,
        @Pattern(regexp = "^[+0-9 -]{7,20}$", message = "must be a valid phone number") String phone,
        @Size(max = 500) String address) {
}
