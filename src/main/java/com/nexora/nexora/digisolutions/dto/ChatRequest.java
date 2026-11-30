package com.nexora.nexora.digisolutions.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ChatRequest(
        @NotBlank @Size(max = 2000) String message,
        @Size(max = 6) List<@Valid ChatTurn> history) {
}
