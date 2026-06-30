package com.example.tmp.repository;

import com.example.tmp.entity.UserEntity;
import com.example.tmp.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private UserEntity savedUser;

    @BeforeEach
    void setUp() {
        UserEntity user = new UserEntity();
        user.setUsername("john_doe");
        user.setPassword("secret");
        user.setRole(Role.ADMIN);
        savedUser = userRepository.save(user);
    }

    @Test
    void findByUsername_shouldReturnUser_whenUsernameExists() {
        Optional<UserEntity> result = userRepository.findByUsername("john_doe");

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("john_doe");
        assertThat(result.get().getId()).isEqualTo(savedUser.getId());
    }

    @Test
    void findByUsername_shouldReturnEmpty_whenUsernameDoesNotExist() {
        Optional<UserEntity> result = userRepository.findByUsername("nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    void save_shouldPersistUser() {
        UserEntity user = new UserEntity();
        user.setUsername("jane_doe");
        user.setPassword("pass");
        user.setRole(Role.ADMIN);

        UserEntity persisted = userRepository.save(user);

        assertThat(persisted.getId()).isNotNull();
        assertThat(persisted.getUsername()).isEqualTo("jane_doe");
    }

    @Test
    void deleteById_shouldRemoveUser() {
        userRepository.deleteById(savedUser.getId());

        assertThat(userRepository.findById(savedUser.getId())).isEmpty();
    }
}
