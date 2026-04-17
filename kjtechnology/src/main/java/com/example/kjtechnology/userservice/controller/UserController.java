package com.example.kjtechnology.userservice.controller;

import com.example.kjtechnology.authservice.dto.request.RegisterRequest;
import com.example.kjtechnology.authservice.entity.User;
import com.example.kjtechnology.userservice.dto.request.PatchUserRequest;
import com.example.kjtechnology.userservice.dto.request.UpdateUserRequest;
import com.example.kjtechnology.userservice.dto.response.UserResponse;
import com.example.kjtechnology.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody RegisterRequest request,
            @AuthenticationPrincipal User loggedInUser) {
        UserResponse response = userService.createUser(request, loggedInUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @AuthenticationPrincipal User loggedInUser) {
        List<UserResponse> users = userService.getAllUsers(loggedInUser);
        return ResponseEntity.ok(users);
    }


    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable UUID id,
            @AuthenticationPrincipal User loggedInUser) {
        UserResponse response = userService.getUserById(id, loggedInUser);
        return ResponseEntity.ok(response);
    }


    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal User loggedInUser) {
        UserResponse response = userService.updateUser(id, request, loggedInUser);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserResponse> patchUser(
            @PathVariable UUID id,
            @RequestBody PatchUserRequest request,
            @AuthenticationPrincipal User loggedInUser) {
        UserResponse response = userService.patchUser(id, request, loggedInUser);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<UserResponse> softDeleteUser(
            @PathVariable UUID id,
            @AuthenticationPrincipal User loggedInUser) {
        UserResponse response = userService.softDeleteUser(id, loggedInUser);
        return ResponseEntity.ok(response);
    }
}