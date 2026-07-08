package com.pulsepay.repository;

import com.pulsepay.entity.RecurringPayment;
import com.pulsepay.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecurringPaymentRepository extends JpaRepository<RecurringPayment, Long> {
    List<RecurringPayment> findByUserOrderByCreatedAtDesc(User user);
}
