package ru.chavkin.em.springemailauth.entity.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignUpRequest(
        @Size(min = 8, max = 50, message = "Email должен содержать от 8 до 50 символов")
        @NotBlank
        @Email(message = "Email должен быть в формате user@example.com")
        String email,

        @Size(min = 8, max = 50, message = "Пароль должен содержать от 8 до 255 символов")
        String password
) {
}
