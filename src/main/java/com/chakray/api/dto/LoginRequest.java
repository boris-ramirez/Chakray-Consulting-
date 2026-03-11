package com.chakray.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    /** tax_id is used as the username. */
    @NotBlank(message = "tax_id is required")
    @JsonProperty("tax_id")
    private String taxId;

    @NotBlank(message = "password is required")
    private String password;
}
