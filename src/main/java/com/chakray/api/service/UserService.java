package com.chakray.api.service;

import com.chakray.api.dto.CreateUserRequest;
import com.chakray.api.dto.PatchUserRequest;
import com.chakray.api.model.Address;
import com.chakray.api.model.User;
import com.chakray.api.util.CryptoUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final ZoneId MADAGASCAR_ZONE = ZoneId.of("Indian/Antananarivo");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final CryptoUtil cryptoUtil;

    /** In-memory user store. */
    private final List<User> users = new ArrayList<>();

    @PostConstruct
    void initData() {
        String sha1Pass = "7c4a8d09ca3762af61e59520943dc26494f8941b";
        users.add(User.builder()
                .id(UUID.randomUUID().toString())
                .email("user1@mail.com")
                .name("user1")
                .phone("+1 55 555 555 55")
                .password(cryptoUtil.encrypt(sha1Pass))
                .taxId("AARR990101XXX")
                .createdAt("01-01-2026 00:00")
                .addresses(List.of(
                        new Address(1, "workaddress", "street No. 1", "UK"),
                        new Address(2, "homeaddress", "street No. 2", "AU")
                ))
                .build());

        users.add(User.builder()
                .id(UUID.randomUUID().toString())
                .email("user2@mail.com")
                .name("user2")
                .phone("+52 55 123 456 78")
                .password(cryptoUtil.encrypt(sha1Pass))
                .taxId("BBRR990202YYY")
                .createdAt("02-01-2026 00:00")
                .addresses(List.of(
                        new Address(1, "workaddress", "avenue No. 10", "MX"),
                        new Address(2, "homeaddress", "boulevard No. 5", "US")
                ))
                .build());

        users.add(User.builder()
                .id(UUID.randomUUID().toString())
                .email("user3@mail.com")
                .name("user3")
                .phone("+1 55 987 654 32")
                .password(cryptoUtil.encrypt(sha1Pass))
                .taxId("CCRR990303ZZZ")
                .createdAt("03-01-2026 00:00")
                .addresses(List.of(
                        new Address(1, "workaddress", "road No. 20", "CA"),
                        new Address(2, "homeaddress", "lane No. 8", "UK")
                ))
                .build());
    }

    // ── Queries ──────────────────────────────────────────────────────────────

    public List<User> getUsers(String sortedBy, String filter) {
        List<User> result = new ArrayList<>(users);

        if (filter != null && !filter.isBlank()) {
            result = applyFilter(result, filter);
        }
        if (sortedBy != null && !sortedBy.isBlank()) {
            result = applySort(result, sortedBy);
        }
        return result;
    }

    public Optional<User> findById(String id) {
        return users.stream().filter(u -> u.getId().equals(id)).findFirst();
    }

    // ── Mutations ────────────────────────────────────────────────────────────

    public User createUser(CreateUserRequest req) {
        if (users.stream().anyMatch(u -> u.getTaxId().equalsIgnoreCase(req.getTaxId()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "tax_id already exists");
        }
        User user = User.builder()
                .id(req.getId() != null && !req.getId().isBlank() ? req.getId() : UUID.randomUUID().toString())
                .email(req.getEmail())
                .name(req.getName())
                .phone(req.getPhone())
                .password(cryptoUtil.encrypt(req.getPassword()))
                .taxId(req.getTaxId())
                .createdAt(nowInMadagascar())
                .addresses(req.getAddresses() != null ? req.getAddresses() : List.of())
                .build();
        users.add(user);
        return user;
    }

    public User patchUser(String id, PatchUserRequest req) {
        User user = users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (req.getEmail() != null)    user.setEmail(req.getEmail());
        if (req.getName() != null)     user.setName(req.getName());
        if (req.getPhone() != null)    user.setPhone(req.getPhone());
        if (req.getPassword() != null) user.setPassword(cryptoUtil.encrypt(req.getPassword()));
        if (req.getTaxId() != null) {
            boolean conflict = users.stream()
                    .anyMatch(u -> !u.getId().equals(id) && u.getTaxId().equalsIgnoreCase(req.getTaxId()));
            if (conflict) throw new ResponseStatusException(HttpStatus.CONFLICT, "tax_id already exists");
            user.setTaxId(req.getTaxId());
        }
        if (req.getAddresses() != null) user.setAddresses(req.getAddresses());

        return user;
    }

    public void deleteUser(String id) {
        boolean removed = users.removeIf(u -> u.getId().equals(id));
        if (!removed) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }

    // ── Internal helpers ─────────────────────────────────────────────────────

    private String nowInMadagascar() {
        return LocalDateTime.now(MADAGASCAR_ZONE).format(DATE_FORMATTER);
    }

    private List<User> applyFilter(List<User> list, String filter) {
        // URL '+' decodes to space, so filter arrives as "field operator value"
        String[] parts = filter.trim().split("\\s+", 3);
        if (parts.length < 3) return list;

        String field    = parts[0].toLowerCase();
        String operator = parts[1].toLowerCase();
        String value    = parts[2];

        return list.stream()
                .filter(u -> matches(getFieldValue(u, field), operator, value))
                .collect(Collectors.toList());
    }

    private boolean matches(String fieldValue, String operator, String value) {
        if (fieldValue == null) return false;
        return switch (operator) {
            case "co" -> fieldValue.contains(value);
            case "eq" -> fieldValue.equals(value);
            case "sw" -> fieldValue.startsWith(value);
            case "ew" -> fieldValue.endsWith(value);
            default   -> false;
        };
    }

    private String getFieldValue(User u, String field) {
        return switch (field) {
            case "id"         -> u.getId();
            case "email"      -> u.getEmail();
            case "name"       -> u.getName();
            case "phone"      -> u.getPhone();
            case "tax_id"     -> u.getTaxId();
            case "created_at" -> u.getCreatedAt();
            default           -> null;
        };
    }

    private List<User> applySort(List<User> list, String sortedBy) {
        Comparator<User> cmp = switch (sortedBy.toLowerCase()) {
            case "email"      -> Comparator.comparing(User::getEmail,      Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "name"       -> Comparator.comparing(User::getName,       Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "phone"      -> Comparator.comparing(User::getPhone,      Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "tax_id"     -> Comparator.comparing(User::getTaxId,      Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "created_at" -> Comparator.comparing(User::getCreatedAt,  Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            default           -> Comparator.comparing(User::getId,         Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        };
        return list.stream().sorted(cmp).collect(Collectors.toList());
    }

    /** Exposed for auth – returns the raw encrypted password of the matching user. */
    public Optional<String> getEncryptedPassword(String taxId) {
        return users.stream()
                .filter(u -> u.getTaxId().equals(taxId))
                .map(User::getPassword)
                .findFirst();
    }
}
