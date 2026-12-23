package com.payflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import com.payflow.dto.TransferRequest;
import com.payflow.entity.UserEntity;
import com.payflow.entity.WalletEntity;
import com.payflow.entity.WalletTransactionEntity;
import com.payflow.repository.UserRepository;
import com.payflow.repository.WalletRepository;
import com.payflow.repository.WalletTransactionRepository;

@SpringBootTest
class TransferServiceRollbackIntegrationTest {

    @Autowired
    private TransferService transferService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @MockitoSpyBean
    private WalletTransactionRepository transactionRepository;

    @Test
    void shouldRollbackBothWalletBalancesWhenTransactionSaveFails() {
        String suffix = UUID.randomUUID().toString();

        WalletEntity sender = createWallet("sender-" + suffix, "sender-" + suffix + "@test.local",
                new BigDecimal("500.00"));
        WalletEntity receiver = createWallet("receiver-" + suffix, "receiver-" + suffix + "@test.local",
                new BigDecimal("100.00"));

        TransferRequest request = new TransferRequest();
        request.setReceiverWalletId(receiver.getId());
        request.setAmount(new BigDecimal("50.00"));
        request.setReference("ROLLBACK-" + suffix);

        doThrow(new RuntimeException("Simulated transaction persistence failure"))
                .when(transactionRepository).save(any(WalletTransactionEntity.class));

        assertThrows(RuntimeException.class,
                () -> transferService.transfer(sender.getId(), request));

        // Re-read from the database after the service transaction has failed.
        WalletEntity senderAfterFailure = walletRepository.findById(sender.getId()).orElseThrow();
        WalletEntity receiverAfterFailure = walletRepository.findById(receiver.getId()).orElseThrow();

        assertEquals(0, senderAfterFailure.getBalance().compareTo(new BigDecimal("500.00")));
        assertEquals(0, receiverAfterFailure.getBalance().compareTo(new BigDecimal("100.00")));
    }

    private WalletEntity createWallet(String username, String email, BigDecimal balance) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash("test-only-password-hash");
        UserEntity savedUser = userRepository.saveAndFlush(user);

        WalletEntity wallet = new WalletEntity();
        wallet.setUser(savedUser);
        wallet.setBalance(balance);
        return walletRepository.saveAndFlush(wallet);
    }
}
