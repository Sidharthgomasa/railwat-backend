package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    classes = ApiGatewayApplication.class
)
class ApiGatewayTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void authEndpoint_withoutToken_shouldBypassSecurity() {

        webTestClient.get()
                .uri("/auth/login")
                .exchange()
                .expectStatus().is5xxServerError(); // auth-service not running
    }

    
    @Test
    void protectedEndpoint_withoutToken_shouldReturn401() {

        webTestClient.get()
                .uri("/trains")
                .exchange()
                .expectStatus().isUnauthorized();
    }

   
    @Test
    void protectedEndpoint_invalidToken_shouldReturn401() {

        webTestClient.get()
                .uri("/reservations/search?source=A&destination=B&date=2026-05-15")
                .header("Authorization", "Bearer invalid-token")
                .exchange()
                .expectStatus().isUnauthorized();
    }
}