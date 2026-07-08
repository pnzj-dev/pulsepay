package com.pulsepay.service;

import com.pulsepay.dto.RecurringPaymentRequest;
import com.pulsepay.entity.RecurringPayment;
import com.pulsepay.entity.User;
import com.pulsepay.entity.enums.RecurringStatus;
import com.pulsepay.exception.PaymentException;
import com.pulsepay.repository.RecurringPaymentRepository;
import com.stripe.model.*;
import com.stripe.param.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RecurringPaymentService {

    private static final Logger log = LoggerFactory.getLogger(RecurringPaymentService.class);
    private final RecurringPaymentRepository recurringPaymentRepository;

    @Transactional
    public RecurringPayment createSubscription(User user, RecurringPaymentRequest request) {
        try {
            Customer customer = findOrCreateCustomer(user);

            PaymentMethod paymentMethod = PaymentMethod.create(
                    PaymentMethodCreateParams.builder()
                            .setType(PaymentMethodCreateParams.Type.CARD)
                            .setCard(PaymentMethodCreateParams.Token.builder()
                                    .setToken("tok_visa")
                                    .build())
                            .build()
            );

            paymentMethod = paymentMethod.attach(
                    PaymentMethodAttachParams.builder()
                            .setCustomer(customer.getId())
                            .build()
            );

            CustomerUpdateParams customerUpdate = CustomerUpdateParams.builder()
                    .setInvoiceSettings(CustomerUpdateParams.InvoiceSettings.builder()
                            .setDefaultPaymentMethod(paymentMethod.getId())
                            .build())
                    .build();
            customer.update(customerUpdate);

            long intervalCount = request.interval() == com.pulsepay.entity.enums.RecurringInterval.QUARTERLY ? 3L : 1L;

            var productParams = ProductCreateParams.builder()
                    .setName("PulsePay " + request.interval().name() + " Subscription")
                    .build();
            Product product = Product.create(productParams);

            var priceParams = PriceCreateParams.builder()
                    .setCurrency("usd")
                    .setUnitAmount(request.amount().movePointRight(2).longValue())
                    .setProduct(product.getId())
                    .setRecurring(PriceCreateParams.Recurring.builder()
                            .setInterval(PriceCreateParams.Recurring.Interval.MONTH)
                            .setIntervalCount(intervalCount)
                            .build())
                    .build();
            Price price = Price.create(priceParams);

            var subParams = SubscriptionCreateParams.builder()
                    .setCustomer(customer.getId())
                    .addItem(SubscriptionCreateParams.Item.builder()
                            .setPrice(price.getId())
                            .build())
                    .setPaymentBehavior(SubscriptionCreateParams.PaymentBehavior.DEFAULT_INCOMPLETE)
                    .addExpand("latest_invoice.payment_intent")
                    .build();
            Subscription subscription = Subscription.create(subParams);

            Instant nextBilling = Instant.now()
                    .plus(intervalCount, ChronoUnit.MONTHS);

            var recurring = RecurringPayment.builder()
                    .user(user)
                    .amount(request.amount())
                    .currency("usd")
                    .interval(request.interval())
                    .stripeSubscriptionId(subscription.getId())
                    .status(RecurringStatus.ACTIVE)
                    .nextBillingDate(nextBilling)
                    .build();

            var saved = recurringPaymentRepository.save(recurring);
            log.info("Subscription created: {}", saved.getStripeSubscriptionId());
            return saved;

        } catch (Exception e) {
            log.error("Subscription creation failed", e);
            throw new PaymentException("Subscription creation failed: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void cancelSubscription(RecurringPayment recurringPayment) {
        try {
            Subscription subscription = Subscription.retrieve(recurringPayment.getStripeSubscriptionId());
            subscription.cancel();
            recurringPayment.setStatus(RecurringStatus.CANCELLED);
            recurringPaymentRepository.save(recurringPayment);
            log.info("Subscription cancelled: {}", recurringPayment.getStripeSubscriptionId());
        } catch (Exception e) {
            log.error("Subscription cancellation failed", e);
            throw new PaymentException("Failed to cancel subscription: " + e.getMessage(), e);
        }
    }

    public List<RecurringPayment> getUserSubscriptions(User user) {
        return recurringPaymentRepository.findByUserOrderByCreatedAtDesc(user);
    }

    private Customer findOrCreateCustomer(User user) throws Exception {
        Map<String, Object> searchParams = new HashMap<>();
        searchParams.put("query", "email:'" + user.getEmail() + "'");
        var customers = Customer.search(searchParams);

        if (!customers.getData().isEmpty()) {
            return customers.getData().get(0);
        }

        var createParams = CustomerCreateParams.builder()
                .setEmail(user.getEmail())
                .setName(user.getFullName())
                .build();
        return Customer.create(createParams);
    }
}
