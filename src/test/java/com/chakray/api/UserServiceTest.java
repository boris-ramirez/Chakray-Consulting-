package com.chakray.api;

import com.chakray.api.dto.CreateUserRequest;
import com.chakray.api.dto.PatchUserRequest;
import com.chakray.api.model.User;
import com.chakray.api.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class UserServiceTest {

    @Autowired
    UserService userService;

    // ── GET /users ────────────────────────────────────────────────────────────

    @Test
    void getAllUsers_returnsInitialThreeUsers() {
        List<User> users = userService.getUsers(null, null);
        assertThat(users).hasSizeGreaterThanOrEqualTo(3);
    }

    @Test
    void sortedByEmail_returnsUsersInEmailOrder() {
        List<User> sorted = userService.getUsers("email", null);
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertThat(sorted.get(i).getEmail().compareToIgnoreCase(sorted.get(i + 1).getEmail()))
                    .isLessThanOrEqualTo(0);
        }
    }

    @Test
    void sortedByName_returnsUsersInNameOrder() {
        List<User> sorted = userService.getUsers("name", null);
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertThat(sorted.get(i).getName().compareToIgnoreCase(sorted.get(i + 1).getName()))
                    .isLessThanOrEqualTo(0);
        }
    }

    @Test
    void filterCo_name_returnsMatchingUsers() {
        List<User> result = userService.getUsers(null, "name co user");
        assertThat(result).isNotEmpty();
        result.forEach(u -> assertThat(u.getName()).contains("user"));
    }

    @Test
    void filterEq_taxId_returnsExactMatch() {
        List<User> result = userService.getUsers(null, "tax_id eq AARR990101XXX");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTaxId()).isEqualTo("AARR990101XXX");
    }

    @Test
    void filterSw_phone_returnsUsersStartingWith() {
        List<User> result = userService.getUsers(null, "phone sw +1");
        assertThat(result).isNotEmpty();
        result.forEach(u -> assertThat(u.getPhone()).startsWith("+1"));
    }

    @Test
    void filterEw_email_returnsUsersEndingWith() {
        List<User> result = userService.getUsers(null, "email ew mail.com");
        assertThat(result).isNotEmpty();
        result.forEach(u -> assertThat(u.getEmail()).endsWith("mail.com"));
    }

    @Test
    void filterWithInvalidOperator_returnsEmptyList() {
        List<User> result = userService.getUsers(null, "name xx user");
        assertThat(result).isEmpty();
    }

    // ── POST /users ───────────────────────────────────────────────────────────

    @Test
    void createUser_addsUserToList() {
        int before = userService.getUsers(null, null).size();

        CreateUserRequest req = new CreateUserRequest();
        req.setEmail("new@test.com");
        req.setName("newUser");
        req.setPhone("+1 55 000 000 00");
        req.setPassword("secret");
        req.setTaxId("NEWU990101AAA");

        User created = userService.createUser(req);

        assertThat(created.getId()).isNotBlank();
        assertThat(created.getEmail()).isEqualTo("new@test.com");
        assertThat(created.getCreatedAt()).isNotBlank();
        assertThat(userService.getUsers(null, null)).hasSize(before + 1);
    }

    @Test
    void createUser_duplicateTaxId_throwsConflict() {
        CreateUserRequest req = new CreateUserRequest();
        req.setEmail("dup@test.com");
        req.setName("dup");
        req.setPhone("+1 55 111 111 11");
        req.setPassword("secret");
        req.setTaxId("AARR990101XXX"); // already exists

        assertThatThrownBy(() -> userService.createUser(req))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    // ── PATCH /users/{id} ─────────────────────────────────────────────────────

    @Test
    void patchUser_updatesOnlyProvidedFields() {
        List<User> all = userService.getUsers(null, null);
        User target = all.get(0);
        String originalEmail = target.getEmail();

        PatchUserRequest req = new PatchUserRequest();
        req.setName("updatedName");

        User updated = userService.patchUser(target.getId(), req);
        assertThat(updated.getName()).isEqualTo("updatedName");
        assertThat(updated.getEmail()).isEqualTo(originalEmail); // unchanged
    }

    @Test
    void patchUser_notFound_throwsNotFound() {
        PatchUserRequest req = new PatchUserRequest();
        req.setName("x");
        assertThatThrownBy(() -> userService.patchUser("nonexistent-id", req))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ── DELETE /users/{id} ────────────────────────────────────────────────────

    @Test
    void deleteUser_removesUserFromList() {
        // Create a disposable user
        CreateUserRequest req = new CreateUserRequest();
        req.setEmail("delete@test.com");
        req.setName("toDelete");
        req.setPhone("+1 55 222 222 22");
        req.setPassword("secret");
        req.setTaxId("DELU990101BBB");
        User created = userService.createUser(req);

        int before = userService.getUsers(null, null).size();
        userService.deleteUser(created.getId());
        assertThat(userService.getUsers(null, null)).hasSize(before - 1);
    }

    @Test
    void deleteUser_notFound_throwsNotFound() {
        assertThatThrownBy(() -> userService.deleteUser("nonexistent-id"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
