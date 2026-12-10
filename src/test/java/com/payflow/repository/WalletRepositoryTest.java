package com.payflow.repository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.payflow.entity.UserEntity;
import com.payflow.entity.WalletEntity;

@DataJpaTest
@AutoConfigureTestDatabase(replace = NONE)
class WalletRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Test
    void shouldSaveAndFindWallet() {
        // TODO 1: Create a UserEntity.
        // TODO 2: Set the user's required fields.
        // TODO 3: Save the user using userRepository.
        // TODO 4: Create a WalletEntity.
        // TODO 5: Set its balance to BigDecimal.ZERO.
        // TODO 6: Associate the saved user with the wallet.
        // TODO 7: Save the wallet.
        // TODO 8: Retrieve the wallet using findById().
        // TODO 9: Assert that the wallet exists and its balance is zero.

        UserEntity userEntity = new UserEntity();

        userEntity.setUsername("Leong");
        userEntity.setEmail("jcleong88@gmail.com");
        userEntity.setPasswordHash("12345abc@");

        UserEntity savedUser = userRepository.save(userEntity);

        WalletEntity walletEntity = new WalletEntity();
        walletEntity.setBalance(BigDecimal.ZERO);
        walletEntity.setUser(savedUser);

        WalletEntity savedWallet = walletRepository.save(walletEntity);

        Optional<WalletEntity> retrievedWallet = walletRepository.findById(savedWallet.getId());

        assertTrue(retrievedWallet.isPresent());
        assertEquals(0, retrievedWallet.get().getBalance().compareTo(BigDecimal.ZERO));

    }

}