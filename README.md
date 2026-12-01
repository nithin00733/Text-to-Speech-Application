# Text-to-Speech Application

React + Tailwind CSS, Java Spring Boot, Google Cloud TTS integration.

## Quick start (Windows PowerShell)
Stop any old backend/frontend servers first. Open this extracted folder in VS Code.
In terminal 1: `cd backend`, then `$env:TTS_DEMO_MODE="true"`, then `mvn spring-boot:run`.
In terminal 2 (from project root): `cd frontend`, `npm install`, `npm run dev`.
Open http://localhost:5173 and click Load demo sample, then Generate Speech.
Demo mode is now the default even without an environment variable. It plays a prerecorded MP3 only for the exact English/Female sample, not arbitrary text.

## Live mode
An authorized project administrator must configure a supported Google Cloud credential, API access and billing if required. Stop backend, set `TTS_DEMO_MODE=false` and configure `GOOGLE_TTS_API_KEY` in the backend environment, then restart. Never commit credentials. Live authentication and synthesis have not been verified.

## API testing
From project root run `powershell -ExecutionPolicy RemoteSigned -File .\test-api.ps1` or import docs/Postman.collection.json. The script assumes demo mode and a running backend. See docs/API.md and docs/TEST-PLAN.md.

## Submission
Includes source, API docs, Postman collection, presentation outline, Docker configuration and GitHub build workflow. Actual screenshots, deployment URL, live provider verification and recorded demonstration remain to be completed. No database or login is included in this basic-level project. Java 17+, Maven and Node 20+ required. Docker Compose is optional. Demo is not a substitute for live synthesis. Builds have not been executed in the packaging environment.
