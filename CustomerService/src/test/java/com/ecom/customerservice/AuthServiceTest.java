package com.ecom.customerservice;

import com.ecom.customerservice.dto.LoginRequest;
import com.ecom.customerservice.dto.RegisterRequest;
import com.ecom.customerservice.entity.User;
import com.ecom.customerservice.repository.UserRepository;
import com.ecom.customerservice.security.JwtUtil;
import com.ecom.customerservice.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setup() {
        // @InjectMocks handles creation; keeping setup for clarity if you want extra init later.
    }

    @Test
    void register_shouldSaveUser_whenEmailNotExists() {
        RegisterRequest req = new RegisterRequest();
        req.setName("Sharmila");
        req.setEmail("a@test.com");
        req.setPassword("pass");

        when(userRepository.existsByEmail("a@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("ENC_PASS");

        authService.register(req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(captor.capture());

        User saved = captor.getValue();
        assertEquals("Sharmila", saved.getName());
        assertEquals("a@test.com", saved.getEmail());
        assertEquals("ENC_PASS", saved.getPasswordHash());
        assertEquals("ROLE_USER", saved.getRole());

        verify(passwordEncoder, times(1)).encode("pass");
        verify(userRepository, times(1)).existsByEmail("a@test.com");
    }

    @Test
    void register_shouldThrow_whenEmailAlreadyExists() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("a@test.com");
        req.setPassword("pass");

        when(userRepository.existsByEmail("a@test.com")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.register(req));
        assertTrue(ex.getMessage().toLowerCase().contains("already"));

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void login_shouldReturnToken_whenCredentialsValid() {
        LoginRequest req = new LoginRequest("a@test.com","pass");

        User u = new User();
        u.setEmail("a@test.com");
        u.setPasswordHash("HASH");
        u.setRole("ROLE_USER");

        when(userRepository.findByEmail("a@test.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("pass", "HASH")).thenReturn(true);
        when(jwtUtil.generateToken("a@test.com", "ROLE_USER")).thenReturn("JWT_TOKEN");

        String token = authService.login(req);

        assertEquals("JWT_TOKEN", token);
        verify(userRepository, times(1)).findByEmail("a@test.com");
        verify(passwordEncoder, times(1)).matches("pass", "HASH");
        verify(jwtUtil, times(1)).generateToken("a@test.com", "ROLE_USER");
    }

    @Test
    void login_shouldThrow_whenUserNotFound() {
        LoginRequest req = new LoginRequest("missing@test.com","pass");

        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(req));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid"));

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }

    @Test
    void login_shouldThrow_whenPasswordMismatch() {
        LoginRequest req = new LoginRequest("a@test.com","wrong");

        User u = new User();
        u.setEmail("a@test.com");
        u.setPasswordHash("HASH");
        u.setRole("ROLE_USER");

        when(userRepository.findByEmail("a@test.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("wrong", "HASH")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(req));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid"));

        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }
}
