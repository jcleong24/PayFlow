package com.payflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payflow.entity.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

}
