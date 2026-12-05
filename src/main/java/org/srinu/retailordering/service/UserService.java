
package org.srinu.retailordering.service;

import org.srinu.retailordering.dto.request.UserRequest;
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

        // 3. Hash the password using BCrypt
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // 4. Assign CUSTOMER role by default
        user.setRole(User.Role.CUSTOMER);

        // 5. Enable the account
        user.setEnabled(true);

        // 6. Save user in MySQL
        User savedUser = userRepository.save(user);

        // 7. Convert entity into response DTO
        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.isEnabled(),
                savedUser.getCreatedAt()
        );
    }

    // Find user by email
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Check whether email is registered
    public boolean isEmailRegistered(String email) {
        return userRepository.existsByEmail(email);
    }
}
