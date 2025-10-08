package ru.chavkin.em.springemailauth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.chavkin.em.springemailauth.entity.dto.request.SignInRequest;
import ru.chavkin.em.springemailauth.entity.dto.request.SignUpRequest;
import ru.chavkin.em.springemailauth.entity.dto.response.SignInResponse;
import ru.chavkin.em.springemailauth.entity.dto.response.SignUpResponse;
import ru.chavkin.em.springemailauth.exception.TokenNotFoundException;
import ru.chavkin.em.springemailauth.service.AuthenticationService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationService authenticationService;

    @Autowired
    private ObjectMapper objectMapper;

    private SignUpRequest signUpRequest;
    private SignInRequest signInRequest;
    private SignUpResponse signUpResponse;
    private SignInResponse signInResponse;

    @BeforeEach
    void setUp() {
        signUpRequest = new SignUpRequest("test@example.com", "p4$$w0rd!@#");
        signInRequest = new SignInRequest("testToken");
        signUpResponse = new SignUpResponse(1L);
        signInResponse = new SignInResponse("jwtToken");
    }

    @Test
    void signUp_ValidRequest_ReturnsCreatedStatusAndResponse() throws Exception {
        // Arrange
        when(authenticationService.signUp(any(SignUpRequest.class))).thenReturn(signUpResponse);

        // Act
        mockMvc.perform(post("/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1L));

        // Assert
        verify(authenticationService, times(1)).signUp(any(SignUpRequest.class));
    }

    @Test
    void signUp_InvalidEmail_ReturnBadRequest() throws Exception {
        // Arrange
        SignUpRequest invalidRequest = new SignUpRequest("invalid-email", "p4$$w0rd!@#");

        // Act
        mockMvc.perform(post("/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email должен быть в формате user@example.com"));

        // Assert
        verify(authenticationService, never()).signUp(any(SignUpRequest.class));
    }

    @Test
    void signUp_ShortPassword_ReturnBadRequest() throws Exception {
        // Arrange
        SignUpRequest shortPasswordRequest = new SignUpRequest("test@example.com", "short");

        // Act
        mockMvc.perform(post("/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(shortPasswordRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Пароль должен содержать не менее 8 символов"));

        // Assert
        verify(authenticationService, never()).signUp(any(SignUpRequest.class));
    }

    @Test
    void signIn_ValidRequest_ReturnsOkStatusAndJwt() throws Exception {
        // Arrange
        when(authenticationService.signIn(any(SignInRequest.class))).thenReturn(signInResponse);

        // Act
        mockMvc.perform(post("auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signInRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwtToken"));

        // Assert
        verify(authenticationService, times(1)).signIn(any(SignInRequest.class));
    }

    @Test
    void signIn_TokenNotFound_ReturnsNotFound() throws Exception {
        // Arrange
        when(authenticationService.signIn(any(SignInRequest.class)))
                .thenThrow(new TokenNotFoundException("Token not found"));

        // Act
        mockMvc.perform(post("auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signInRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Token not found"));

        // Assert
        verify(authenticationService, times(1)).signIn(any(SignInRequest.class));
    }
}