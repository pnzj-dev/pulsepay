package com.pulsepay.service;

import com.pulsepay.entity.Payment;
import com.pulsepay.entity.RecurringPayment;
import com.pulsepay.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PaymentService paymentService;
    private final RecurringPaymentService recurringPaymentService;

    public DashboardData getDashboard(User user) {
        List<Payment> recentPayments = paymentService.getRecentPayments(user);
        List<RecurringPayment> subscriptions = recurringPaymentService.getUserSubscriptions(user);
        long totalPayments = paymentService.getPaymentCount(user);

        return new DashboardData(
                user.getBalance(),
                totalPayments,
                subscriptions.size(),
                recentPayments,
                subscriptions
        );
    }

    public record DashboardData(
            java.math.BigDecimal balance,
            long totalPayments,
            int activeSubscriptions,
            List<Payment> recentPayments,
            List<RecurringPayment> subscriptions
    ) {}
}
