package com.tts.backend.controller;
import com.tts.backend.dto.*;
import com.tts.backend.service.TTSService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.MethodArgumentNotValidException;
@RestController
@RequestMapping("/api")
@CrossOrigin(origins="${app.frontend-origin:http://localhost:5173}")
public class TTSController {
 private final TTSService service;
 private long windowStart=System.currentTimeMillis();
 private int requests=0;
 private synchronized boolean permit(){long now=System.currentTimeMillis(); if(now-windowStart>=60000){windowStart=now;requests=0;} return ++requests<=20;}

 public TTSController(TTSService service){this.service=service;}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","UP","mode",service.isDemo()?"demo":"live");}
 @GetMapping("/voices") public Map<String,Object> voices(){return Map.of("languages",TTSService.LANGUAGES,"voices",List.of("female","male"));}
 @PostMapping(value="/tts", consumes=MediaType.APPLICATION_JSON_VALUE) public TTSResponse generate(@Valid @RequestBody TTSRequest request){if(!permit()) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Rate limit exceeded"); return new TTSResponse(true,service.isDemo() ? "Prerecorded demo audio (not generated from input)" : "Speech generated successfully",service.generate(request));}
 @ExceptionHandler({IllegalArgumentException.class,MethodArgumentNotValidException.class}) public ResponseEntity<TTSResponse> invalid(Exception e){return ResponseEntity.badRequest().body(new TTSResponse(false,e instanceof IllegalArgumentException ? e.getMessage() : "Invalid text, language or voice (maximum 500 characters)",null));}
 @ExceptionHandler(IllegalStateException.class) public ResponseEntity<TTSResponse> config(IllegalStateException e){return ResponseEntity.status(503).body(new TTSResponse(false,e.getMessage(),null));}
 @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class) public ResponseEntity<TTSResponse> malformed(Exception e){return ResponseEntity.badRequest().body(new TTSResponse(false,"Malformed JSON request",null));}
 @ExceptionHandler(RestClientException.class) public ResponseEntity<TTSResponse> provider(RestClientException e){return ResponseEntity.status(502).body(new TTSResponse(false,"Speech provider request failed. Check credentials, billing and voice support.",null));}
}
