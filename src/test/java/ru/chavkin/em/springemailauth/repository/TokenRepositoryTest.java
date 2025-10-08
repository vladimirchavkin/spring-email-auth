package ru.chavkin.em.springemailauth.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import ru.chavkin.em.springemailauth.entity.Token;
import ru.chavkin.em.springemailauth.entity.TokenType;
import ru.chavkin.em.springemailauth.entity.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TokenRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TokenRepository tokenRepository;

    @Test
    void findByTokenValue_WhenTokenExists_ReturnsToken() {
        // Arrange
        User user = User.builder()
                .email("test@example.com")
                .password("p4$$w0rd!@#")
                .build();
        entityManager.persistAndFlush(user);

        Token token = Token.builder()
                .user(user)
                .tokenValue("testTokenValue")
                .emailToken(TokenType.CONFIRM_TOKEN)
                .isActive(true)
                .build();
        entityManager.persistAndFlush(token);

        // Act
        Optional<Token> foundToken = tokenRepository.findByTokenValue("testTokenValue");

        // Assert
        assertTrue(foundToken.isPresent());
        assertEquals("testTokenValue", foundToken.get().getTokenValue());
        assertEquals(TokenType.CONFIRM_TOKEN, foundToken.get().getEmailToken());
        assertTrue(foundToken.get().isActive());
        assertEquals(user, foundToken.get().getUser());
    }

    @Test
    void findByTokenValue_WhenTokenDoesNotExists_ReturnsEmpty() {
        // Act
        Optional<Token> foundToken = tokenRepository.findByTokenValue("testTokenValue");

        // Assert
        assertTrue(foundToken.isEmpty());
    }


}