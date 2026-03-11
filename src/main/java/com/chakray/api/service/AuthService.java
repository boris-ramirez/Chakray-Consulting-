package com.chakray.api.service;

import com.chakray.api.dto.LoginRequest;
import com.chakray.api.dto.LoginResponse;
import com.chakray.api.model.User;
import com.chakray.api.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final CryptoUtil cryptoUtil;

    public LoginResponse login(LoginRequest request) {
        User user = userService.getUsers(null, null).stream()
                .filter(u -> u.getTaxId().equals(request.getTaxId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        String storedEncrypted = userService.getEncryptedPassword(request.getTaxId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        String storedPlain;
        try {
            storedPlain = cryptoUtil.decrypt(storedEncrypted);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Authentication error");
        }

        if (!storedPlain.equals(request.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        return LoginResponse.builder()
                .success(true)
                .message("Login successful")
                .userId(user.getId())
                .taxId(user.getTaxId())
                .name(user.getName())
                .email(user.getEmail())
                .build();
    }
}
