package com.pulsepay.controller;

import com.pulsepay.entity.User;
import com.pulsepay.repository.UserRepository;
import com.pulsepay.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    @GetMapping("/")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        var user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow();
        var data = dashboardService.getDashboard(user);
        model.addAttribute("user", user);
        model.addAttribute("data", data);
        return "pages/dashboard";
    }
}
