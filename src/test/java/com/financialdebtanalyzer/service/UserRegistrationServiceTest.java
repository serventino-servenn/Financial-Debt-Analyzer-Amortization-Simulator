package com.financialdebtanalyzer.service;

import com.financialdebtanalyzer.domain.dto.user.UserRegistrationRequest;
import com.financialdebtanalyzer.domain.dto.user.UserRegistrationResponse;
import com.financialdebtanalyzer.domain.entity.User;
import com.financialdebtanalyzer.exception.EmailAlreadyExistsException;
import com.financialdebtanalyzer.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRegistrationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserRegistrationService userRegistrationService;



    @Test
    void shouldRegisterUserSuccessfully() {

        UserRegistrationRequest request = new UserRegistrationRequest(
                "John",
                "Doe",
                "  JOHN@EXAMPLE.COM  ",
                "password123");

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    user.setCreatedAt(LocalDateTime.now());
                    return user;
                });

        UserRegistrationResponse response = userRegistrationService.registerUser(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Doe");
        assertThat(response.email()).isEqualTo("john@example.com");
        assertThat(response.createdAt()).isNotNull();

        verify(userRepository).existsByEmail("john@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        UserRegistrationRequest request = new UserRegistrationRequest(
                "John",
                "Doe",
                "john@example.com",
                "password123");

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(true);

        assertThatThrownBy(() -> userRegistrationService.registerUser(request))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessage("An account with this email already exists.");

        verify(userRepository).existsByEmail("john@example.com");
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldStoreEncodedPasswordInsteadOfRawPassword() {

        UserRegistrationRequest request = new UserRegistrationRequest(
                "John",
                "Doe",
                "john@example.com",
                "password123");

        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("bcrypt-hashed-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        userRegistrationService.registerUser(request);

        verify(userRepository).save(argThat(user -> user.getPasswordHash().equals("bcrypt-hashed-password")
                && !user.getPasswordHash().equals("password123")));
    }

}
