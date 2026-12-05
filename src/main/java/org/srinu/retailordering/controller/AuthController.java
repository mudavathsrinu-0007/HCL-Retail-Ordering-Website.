
package org.srinu.retailordering.controller;

import jakarta.validation.Valid;

import org.srinu.retailordering.dto.request.UserRequest;
import org.srinu.retailordering.dto.request.LoginRequest;
import org.srinu.retailordering.dto.response.UserResponse;
import org.srinu.retailordering.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    // Constructor injection
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // CUSTOMER REGISTRATION API (SIGN UP)
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody UserRequest request) {

        UserResponse response = userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // CUSTOMER LOGIN API (SIGN IN)
    @PostMapping("/login")
    public ResponseEntity<UserResponse> loginUser(
            @Valid @RequestBody LoginRequest request) {

        UserResponse response =
                userService.authenticateUser(request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
