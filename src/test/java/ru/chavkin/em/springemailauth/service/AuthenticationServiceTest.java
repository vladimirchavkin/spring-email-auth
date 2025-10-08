package ru.chavkin.em.springemailauth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.chavkin.em.springemailauth.entity.Token;
import ru.chavkin.em.springemailauth.entity.TokenType;
import ru.chavkin.em.springemailauth.entity.User;
import ru.chavkin.em.springemailauth.entity.dto.request.SignInRequest;
import ru.chavkin.em.springemailauth.entity.dto.request.SignUpRequest;
import ru.chavkin.em.springemailauth.entity.dto.response.SignInResponse;
import ru.chavkin.em.springemailauth.entity.dto.response.SignUpResponse;
import ru.chavkin.em.springemailauth.exception.TokenNotFoundException;
import ru.chavkin.em.springemailauth.kafka.KafkaSender;
import ru.chavkin.em.springemailauth.repository.TokenRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthenticationServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private TokenService tokenService;

    @Mock
    private TokenRepository tokenRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private KafkaSender kafkaSender;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private AuthenticationService authenticationService;

    private User testUser;
    private Token testToken;
    private SignUpRequest testSignUpRequest;
    private SignInRequest testSignInRequest;

    @BeforeEach
    void setUp() {
        // Arrange User
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("p4$$w0rd!@#")
                .build();

        // Arrange Token
        testToken = Token.builder()
                .id(1L)
                .tokenValue("testTokenValue")
                .emailToken(TokenType.CONFIRM_TOKEN)
                .isActive(true)
                .user(testUser)
                .build();

        // Arrange SignUpRequest
        testSignUpRequest = new SignUpRequest("test@example.com", "p4$$w0rd!@#");

        // Arrange SignInRequest
        testSignInRequest = new SignInRequest("testTokenValue");
    }

    @Test
    void signUp_CreatesUserAndToken_ReturnsSignUpResponse() {
        // Arrange
        when(passwordEncoder.encode("p4$$w0rd!@#")).thenReturn("encodedPassword");
        when(userService.create(any(User.class))).thenReturn(testUser);
        when(tokenService.create(any(Token.class))).thenReturn(testToken);
        doNothing().when(kafkaSender).sendMessage(anyString(), eq("email-confirm-token"));

        // Act
        SignUpResponse response = authenticationService.signUp(testSignUpRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.userId());
        verify(passwordEncoder, times(1)).encode("p4$$w0rd!@#");
        verify(userService, times(1)).create(any(User.class));
        verify(tokenService, times(1)).create(any(Token.class));
        verify(kafkaSender, times(1)).sendMessage(anyString(), eq("email-confirm-token"));
    }

    @Test
    void signIn_WhenTokenExists_AuthenticatesANdReturnsJwt() {
        // Arrange
        when(tokenRepository.findByTokenValue("testTokenValue")).thenReturn(Optional.of(testToken));
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtService.generateToken(testUser)).thenReturn("jwtToken");
        SecurityContextHolder.setContext(securityContext);
        doNothing().when(securityContext).setAuthentication(authentication);

        // Act
        SignInResponse response = authenticationService.signIn(testSignInRequest);

        // Assert
        assertNotNull(response);
        assertEquals("jwtToken", response.accessToken());
        verify(tokenRepository, times(1)).findByTokenValue("testTokenValue");
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService, times(1)).generateToken(testUser);
        verify(securityContext, times(1)).setAuthentication(authentication);
    }

    @Test
    void signIn_WhenTokenDoesNotExist_ThrowsTokenNotFoundException() {
        // Arrange
        when(tokenRepository.findByTokenValue("nonExistsToken")).thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(TokenNotFoundException.class, () ->
                authenticationService.signIn(new SignInRequest("nonExistsToken")));
        verify(tokenRepository, times(1)).findByTokenValue("nonExistsToken");
        verify(authenticationManager, never()).authenticate(any());
        verify(jwtService, never()).generateToken(any());
    }



}