package org.example.api_gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class FallbackController {

    @RequestMapping("/fallback/academic")
    public ResponseEntity<Map<String, String>> academicFallback() {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "message", "Academic Service is temporarily unavailable. Please try again later."
                ));
    }

    @RequestMapping("/fallback/registration")
    public ResponseEntity<Map<String, String>> registrationFallback() {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "message", "Registration Service is temporarily unavailable. Please try again later."
                ));
    }
}