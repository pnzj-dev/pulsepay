package com.pulsepay.repository;

import com.pulsepay.entity.Payment;
import com.pulsepay.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByUserOrderByCreatedAtDesc(User user);
    List<Payment> findTop10ByUserOrderByCreatedAtDesc(User user);
    long countByUser(User user);
}
