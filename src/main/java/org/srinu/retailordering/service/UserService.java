
package org.srinu.retailordering.service;

import org.srinu.retailordering.dto.request.UserRequest;
import org.srinu.retailordering.dto.request.LoginRequest;
import org.srinu.retailordering.dto.response.UserResponse;
import org.srinu.retailordering.entity.User;
import org.srinu.retailordering.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // USER REGISTRATION
    public UserResponse registerUser(UserRequest request) {

        // 1. Check whether email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        // 2. Create a new User entity
        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        // 3. Hash password using BCrypt
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // 4. Assign CUSTOMER role by default
        user.setRole(User.Role.CUSTOMER);

        // 5. Enable account
        user.setEnabled(true);

        // 6. Save user in MySQL
        User savedUser = userRepository.save(user);

        // 7. Return user response
        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.isEnabled(),
                savedUser.getCreatedAt()
        );
    }

    // USER LOGIN AUTHENTICATION
    public UserResponse authenticateUser(LoginRequest request) {

        // 1. Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        // 2. Verify entered password against BCrypt hash
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // 3. Check whether account is enabled
        if (!user.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Account is disabled"
            );
        }

        // 4. Return user details
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }

    // FIND USER BY EMAIL
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // CHECK WHETHER EMAIL IS REGISTERED
    public boolean isEmailRegistered(String email) {
        return userRepository.existsByEmail(email);
    }
}
