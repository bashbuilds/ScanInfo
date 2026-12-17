# ScanInfo – AI-Powered Object Recognition Android App

ScanInfo is an Android application that allows users to take a picture or select an image from their gallery and receive AI-generated information about the object in the image.

The application uses a Java-based Android interface and a Node.js backend connected to the OpenAI API to analyze images and return useful information.

## Features

- Capture images using the device camera.
- Select images from the device gallery.
- Analyze images using AI.
- Identify objects and display their names and categories.
- Display descriptions, common uses, and interesting facts.
- Communicate with a Node.js backend through a REST API.

## Technologies Used

### Android Application
- Java
- XML
- Android Studio
- Android CameraX
- Android Image Picker
- HTTP Networking
- JSON

### Backend
- Node.js
- Express.js
- OpenAI API
- REST API
- CORS
- dotenv

## Project Structure

```text
ScanInfo/
│
├── AndroidApp/
│   ├── app/
│   ├── gradle/
│   ├── build.gradle.kts
│   └── settings.gradle.kts
│
├── scaninfo-server/
│   ├── server.js
│   ├── package.json
│   └── package-lock.json
│
└── .gitignore
```

## How It Works

1. The user captures an image or selects one from the gallery.
2. The Android application converts the image into Base64 format.
3. The image is sent to the Node.js backend through an HTTP POST request.
4. The backend sends the image to the OpenAI API for analysis.
5. The backend returns the analysis as JSON.
6. The Android application displays the identified object and its information.

## Backend Setup

### Requirements

- Node.js and npm
- An OpenAI API key

### Installation

1. Open the `scaninfo-server` folder in your terminal.
2. Install the dependencies:

```bash
npm install
```

3. Create a `.env` file inside the `scaninfo-server` folder.

4. Add your OpenAI API key:

```env
OPENAI_API_KEY=your_openai_api_key
```

Replace `your_openai_api_key` with your own API key.

5. Start the backend:

```bash
node server.js
```

The backend should start on port 3000.

## Android App Setup

1. Open the `AndroidApp` folder in Android Studio.
2. Allow Gradle to sync.
3. Make sure the backend is running.
4. Update the server URL in `ApiClient.java` to use your computer's current local IPv4 address:

```java
private static final String SERVER_URL =
        "http://YOUR_COMPUTER_IP:3000/analyze";
```

5. Connect your Android device to the same Wi-Fi network as your computer.
6. Run the application.

**Note:** The local HTTP server address is intended for development and testing. A production deployment should use a secured HTTPS backend.

## Security

- Keep your OpenAI API key inside the backend `.env` file.
- Never upload `.env` files or API keys to GitHub.
- Do not place private API keys directly inside Android source code.

## Learning Objectives

This project demonstrates practical experience with:

- Android application development using Java.
- Building user interfaces with XML.
- Image selection and camera integration.
- REST API integration.
- Base64 image encoding.
- Node.js backend development.
- JSON data handling.
- Integrating AI-powered image analysis.

## Developer

**Bashiru Faruq**

Android Developer | Mobile Application Developer

GitHub: https://github.com/bashbuilds

LinkedIn: https://www.linkedin.com/in/bashiru-faruq

*Building mobile solutions that solve real problems.*

---

**Project:** ScanInfo  
**Status:** In Development
## Application Screenshots

Here are some screenshots of the ScanInfo Android application.

### Home Screen

![ScanInfo Home Screen](screenshots/home_page.webp.jpeg)

### AI Object Recognition – Scan Result

![ScanInfo Scan Result 1](screenshots/scan_result_1.webp.jpeg)

![ScanInfo Scan Result 2](screenshots/scan_result_2.webp.jpeg)
## System Architecture

ScanInfo follows a client-server architecture. The Android application handles user interactions and image selection, while the Node.js backend processes image-analysis requests using the OpenAI API.

### Architecture Flow

```text
┌─────────────────────────────┐
│       Android App           │
│                             │
│  Java + XML                 │
│  Camera / Gallery           │
└──────────────┬──────────────┘
               │
               │ Image converted
               │ to Base64
               ▼
┌─────────────────────────────┐
│       Node.js Backend       │
│                             │
│  Express.js REST API        │
│  POST /analyze              │
└──────────────┬──────────────┘
               │
               │ Image request
               ▼
┌─────────────────────────────┐
│         OpenAI API          │
│                             │
│     AI Image Analysis       │
└──────────────┬──────────────┘
               │
               │ Analysis response
               ▼
┌─────────────────────────────┐
│       Node.js Backend       │
│                             │
│       JSON Response         │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│        Android App          │
│                             │
│  Displays object name,      │
│  category, description,     │
│  uses and interesting facts │
└─────────────────────────────┘
```

### Main Components

**1. Android Application**
- Built using Java and XML.
- Handles camera and gallery image selection.
- Converts images into Base64 format.
- Sends requests to the backend.
- Displays AI-generated results.

**2. Node.js Backend**
- Built using Node.js and Express.js.
- Provides the `/analyze` REST API endpoint.
- Receives image data from the Android application.
- Communicates with the OpenAI API.
- Returns analysis results in JSON format.

**3. OpenAI API**
- Processes submitted images.
- Identifies objects.
- Generates descriptions, uses and interesting facts.

### Data Communication

The Android application communicates with the backend using HTTP POST requests with JSON payloads.

The backend communicates with the OpenAI API and returns structured JSON data to the Android application.