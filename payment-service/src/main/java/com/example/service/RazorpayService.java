package com.example.service;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.dto.ReservationDTO;
import com.example.entity.PaymentTransaction;
import com.example.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class RazorpayService {

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private HttpServletRequest request;

    private Long getUserIdFromHeader() {
        String id = request.getHeader("X-User-Id");
        if (id == null || id.isBlank()) {
            throw new RuntimeException("X-User-Id header missing");
        }
        return Long.valueOf(id);
    }

    public Order createOrder(Double amount, String pnr) throws Exception {

        RazorpayClient client = new RazorpayClient(keyId, keySecret);

        JSONObject options = new JSONObject();
        options.put("amount", amount * 100); 
        options.put("currency", "INR");
        options.put("receipt", pnr);

        return client.orders.create(options);
    }

    public void markPaymentSuccess(String pnr) {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null) {
            throw new RuntimeException("Authorization header missing");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<ReservationDTO> response =
                restTemplate.exchange(
                        "http://localhost:8080/reservations/pnr/" + pnr,
                        HttpMethod.GET,
                        entity,
                        ReservationDTO.class
                );

        ReservationDTO booking = response.getBody();
        if (booking == null) {
            throw new RuntimeException("Invalid PNR");
        }

        Double amount = booking.getSeatsBooked() * 550.0;

        PaymentTransaction pt = new PaymentTransaction();
        pt.setPnr(pnr);
        pt.setUserId(getUserIdFromHeader());
        pt.setAmount(amount);
        pt.setStatus("SUCCESS");

        paymentRepository.save(pt);
    }
}
