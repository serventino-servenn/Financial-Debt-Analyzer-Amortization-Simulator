package com.financialdebtanalyzer.controller;

import com.financialdebtanalyzer.domain.dto.user.UserRegistrationRequest;
import com.financialdebtanalyzer.domain.dto.user.UserRegistrationResponse;
import com.financialdebtanalyzer.exception.EmailAlreadyExistsException;
import com.financialdebtanalyzer.service.UserRegistrationService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserRegistrationService userRegistrationService;

    @Test
    void shouldReturnCreatedWhenRegistrationIsSuccessful() throws Exception {

        UserRegistrationRequest request = new UserRegistrationRequest(
                "John",
                "Doe",
                "john@example.com",
                "password123");

        UserRegistrationResponse response = new UserRegistrationResponse(
                1L,
                "John",
                "Doe",
                "john@example.com",
                LocalDateTime.now());

        when(userRegistrationService.registerUser(any(UserRegistrationRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void shouldReturnBadRequestWhenRegistrationDataIsInvalid() throws Exception {

        UserRegistrationRequest request = new UserRegistrationRequest(
                "",
                "Doe",
                "invalid-email",
                "short");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userRegistrationService);
    }

    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {

        UserRegistrationRequest request = new UserRegistrationRequest(
                "John",
                "Doe",
                "john@example.com",
                "password123");

        doThrow(new EmailAlreadyExistsException(
                "An account with this email already exists.")).when(userRegistrationService)
                .registerUser(any(UserRegistrationRequest.class));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        verify(userRegistrationService)
                .registerUser(any(UserRegistrationRequest.class));
    }

}