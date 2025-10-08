package ru.chavkin.em.springemailauth.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.chavkin.em.springemailauth.service.UserService;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExampleController.class)
class ExampleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    @WithMockUser(username = "test@example.com")
    void example_WithAuthenticatedUser_ReturnsOkAndMessage() throws Exception {
        // Act
        mockMvc.perform(get("/example"))
                .andExpect(status().isOk())
                .andExpect(content().string("This endpoint can reach only authorized users."));

        // Assert
        verify(userService, never()).getCurrentUser();
    }

    @Test
    void example_WithoutAuthentication_ReturnUnauthorized() throws Exception {
        // Act
        mockMvc.perform(get("/example"))
                .andExpect(status().isUnauthorized());

        // Assert
        verify(userService, never()).getCurrentUser();
    }

}