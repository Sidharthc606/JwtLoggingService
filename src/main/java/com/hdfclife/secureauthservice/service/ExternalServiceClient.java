package com.hdfclife.secureauthservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ExternalServiceClient {

    private final RestTemplate restTemplate;

    public ExternalServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "externalServiceCB", fallbackMethod = "fallbackResponse")
    public ResponseEntity<String> callExternalService() {
        String url = "http://localhost:9090/mock/data";
        String response = restTemplate.getForObject(url, String.class);
        return ResponseEntity.ok(response); // 200 OK if successful
    }

    public ResponseEntity<String> fallbackResponse(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Service Unavailable"); // 503 status
    }
}

