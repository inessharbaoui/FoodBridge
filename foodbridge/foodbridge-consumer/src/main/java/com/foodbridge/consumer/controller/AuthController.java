package com.foodbridge.consumer.controller;

import java.util.Map;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import com.foodbridge.consumer.client.DonationClient;
import com.foodbridge.consumer.stub.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final DonationClient client;

    public AuthController(DonationClient client) {
        this.client = client;
    }

    @PostMapping("/register")
    public Object register(@RequestBody RegisterUserRequest request) {
        return client.call(request);
    }

    @PostMapping("/login")
    public Object login(@RequestBody AuthenticateUserRequest request, HttpServletRequest http) {
        AuthenticateUserResponse response = (AuthenticateUserResponse) client.call(request);
        http.getSession(true);
        http.changeSessionId();
        http.getSession().setAttribute("name", response.getUser().getFullName());
        http.getSession().setAttribute("role", response.getUser().getRole());
        return response;
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest http) {
        HttpSession s = http.getSession(false);
        if (s == null || s.getAttribute("role") == null) return Map.of();
        return Map.of("name", s.getAttribute("name"), "role", s.getAttribute("role"));
    }

    @PostMapping("/logout")
    public void logout(HttpServletRequest http) {
        if (http.getSession(false) != null) http.getSession().invalidate();
    }
}
