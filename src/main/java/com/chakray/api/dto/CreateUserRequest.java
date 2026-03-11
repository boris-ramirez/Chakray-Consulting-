package com.chakray.api.dto;

import com.chakray.api.model.Address;
import com.chakray.api.validation.AndresPhone;
import com.chakray.api.validation.Rfc;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateUserRequest {

    /** Optional – a UUID will be generated if omitted. */
    private String id;

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    private String email;

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "phone is required")
    @AndresPhone
    private String phone;

    @NotBlank(message = "password is required")
    private String password;

    @NotBlank(message = "tax_id is required")
    @Rfc
    @JsonProperty("tax_id")
    private String taxId;

    private List<Address> addresses;
}
