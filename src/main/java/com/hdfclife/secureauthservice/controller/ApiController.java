package com.hdfclife.secureauthservice.controller;

import com.hdfclife.secureauthservice.service.ExternalServiceClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ExternalServiceClient externalServiceClient;

    public ApiController(ExternalServiceClient externalServiceClient) {
        this.externalServiceClient = externalServiceClient;
    }

    @GetMapping("/get-data")
    public ResponseEntity<String> getData() {
        // Directly return the ResponseEntity from the service
        return externalServiceClient.callExternalService();
    }
}

