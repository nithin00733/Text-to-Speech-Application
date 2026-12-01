
package com.tts.backend.service;

import com.tts.backend.dto.TTSRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.core.io.ClassPathResource;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class TTSService {

    private static final String API = "https://api.tts.ai";

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Set<String> ALLOWED_HOSTS = Set.of(
            "api.tts.ai",
            "cdn.tts.ai"
    );

    // Supported languages
    public static final Map<String, String> LANGUAGES = Map.of(
            "en-US", "English",
            "es-ES", "Spanish",
            "fr-FR", "French",
            "hi-IN", "Hindi",
            "it-IT", "Italian",
            "pt-PT", "Portuguese",
            "ja-JP", "Japanese",
            "zh-CN", "Chinese"
    );

    // Female voices
    private static final Map<String, String> FEMALE_VOICES = Map.of(
            "en-US", "af_bella",
            "es-ES", "ef_dora",
            "fr-FR", "ff_siwis",
            "hi-IN", "hf_alpha",
            "it-IT", "if_sara",
            "pt-PT", "pf_dora",
            "ja-JP", "jf_alpha",
            "zh-CN", "zf_xiaobei"
    );

    // Male voice candidates
    private static final Map<String, String> MALE_VOICES = Map.of(
            "en-US", "am_adam",
            "es-ES", "em_alex",
            "hi-IN", "hm_omega",
            "it-IT", "im_nicola",
            "pt-PT", "pm_alex",
            "ja-JP", "jm_kumo",
            "zh-CN", "zm_yunxi"
    );

    private final RestClient client = RestClient.builder()
            .requestFactory(requestFactory())
            .build();

    private static JdkClientHttpRequestFactory requestFactory() {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        var factory = new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(Duration.ofSeconds(30));

        return factory;
    }

    // Check demo mode
    public boolean isDemo() {

        return !"false".equalsIgnoreCase(
                System.getenv("TTS_DEMO_MODE")
        );
    }

    // Main speech generation method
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
        if (request.language() == null ||
                request.voice() == null ||
                !LANGUAGES.containsKey(request.language()) ||
                !Set.of("male", "female").contains(request.voice())) {

            throw new IllegalArgumentException(
                    "Unsupported language or voice"
            );
        }

        // Preserve demo mode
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

        // Extract language code
        String language = request.language().split("-")[0];

        // Select appropriate voice
        String voice = findVoice(
                request.language(),
                request.voice()
        );

        // Use only the free Kokoro model
        String model = "kokoro";

        // Prepare request body
        Map<String, Object> body = new LinkedHashMap<>();

        body.put("model", model);
        body.put("text", request.text().trim());
        body.put("voice", voice);
        body.put("language", language);
        body.put("format", "mp3");

        // Convert request into JSON
        String json;

        try {

            json = objectMapper.writeValueAsString(body);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Failed to create JSON request", e
            );
        }

        System.out.println("Submitting TTS request");
        System.out.println("Language: " + language);
        System.out.println("Model: " + model);
        System.out.println("Voice: " + voice);

        // Submit speech generation request
        Map<?, ?> response = client.post()
                .uri(API + "/v1/tts/")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(json.getBytes(StandardCharsets.UTF_8))
                .retrieve()
                .body(Map.class);

        // Validate returned UUID
        if (response == null ||
                !(response.get("uuid") instanceof String uuid)) {

            throw new IllegalStateException(
                    "TTS provider did not return a job UUID"
            );
        }

        System.out.println("TTS job submitted successfully");

        // Poll for generated audio
        for (int attempt = 0; attempt < 15; attempt++) {

            try {

                Thread.sleep(2000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                throw new IllegalStateException(
                        "Speech generation interrupted", e
                );
            }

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

                // Validate audio URL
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

                // Download audio with a 10 MB limit
                byte[] audio = client.get()
                        .uri(audioUri)
                        .exchange((req, res) -> {

                            if (!res.getStatusCode().is2xxSuccessful()) {

                                throw new IllegalStateException(
                                        "Audio download failed"
                                );
                            }

                            byte[] bytes = res.getBody()
                                    .readNBytes(10 * 1024 * 1024 + 1);

                            if (bytes.length > 10 * 1024 * 1024) {

                                throw new IllegalStateException(
                                        "Audio file too large"
                                );
                            }

                            return bytes;
                        });

                if (audio == null || audio.length == 0) {

                    throw new IllegalStateException(
                            "No audio returned"
                    );
                }

                System.out.println(
                        "Audio received: " + audio.length + " bytes"
                );

                // Convert MP3 to Base64
                return "data:audio/mpeg;base64," +
                        Base64.getEncoder()
                                .encodeToString(audio);
            }
        }

        throw new IllegalStateException(
                "Speech generation timed out. Please try again."
        );
    }

    // Select voice according to language and gender
    private String findVoice(String language, String gender) {

        String voice;

        if ("female".equals(gender)) {

            voice = FEMALE_VOICES.get(language);

        } else {

            voice = MALE_VOICES.get(language);
        }

        if (voice == null) {

            throw new IllegalArgumentException(
                    "Selected voice is unavailable. Please choose Female."
            );
        }

        return voice;
    }
}
