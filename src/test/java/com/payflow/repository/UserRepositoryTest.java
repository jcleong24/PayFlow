package com.payflow.repository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.payflow.entity.UserEntity;

@DataJpaTest
@AutoConfigureTestDatabase(replace = NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindUser() {

        UserEntity userEntity = new UserEntity();
        userEntity.setUsername("Leong");
        userEntity.setEmail("jcleong88@gmail.com");
        userEntity.setPasswordHash("123456@abc");

        UserEntity savedUser = userRepository.save(userEntity);

        Optional<UserEntity> retrievedUser = userRepository.findById(savedUser.getId());

        assertTrue(retrievedUser.isPresent());
        assertEquals(userEntity.getUsername(), retrievedUser.get().getUsername());
        assertEquals(userEntity.getEmail(), retrievedUser.get().getEmail());
        assertEquals(userEntity.getPasswordHash(), retrievedUser.get().getPasswordHash());
    }
}
