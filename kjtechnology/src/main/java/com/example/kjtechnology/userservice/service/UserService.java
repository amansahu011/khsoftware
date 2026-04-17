package com.example.kjtechnology.userservice.service;

import com.example.kjtechnology.authservice.entity.User;
import com.example.kjtechnology.authservice.dto.request.RegisterRequest;
import com.example.kjtechnology.userservice.dto.request.PatchUserRequest;
import com.example.kjtechnology.userservice.dto.request.UpdateUserRequest;
import com.example.kjtechnology.userservice.dto.response.UserResponse;

import java.util.List;
import java.util.UUID;

public interface UserService {

    // POST
    UserResponse createUser(RegisterRequest request, User loggedInUser);

    // GET
    List<UserResponse> getAllUsers(User loggedInUser);

    // GET
    UserResponse getUserById(UUID userId, User loggedInUser);

    // PUT
    UserResponse updateUser(UUID userId, UpdateUserRequest request, User loggedInUser);

    // PATCH
    UserResponse patchUser(UUID userId, PatchUserRequest request, User loggedInUser);

    // Soft delete
    UserResponse softDeleteUser(UUID userId, User loggedInUser);
}