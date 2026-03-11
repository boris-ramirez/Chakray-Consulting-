package com.chakray.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private String id;
    private String email;
    private String name;
    private String phone;

    /** Stored as AES-256 encrypted, never returned in API responses. */
    @JsonIgnore
    private String password;

    @JsonProperty("tax_id")
    private String taxId;

    @JsonProperty("created_at")
    private String createdAt;

    private List<Address> addresses;
}
