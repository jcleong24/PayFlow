package com.payflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payflow.entity.WalletEntity;

public interface WalletRepository extends JpaRepository<WalletEntity, Long> {

}
