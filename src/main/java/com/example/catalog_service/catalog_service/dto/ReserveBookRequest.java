package com.example.catalog_service.catalog_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReserveBookRequest(
		@NotBlank @Size(max = 100) String requestId) {
}
