package com.chakray.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private boolean success;
    private String message;
    @JsonProperty("user_id")
    private String userId;
    @JsonProperty("tax_id")
    private String taxId;
    private String name;
    private String email;
}
