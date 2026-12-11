package dev.mercadolab.store.controller;

import dev.mercadolab.store.domain.model.User;
import dev.mercadolab.store.dto.UserFilter;
import dev.mercadolab.store.dto.request.UserRequest;
import dev.mercadolab.store.dto.response.PageResponse;
import dev.mercadolab.store.dto.response.UserDetailsResponse;
import dev.mercadolab.store.exception.BadRequestException;
import dev.mercadolab.store.service.EmailService;
import dev.mercadolab.store.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final EmailService emailService;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody UserRequest userRequest) {
        User user = userService.createUser(userRequest);
        emailService.sendRegisterPasswordEmail(user.getEmail(), user.getRole(), user.getActivationToken());
        URI location = URI.create("/api/users/" + user.getId());

        return ResponseEntity.created(location).build();
    }

    @GetMapping
    public ResponseEntity<?> list(@ModelAttribute UserFilter userFilter,
                                  @AuthenticationPrincipal UserDetails user,
                                  @PageableDefault(size = 20, sort = "id",
                                          direction = Sort.Direction.DESC) Pageable pageable) {
        Page<?> response = userService.getUsers(user.getUsername(), userFilter, pageable);

        return ResponseEntity.ok(new PageResponse<>(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> details(@PathVariable Long id, @AuthenticationPrincipal UserDetails user,
                                     @PageableDefault(size = 10, sort = "id",
                                             direction = Sort.Direction.DESC) Pageable pageable) {
        UserDetailsResponse response = userService.getUserDetails(id, user.getUsername(), pageable);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        userService.updateUser(id, request);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sellers")
    public ResponseEntity<?> listSellers() {
        List<?> response = userService.getSellers();

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> switchUser(@PathVariable Long id, @RequestBody Map<String, Boolean> request) {
        Boolean isEnabled = request.get("isEnabled");
        if (isEnabled != null) {
            userService.switchUser(id, isEnabled);
        } else {
            throw new BadRequestException("Invalid body");
        }

        return ResponseEntity.noContent().build();
    }
}

