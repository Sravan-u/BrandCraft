# BrandCraft — AI-Powered Branding Platform

## Quick Start

### Prerequisites
- Node.js 18+
- Java 17+, Maven
- Python 3.10+
- MySQL 8+

---

## 1. Database Setup
```bash
cd database
mysql -u root -p < schema.sql
```

## 2. AI Service (Python)
```bash
cd ai-service
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

## 3. Backend (Spring Boot)
```bash
cd backend
# Edit src/main/resources/application.properties with your DB credentials
mvn spring-boot:run
# Runs on http://localhost:8080
```

## 4. Frontend (React)
```bash
cd frontend
npm install
npm start
# Opens http://localhost:3000
```

---

## Architecture
```
React (3000) → Spring Boot (8080) → Python FastAPI (8000)
                    ↓
                 MySQL (3306)
```

## Features
- AI logo generation (Stable Diffusion)
- Color palette generation
- Tagline generation (LLM)
- Typography recommendation
- Brand consistency validation
- Brand kit export (ZIP with SVG, PNG, CSS)
