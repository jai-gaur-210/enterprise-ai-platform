package com.jai.enterprise_ai_platform.service;

import com.jai.enterprise_ai_platform.dto.UserRequest;
import com.jai.enterprise_ai_platform.entity.User;
import com.jai.enterprise_ai_platform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTests {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void findAllReturnsRepositoryUsers() {
        List<User> users = List.of(new User(), new User());
        when(userRepository.findAll()).thenReturn(users);

        assertEquals(users, userService.findAll());
    }

    @Test
    void findByIdReturnsRepositoryResult() {
        UUID id = UUID.randomUUID();
        User user = new User();
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        assertEquals(Optional.of(user), userService.findById(id));
    }

    @Test
    void saveEncodesPasswordAndSavesUser() {
        UserRequest request = new UserRequest("Ada", "ada@example.com", "password123");
        User saved = new User();
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenReturn(saved);

        assertSame(saved, userService.save(request));

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateChangesExistingUserAndEncodesPassword() {
        UUID id = UUID.randomUUID();
        User existing = new User();
        existing.setName("Before");
        existing.setEmail("before@example.com");
        when(userRepository.findById(id)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-new-password");
        when(userRepository.save(existing)).thenReturn(existing);

        Optional<User> result = userService.update(
                id,
                new UserRequest("After", "after@example.com", "new-password")
        );

        assertTrue(result.isPresent());
        assertEquals("After", existing.getName());
        assertEquals("after@example.com", existing.getEmail());
        assertEquals("encoded-new-password", existing.getPassword());
        verify(userRepository).save(existing);
    }

    @Test
    void updateReturnsEmptyForMissingUser() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertTrue(userService.update(
                id,
                new UserRequest("Ada", "ada@example.com", "password123")
        ).isEmpty());

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteExistingUserReturnsTrue() {
        UUID id = UUID.randomUUID();
        when(userRepository.existsById(id)).thenReturn(true);

        assertTrue(userService.deleteById(id));
        verify(userRepository).deleteById(id);
    }

    @Test
    void deleteMissingUserReturnsFalse() {
        UUID id = UUID.randomUUID();
        when(userRepository.existsById(id)).thenReturn(false);

        assertFalse(userService.deleteById(id));
        verify(userRepository, never()).deleteById(id);
    }
}
