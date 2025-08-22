package com.skillspark.backend.controller;

import com.skillspark.backend.model.Payment;
import com.skillspark.backend.repository.PaymentRepository;
import com.skillspark.backend.dto.PaymentRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    // You should inject your membershipService if you use one to activate membership.
    // @Autowired
    // private MembershipService membershipService;

    @PostMapping("/fakePayment")
    public ResponseEntity<?> fakePayment(@RequestBody PaymentRequest request, Authentication authentication) {
        // Get user ID from JWT principal (adapt below as per your setup)
        Long userIdLong = getUserIdFromAuthentication(authentication); // Implement as needed

        Payment payment = new Payment();
        Integer userId = userIdLong != null ? userIdLong.intValue() : null;
        payment.setUserId(userId); // Now works!
        payment.setMembershipPlan(request.getMembershipPlan());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentDetails(request.getPaymentDetails());  // Store as stringified JSON (no PII)
        payment.setAmount(request.getAmount());
        payment.setStatus("SUCCESS");
        paymentRepository.save(payment);

        // Upgrade membership here, e.g.:
        // membershipService.upgradeMembership(userId, request.getMembershipPlan());

        return ResponseEntity.ok(Map.of(
                "message", "Payment successful and membership upgraded!"
        ));
    }

    private Long getUserIdFromAuthentication(Authentication authentication) {
        // Adapt this to your Security setup; example for username to user id mapping
        // Example only:
        // return userRepository.findByUsername(authentication.getName()).getId();
        return 1L; // Demo: replace with actual logic
    }
}
