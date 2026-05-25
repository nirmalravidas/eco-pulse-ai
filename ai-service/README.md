# EcoPulse AI — AI Service (FastAPI)

This is a lightweight FastAPI service used as the AI/ML microservice for EcoPulse.

Endpoints:
- GET `/` — health endpoint
- POST `/ai/analyze` — accepts a CSV upload and returns a small summary.
- POST `/ai/predict` — accepts JSON request and returns mock predictions.
- POST `/ai/generate-summary` — accepts JSON with `text` and returns a naive summary.

Run locally:

```bash
cd ai-service
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn main:app --reload
```
