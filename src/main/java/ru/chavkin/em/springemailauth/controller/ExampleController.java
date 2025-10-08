package ru.chavkin.em.springemailauth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.chavkin.em.springemailauth.service.UserService;

@RestController
@RequestMapping("/example")
@RequiredArgsConstructor
public class ExampleController {

    @GetMapping
    public String example() {
        return "This endpoint can reach only authorized users.";
    }

}
