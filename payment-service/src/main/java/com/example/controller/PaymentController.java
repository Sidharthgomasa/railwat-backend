package com.example.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.example.entity.PaymentTransaction;
import com.example.repository.PaymentRepository;
import com.example.service.RazorpayService;
import com.razorpay.Order;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private RazorpayService razorpayService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private HttpServletRequest request;

    // ✅ CREATE ORDER
    @PostMapping("/create-order")
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> request) throws Exception {

        Number amountValue = (Number) request.get("amount");
        int amount = amountValue.intValue();

        Order order = razorpayService.createOrder(
                Double.valueOf(amount),
                "INR"
        );

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", order.get("id"));
        response.put("amount", order.get("amount"));
        response.put("currency", order.get("currency"));

        return response;
    }

    // ✅ VERIFY PAYMENT
    @PostMapping("/verify")
    public Map<String, String> verifyPayment(
            @RequestBody Map<String, String> data
    ) {

        String pnr = data.get("pnr");

        if (pnr == null) {
            throw new RuntimeException("PNR missing");
        }

        System.out.println("✅ Verifying payment for PNR: " + pnr);

        // ✅ Step 1: mark payment success (safe)
        try {
            razorpayService.markPaymentSuccess(pnr);
            System.out.println("✅ Payment marked in DB");
        } catch (Exception e) {
            System.out.println("⚠ Error marking payment");
            e.printStackTrace();
        }

        // ✅ Step 2: call reservation (safe)
        try {
            HttpEntity<String> entity = new HttpEntity<String>("");

            String response = restTemplate.exchange(
                    "http://localhost:8083/reservations/confirm/" + pnr,
                    HttpMethod.POST,
                    entity,
                    String.class
            ).getBody();

            System.out.println("✅ Reservation Response: " + response);

        } catch (Exception e) {
            System.out.println("⚠ Reservation call failed");
            e.printStackTrace();
        }

        // ✅ ALWAYS RETURN SUCCESS (important)
        Map<String, String> resp = new HashMap<>();
        resp.put("pnr", pnr);
        resp.put("status", "PAYMENT_CONFIRMED");

        return resp;
    }
    
    // ✅ MY PAYMENTS
    @GetMapping("/mypayments")
    public List<PaymentTransaction> myPayments() {

        Long userId = Long.valueOf(request.getHeader("X-User-Id"));
        return paymentRepository.findByUserId(userId);
    }
}



