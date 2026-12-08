# TalentBridge

**Intelligent Resume & Job Matching Platform**

TalentBridge compares a candidate's resume with a job description, identifies skill gaps and provides evidence-based AI explanations through a full-stack web interface.

## Features

- Resume and job description text input or PDF/TXT upload
- Matched and missing skills from a predefined vocabulary
- Semantic similarity using MiniLM embeddings and cosine similarity
- Weighted compatibility score and retrieval-augmented explanations
- PostgreSQL persistence for resumes, jobs and match analyses

## Architecture

```text
Angular / Nginx → Spring Boot REST API → PostgreSQL
                         ↓
              MiniLM → cosine similarity
                         ↓
              Retrieved evidence → Groq LLM
```

| Layer | Technology |
|---|---|
| Frontend | Angular, TypeScript, Nginx |
| Backend | Java, Spring Boot, Spring Data JPA |
| Database | PostgreSQL |
| AI | LangChain4j, all-MiniLM-L6-v2, Groq GPT-OSS-20B |
| Document processing | Apache PDFBox |
| Deployment | Docker Compose, Kubernetes |

## Matching workflow

1. Extract text from uploaded files or accept manually entered text.
2. Identify skills and compare resume and job requirements.
3. Generate embeddings and compute semantic similarity.
4. Retrieve relevant resume excerpts and generate an explanation grounded in the evidence.
5. Persist the analysis and display the results.

The compatibility score combines 60% keyword coverage and 40% semantic similarity. It is a heuristic, not a validated hiring prediction.

## Getting started

Prerequisites: Docker Desktop with Compose, and a Groq API key. Set `GROQ_API_KEY` in your shell environment; never commit the key.

```sh
docker compose up --build -d
```

Open http://localhost:4200.

For local Kubernetes, build the images using Compose, create the `talentbridge-secrets` secret with `DB_PASSWORD` and `GROQ_API_KEY`, then apply the manifests:

```sh
kubectl apply -f k8s/deployment.yaml
kubectl port-forward service/frontend 4200:80
```

## Limitations

- Text-based PDF and TXT only; no OCR. Backend upload limit is 5 MB; reverse-proxy limits may be lower.
- Skill extraction uses a predefined vocabulary.
- Generated explanations may contain inaccuracies.
- No authentication; intended for local demonstration, not production hiring.

## Author

Ishwari Dekhane — B.Tech Computer Science & Engineering (AI & Analytics).
