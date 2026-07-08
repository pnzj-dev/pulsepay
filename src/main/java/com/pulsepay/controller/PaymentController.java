package com.pulsepay.controller;

import com.pulsepay.dto.PaymentRequest;
import com.pulsepay.entity.Payment;
import com.pulsepay.exception.PaymentException;
import com.pulsepay.repository.UserRepository;
import com.pulsepay.service.PaymentService;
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
import starfederation.datastar.events.ExecuteScript;
import starfederation.datastar.utils.ServerSentEventGenerator;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;
    private final UserRepository userRepository;

    @GetMapping("/send")
    public String sendForm(Model model) {
        model.addAttribute("paymentRequest", new PaymentRequest(
                java.math.BigDecimal.ZERO, "", "", "", "", ""));
        return "pages/payments/send";
    }

    @PostMapping(value = "/send", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    public String processPayment(@Valid @ModelAttribute PaymentRequest request,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  HttpServletResponse response) {
        var user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        var gen = DatastarHelper.createGenerator(response);

        try {
            Payment payment = paymentService.processPayment(user, request);

            DatastarHelper.patchElementById(gen, "payment-result", """
                <div id="payment-result" class="rounded-lg bg-green-50 p-4 border border-green-200">
                    <p class="text-green-800 font-semibold">Payment Successful!</p>
                    <p class="text-green-600 text-sm">Amount: $%s | ID: %s</p>
                </div>
                """.formatted(payment.getAmount(), payment.getStripePaymentIntentId()));

            gen.send(ExecuteScript.builder()
                    .script("$balance.setValue($balance.value - " + payment.getAmount() + ")")
                    .autoRemove(true)
                    .build());

            DatastarHelper.patchElementById(gen, "send-money-form", """
                <div id="send-money-form" class="rounded-lg bg-green-50 p-4 border border-green-200">
                    <p class="text-green-800">Payment sent successfully! You can send another payment below.</p>
                    <button class="mt-3 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700"
                            data-on:click="@get('/payments/send')">
                        Send Another
                    </button>
                </div>
                """);

        } catch (PaymentException e) {
            log.error("Payment failed: {}", e.getMessage());
            DatastarHelper.patchElementById(gen, "payment-result", """
                <div id="payment-result" class="rounded-lg bg-red-50 p-4 border border-red-200">
                    <p class="text-red-800 font-semibold">Payment Failed</p>
                    <p class="text-red-600 text-sm">%s</p>
                </div>
                """.formatted(e.getMessage().replace("'", "\\'")));
        }

        return "";
    }

    @GetMapping("/history")
    public String history(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        var user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<Payment> payments = paymentService.getPaymentHistory(user);
        model.addAttribute("payments", payments);
        return "pages/payments/history";
    }

    @GetMapping(value = "/history/rows", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    public String historyRows(@AuthenticationPrincipal UserDetails userDetails,
                               HttpServletResponse response) {
        var user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        var gen = DatastarHelper.createGenerator(response);
        var payments = paymentService.getPaymentHistory(user);

        StringBuilder html = new StringBuilder();
        html.append("<tbody id=\"payment-rows\">");
        for (Payment p : payments) {
            String statusColor = p.getStatus().name().equals("SUCCEEDED") ? "text-green-700 bg-green-50" : "text-red-700 bg-red-50";
            html.append("""
                <tr class="border-b border-gray-100 hover:bg-gray-50">
                    <td class="px-4 py-3 text-sm text-gray-600">%s</td>
                    <td class="px-4 py-3 text-sm font-medium">$%.2f</td>
                    <td class="px-4 py-3"><span class="px-2 py-1 text-xs rounded-full %s">%s</span></td>
                    <td class="px-4 py-3 text-sm text-gray-600">%s</td>
                </tr>
                """.formatted(
                    p.getCreatedAt().toString().substring(0, 16).replace("T", " "),
                    p.getAmount(),
                    statusColor,
                    p.getStatus(),
                    p.getDescription() != null ? p.getDescription() : ""
                ));
        }
        html.append("</tbody>");

        DatastarHelper.patchElementById(gen, "payment-rows", html.toString());
        return "";
    }
}
