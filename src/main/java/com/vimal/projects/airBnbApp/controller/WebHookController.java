package com.vimal.projects.airBnbApp.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import com.vimal.projects.airBnbApp.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("webhook")
@RequiredArgsConstructor
public class WebHookController {

    private final BookingService bookingService;

    //TODO: to get the secret key from stripe and test the below api
    @Value("${stripe.webhook.secret}")
    private String endpointSecret;


    @PostMapping("/payment")
    public ResponseEntity<Void> capturePayments(@RequestBody String payload, @RequestHeader("Stripe-Signature") String signHeader){
        try {
            Event event= Webhook.constructEvent(payload,signHeader,endpointSecret);
            bookingService.capturePayment(event);
            return ResponseEntity.noContent().build();
        } catch (SignatureVerificationException e) {
            throw new RuntimeException(e);
        }
    }
}
