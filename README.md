# 🏋️ MotionGrade

**Computer-vision coaching that grades every rep of your lift.** Upload a workout clip, pick your exercise, and get instant biomechanical feedback with an annotated skeleton video — powered by MediaPipe Pose, FastAPI, Spring Boot, and Next.js.

<p align="center">
  <img src="docs/motiongrade-banner.png" alt="MotionGrade — AI Exercise Form Analyzer" width="100%" />
</p>

---

## ✨ Features

### 🎥 Video Upload & Exercise Selection
- Drag-and-drop or browse to upload workout clips (`MP4`, `MOV`, `AVI`, `MKV` — up to 500 MB)
- **12 supported exercises** across 4 muscle groups: Legs, Chest, Shoulders, and Back
- Inline camera-angle guidance per lift (`Side view`, `Front view`, `Any angle`)
- Real-time upload & processing progress bar with safe request cancellation on navigation

### 🎯 AI Form Analysis
- **MediaPipe Pose** tracks 33 body landmarks across every frame
- Rule-based biomechanical classifiers evaluate key joint angles against exercise-specific thresholds
- Clear overall grade: **Solid form** · **Room to improve** · **Needs work**
- Aspect-by-aspect feedback (`ok`, `warning`, `error`) covering depth, back angle, knee alignment, elbow angle, bar path, lockout, and more
- Automatic camera-angle validation with a clear error card when filmed from the wrong perspective

### 📹 Joint-Tracked Skeleton Visualization
- Frame-by-frame skeleton overlay rendered with OpenCV and re-encoded to browser-ready H.264 MP4 (`+faststart`) via FFmpeg
- Active joint angle arcs and degree labels with dynamic **green / orange / red** status coloring
- Near-side filtering on side-view exercises so overlays remain clean and readable
- Smooth in-browser seeking via HTTP Range streaming (`Accept-Ranges: bytes`)

### 📊 Session History
- All past reports and tracked videos saved privately per user in MySQL
- Browse your archive by date with compact grade badges at a glance
- Open any session to replay the joint-tracked clip and review aspect notes
- Delete individual sessions or clear your entire history with one click

### 🔐 Authentication & Local Privacy
- **Self-hosted & local-first** — your workout videos stay on your own machine
- Email + password registration and sign-in
- Stateless JWT authentication with 7-day token expiration

---

## 🏋️ Supported Exercises

| Muscle Group | Exercise | Recommended Camera View | Evaluated Aspects |
| :--- | :--- | :--- | :--- |
| **Legs** | Squat | Side view | Knee alignment, Depth, Back angle, Hip hinge |
| **Legs** | Lunge | Side view | Front knee depth, Torso position, Back knee, Stride |
| **Legs** | Romanian Deadlift | Side view | Hip hinge, Back position, Knee bend, Bar path |
| **Chest** | Bench Press | Any angle | Bar path, Elbow angle, Arch position, Grip width |
| **Chest** | Incline Bench Press | Side view | Bar path, Elbow angle, Bench angle, Grip width |
| **Chest** | Push-up | Side view | Body alignment, Elbow angle, Depth, Hand placement |
| **Shoulders** | Overhead Press | Any angle | Bar path, Back lean, Lockout, Elbow position |
| **Shoulders** | Lateral Raise | Any angle | Arm angle, Shoulder height, Body swing, Elbow bend |
| **Shoulders** | Upright Row | Front view | Pull height, Elbow bend, Body swing, Bar path |
| **Back** | Pull-up | Any angle | Full extension, Chin over bar, Body swing, Grip |
| **Back** | Barbell Row | Side view | Back angle, Elbow path, Hip hinge, Bar path |
| **Back** | Deadlift | Side view | Back position, Hip hinge, Bar path, Lockout |

---

## 🏗️ Architecture

MotionGrade runs as four Docker Compose services coordinated with health checks and a shared volume for rendered skeleton videos:

```mermaid
flowchart LR
    User["Browser (Next.js 14 :3000)"] -->|"REST + JWT / Range Video"| Backend["Spring Boot API (:8080)"]
    Backend -->|"Multipart Video + exercise_id"| ML["FastAPI ML Service (:8000)"]
    Backend -->|"Users, Analyses, Feedback"| DB[("MySQL 8.0 (:3306)")]
    ML -.->|"Writes H.264 Skeleton MP4"| Vol[("Shared Docker Volume")]
    Backend -.->|"Streams MP4"| Vol
```

---

## 🛠️ Tech Stack

### Frontend
![Next.js](https://img.shields.io/badge/Next.js-black?style=for-the-badge&logo=next.js&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-%23007ACC.svg?style=for-the-badge&logo=typescript&logoColor=white)
![TailwindCSS](https://img.shields.io/badge/Tailwind-%2338B2AC.svg?style=for-the-badge&logo=tailwind-css&logoColor=white)

### Backend
![Java](https://img.shields.io/badge/Java_21-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-%236DB33F.svg?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1.svg?style=for-the-badge&logo=mysql&logoColor=white)

### ML Service
![Python](https://img.shields.io/badge/Python_3.10-3670A0?style=for-the-badge&logo=python&logoColor=ffdd54)
![FastAPI](https://img.shields.io/badge/FastAPI-005571?style=for-the-badge&logo=fastapi)
![OpenCV](https://img.shields.io/badge/OpenCV-%235C3EE8.svg?style=for-the-badge&logo=opencv&logoColor=white)
![MediaPipe](https://img.shields.io/badge/MediaPipe-0097A7?style=for-the-badge&logoColor=white)

### DevOps
![Docker](https://img.shields.io/badge/Docker-%230db7ed.svg?style=for-the-badge&logo=docker&logoColor=white)

---

## 🚀 Getting Started

### Prerequisites

- Docker Engine 20.10+ and Docker Compose 2.0+
- ~6 GB available RAM (the pose-estimation ML service is memory-intensive)
- ~8 GB free disk space (the ML image installs MediaPipe, OpenCV, FFmpeg, and CPU-only PyTorch)

### Running with Docker

1. **Clone the repository**
   ```bash
   git clone https://github.com/iareebmohsin/MotionGrade.git
   cd MotionGrade
   ```

2. **Configure environment files**
   ```bash
   cp .env.example .env
   cp frontend/.env.example frontend/.env
   ```
   Edit `.env` and set your own credentials:
   ```env
   MYSQL_ROOT_PASSWORD=your_root_password
   MYSQL_DATABASE=motiongrade_db
   MYSQL_USER=motiongrade
   MYSQL_PASSWORD=your_password
   JWT_SECRET=your_secret_key_minimum_32_characters_long
   ```
   `frontend/.env` is pre-configured (`NEXT_PUBLIC_API_URL=http://localhost:8080`) for local Docker and needs no changes.

3. **Build and start all services**
   ```bash
   docker compose up --build
   ```
   > The initial build downloads Python/ML dependencies and may take a few minutes; subsequent starts are fast.

4. **Open MotionGrade**
   - **Web App**: `http://localhost:3000`
   - **Backend Health**: `http://localhost:8080/actuator/health`
   - **ML Service Health**: `http://localhost:8000/health`

---

## 📁 Project Structure

```text
MotionGrade/
├── frontend/          # Next.js 14 App Router UI (TypeScript + Tailwind CSS)
├── backend/           # Spring Boot 3.2 REST API, JWT auth, JPA, video streaming
├── ml/                # FastAPI + MediaPipe Pose + 12 exercise classifiers + OpenCV/FFmpeg renderer
├── db/                # MySQL 8.0 schema initialization (init.sql)
├── docs/              # Documentation assets (README banner)
└── compose.yaml       # Multi-service Docker Compose orchestration
```

---

## 👨‍💻 Author

**Areeb Mohsin**
- GitHub: [@iareebmohsin](https://github.com/iareebmohsin)
