package com.example.demo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.controller.AuthController;
import com.example.demo.dto.UserResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @InjectMocks
    private AuthController authController;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Test
    void registerUser_success() {

        User inputUser = new User();
        inputUser.setUsername("testuser");
        inputUser.setPassword("plainpass");

        User savedUser = new User();
        savedUser.setUserId(1L);
        savedUser.setUsername("testuser");
        savedUser.setPassword("hashedpass");
        savedUser.setRole("PASSENGER");

        when(passwordEncoder.encode("plainpass")).thenReturn("hashedpass");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = authController.register(inputUser);

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("testuser", response.getUsername());
        assertEquals("PASSENGER", response.getRole());

        verify(passwordEncoder, times(1)).encode("plainpass");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void login_success() {

        User loginRequest = new User();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password");

        User dbUser = new User();
        dbUser.setUserId(1L);
        dbUser.setUsername("testuser");
        dbUser.setPassword("hashedpass");
        dbUser.setRole("PASSENGER");

        when(userRepository.findByUsername("testuser")).thenReturn(dbUser);
        when(passwordEncoder.matches("password", "hashedpass")).thenReturn(true);

        when(jwtUtil.generateToken(anyLong(), anyString(), anyString()))
                .thenReturn("jwt-token");

        Map<String, String> response = authController.login(loginRequest);

        assertNotNull(response);
        assertEquals("jwt-token", response.get("token"));
    }

    @Test
    void login_invalidUsername() {

        User loginRequest = new User();
        loginRequest.setUsername("unknown");
        loginRequest.setPassword("password");

        when(userRepository.findByUsername("unknown")).thenReturn(null);

        RuntimeException exception =
                assertThrows(RuntimeException.class,
                        () -> authController.login(loginRequest));

        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    void login_invalidPassword() {

        User loginRequest = new User();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("wrongpass");

        User dbUser = new User();
        dbUser.setUserId(1L);
        dbUser.setUsername("testuser");
        dbUser.setPassword("hashedpass");
        dbUser.setRole("PASSENGER");

        when(userRepository.findByUsername("testuser")).thenReturn(dbUser);
        when(passwordEncoder.matches("wrongpass", "hashedpass")).thenReturn(false);

        RuntimeException exception =
                assertThrows(RuntimeException.class,
                        () -> authController.login(loginRequest));

        assertEquals("Invalid credentials", exception.getMessage());
    }
}