package com.shopmate.dto;

import jakarta.validation.constraints.*;
import com.shopmate.entity.*;

public record StatusUpdateRequest(@NotNull OrderStatus status) {
}
