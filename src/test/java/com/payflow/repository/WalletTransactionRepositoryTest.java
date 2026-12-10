package com.payflow.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.payflow.entity.UserEntity;
import com.payflow.entity.WalletEntity;
import com.payflow.entity.WalletTransactionEntity;

@DataJpaTest
@AutoConfigureTestDatabase(replace = NONE)
class WalletTransactionRepositoryTest {

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private WalletRepository walletRepository;

        @Autowired
        private WalletTransactionRepository walletTransactionRepository;

        @Test
        void shouldSaveAndFindTransaction() {
                // TODO 1: Create a UserEntity and save it.
                // TODO 2: Create two WalletEntity objects.
                // TODO 3: Set both wallet balances to BigDecimal.ZERO.
                // TODO 4: Associate each wallet with a different saved user.
                // TODO 5: Save both wallets.
                // TODO 6: Create a WalletTransactionEntity.

                UserEntity userA = new UserEntity();
                userA.setUsername("Leong");
                userA.setEmail("leong98@gmail.com");
                userA.setPasswordHash("12345@bcd");

                UserEntity savedUserA = userRepository.save(userA);

                UserEntity userB = new UserEntity();
                userB.setUsername("Milly");
                userB.setEmail("Ming98@gmail.com");
                userB.setPasswordHash("123345@bcd");

                UserEntity savedUserB = userRepository.save(userB);

                WalletEntity walletEntityA = new WalletEntity();
                walletEntityA.setBalance(BigDecimal.ZERO);

                WalletEntity walletEntityB = new WalletEntity();
                walletEntityB.setBalance(BigDecimal.ZERO);

                walletEntityA.setUser(savedUserA);
                walletEntityB.setUser(savedUserB);

                WalletEntity savedWalletA = walletRepository.save(walletEntityA);
                WalletEntity savedWalletB = walletRepository.save(walletEntityB);

                WalletTransactionEntity walletTransactionEntity = new WalletTransactionEntity();
                walletTransactionEntity.setSenderWallet(savedWalletA);
                walletTransactionEntity.setReceiverWallet(savedWalletB);

                walletTransactionEntity.setAmount(new BigDecimal("25.00"));
                walletTransactionEntity.setType("TRANSFER");
                walletTransactionEntity.setStatus("SUCCESS");
                walletTransactionEntity.setReference("TXN-TEST-001");
                walletTransactionEntity.setCreatedAt(LocalDateTime.now());

                WalletTransactionEntity savedWalletTransactionEntity = walletTransactionRepository
                                .save(walletTransactionEntity);

                Optional<WalletTransactionEntity> retrievedWalletTransaction = walletTransactionRepository
                                .findById(savedWalletTransactionEntity.getId());

                assertTrue(retrievedWalletTransaction.isPresent());
                assertEquals(0, retrievedWalletTransaction.get().getAmount().compareTo(new BigDecimal("25.00")));
                assertEquals("TXN-TEST-001", retrievedWalletTransaction.get().getReference());
                assertEquals("TRANSFER", retrievedWalletTransaction.get().getType());
                assertEquals("SUCCESS", retrievedWalletTransaction.get().getStatus());
                assertEquals(savedWalletA.getId(), retrievedWalletTransaction.get().getSenderWallet().getId());
                assertEquals(savedWalletB.getId(), retrievedWalletTransaction.get().getReceiverWallet().getId());

        }

        @Test
        void shouldFindTransactionsBySenderOrReceiverWalletId() {
                // Test implementation

                UserEntity userA = new UserEntity();
                userA.setUsername("Leong");
                userA.setEmail("leong98@gmail.com");
                userA.setPasswordHash("12345@bcd");

                UserEntity savedUserA = userRepository.save(userA);

                UserEntity userB = new UserEntity();
                userB.setUsername("Milly");
                userB.setEmail("Ming98@gmail.com");
                userB.setPasswordHash("123345@bcd");

                UserEntity savedUserB = userRepository.save(userB);

                WalletEntity walletEntityA = new WalletEntity();
                walletEntityA.setBalance(BigDecimal.ZERO);

                WalletEntity walletEntityB = new WalletEntity();
                walletEntityB.setBalance(BigDecimal.ZERO);

                walletEntityA.setUser(savedUserA);
                walletEntityB.setUser(savedUserB);

                WalletEntity savedWalletA = walletRepository.save(walletEntityA);
                WalletEntity savedWalletB = walletRepository.save(walletEntityB);

                WalletTransactionEntity walletTransactionEntity = new WalletTransactionEntity();
                walletTransactionEntity.setSenderWallet(savedWalletA);
                walletTransactionEntity.setReceiverWallet(savedWalletB);

                walletTransactionEntity.setAmount(new BigDecimal("25.00"));
                walletTransactionEntity.setType("TRANSFER");
                walletTransactionEntity.setStatus("SUCCESS");
                walletTransactionEntity.setReference("TXN-TEST-001");
                walletTransactionEntity.setCreatedAt(LocalDateTime.now());

                WalletTransactionEntity savedWalletTransactionEntity = walletTransactionRepository
                                .save(walletTransactionEntity);

                Page<WalletTransactionEntity> transaction = walletTransactionRepository
                                .findBySenderWallet_IdOrReceiverWallet_Id(savedWalletA.getId(),
                                                savedWalletA.getId(), PageRequest.of(0, 10));

                assertEquals(1, transaction.getTotalElements());
                assertEquals(1, transaction.getContent().size());
                assertEquals("TXN-TEST-001", transaction.getContent().get(0).getReference());

        }

        @Test
        void shouldFindTransactionsByReceiverWalletId() {
                // Arrange: Create users, wallets and transaction.
                // Act: Query using wallet B's ID.
                // Assert: Verify the transaction is returned.

                UserEntity userA = new UserEntity();
                userA.setUsername("Leong");
                userA.setEmail("leong98@gmail.com");
                userA.setPasswordHash("12345@bcd");

                UserEntity savedUserA = userRepository.save(userA);

                UserEntity userB = new UserEntity();
                userB.setUsername("Milly");
                userB.setEmail("Ming98@gmail.com");
                userB.setPasswordHash("123345@bcd");

                UserEntity savedUserB = userRepository.save(userB);

                WalletEntity walletEntityA = new WalletEntity();
                walletEntityA.setBalance(BigDecimal.ZERO);

                WalletEntity walletEntityB = new WalletEntity();
                walletEntityB.setBalance(BigDecimal.ZERO);

                walletEntityA.setUser(savedUserA);
                walletEntityB.setUser(savedUserB);

                WalletEntity savedWalletA = walletRepository.save(walletEntityA);
                WalletEntity savedWalletB = walletRepository.save(walletEntityB);

                WalletTransactionEntity walletTransactionEntity = new WalletTransactionEntity();
                walletTransactionEntity.setSenderWallet(savedWalletA);
                walletTransactionEntity.setReceiverWallet(savedWalletB);

                walletTransactionEntity.setAmount(new BigDecimal("25.00"));
                walletTransactionEntity.setType("TRANSFER");
                walletTransactionEntity.setStatus("SUCCESS");
                walletTransactionEntity.setReference("TXN-TEST-001");
                walletTransactionEntity.setCreatedAt(LocalDateTime.now());

                WalletTransactionEntity savedWalletTransactionEntity = walletTransactionRepository
                                .save(walletTransactionEntity);

                Page<WalletTransactionEntity> transaction = walletTransactionRepository
                                .findBySenderWallet_IdOrReceiverWallet_Id(savedWalletB.getId(),
                                                savedWalletB.getId(), PageRequest.of(0, 10));

                assertEquals(1, transaction.getTotalElements());
                assertEquals(1, transaction.getContent().size());
                assertEquals("TXN-TEST-001", transaction.getContent().get(0).getReference());
        }

        @Test
        void shouldReturnPaginationTransactionHistory() {
                UserEntity userA = new UserEntity();
                userA.setUsername("Leong");
                userA.setEmail("jcleong88@gmail.com");
                userA.setPasswordHash("12345678bbc@");

                UserEntity savedUserA = userRepository.save(userA);

                UserEntity userB = new UserEntity();
                userB.setUsername("Jimmy");
                userB.setEmail("jimmy33@gmail.com");
                userB.setPasswordHash("12345688bcd@");

                UserEntity savedUserB = userRepository.save(userB);

                WalletEntity walletEntityA = new WalletEntity();
                walletEntityA.setBalance(BigDecimal.ZERO);

                WalletEntity walletEntityB = new WalletEntity();
                walletEntityB.setBalance(BigDecimal.ZERO);

                walletEntityA.setUser(savedUserA);
                walletEntityB.setUser(savedUserB);

                WalletEntity savedWalletA = walletRepository.save(walletEntityA);
                WalletEntity savedWalletB = walletRepository.save(walletEntityB);

                WalletTransactionEntity walletTransactionEntity1 = new WalletTransactionEntity();
                walletTransactionEntity1.setSenderWallet(savedWalletA);
                walletTransactionEntity1.setReceiverWallet(savedWalletB);

                walletTransactionEntity1.setAmount(new BigDecimal("25.00"));
                walletTransactionEntity1.setType("TRANSFER");
                walletTransactionEntity1.setStatus("SUCCESS");
                walletTransactionEntity1.setReference("TXN-TEST-001");
                walletTransactionEntity1.setCreatedAt(LocalDateTime.now());

                WalletTransactionEntity walletTransactionEntity2 = new WalletTransactionEntity();
                walletTransactionEntity2.setSenderWallet(savedWalletA);
                walletTransactionEntity2.setReceiverWallet(savedWalletB);

                walletTransactionEntity2.setAmount(new BigDecimal("25.00"));
                walletTransactionEntity2.setType("TRANSFER");
                walletTransactionEntity2.setStatus("SUCCESS");
                walletTransactionEntity2.setReference("TXN-TEST-002");
                walletTransactionEntity2.setCreatedAt(LocalDateTime.now());

                WalletTransactionEntity walletTransactionEntity3 = new WalletTransactionEntity();
                walletTransactionEntity3.setSenderWallet(savedWalletA);
                walletTransactionEntity3.setReceiverWallet(savedWalletB);

                walletTransactionEntity3.setAmount(new BigDecimal("25.00"));
                walletTransactionEntity3.setType("TRANSFER");
                walletTransactionEntity3.setStatus("SUCCESS");
                walletTransactionEntity3.setReference("TXN-TEST-003");
                walletTransactionEntity3.setCreatedAt(LocalDateTime.now());

                WalletTransactionEntity walletTransactionEntity4 = new WalletTransactionEntity();
                walletTransactionEntity4.setSenderWallet(savedWalletA);
                walletTransactionEntity4.setReceiverWallet(savedWalletB);

                walletTransactionEntity4.setAmount(new BigDecimal("25.00"));
                walletTransactionEntity4.setType("TRANSFER");
                walletTransactionEntity4.setStatus("SUCCESS");
                walletTransactionEntity4.setReference("TXN-TEST-004");
                walletTransactionEntity4.setCreatedAt(LocalDateTime.now());

                walletTransactionRepository.saveAll(
                                List.of(
                                                walletTransactionEntity1,
                                                walletTransactionEntity2,
                                                walletTransactionEntity3,
                                                walletTransactionEntity4));

                Page<WalletTransactionEntity> page0 = walletTransactionRepository
                                .findBySenderWallet_IdOrReceiverWallet_Id(
                                                savedWalletA.getId(),
                                                savedWalletA.getId(),
                                                PageRequest.of(0, 2));

                assertEquals(4, page0.getTotalElements());
                assertEquals(2, page0.getContent().size());
                assertEquals(0, page0.getNumber());
                assertEquals(2, page0.getSize());
                assertEquals(2, page0.getContent().size());
                assertTrue(page0.isFirst());
                assertFalse(page0.isLast());

        }
}
