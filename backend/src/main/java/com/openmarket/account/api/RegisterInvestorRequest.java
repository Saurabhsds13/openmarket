package com.openmarket.account.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for registering an investor. Bean Validation rejects bad input before any business code runs.
 * Use fictional data only: never enter a real person's details.
 */
public record RegisterInvestorRequest(
        @Schema(example = "Asha Rao", description = "Fictional full name")
        @NotBlank @Size(max = 100) String fullName,

        @Schema(example = "asha@example.com", description = "Fictional email address")
        @NotBlank @Email @Size(max = 254) String email) {
}
