package dev.mercadolab.store.controller;

import dev.mercadolab.store.domain.model.User;
import dev.mercadolab.store.dto.request.*;
import dev.mercadolab.store.dto.response.AuthResponse;
import dev.mercadolab.store.service.AuthService;
import dev.mercadolab.store.service.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmailService emailService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.registerUser(request);
        emailService.sendActivationEmail(user.getEmail(), user.getActivationToken());
        URI location = URI.create("/api/users/" + user.getId());

        return ResponseEntity.created(location).build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.authenticateUser(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/activate")
    public ResponseEntity<?> activate(@Valid @RequestBody TokenRequest request) {
        authService.activateUser(request.token());

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> sendEmailToResetPassword(@Valid @RequestBody EmailRequest request) {
        User user = authService.resetUserPassword(request.email());
        emailService.sendSetPasswordEmail(user.getEmail(), user.getActivationToken());

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/register-password")
    public ResponseEntity<?> registerPassword(@Valid @RequestBody RegisterPasswordRequest request) {
        authService.registerUserPassword(request);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/set-password")
    public ResponseEntity<?> setPassword(@Valid @RequestBody SetPasswordRequest request) {
        authService.setUserPassword(request, null);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/profile/set-password")
    public ResponseEntity<?> setPasswordFromProfile(@AuthenticationPrincipal UserDetails user,
                                                    @Valid @RequestBody SetPasswordRequest request) {
        authService.setUserPassword(request, user.getUsername());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profile")
    public ResponseEntity<?> readUserLogged(@AuthenticationPrincipal UserDetails user) {
        var response = authService.getAuthUser(user.getUsername());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateUserLogged(@AuthenticationPrincipal UserDetails user,
                                              @Valid @RequestBody AuthUserRequest request) {
        authService.updateAuthUser(user.getUsername(), request);

        return ResponseEntity.noContent().build();
    }
}

