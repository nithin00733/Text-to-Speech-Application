
# Text-to-Speech API Documentation

## Overview

REST API developed using Java Spring Boot and
integrated with the TTS.ai Kokoro speech provider.

## Base URLs

Local:
http://localhost:8080

Production:
https://text-to-speech-backend-riut.onrender.com

## 1. Health Check

Method: GET
Endpoint: /api/health

Example response:

```json
{
  "status": "UP",
  "mode": "live"
}
```

## 2. Supported Languages and Voices

Method: GET
Endpoint: /api/voices

Returns the supported languages and voice options.

| Language | Language Code |
|---|---|
| English | en-US |
| Hindi | hi-IN |
| Spanish | es-ES |
| French | fr-FR |
| Italian | it-IT |
| Portuguese | pt-PT |
| Japanese | ja-JP |
| Chinese | zh-CN |

Voice options:
- female
- male (where supported)

French currently supports female voice only.

## 3. Generate Speech

Method: POST
Endpoint: /api/tts
Content-Type: application/json

### Request Body

```json
{
  "text": "Hello, welcome to my project.",
  "language": "en-US",
  "voice": "female"
}
```

### Request Parameters

| Parameter | Type | Required |
|---|---|---|
| text | String | Yes |
| language | String | Yes |
| voice | String | Yes |

### Successful Response

Illustrative response:

```json
{
  "success": true,
  "message": "Speech generated successfully",
  "audioUrl": "data:audio/mpeg;base64,..."
}
```

The audioUrl contains Base64-encoded MP3 audio
that can be played or downloaded by the frontend.

## 4. HTTP Status Codes

| Code | Description |
|---|---|
| 200 | Successful request |
| 400 | Invalid input |
| 429 | Rate limit exceeded |
| 502 | External provider request failed |
| 503 | Speech service unavailable |

## 5. Input Validation

- Text cannot be empty.
- Maximum text length: 500 characters.
- Language must be supported.
- Voice must be supported for the language.

## 6. Speech Generation Workflow

1. Frontend submits text, language and voice.
2. Spring Boot validates the request.
3. Backend submits a job to the TTS provider.
4. Backend checks the job status.
5. Provider returns the generated audio URL.
6. Backend retrieves and encodes the MP3.
7. Frontend displays the audio player.
8. User can play or download the audio.

## 7. Security

- Input validation
- CORS configuration
- Request rate limiting
- HTTPS audio URL validation
- Restricted audio hosting domains

## 8. Limitations

- Free provider availability may vary.
- Speech generation may take several seconds.
- Some languages have limited voice options.
- Tamil is not currently supported.
- Render free hosting may experience cold starts.
- Avoid submitting sensitive text to the provider.

## 9. Live Application

https://text-to-speech-application-six.vercel.app
