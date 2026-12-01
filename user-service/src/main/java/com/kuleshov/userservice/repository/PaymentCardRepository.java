package com.kuleshov.userservice.repository;

import com.kuleshov.userservice.entity.PaymentCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface  PaymentCardRepository extends JpaRepository<PaymentCard, Long> {

    List<PaymentCard> findByUserId(Long userId);

    @Query("SELECT COUNT(p) FROM PaymentCard p WHERE p.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
}
