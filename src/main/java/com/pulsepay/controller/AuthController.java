package com.pulsepay.controller;

import com.pulsepay.dto.LoginRequest;
import com.pulsepay.dto.RegisterRequest;
import com.pulsepay.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginPage(HttpServletRequest request, Model model) {
        model.addAttribute("loginRequest", new LoginRequest("", ""));
        if (request.getParameter("registered") != null) {
            model.addAttribute("success", "Registration successful! Please login.");
        }
        if (request.getParameter("logout") != null) {
            model.addAttribute("success", "You have been logged out.");
        }
        if (request.getParameter("error") != null) {
            model.addAttribute("error", "Invalid email or password.");
        }
        return "pages/auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest("", "", ""));
        return "pages/auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest request,
                           BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("registerRequest", request);
            model.addAttribute("error", "Please fix validation errors.");
            return "pages/auth/register";
        }

        try {
            authService.register(request);
            return "redirect:/auth/login?registered";
        } catch (IllegalArgumentException e) {
            model.addAttribute("registerRequest", request);
            model.addAttribute("error", e.getMessage());
            return "pages/auth/register";
        }
    }
}
