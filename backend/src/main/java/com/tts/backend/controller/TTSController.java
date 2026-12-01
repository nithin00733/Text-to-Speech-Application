
package com.tts.backend.controller;

import com.tts.backend.dto.*;
import com.tts.backend.service.TTSService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "${app.frontend-origin:http://localhost:5173}")
public class TTSController {

    private final TTSService service;

    private long windowStart = System.currentTimeMillis();
    private int requests = 0;

    // Constructor
    public TTSController(TTSService service) {
        this.service = service;
    }

    // Rate limiting: maximum 20 requests per minute
    private synchronized boolean permit() {

        long now = System.currentTimeMillis();

        if (now - windowStart >= 60000) {
            windowStart = now;
            requests = 0;
        }

        return ++requests <= 20;
    }

    // Backend health check
    @GetMapping("/health")
    public Map<String, String> health() {

        return Map.of(
                "status", "UP",
                "mode", service.isDemo() ? "demo" : "live"
        );
    }

    // Return available languages and voices
    @GetMapping("/voices")
    public Map<String, Object> voices() {

        return Map.of(
                "languages", TTSService.LANGUAGES,
                "voices", List.of("female", "male")
        );
    }

    // Generate speech
    @PostMapping(
            value = "/tts",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public TTSResponse generate(
            @Valid @RequestBody TTSRequest request) {

        if (!permit()) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Rate limit exceeded"
            );
        }

        String audio = service.generate(request);

        return new TTSResponse(
                true,
                service.isDemo()
                        ? "Prerecorded demo audio (not generated from input)"
                        : "Speech generated successfully",
                audio
        );
    }

    // Handle invalid input
    @ExceptionHandler({
            IllegalArgumentException.class,
            MethodArgumentNotValidException.class
    })
    public ResponseEntity<TTSResponse> invalid(Exception e) {

        String message =
                e instanceof IllegalArgumentException
                        ? e.getMessage()
                        : "Invalid text, language or voice (maximum 500 characters)";

        return ResponseEntity.badRequest().body(
                new TTSResponse(false, message, null)
        );
    }

    // Handle service configuration errors
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<TTSResponse> config(
            IllegalStateException e) {

        System.err.println("========== TTS SERVICE ERROR ==========");

        e.printStackTrace();

        System.err.println("=======================================");

        return ResponseEntity.status(503).body(
                new TTSResponse(
                        false,
                        e.getMessage(),
                        null
                )
        );
    }

    // Handle malformed JSON requests
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<TTSResponse> malformed(Exception e) {

        return ResponseEntity.badRequest().body(
                new TTSResponse(
                        false,
                        "Malformed JSON request",
                        null
                )
        );
    }

    // Handle external TTS API errors
    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<TTSResponse> provider(
            RestClientException e) {

        System.err.println("========== TTS API ERROR ==========");

        e.printStackTrace();

        System.err.println("===================================");

        return ResponseEntity.status(502).body(
                new TTSResponse(
                        false,
                        "Speech provider request failed. Check backend terminal.",
                        null
                )
        );
    }
}
