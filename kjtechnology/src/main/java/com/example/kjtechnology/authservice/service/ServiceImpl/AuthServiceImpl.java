package com.example.kjtechnology.authservice.service.ServiceImpl;

import com.example.kjtechnology.authservice.dto.request.LoginRequest;
import com.example.kjtechnology.authservice.dto.request.RegisterRequest;
import com.example.kjtechnology.authservice.dto.response.AuthResponse;
import com.example.kjtechnology.authservice.entity.Address;
import com.example.kjtechnology.authservice.entity.User;
import com.example.kjtechnology.authservice.enums.Role;
import com.example.kjtechnology.authservice.repository.UserRepository;
import com.example.kjtechnology.authservice.service.AuthService;
import com.example.kjtechnology.authservice.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;


    @Override
    public AuthResponse register(RegisterRequest request) {


        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered: " + request.getEmail());
        }


        boolean masterAdminExists = userRepository.existsByRole(Role.MASTER_ADMIN);
        if (masterAdminExists) {
            throw new RuntimeException(
                    "MASTER_ADMIN already exists. Use POST /api/v1/users with a valid JWT to create new users."
            );
        }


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

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.MASTER_ADMIN)  // Pehla banda hamesha MASTER_ADMIN
                .active(true)
                .createdBy(null)
                .address(address)
                .build();

        User savedUser = userRepository.save(user);

        String token = jwtUtil.generateToken(savedUser.getEmail(), savedUser.getRole().name());

        return AuthResponse.builder()
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .active(savedUser.isActive())
                .createdAt(savedUser.getCreatedAt())
                .accessToken(token)
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = (User) authentication.getPrincipal();

        if (!user.isActive()) {
            throw new RuntimeException("Account is deactivated. Please contact admin.");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .accessToken(token)
                .build();
    }
}

