package com.chakray.api.dto;

import com.chakray.api.model.Address;
import com.chakray.api.validation.AndresPhone;
import com.chakray.api.validation.Rfc;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import lombok.Data;

import java.util.List;

/** All fields are optional – only non-null fields will be updated. */
@Data
public class PatchUserRequest {

    @Email(message = "email must be a valid email address")
    private String email;

    private String name;

    @AndresPhone
    private String phone;

    private String password;

    @Rfc
    @JsonProperty("tax_id")
    private String taxId;

    private List<Address> addresses;
}
