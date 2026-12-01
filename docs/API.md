# REST API
Base URL: http://localhost:8080

- GET `/api/health`: returns `{"status":"UP","mode":"demo"}` (server health, not provider readiness).
- GET `/api/voices`: returns configured languages and gender preferences.
- POST `/api/tts`: JSON body `{"text":"This is a demo.","language":"en-US","voice":"female"}`.
  Successful response contains `success`, `message`, and `audioUrl` (MP3 data URL).
  Errors: 400 invalid input, 503 missing provider configuration, 502 provider failure.

Demo mode is default; only the exact English/female sample is supported. Live mode requires explicit configuration.
