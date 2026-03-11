package com.chakray.api;

import com.chakray.api.controller.UserController;
import com.chakray.api.model.Address;
import com.chakray.api.model.User;
import com.chakray.api.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    UserService userService;

    private User sampleUser() {
        return User.builder()
                .id("test-uuid")
                .email("user1@mail.com")
                .name("user1")
                .phone("+1 55 555 555 55")
                .taxId("AARR990101XXX")
                .createdAt("01-01-2026 00:00")
                .addresses(List.of(new Address(1, "work", "street 1", "UK")))
                .build();
    }

    @Test
    void getUsers_returns200WithList() throws Exception {
        when(userService.getUsers(null, null)).thenReturn(List.of(sampleUser()));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("user1@mail.com"));
    }

    @Test
    void getUsers_sortedByEmail_returns200() throws Exception {
        when(userService.getUsers(eq("email"), eq(null))).thenReturn(List.of(sampleUser()));

        mockMvc.perform(get("/users").param("sortedBy", "email"))
                .andExpect(status().isOk());
    }

    @Test
    void getUsers_withFilter_returns200() throws Exception {
        when(userService.getUsers(eq(null), eq("name co user"))).thenReturn(List.of(sampleUser()));

        mockMvc.perform(get("/users").param("filter", "name co user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("user1"));
    }

    @Test
    void postUser_validRequest_returns201() throws Exception {
        when(userService.createUser(any())).thenReturn(sampleUser());

        String body = """
                {
                  "email": "user1@mail.com",
                  "name": "user1",
                  "phone": "+1 55 555 555 55",
                  "password": "secret",
                  "tax_id": "AARR990101XXX"
                }
                """;

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("user1@mail.com"));
    }

    @Test
    void postUser_missingRequiredField_returns400() throws Exception {
        String body = """
                {
                  "name": "user1"
                }
                """;

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchUser_returns200() throws Exception {
        when(userService.patchUser(eq("test-uuid"), any())).thenReturn(sampleUser());

        String body = """
                { "name": "updated" }
                """;

        mockMvc.perform(patch("/users/test-uuid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    @Test
    void deleteUser_returns204() throws Exception {
        doNothing().when(userService).deleteUser("test-uuid");

        mockMvc.perform(delete("/users/test-uuid"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getUsers_passwordNotReturnedInResponse() throws Exception {
        when(userService.getUsers(null, null)).thenReturn(List.of(sampleUser()));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }
}
