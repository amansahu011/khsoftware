package com.example.kjtechnology.userservice.service.impl;

import com.example.kjtechnology.authservice.dto.request.RegisterRequest;
import com.example.kjtechnology.authservice.entity.Address;
import com.example.kjtechnology.authservice.entity.User;
import com.example.kjtechnology.authservice.enums.Role;
import com.example.kjtechnology.authservice.repository.UserRepository;
import com.example.kjtechnology.userservice.dto.request.PatchUserRequest;
import com.example.kjtechnology.userservice.dto.request.UpdateUserRequest;
import com.example.kjtechnology.userservice.dto.response.UserResponse;
import com.example.kjtechnology.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ==================== CREATE USER ====================
    @Override
    public UserResponse createUser(RegisterRequest request, User loggedInUser) {
        Role callerRole = loggedInUser.getRole();

        // Sirf MASTER_ADMIN, SYSTEM_ADMIN, TECH_ADMIN create kar sakte hain
        if (callerRole == Role.USER) {
            throw new RuntimeException("Access Denied: USER role cannot create users");
        }

        // SYSTEM_ADMIN aur TECH_ADMIN sirf USER role create kar sakte hain
        if ((callerRole == Role.SYSTEM_ADMIN || callerRole == Role.TECH_ADMIN)
                && request.getRole() != Role.USER) {
            throw new RuntimeException(
                    "Access Denied: " + callerRole + " can only create users with role USER"
            );
        }

        // Email duplicate check
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered: " + request.getEmail());
        }

        // Address build (optional)
        Address address = null;
        if (request.getAddressLine1() != null && !request.getAddressLine1().isBlank()) {
            address = Address.builder()
                    .addressLine1(request.getAddressLine1())
                    .addressLine2(request.getAddressLine2())
                    .city(request.getCity())
                    .state(request.getState())
                    .country(request.getCountry())
                    .pincode(request.getPincode())
                    .build();
        }

        User newUser = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(true)
                .createdBy(loggedInUser.getId())  // kaun bana raha hai track karo
                .address(address)
                .build();

        User savedUser = userRepository.save(newUser);
        return toUserResponse(savedUser);
    }

    // ==================== GET ALL ====================
    @Override
    public List<UserResponse> getAllUsers(User loggedInUser) {
        Role role = loggedInUser.getRole();

        List<User> users;

        if (role == Role.MASTER_ADMIN) {
            users = userRepository.findAll();
        } else if (role == Role.SYSTEM_ADMIN || role == Role.TECH_ADMIN) {
            users = userRepository.findByCreatedBy(loggedInUser.getId());
        } else {
            throw new RuntimeException("Access Denied: You don't have permission to view users");
        }

        return users.stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }

    // ==================== GET BY ID ====================
    @Override
    public UserResponse getUserById(UUID userId, User loggedInUser) {
        User targetUser = findUserOrThrow(userId);
        checkAccess(loggedInUser, targetUser, "view");
        return toUserResponse(targetUser);
    }

    // ==================== PUT (Full Update) ====================
    @Override
    public UserResponse updateUser(UUID userId, UpdateUserRequest request, User loggedInUser) {
        User targetUser = findUserOrThrow(userId);
        checkAccess(loggedInUser, targetUser, "update");

        if (!targetUser.getEmail().equals(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use: " + request.getEmail());
        }

        targetUser.setName(request.getName());
        targetUser.setEmail(request.getEmail());

        Address address = targetUser.getAddress();
        if (address == null) address = new Address();
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setCountry(request.getCountry());
        address.setPincode(request.getPincode());
        targetUser.setAddress(address);

        User savedUser = userRepository.save(targetUser);
        return toUserResponse(savedUser);
    }

    // ==================== PATCH (Partial Update) ====================
    @Override
    public UserResponse patchUser(UUID userId, PatchUserRequest request, User loggedInUser) {
        User targetUser = findUserOrThrow(userId);
        checkAccess(loggedInUser, targetUser, "patch");

        if (request.getName() != null && !request.getName().isBlank()) {
            targetUser.setName(request.getName());
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (!targetUser.getEmail().equals(request.getEmail())
                    && userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email already in use: " + request.getEmail());
            }
            targetUser.setEmail(request.getEmail());
        }

        Address address = targetUser.getAddress();
        if (address == null) address = new Address();

        if (request.getAddressLine1() != null) address.setAddressLine1(request.getAddressLine1());
        if (request.getAddressLine2() != null) address.setAddressLine2(request.getAddressLine2());
        if (request.getCity() != null) address.setCity(request.getCity());
        if (request.getState() != null) address.setState(request.getState());
        if (request.getCountry() != null) address.setCountry(request.getCountry());
        if (request.getPincode() != null) address.setPincode(request.getPincode());
        targetUser.setAddress(address);

        User savedUser = userRepository.save(targetUser);
        return toUserResponse(savedUser);
    }

    // ==================== SOFT DELETE ====================
    @Override
    public UserResponse softDeleteUser(UUID userId, User loggedInUser) {
        User targetUser = findUserOrThrow(userId);
        checkAccess(loggedInUser, targetUser, "delete");

        targetUser.setActive(false);
        User savedUser = userRepository.save(targetUser);
        return toUserResponse(savedUser);
    }

    // ==================== PRIVATE HELPERS ====================

    private void checkAccess(User loggedInUser, User targetUser, String action) {
        Role role = loggedInUser.getRole();

        if (role == Role.MASTER_ADMIN) return;

        if (role == Role.USER) {
            throw new RuntimeException("Access Denied: USER role cannot " + action + " any user");
        }

        if (!loggedInUser.getId().equals(targetUser.getCreatedBy())) {
            throw new RuntimeException("Access Denied: You can only " + action + " users you created");
        }
    }

    private User findUserOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    private UserResponse toUserResponse(User user) {
        UserResponse.UserResponseBuilder builder = UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .createdBy(user.getCreatedBy());

        if (user.getAddress() != null) {
            Address addr = user.getAddress();
            builder
                    .addressLine1(addr.getAddressLine1())
                    .addressLine2(addr.getAddressLine2())
                    .city(addr.getCity())
                    .state(addr.getState())
                    .country(addr.getCountry())
                    .pincode(addr.getPincode());
        }

        return builder.build();
    }
}