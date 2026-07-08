package com.pulsepay.service;

import com.pulsepay.dto.PaymentRequest;
import com.pulsepay.entity.Payment;
import com.pulsepay.entity.User;
import com.pulsepay.entity.enums.PaymentStatus;
import com.pulsepay.exception.PaymentException;
import com.pulsepay.repository.PaymentRepository;
import com.pulsepay.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private UserRepository userRepository;

    private PaymentService paymentService;

    private User testUser;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(paymentRepository, userRepository);
        testUser = User.builder()
                .id(1L)
                .email("test@test.com")
                .passwordHash("hash")
                .fullName("Test User")
                .balance(new BigDecimal("1000.00"))
                .build();
    }

    @Test
    void getPaymentHistoryReturnsPayments() {
        var payments = List.of(
                Payment.builder().id(1L).user(testUser).amount(new BigDecimal("50.00")).status(PaymentStatus.SUCCEEDED).stripePaymentIntentId("pi_1").build(),
                Payment.builder().id(2L).user(testUser).amount(new BigDecimal("25.00")).status(PaymentStatus.SUCCEEDED).stripePaymentIntentId("pi_2").build()
        );
        when(paymentRepository.findByUserOrderByCreatedAtDesc(testUser)).thenReturn(payments);

        var result = paymentService.getPaymentHistory(testUser);
        assertThat(result).hasSize(2);
    }

    @Test
    void getRecentPaymentsReturnsMax10() {
        when(paymentRepository.findTop10ByUserOrderByCreatedAtDesc(testUser)).thenReturn(List.of());

        var result = paymentService.getRecentPayments(testUser);
        assertThat(result).isEmpty();
    }

    @Test
    void getPaymentCountReturnsCount() {
        when(paymentRepository.countByUser(testUser)).thenReturn(5L);

        var result = paymentService.getPaymentCount(testUser);
        assertThat(result).isEqualTo(5L);
    }
}
