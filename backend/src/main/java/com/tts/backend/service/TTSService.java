
package com.tts.backend.service;

import com.tts.backend.dto.TTSRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.core.io.ClassPathResource;

import java.net.URI;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class TTSService {

    private static final String API = "https://api.tts.ai";

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Allowed audio hosting domains
    private static final Set<String> ALLOWED_HOSTS = Set.of(
            "api.tts.ai",
            "cdn.tts.ai"
    );

    // Supported languages
    public static final Map<String, String> LANGUAGES = Map.of(
            "en-US", "English"
    );

    // HTTP client
    private final RestClient client = RestClient.builder()
            .requestFactory(requestFactory())
            .build();

    private static SimpleClientHttpRequestFactory requestFactory() {

        var factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(10000);
        factory.setReadTimeout(15000);

        return factory;
    }

    // Check demo mode
    public boolean isDemo() {

        return !"false".equalsIgnoreCase(
                System.getenv("TTS_DEMO_MODE")
        );
    }

    // Generate speech
    public String generate(TTSRequest request) {

        // Validate text
        if (request.text() == null ||
                request.text().isBlank() ||
                request.text().length() > 500) {

            throw new IllegalArgumentException(
                    "Enter between 1 and 500 characters"
            );
        }

        // Validate language and voice
        if (!LANGUAGES.containsKey(request.language()) ||
                !Set.of("male", "female").contains(request.voice())) {

            throw new IllegalArgumentException(
                    "Unsupported language or voice"
            );
        }

        // Demo mode
        if (isDemo()) {

            if (!request.text().equals("This is a demo.") ||
                    !request.language().equals("en-US") ||
                    !request.voice().equals("female")) {

                throw new IllegalArgumentException(
                        "Demo mode accepts only: This is a demo. (English, Female)"
                );
            }

            try (var in = new ClassPathResource(
                    "demo.mp3").getInputStream()) {

                return "data:audio/mpeg;base64," +
                        Base64.getEncoder()
                                .encodeToString(in.readAllBytes());

            } catch (IOException e) {

                throw new IllegalStateException(
                        "Demo audio missing", e
                );
            }
        }

        // Extract language
        String language = request.language().split("-")[0];

        // Select voice
        String voice = findVoice(language, request.voice());

        // Prepare request parameters
        Map<String, Object> body = new LinkedHashMap<>();

        body.put("model", "kokoro");
        body.put("text", request.text().trim());
        body.put("voice", voice);
        body.put("language", language);
        body.put("format", "mp3");

        // Convert Java map into JSON
        String json;

        try {

            json = objectMapper.writeValueAsString(body);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Failed to create JSON request", e
            );
        }

        System.out.println("Submitting TTS request");
        System.out.println("Selected voice: " + voice);

        // Submit request to TTS API
        Map<?, ?> response = client.post()
                .uri(API + "/v1/tts/")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(json.getBytes(StandardCharsets.UTF_8))
                .retrieve()
                .body(Map.class);

        // Check returned job UUID
        if (response == null ||
                !(response.get("uuid") instanceof String uuid)) {

            throw new IllegalStateException(
                    "TTS provider did not return a job UUID"
            );
        }

        System.out.println("TTS job submitted successfully");

        // Wait for speech generation
        for (int attempt = 0; attempt < 10; attempt++) {

            try {

                Thread.sleep(2000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                throw new IllegalStateException(
                        "Speech generation interrupted", e
                );
            }

            // Retrieve job status
            Map<?, ?> result = client.get()
                    .uri(
                            API + "/v1/speech/results/?uuid={uuid}",
                            uuid
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(Map.class);

            if (result == null) {
                continue;
            }

            String status = String.valueOf(
                    result.get("status")
            );

            System.out.println("TTS job status: " + status);

            // Handle failed generation
            if ("failed".equalsIgnoreCase(status)) {

                throw new IllegalStateException(
                        "Speech generation failed"
                );
            }

            // Handle completed generation
            if ("completed".equalsIgnoreCase(status)) {

                if (!(result.get("result_url") instanceof String url)) {

                    throw new IllegalStateException(
                            "Audio URL missing"
                    );
                }

                URI audioUri = URI.create(url);

                String host = audioUri.getHost();

                // Validate audio hosting domain
                if (!"https".equalsIgnoreCase(audioUri.getScheme()) ||
                        host == null ||
                        !ALLOWED_HOSTS.contains(
                                host.toLowerCase(Locale.ROOT)) ||
                        audioUri.getUserInfo() != null ||
                        (audioUri.getPort() != -1 &&
                         audioUri.getPort() != 443)) {

                    throw new IllegalStateException(
                            "Unexpected audio URL"
                    );
                }

                System.out.println("Downloading generated audio");

                // Download MP3 from provider CDN
                byte[] audio = client.get()
                        .uri(audioUri)
                        .retrieve()
                        .body(byte[].class);

                // Validate audio
                if (audio == null || audio.length == 0) {

                    throw new IllegalStateException(
                            "No audio returned"
                    );
                }

                System.out.println(
                        "Audio received: " + audio.length + " bytes"
                );

                // Convert MP3 to Base64 for React
                return "data:audio/mpeg;base64," +
                        Base64.getEncoder()
                                .encodeToString(audio);
            }
        }

        throw new IllegalStateException(
                "Speech generation timed out. Please try again."
        );
    }

    // Select English voice
    private String findVoice(String language, String gender) {

        if ("en".equals(language)) {

            if ("female".equals(gender)) {
                return "af_bella";
            }

            return "am_adam";
        }

        throw new IllegalArgumentException(
                "Only English is currently enabled for testing"
        );
    }
}
