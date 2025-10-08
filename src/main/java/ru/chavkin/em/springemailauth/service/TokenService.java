package ru.chavkin.em.springemailauth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.chavkin.em.springemailauth.entity.Token;
import ru.chavkin.em.springemailauth.repository.TokenRepository;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final TokenRepository tokenRepository;

    public Token create(Token token) {
        return tokenRepository.save(token);
    }

}
