# TalentBridge - Intelligent Resume and Job Matching Platform

TalentBridge is a full-stack AI-powered application that compares resumes with job descriptions and generates compatibility reports.

## Features

- Resume and job description text input
- Matched and missing skill identification
- Semantic similarity using MiniLM embeddings
- Weighted compatibility scoring
- RAG-based AI explanations using Groq
- PostgreSQL database persistence
- Docker Compose deployment
- Local Kubernetes deployment

## Technology Stack

- Frontend: Angular, TypeScript, Nginx
- Backend: Java, Spring Boot, REST API
- Database: PostgreSQL
- AI: LangChain4j, MiniLM, Groq GPT-OSS-20B
- DevOps: Docker, Docker Compose, Kubernetes

## Architecture

Angular -> Spring Boot REST API -> Service Layer -> PostgreSQL

The backend uses embeddings and cosine similarity to retrieve relevant resume evidence and generate AI-powered explanations.

## Compatibility Score

Final score = 60% keyword matching + 40% semantic similarity.

This is a heuristic score, not a validated hiring prediction.

## Run Using Docker

Set GROQ_API_KEY as an environment variable.

Run:

    docker compose up --build -d

Open http://localhost:4200

## Kubernetes

Kubernetes manifests are available in k8s/deployment.yaml.

Create the talentbridge-secrets Secret with DB_PASSWORD and GROQ_API_KEY before applying the manifests.

    kubectl apply -f k8s/deployment.yaml
    kubectl port-forward service/frontend 4200:80

## Testing

Sample end-to-end functionality tested successfully using Docker Compose and local Kubernetes.

## Limitations

- Text input only
- Predefined skill vocabulary
- AI explanations may contain inaccuracies
- No authentication
- Local demonstration, not production-ready

## Author

Ishwari Dekhane

### File Upload
Supports PDF and TXT uploads for resumes and job descriptions using Apache PDFBox. Maximum file size: 5 MB. Scanned PDFs are not supported.
