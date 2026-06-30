package com.example.tmp.service.impl;

import com.example.tmp.config.PasswordEncoder;
import com.example.tmp.entity.UserEntity;
import com.example.tmp.enums.Role;
import com.example.tmp.payload.request.UserCreationRequest;
import com.example.tmp.payload.response.UserResponse;
import com.example.tmp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplCreateUserTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private BCryptPasswordEncoder delegateEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encoder()).thenReturn(delegateEncoder);
    }

    @Test
    @DisplayName("createUser - should save user and return correct UserResponse")
    void createUser_shouldSaveAndReturnResponse() {
        // Given
        UserCreationRequest request = new UserCreationRequest("john", "secret123", Role.ADMIN);

        UserEntity savedEntity = new UserEntity(1L, "john", "encoded_secret123", Role.ADMIN);

        when(delegateEncoder.encode("secret123")).thenReturn("encoded_secret123");
        when(repository.save(any(UserEntity.class))).thenReturn(savedEntity);

        // When
        UserResponse response = userService.createUser(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.username()).isEqualTo("john");
        assertThat(response.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    @DisplayName("createUser - should encode the password before saving")
    void createUser_shouldEncodePassword() {
        // Given
        UserCreationRequest request = new UserCreationRequest("jane", "plainPassword", Role.STAFF);

        UserEntity savedEntity = new UserEntity(2L, "jane", "encodedPassword", Role.STAFF);

        when(delegateEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(repository.save(any(UserEntity.class))).thenReturn(savedEntity);

        // When
        userService.createUser(request);

        // Then
        verify(delegateEncoder, times(1)).encode("plainPassword");
    }

    @Test
    @DisplayName("createUser - should call repository.save exactly once")
    void createUser_shouldSaveExactlyOnce() {
        // Given
        UserCreationRequest request = new UserCreationRequest("alice", "pass", Role.STAFF);

        UserEntity savedEntity = new UserEntity(3L, "alice", "encodedPass", Role.STAFF);

        when(delegateEncoder.encode(anyString())).thenReturn("encodedPass");
        when(repository.save(any(UserEntity.class))).thenReturn(savedEntity);

        // When
        userService.createUser(request);

        // Then
        verify(repository, times(1)).save(any(UserEntity.class));
    }

    @Test
    @DisplayName("createUser - should map all fields from request to entity before saving")
    void createUser_shouldMapAllFieldsFromRequest() {
        // Given
        UserCreationRequest request = new UserCreationRequest("bob", "password", Role.STAFF);

        UserEntity savedEntity = new UserEntity(4L, "bob", "encodedPassword", Role.STAFF);

        when(delegateEncoder.encode("password")).thenReturn("encodedPassword");
        when(repository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity entity = invocation.getArgument(0);
            // Verify the entity was properly populated before saving
            assertThat(entity.getUsername()).isEqualTo("bob");
            assertThat(entity.getPassword()).isEqualTo("encodedPassword");
            assertThat(entity.getRole()).isEqualTo(Role.STAFF);
            return savedEntity;
        });

        // When
        userService.createUser(request);
    }

    @Test
    @DisplayName("createUser - response id should come from the saved entity, not the request")
    void createUser_responseShouldReflectSavedEntityId() {
        // Given
        UserCreationRequest request = new UserCreationRequest("carol", "pass", Role.ADMIN);

        Long generatedId = 99L;
        UserEntity savedEntity = new UserEntity(generatedId, "carol", "encodedPass", Role.ADMIN);

        when(delegateEncoder.encode(anyString())).thenReturn("encodedPass");
        when(repository.save(any(UserEntity.class))).thenReturn(savedEntity);

        // When
        UserResponse response = userService.createUser(request);

        // Then
        assertThat(response.id()).isEqualTo(generatedId);
    }
}
