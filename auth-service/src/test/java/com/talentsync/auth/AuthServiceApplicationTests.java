package com.talentsync.auth;

import com.talentsync.auth.controller.AuthController;
import com.talentsync.auth.entity.User;
import com.talentsync.auth.repository.UserRepository;
import com.talentsync.auth.service.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthController authController;

    @Test
    void registerShouldSaveNewUserWithEncodedPassword() {
        User user = new User();
        user.setFullName("Alice HR");
        user.setEmail("alice@corp.com");
        user.setPassword("plain123");
        user.setRole("recruiter");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail("alice@corp.com");
        savedUser.setRole("RECRUITER");

        when(userRepository.findByEmail("alice@corp.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plain123")).thenReturn("hashed123");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        ResponseEntity<?> response = authController.register(user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(passwordEncoder, times(1)).encode("plain123");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        User existing = new User();
        existing.setEmail("alice@corp.com");

        when(userRepository.findByEmail("alice@corp.com")).thenReturn(Optional.of(existing));

        ResponseEntity<?> response = authController.register(existing);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginShouldReturnJwtTokenWhenCredentialsAreValid() {
        User user = new User();
        user.setId(1L);
        user.setEmail("alice@corp.com");
        user.setPassword("hashed123");
        user.setRole("RECRUITER");

        when(userRepository.findByEmail("alice@corp.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("plain123", "hashed123")).thenReturn(true);
        when(jwtService.generateToken(1L, "alice@corp.com", "RECRUITER")).thenReturn("mock.jwt.token");

        ResponseEntity<?> response = authController.login(Map.of("email", "alice@corp.com", "password", "plain123"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("mock.jwt.token", body.get("token"));
    }
}
