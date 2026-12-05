
package org.srinu.retailordering.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.srinu.retailordering.dto.request.UserRequest;
import org.srinu.retailordering.dto.request.LoginRequest;
import org.srinu.retailordering.dto.response.UserResponse;
import org.srinu.retailordering.entity.User;
import org.srinu.retailordering.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private UserRequest userRequest;

    @BeforeEach
    void setUp() {
        userRequest = new UserRequest();
        userRequest.setFullName("Srinu");
        userRequest.setEmail("srinu@gmail.com");
        userRequest.setPassword("Password@123");
    }

    // REGISTRATION TESTS

    @Test
    void registerUser_Success() {

        when(userRepository.existsByEmail("srinu@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password@123"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.registerUser(userRequest);

        assertNotNull(response);
        assertEquals("Srinu", response.getFullName());
        assertEquals("srinu@gmail.com", response.getEmail());
        assertEquals(User.Role.CUSTOMER, response.getRole());
        assertTrue(response.isEnabled());

        verify(userRepository).existsByEmail("srinu@gmail.com");
        verify(passwordEncoder).encode("Password@123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_DuplicateEmail_ThrowsException() {

        when(userRepository.existsByEmail("srinu@gmail.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(userRequest)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void registerUser_PasswordIsEncoded() {

        when(userRepository.existsByEmail("srinu@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password@123"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        userService.registerUser(userRequest);

        verify(userRepository).save(argThat(user ->
                "encoded-password".equals(user.getPassword())
        ));
    }

    @Test
    void registerUser_DefaultRoleAndEnabledStatus() {

        when(userRepository.existsByEmail("srinu@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode(anyString()))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        userService.registerUser(userRequest);

        verify(userRepository).save(argThat(user ->
                user.getRole() == User.Role.CUSTOMER
                        && user.isEnabled()
        ));
    }

    // LOGIN TESTS

    private LoginRequest createLoginRequest() {

        LoginRequest request = new LoginRequest();
        request.setEmail("srinu@gmail.com");
        request.setPassword("Password@123");

        return request;
    }

    private User createExistingUser() {

        User user = new User();
        user.setFullName("Srinu");
        user.setEmail("srinu@gmail.com");
        user.setPassword("encoded-password");
        user.setRole(User.Role.CUSTOMER);
        user.setEnabled(true);

        return user;
    }

    @Test
    void authenticateUser_Success() {

        LoginRequest request = createLoginRequest();
        User user = createExistingUser();

        when(userRepository.findByEmail("srinu@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "Password@123",
                "encoded-password"
        )).thenReturn(true);

        UserResponse response = userService.authenticateUser(request);

        assertNotNull(response);
        assertEquals("Srinu", response.getFullName());
        assertEquals("srinu@gmail.com", response.getEmail());
        assertEquals(User.Role.CUSTOMER, response.getRole());
        assertTrue(response.isEnabled());

        verify(userRepository).findByEmail("srinu@gmail.com");
        verify(passwordEncoder).matches(
                "Password@123",
                "encoded-password"
        );
    }

    @Test
    void authenticateUser_InvalidPassword_ThrowsException() {

        LoginRequest request = createLoginRequest();
        User user = createExistingUser();

        when(userRepository.findByEmail("srinu@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "Password@123",
                "encoded-password"
        )).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.authenticateUser(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

        verify(passwordEncoder).matches(
                "Password@123",
                "encoded-password"
        );
    }

    @Test
    void authenticateUser_UserNotFound_ThrowsException() {

        LoginRequest request = createLoginRequest();

        when(userRepository.findByEmail("srinu@gmail.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.authenticateUser(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void authenticateUser_DisabledAccount_ThrowsException() {

        LoginRequest request = createLoginRequest();
        User user = createExistingUser();
        user.setEnabled(false);

        when(userRepository.findByEmail("srinu@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "Password@123",
                "encoded-password"
        )).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.authenticateUser(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }
}
