package com.foodbridge.consumer.controller;

import com.foodbridge.consumer.client.DonationClient;
import com.foodbridge.consumer.stub.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/donations")
public class DonationController {
    private final DonationClient client;

    public DonationController(DonationClient client) {
        this.client = client;
    }

    @PostMapping
    public Object publish(@RequestBody PublishDonationRequest request, HttpSession session) {
        request.setDonorName(requireRole(session, "DONOR"));
        return client.call(request);
    }

    @GetMapping
    public Object available() {
        return client.call(new GetAvailableDonationsRequest());
    }

    @PostMapping("/reserve")
    public Object reserve(@RequestBody ReserveDonationRequest request, HttpSession session) {
        request.setCharityName(requireRole(session, "CHARITY"));
        return client.call(request);
    }

    private String requireRole(HttpSession session, String role) {
        Object current = session.getAttribute("role");
        if (current == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
        if (!role.equals(current)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Role required: " + role);
        return (String) session.getAttribute("name");
    }
}
