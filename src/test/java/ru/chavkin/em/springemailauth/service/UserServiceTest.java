package ru.chavkin.em.springemailauth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import ru.chavkin.em.springemailauth.entity.User;
import ru.chavkin.em.springemailauth.exception.UserNotFoundByEmailException;
import ru.chavkin.em.springemailauth.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Mock
    private SecurityContext securityContext;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Arrange User
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("p4$$w0rd!@#")
                .build();
    }

    @Test
    void create_WhenEmailDoesNotExists_ReturnsUser() {
        // Arrange
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        User createdUser = userService.create(testUser);

        // Assert
        assertEquals(testUser, createdUser);
        verify(userRepository, times(1)).existsByEmail("test@example.com");
        verify(userRepository, times(1)).save(testUser);


    }
    @Test
    void getUserByEmail_WhenUserExists_ReturnsUser() {
        // Подготовка: пользователь существует
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        // Действие: получаем пользователя по email
        User foundUser = userService.getUserByEmail("test@example.com");

        // Проверка: пользователь найден
        assertNotNull(foundUser, "Пользователь должен быть найден");
        assertEquals("test@example.com", foundUser.getEmail(), "Email должен совпадать");
        verify(userRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    void getUserByEmail_WhenUserNotExists_ThrowsException() {
        // Подготовка: пользователь не существует
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // Проверка: выброс исключения при отсутствии пользователя
        assertThrows(UserNotFoundByEmailException.class, () -> userService.getUserByEmail("nonexistent@example.com"),
                "Должно быть выброшено исключение UserNotFoundByEmailException");
        verify(userRepository, times(1)).findByEmail("nonexistent@example.com");
    }

    @Test
    void userDetailsService_WhenUserExists_ReturnsUserDetails() {
        // Подготовка: пользователь существует
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        // Действие: получаем UserDetailsService и вызываем его
        UserDetailsService userDetailsService = userService.userDetailsService();
        UserDetails userDetails = userDetailsService.loadUserByUsername("test@example.com");

        // Проверка: возвращается корректный UserDetails
        assertNotNull(userDetails, "UserDetails должен быть возвращен");
        assertEquals("test@example.com", userDetails.getUsername(), "Username должен совпадать с email");
        assertEquals("encodedPassword", userDetails.getPassword(), "Пароль должен совпадать");
        verify(userRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    void userDetailsService_WhenUserNotExists_ThrowsException() {
        // Подготовка: пользователь не существует
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // Действие: получаем UserDetailsService
        UserDetailsService userDetailsService = userService.userDetailsService();

        // Проверка: выброс исключения при отсутствии пользователя
        assertThrows(UserNotFoundByEmailException.class, () -> userDetailsService.loadUserByUsername("nonexistent@example.com"),
                "Должно быть выброшено исключение UserNotFoundByEmailException");
        verify(userRepository, times(1)).findByEmail("nonexistent@example.com");
    }

    @Test
    void getCurrentUser_WhenAuthenticated_ReturnsUser() {
        // Подготовка: имитируем аутентифицированного пользователя
        when(securityContext.getAuthentication()).thenReturn(mock(org.springframework.security.core.Authentication.class));
        when(securityContext.getAuthentication().getName()).thenReturn("test@example.com");
        SecurityContextHolder.setContext(securityContext);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        // Действие: получаем текущего пользователя
        User currentUser = userService.getCurrentUser();

        // Проверка: возвращается корректный пользователь
        assertNotNull(currentUser, "Текущий пользователь должен быть возвращен");
        assertEquals("test@example.com", currentUser.getEmail(), "Email должен совпадать");
        verify(userRepository, times(1)).findByEmail("test@example.com");
    }
}