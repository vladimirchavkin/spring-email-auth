package ru.chavkin.em.springemailauth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.chavkin.em.springemailauth.entity.TokenType;
import ru.chavkin.em.springemailauth.entity.Token;
import ru.chavkin.em.springemailauth.entity.User;
import ru.chavkin.em.springemailauth.entity.dto.request.SignInRequest;
import ru.chavkin.em.springemailauth.entity.dto.request.SignUpRequest;
import ru.chavkin.em.springemailauth.entity.dto.response.SignInResponse;
import ru.chavkin.em.springemailauth.entity.dto.response.SignUpResponse;
import ru.chavkin.em.springemailauth.exception.TokenNotFoundException;
import ru.chavkin.em.springemailauth.kafka.KafkaSender;
import ru.chavkin.em.springemailauth.repository.TokenRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserService userService;

    private final TokenService tokenService;

    private final TokenRepository tokenRepository;

    private final JwtService jwtService;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final KafkaSender kafkaSender;


    public SignUpResponse signUp(SignUpRequest request) {

        String confirmToken = UUID.randomUUID().toString();


        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .build();

        userService.create(user);

        Token token = Token.builder()
                .tokenValue(confirmToken)
                .emailToken(TokenType.CONFIRM_TOKEN)
                .isActive(true)
                .user(user)
                .build();

        tokenService.create(token);

        kafkaSender.sendMessage(confirmToken, "email-confirm-token");

        return new SignUpResponse(user.getId());
    }

    public SignInResponse signIn(SignInRequest request) {

        Token token = tokenRepository
                .findByTokenValue(request.token())
                .orElseThrow(() -> new TokenNotFoundException("Token not found"));

        User user = token.getUser();

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = jwtService.generateToken(user);
        return new SignInResponse(jwt);
    }

}
