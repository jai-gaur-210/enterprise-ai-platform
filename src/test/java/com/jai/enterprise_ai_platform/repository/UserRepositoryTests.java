package com.jai.enterprise_ai_platform.repository;

import com.jai.enterprise_ai_platform.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTests {
    @Autowired
    private UserRepository userRepository;

    @Test
    void savePersistsGeneratedIdAndFields() {
        User user = user("Ada", "ada@example.com");

        User saved = userRepository.saveAndFlush(user);

        assertNotNull(saved.getId());
        Optional<User> found = userRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Ada", found.orElseThrow().getName());
        assertEquals("ada@example.com", found.orElseThrow().getEmail());
    }

    @Test
    void findByIdReturnsPersistedUser() {
        User saved = userRepository.saveAndFlush(user("Grace", "grace@example.com"));

        assertTrue(userRepository.findById(saved.getId()).isPresent());
    }

    @Test
    void deleteByIdRemovesPersistedUser() {
        UUID id = userRepository.saveAndFlush(user("Lin", "lin@example.com")).getId();

        userRepository.deleteById(id);
        userRepository.flush();

        assertTrue(userRepository.findById(id).isEmpty());
    }

    private static User user(String name, String email) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword("$2a$10$test-password-hash");
        return user;
    }
}
