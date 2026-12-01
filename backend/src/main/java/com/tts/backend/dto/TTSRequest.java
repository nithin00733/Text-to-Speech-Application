package com.tts.backend.dto;
import jakarta.validation.constraints.*;
public record TTSRequest(@NotBlank @Size(max=500) String text, @NotBlank String language, @NotBlank String voice) {}
