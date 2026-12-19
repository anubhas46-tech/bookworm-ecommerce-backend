package com.capstone.ecommerce.repository;

import com.capstone.ecommerce.entity.GiftPointAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GiftPointRepository extends JpaRepository<GiftPointAccount, Long> {
    Optional<GiftPointAccount> findByUserId(Long userId);
}
