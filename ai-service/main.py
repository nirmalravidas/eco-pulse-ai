from fastapi import FastAPI, File, UploadFile
from fastapi.responses import JSONResponse
from pydantic import BaseModel
from typing import Optional, Any
import pandas as pd
import base64

app = FastAPI(title="EcoPulse AI Service")


class PredictRequest(BaseModel):
    dataset_id: Optional[int]
    params: Optional[dict] = None


@app.post("/ai/analyze")
async def analyze(file: UploadFile | None = File(None), payload: dict[Any, Any] | None = None):
    contents = None
    if file is not None:
        contents = await file.read()
    elif payload and isinstance(payload, dict) and payload.get("content"):
        try:
            contents = base64.b64decode(payload.get("content"))
        except Exception:
            return JSONResponse({"status": "error", "message": "invalid base64 content"}, status_code=400)

    if contents is None:
        return JSONResponse({"status": "error", "message": "no file provided"}, status_code=400)

    try:
        if isinstance(contents, bytes):
            df = pd.read_csv(pd.io.common.BytesIO(contents))
        else:
            df = pd.read_csv(contents)
        summary = {
            "rows": len(df),
            "columns": list(df.columns)[:10]
        }
    except Exception:
        summary = {"message": "uploaded file processed (non-CSV or read error)"}
    return {"status": "ok", "summary": summary}


@app.get("/")
async def root():
    return {"status": "ok", "service": "EcoPulse AI service"}


@app.post("/ai/predict")
async def predict(req: PredictRequest):
    # Return a mocked prediction
    return {"status": "ok", "predictions": [0.1, 0.2, 0.15], "meta": {"dataset_id": req.dataset_id}}


@app.post("/ai/generate-summary")
async def generate_summary(payload: dict[Any, Any]):
    # Very small text-based stub
    text = payload.get("text") if isinstance(payload, dict) else None
    if not text:
        return {"status": "error", "message": "no text provided"}
    # naive summary: first 200 chars
    return {"status": "ok", "summary": text[:200]}


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
