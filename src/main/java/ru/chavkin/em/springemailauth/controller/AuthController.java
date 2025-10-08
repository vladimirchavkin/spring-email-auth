package ru.chavkin.em.springemailauth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.chavkin.em.springemailauth.entity.dto.request.SignInRequest;
import ru.chavkin.em.springemailauth.entity.dto.request.SignUpRequest;
import ru.chavkin.em.springemailauth.entity.dto.response.SignInResponse;
import ru.chavkin.em.springemailauth.entity.dto.response.SignUpResponse;
import ru.chavkin.em.springemailauth.service.AuthenticationService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/sign-up")
    public SignUpResponse signUp(@RequestBody @Valid SignUpRequest request) {
        return authenticationService.signUp(request);
    }

    @PostMapping("/sign-in")
    public SignInResponse signIn(@RequestBody @Valid SignInRequest request) {
        return authenticationService.signIn(request);
    }


}
