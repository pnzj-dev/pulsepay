package com.pulsepay.controller;

import com.pulsepay.dto.RecurringPaymentRequest;
import com.pulsepay.entity.RecurringPayment;
import com.pulsepay.entity.enums.RecurringInterval;
import com.pulsepay.exception.PaymentException;
import com.pulsepay.repository.RecurringPaymentRepository;
import com.pulsepay.repository.UserRepository;
import com.pulsepay.service.RecurringPaymentService;
import com.pulsepay.util.DatastarHelper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/recurring")
@RequiredArgsConstructor
public class RecurringPaymentController {

    private static final Logger log = LoggerFactory.getLogger(RecurringPaymentController.class);
    private final RecurringPaymentService recurringPaymentService;
    private final RecurringPaymentRepository recurringPaymentRepository;
    private final UserRepository userRepository;

    @GetMapping("/setup")
    public String setupForm(Model model) {
        model.addAttribute("request", new RecurringPaymentRequest(
                BigDecimal.ZERO, RecurringInterval.MONTHLY, "", "", "", ""));
        return "pages/recurring/setup";
    }

    @PostMapping(value = "/setup", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    public String createSubscription(@Valid @ModelAttribute RecurringPaymentRequest request,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      HttpServletResponse response) {
        var user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        var gen = DatastarHelper.createGenerator(response);

        try {
            RecurringPayment rp = recurringPaymentService.createSubscription(user, request);
            DatastarHelper.patchElementById(gen, "subscription-result", """
                <div id="subscription-result" class="rounded-lg bg-green-50 p-4 border border-green-200">
                    <p class="text-green-800 font-semibold">Subscription Created!</p>
                    <p class="text-green-600 text-sm">$%s %s — Next billing: %s</p>
                </div>
                """.formatted(rp.getAmount(), rp.getInterval().name(), rp.getNextBillingDate()));

            DatastarHelper.patchElementById(gen, "subscription-form", """
                <div id="subscription-form" class="rounded-lg bg-green-50 p-4 border border-green-200">
                    <p class="text-green-800">Subscription active! You can manage it below.</p>
                </div>
                """);

        } catch (PaymentException e) {
            log.error("Subscription failed: {}", e.getMessage());
            DatastarHelper.patchElementById(gen, "subscription-result", """
                <div id="subscription-result" class="rounded-lg bg-red-50 p-4 border border-red-200">
                    <p class="text-red-800 font-semibold">Subscription Failed</p>
                    <p class="text-red-600 text-sm">%s</p>
                </div>
                """.formatted(e.getMessage().replace("'", "\\'")));
        }

        return "";
    }

    @GetMapping("/list")
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        var user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<RecurringPayment> subscriptions = recurringPaymentService.getUserSubscriptions(user);
        model.addAttribute("subscriptions", subscriptions);
        return "pages/recurring/list";
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        var rp = recurringPaymentRepository.findById(id).orElseThrow();
        recurringPaymentService.cancelSubscription(rp);
        return "redirect:/recurring/list";
    }
}
