package com.ecom.customerservice;

import com.ecom.customerservice.controller.AuthController;
import com.ecom.customerservice.dto.LoginRequest;
import com.ecom.customerservice.dto.RegisterRequest;
import com.ecom.customerservice.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
        import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)

class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_shouldReturnOk_andMessage() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setName("Sharmila");
        req.setEmail("a@test.com");
        req.setPassword("pass");

        doNothing().when(authService).register(any(RegisterRequest.class));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                // ResponseEntity.ok("Registered successfully") -> plain string body
                .andExpect(content().string("Registered successfully"));

        verify(authService, times(1)).register(any(RegisterRequest.class));
    }

    @Test
    void login_shouldReturnOk_andTokenInResponse() throws Exception {
        LoginRequest req = new LoginRequest("a@test.com","pass");

        when(authService.login(any(LoginRequest.class))).thenReturn("JWT_TOKEN");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                // AuthResponse(token) -> assuming JSON field name is "token"
                .andExpect(jsonPath("$.token", is("JWT_TOKEN")));

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    void login_shouldReturn500_whenServiceThrowsRuntimeException() throws Exception {
        LoginRequest req = new LoginRequest("a@test.com","wrong");

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid credentials"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid credentials"));
        ;

        verify(authService, times(1)).login(any(LoginRequest.class));
    }
}

