package com.pulsepay.service;

import com.pulsepay.dto.PaymentRequest;
import com.pulsepay.entity.Payment;
import com.pulsepay.entity.User;
import com.pulsepay.entity.enums.PaymentStatus;
import com.pulsepay.exception.PaymentException;
import com.pulsepay.repository.PaymentRepository;
import com.pulsepay.repository.UserRepository;
import com.stripe.model.PaymentIntent;
import com.stripe.model.PaymentMethod;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.PaymentMethodCreateParams;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    @Transactional
    public Payment processPayment(User user, PaymentRequest request) {
        try {
            var paymentMethod = createPaymentMethod(request);
            var paymentIntent = createPaymentIntent(request, paymentMethod.getId());
            paymentIntent = paymentIntent.confirm();

            var status = "succeeded".equals(paymentIntent.getStatus())
                    ? PaymentStatus.SUCCEEDED
                    : PaymentStatus.FAILED;

            var payment = Payment.builder()
                    .user(user)
                    .amount(request.amount())
                    .currency("usd")
                    .stripePaymentIntentId(paymentIntent.getId())
                    .status(status)
                    .description(request.description())
                    .build();

            if (status == PaymentStatus.SUCCEEDED) {
                user.setBalance(user.getBalance().subtract(request.amount()));
                userRepository.save(user);
            }

            var saved = paymentRepository.save(payment);
            log.info("Payment {} processed: {}", saved.getStripePaymentIntentId(), saved.getStatus());
            return saved;

        } catch (Exception e) {
            log.error("Payment processing failed", e);
            throw new PaymentException("Payment failed: " + e.getMessage(), e);
        }
    }

    public List<Payment> getPaymentHistory(User user) {
        return paymentRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Payment> getRecentPayments(User user) {
        return paymentRepository.findTop10ByUserOrderByCreatedAtDesc(user);
    }

    public long getPaymentCount(User user) {
        return paymentRepository.countByUser(user);
    }

    private PaymentMethod createPaymentMethod(PaymentRequest request) throws Exception {
        var params = PaymentMethodCreateParams.builder()
                .setType(PaymentMethodCreateParams.Type.CARD)
                .setCard(PaymentMethodCreateParams.Token.builder()
                        .setToken("tok_visa")
                        .build())
                .build();
        return PaymentMethod.create(params);
    }

    private PaymentIntent createPaymentIntent(PaymentRequest request, String paymentMethodId) throws Exception {
        var params = PaymentIntentCreateParams.builder()
                .setAmount(request.amount().movePointRight(2).longValue())
                .setCurrency("usd")
                .setPaymentMethod(paymentMethodId)
                .setConfirm(false)
                .setDescription("PulsePay: " + (request.description() != null ? request.description() : "Payment"))
                .build();
        return PaymentIntent.create(params);
    }
}
