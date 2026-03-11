package com.chakray.api.controller;

import com.chakray.api.dto.CreateUserRequest;
import com.chakray.api.dto.PatchUserRequest;
import com.chakray.api.model.User;
import com.chakray.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management endpoints")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(
        summary = "List users",
        description = "Returns users sorted and/or filtered. " +
                "sortedBy accepts: email|id|name|phone|tax_id|created_at. " +
                "filter format: <field>+<operator>+<value>  where operator is co|eq|sw|ew. " +
                "Example: /users?filter=name+co+user"
    )
    public ResponseEntity<List<User>> getUsers(
            @Parameter(description = "Field to sort by: email|id|name|phone|tax_id|created_at")
            @RequestParam(required = false) String sortedBy,
            @Parameter(description = "Filter expression, e.g. name co user (URL-encoded: name+co+user)")
            @RequestParam(required = false) String filter) {
        return ResponseEntity.ok(userService.getUsers(sortedBy, filter));
    }

    @PostMapping
    @Operation(summary = "Create user", description = "Stores a new user. tax_id must be unique.")
    public ResponseEntity<User> createUser(@Valid @RequestBody CreateUserRequest request) {
        User created = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update user", description = "Partially updates a user. Only provided fields are updated.")
    public ResponseEntity<User> patchUser(
            @PathVariable String id,
            @Valid @RequestBody PatchUserRequest request) {
        return ResponseEntity.ok(userService.patchUser(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Removes a user by id.")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
