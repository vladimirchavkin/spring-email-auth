package ru.chavkin.em.springemailauth.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import ru.chavkin.em.springemailauth.entity.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByEmail_WhenUserExists_ReturnsUser() {
        // Arrange
        User user = User.builder()
                .email("test@example.com")
                .password("p4$$w0rd!@#")
                .build();
        entityManager.persistAndFlush(user);

        // Act
        Optional<User> foundUser = userRepository.findByEmail("test@example.com");

        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals("test@example.com", foundUser.get().getEmail());
        assertEquals("p4$$w0rd!@#", foundUser.get().getPassword());
    }

    @Test
    void findByEmail_WhenUserDoesNotExists_ReturnsEmpty() {
        // Act
        Optional<User> foundUser = userRepository.findByEmail("test@example.com");

        // Assert
        assertFalse(foundUser.isPresent());
    }

    @Test
    void existsByEmail_WhenUserExists_ReturnsTrue() {
        // Arrange
        User user = User.builder()
                .email("test@example.com")
                .password("p4$$w0rd!@#")
                .build();
        entityManager.persistAndFlush(user);

        // Act
        boolean exists = userRepository.existsByEmail("test@example.com");

        // Assert
        assertTrue(exists);
    }

    @Test
    void existsByEmail_WhenUserDoesNotExists_ReturnsFalse() {
        // Act
        boolean exists = userRepository.existsByEmail("test@example.com");

        // Assert
        assertFalse(exists);
    }
}