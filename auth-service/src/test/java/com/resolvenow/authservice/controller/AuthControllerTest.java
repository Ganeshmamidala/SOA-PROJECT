package com.resolvenow.authservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolvenow.authservice.entity.User;
import com.resolvenow.authservice.security.JwtUtil;
import com.resolvenow.authservice.service.AuthService;

import org.springframework.context.annotation.Import;
import com.resolvenow.authservice.config.SecurityConfig;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_ShouldReturn200AndUserWithNullPassword() throws Exception {
        User input = new User("newuser", "newuser@example.com", "pass123", "ADMIN");
        User saved = new User("newuser", "newuser@example.com", "encodedPass", "USER");
        saved.setId(10L);

        when(authService.register(any(User.class))).thenReturn(saved);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("newuser"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void login_ShouldReturnToken_WhenCredentialsValid() throws Exception {
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        User user = new User("testuser", "test@example.com", "encodedPassword", "USER");
        user.setId(1L);

        when(authService.findByUsername("testuser")).thenReturn(user);
        when(authService.passwordMatches("password123", "encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("testuser", "USER", 1L)).thenReturn("mocked-jwt-token");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked-jwt-token"))
                .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    void login_ShouldReturn401_WhenPasswordInvalid() throws Exception {
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        User user = new User("testuser", "test@example.com", "encodedPassword", "USER");
        user.setId(1L);

        when(authService.findByUsername("testuser")).thenReturn(user);
        when(authService.passwordMatches("wrongpassword", "encodedPassword")).thenReturn(false);

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
