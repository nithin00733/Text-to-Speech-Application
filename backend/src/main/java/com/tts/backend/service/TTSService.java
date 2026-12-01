package com.tts.backend.service;
import com.tts.backend.dto.TTSRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.*;
@Service
public class TTSService {
 public static final Map<String,String> LANGUAGES=Map.of("en-US","English","hi-IN","Hindi","ta-IN","Tamil","gu-IN","Gujarati","mr-IN","Marathi","es-ES","Spanish","fr-FR","French","de-DE","German");
 private final RestClient client=RestClient.builder().requestFactory(requestFactory()).build();
 private static org.springframework.http.client.SimpleClientHttpRequestFactory requestFactory() {
  var factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
  factory.setConnectTimeout(10000);
  factory.setReadTimeout(30000);
  return factory;
 }
 public boolean isDemo() { return !"false".equalsIgnoreCase(System.getenv("TTS_DEMO_MODE")); }
 public String generate(TTSRequest request) {
  if (!LANGUAGES.containsKey(request.language()) || !Set.of("male","female").contains(request.voice())) throw new IllegalArgumentException("Unsupported language or voice");
  if (isDemo()) {
   if (!request.text().equals("This is a demo.") || !request.language().equals("en-US") || !request.voice().equals("female")) throw new IllegalArgumentException("Demo mode accepts only: This is a demo. (English, Female)");
   try (var in = new org.springframework.core.io.ClassPathResource("demo.mp3").getInputStream()) {
    return "data:audio/mpeg;base64," + Base64.getEncoder().encodeToString(in.readAllBytes());
   } catch (java.io.IOException e) { throw new IllegalStateException("Demo audio missing"); }
  }
  String key=System.getenv("GOOGLE_TTS_API_KEY");
  if(key==null || key.isBlank()) throw new IllegalStateException("Configure GOOGLE_TTS_API_KEY on the backend");
  Map<String,Object> body=Map.of("input",Map.of("text",request.text()),"voice",Map.of("languageCode",request.language(),"ssmlGender",request.voice().toUpperCase(Locale.ROOT)),"audioConfig",Map.of("audioEncoding","MP3"));
  Map<?,?> result=client.post().uri("https://texttospeech.googleapis.com/v1/text:synthesize").header("X-Goog-Api-Key",key).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(body).retrieve().body(Map.class);
  if(result==null || !(result.get("audioContent") instanceof String audio) || audio.isBlank()) throw new IllegalStateException("No audio returned");
  return "data:audio/mpeg;base64,"+audio;
 }
}
