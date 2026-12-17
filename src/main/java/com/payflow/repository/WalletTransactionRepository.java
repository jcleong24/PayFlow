package com.payflow.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.payflow.entity.WalletTransactionEntity;

public interface WalletTransactionRepository extends JpaRepository<WalletTransactionEntity, Long> {

    Page<WalletTransactionEntity> findBySenderWallet_IdOrReceiverWallet_Id(Long senderWalletId, Long receiverWalletId,
            Pageable pageable);

    boolean existsByReference(String reference);
}
