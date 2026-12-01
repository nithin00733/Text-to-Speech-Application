## Application Screenshots

### 1. Home Page
![Home Page](screenshots/01-homepage.png)

### 2. Demo Audio Playback
![Demo Audio](screenshots/02-demo-audio.png)

### 3. API Testing Results
![API Testing](screenshots/03-api-testing.png)

### 4. Input Validation
![Validation](screenshots/04-validation.png)

## Testing Results

| Test Case | Result |
|---|---|
| Health API | Passed |
| Voices API | Passed |
| Demo Audio Delivery | Passed |
| Empty Input Validation | Passed |

**Note:** Demo mode uses prerecorded audio. Live speech synthesis requires Google Cloud credentials and has not yet been verified.

# 🎙️ Multilingual Text-to-Speech Application

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Vercel](https://img.shields.io/badge/Vercel-000000?style=for-the-badge&logo=vercel&logoColor=white)
![Render](https://img.shields.io/badge/Render-46E3B7?style=for-the-badge&logo=render&logoColor=black)

## 📖 Project Overview

A multilingual, full-stack Text-to-Speech application
that converts written text into natural-sounding,
downloadable speech using Java Spring Boot, React,
Tailwind CSS and the Kokoro TTS API.

The application supports eight languages, dynamic
language selection, voice preferences, real speech
generation, audio playback and MP3 downloads.

This project was developed as part of a Java Full-Stack
Development Internship to demonstrate practical
knowledge of frontend development, backend engineering,
third-party AI API integration and cloud deployment.

---

## 🌐 Live Application

| Resource | Link |
|---|---|
| Live Website | [Launch Application](https://text-to-speech-application-six.vercel.app) |
| Backend API | [Health Check](https://text-to-speech-backend-riut.onrender.com/api/health) |
| Supported Languages | [Languages API](https://text-to-speech-backend-riut.onrender.com/api/voices) |
| Source Code | [GitHub Repository](https://github.com/nithin00733/Text-to-Speech-Application) |

> The backend uses Render free hosting. The first
> request may take longer while the server wakes up.

---

## ✨ Key Features

- Real text-to-speech generation
- Eight supported languages
- Dynamic language loading from the backend
- Male and female voice preferences where supported
- Built-in audio player
- Downloadable MP3 audio
- Language-specific download filenames
- Live word and character counter
- Maximum input limit of 500 characters
- Responsive and user-friendly interface
- Speech generation loading indicator
- Backend connection status handling
- Input validation and error handling
- REST API integration
- Request rate limiting
- Demo and live speech generation modes
- Cloud-hosted frontend and backend

---

## 🌍 Supported Languages

| No. | Language | Language Code |
|---|---|---|
| 1 | English | en-US |
| 2 | Hindi | hi-IN |
| 3 | Spanish | es-ES |
| 4 | French | fr-FR |
| 5 | Italian | it-IT |
| 6 | Portuguese | pt-PT |
| 7 | Japanese | ja-JP |
| 8 | Chinese | zh-CN |

The language dropdown is dynamically populated
using the backend `/api/voices` endpoint.

French currently supports a female voice only.
Other voice options depend on provider support.

---

## 🛠️ Technology Stack

### Frontend

| Technology | Purpose |
|---|---|
| React.js | User interface development |
| Tailwind CSS | Responsive styling |
| JavaScript | Application logic |
| Vite | Development and production builds |
| Fetch API | Backend communication |

### Backend

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Application framework |
| Spring Web | REST API development |
| Spring Validation | Input validation |
| RestClient | External API communication |
| Jackson | JSON processing |
| Maven | Dependency and build management |

### AI Integration

| Technology | Purpose |
|---|---|
| TTS.ai API | External speech generation service |
| Kokoro TTS | Text-to-speech model |
| Audio CDN | Generated audio delivery |
| Base64 | Audio encoding and transfer |

### Deployment and Development Tools

- Git and GitHub
- Visual Studio Code
- Docker
- Vercel
- Render
- GitHub Actions
- PowerShell
- Postman collection

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[User] --> B[React Frontend]
    B --> C[Spring Boot REST API]
    C --> D[Input Validation]
    D --> E[TTS Service]
    E --> F[TTS.ai Kokoro API]
    F --> G[Speech Generation Job]
    G --> H[Job Status Polling]
    H --> I[Audio CDN]
    I --> J[Backend Audio Processing]
    J --> K[Base64 MP3 Response]
    K --> B
    B --> L[Audio Playback]
    B --> M[MP3 Download]
```

### Application Workflow

1. The user enters text into the application.
2. The user selects a language and voice preference.
3. React sends a POST request to the Spring Boot API.
4. The backend validates the submitted input.
5. The TTS service submits a speech generation job.
6. The backend polls the provider for job completion.
7. The provider returns the generated audio URL.
8. The backend retrieves and encodes the MP3 audio.
9. The frontend receives the audio response.
10. The user can listen to or download the audio.

---

## 📂 Project Structure

```text
Text-to-Speech-Application/
│
├── .github/
│   └── workflows/
│       └── build.yml
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/tts/backend/
│   │       │       ├── controller/
│   │       │       │   └── TTSController.java
│   │       │       ├── service/
│   │       │       │   └── TTSService.java
│   │       │       ├── dto/
│   │       │       │   ├── TTSRequest.java
│   │       │       │   └── TTSResponse.java
│   │       │       └── BackendApplication.java
│   │       └── resources/
│   │           ├── application.properties
│   │           └── demo.mp3
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── index.css
│   │   └── main.jsx
│   ├── Dockerfile
│   ├── index.html
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.js
│
├── docs/
│   ├── API.md
│   ├── Postman.collection.json
│   ├── TEST-PLAN.md
│   └── PRESENTATION-OUTLINE.md
│
├── screenshots/
├── .env.example
├── .gitignore
├── compose.yaml
├── test-api.ps1
└── README.md
```

---

## 🔌 REST API Documentation

### Base URLs

Local development:

```text
http://localhost:8080
```

Production:

```text
https://text-to-speech-backend-riut.onrender.com
```

### Available Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/health | Check backend health and mode |
| GET | /api/voices | Retrieve supported languages and voices |
| POST | /api/tts | Generate speech from text |

### Health Check Response

```json
{
  "status": "UP",
  "mode": "live"
}
```

### Generate Speech Request

```http
POST /api/tts
Content-Type: application/json
```

```json
{
  "text": "Hello, welcome to my Text-to-Speech application.",
  "language": "en-US",
  "voice": "female"
}
```

### Successful Response

Illustrative response:

```json
{
  "success": true,
  "message": "Speech generated successfully",
  "audioUrl": "data:audio/mpeg;base64,..."
}
```

### Error Response

```json
{
  "success": false,
  "message": "Invalid text, language or voice",
  "audioUrl": null
}
```

### HTTP Status Codes

| Status | Description |
|---|---|
| 200 | Successful request |
| 400 | Invalid input |
| 429 | Request rate limit exceeded |
| 502 | External speech provider error |
| 503 | Speech service unavailable |

For additional details:

- [Complete API Documentation](docs/API.md)
- [Postman Collection](docs/Postman.collection.json)
- [Test Plan](docs/TEST-PLAN.md)

---

## 🚀 Local Installation

### Prerequisites

Make sure the following tools are installed:

- Java JDK 17 or newer, compatible with pom.xml
- Apache Maven
- Node.js
- npm
- Git

### Step 1: Clone the Repository

```bash
git clone https://github.com/nithin00733/Text-to-Speech-Application.git
cd Text-to-Speech-Application
```

### Step 2: Start the Backend

Open a PowerShell terminal:

```powershell
cd backend
$env:TTS_DEMO_MODE="false"
mvn spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### Step 3: Start the Frontend

Open another terminal from the project root:

```bash
cd frontend
npm install
npm run dev
```

The frontend runs at:

```text
http://localhost:5173
```

### Step 4: Use the Application

1. Open the frontend URL.
2. Enter the text to convert.
3. Select a supported language.
4. Select a voice preference.
5. Click Generate Speech.
6. Play or download the generated MP3.

---

## ⚙️ Environment Variables

### Backend

| Variable | Description |
|---|---|
| TTS_DEMO_MODE | Set false to enable live speech generation |
| APP_FRONTEND_ORIGIN | Allowed frontend origin for CORS |

Example local configuration:

```powershell
$env:TTS_DEMO_MODE="false"
$env:APP_FRONTEND_ORIGIN="http://localhost:5173"
```

### Frontend

| Variable | Description |
|---|---|
| VITE_API_URL | Spring Boot backend base URL |

Example:

```env
VITE_API_URL=http://localhost:8080
```

For production, configure VITE_API_URL with
the deployed Render backend URL.

Do not store private credentials in frontend
environment variables or commit them to GitHub.

---

## ☁️ Cloud Deployment

### Frontend — Vercel

- Framework: Vite
- Root directory: frontend
- Build command: npm run build
- Output directory: dist

Environment variable:

```env
VITE_API_URL=https://text-to-speech-backend-riut.onrender.com
```

### Backend — Render

- Runtime: Docker
- Root directory: backend
- Dockerfile: ./Dockerfile

Environment variables:

```env
TTS_DEMO_MODE=false
APP_FRONTEND_ORIGIN=https://text-to-speech-application-six.vercel.app
```

GitHub integration enables deployment of updated
application versions.

---

## 🔒 Security and Reliability

The application incorporates:

- Server-side input validation
- Maximum character limit
- Language and voice validation
- CORS origin restrictions
- API request rate limiting
- HTTPS audio URL validation
- Restricted audio hosting domains
- External provider error handling
- Connection and request timeouts
- Bounded speech generation polling
- User-friendly error messages

Users should avoid submitting passwords,
confidential documents or sensitive personal
information because text is processed by an
external speech generation provider.

---

## 🧪 Testing

The project includes functional testing,
REST API testing and multilingual generation tests.

| Test Case | Expected Result |
|---|---|
| Backend health check | Server reports UP |
| Supported languages | Eight languages returned |
| Valid English text | Speech generated |
| Multilingual text | Selected language generated |
| Empty text | Request rejected |
| Unsupported language | Request rejected |
| Invalid voice | Request rejected |
| Text exceeding limit | Request rejected |
| Audio playback | Audio plays successfully |
| MP3 download | Audio file downloaded |
| Clear button | Input and output reset |
| Dynamic dropdown | Supported languages displayed |

### API Testing Resources

The Postman collection contains 13 requests:

- Backend health check
- Supported languages check
- Eight language generation requests
- Three invalid input requests

The collection can be imported into Postman
for manual API testing.

PowerShell was also used to test API requests
and speech generation responses.

---

## 📸 Application Screenshots

### Application Interface

![Application Interface](screenshots/01-homepage.png)

### Demo Audio Playback

![Demo Audio Playback](screenshots/02-demo-audio.png)

### API Testing

![API Testing](screenshots/03-api-testing.png)

### Input Validation

![Input Validation](screenshots/04-validation.png)

Additional screenshots of the final multilingual
application can be found in the screenshots folder
once added.

---

## 🎯 Project Objectives

- Develop a complete Java full-stack application.
- Integrate an external AI speech generation API.
- Implement multilingual speech generation.
- Build a responsive React user interface.
- Develop secure and structured REST endpoints.
- Implement audio playback and file downloads.
- Handle asynchronous provider jobs.
- Deploy a full-stack application to the cloud.
- Maintain professional project documentation.

---

## 🎓 Learning Outcomes

Through this project, I gained practical
experience in:

- Java and Spring Boot development
- React component development
- State management using React Hooks
- Tailwind CSS styling
- REST API design and integration
- JSON serialization and deserialization
- Data Transfer Objects (DTOs)
- Input validation and exception handling
- Asynchronous job polling
- Audio retrieval and Base64 encoding
- CORS and environment configuration
- Git and GitHub version control
- Docker-based application deployment
- Cloud hosting using Vercel and Render
- API testing and technical documentation

---

## ⚠️ Current Limitations

- Free TTS provider availability and limits may change.
- Speech generation requires an internet connection.
- Generation time depends on the external provider.
- Render free hosting may experience cold starts.
- Voice availability varies by language.
- French currently supports a female voice only.
- Additional male voice combinations require verification.
- Tamil is not currently supported.
- Maximum text length is 500 characters.
- User authentication and persistent history are not implemented.

---

## 🔮 Future Enhancements

- Tamil and additional regional languages
- More verified male and female voices
- Speech speed and pitch controls
- Multiple audio output formats
- User authentication
- Speech generation history
- Database integration
- Favourite voices
- Dark mode
- Improved accessibility
- Automated integration testing
- Enhanced provider fallback handling

---

## 📚 Documentation

| Document | Link |
|---|---|
| API Documentation | [View API Documentation](docs/API.md) |
| Postman Collection | [View Collection](docs/Postman.collection.json) |
| Test Plan | [View Test Plan](docs/TEST-PLAN.md) |
| Presentation Outline | [View Outline](docs/PRESENTATION-OUTLINE.md) |

---

## 👨‍💻 Developer

### Nithin R

**B.E. Computer Science and Engineering
(Artificial Intelligence)**

Sathyabama Institute of Science and Technology,
Chennai, India.

Interests:
- Artificial Intelligence
- Machine Learning
- Java Full-Stack Development
- Python Development
- Software Engineering

[![GitHub](https://img.shields.io/badge/GitHub-Profile-181717?style=for-the-badge&logo=github)](https://github.com/nithin00733)

---

## 🙏 Acknowledgements

- Spring Boot
- React
- Tailwind CSS
- TTS.ai
- Kokoro TTS
- Vercel
- Render
- GitHub

---

<div align="center">

### 🎙️ Transforming Text into Voice with Technology

**Developed as a Java Full-Stack Development
Internship Project**

⭐ Star this repository if you find it useful.

</div>


