package com.shopmate.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record CompareRequest(@NotNull @Size(min = 2, max = 4) List<@NotNull Long> productIds) {
}
