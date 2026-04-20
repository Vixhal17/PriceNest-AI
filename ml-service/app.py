from pathlib import Path
from typing import List

import joblib
import pandas as pd
from fastapi import FastAPI
from pydantic import BaseModel

BASE_DIR = Path(__file__).resolve().parent
MODEL_PATH = BASE_DIR / "artifacts" / "price_model.joblib"

app = FastAPI(title="Real Estate ML Prediction Service")


class PredictRequest(BaseModel):
    location: str
    area_sqft: float
    bedrooms: int
    bathrooms: int
    amenities_score: float


class PredictResponse(BaseModel):
    predicted_price: float
    model_version: str


bundle = joblib.load(MODEL_PATH)
model = bundle["model"]
model_version = bundle["model_version"]


@app.get("/health")
def health() -> dict:
    return {"status": "ok", "model_version": model_version}


@app.post("/predict", response_model=PredictResponse)
def predict(payload: PredictRequest) -> PredictResponse:
    df = pd.DataFrame(
        [
            {
                "location": payload.location,
                "area_sqft": payload.area_sqft,
                "bedrooms": payload.bedrooms,
                "bathrooms": payload.bathrooms,
                "amenities_score": payload.amenities_score,
            }
        ]
    )
    prediction = float(model.predict(df)[0])
    return PredictResponse(predicted_price=round(prediction, 2), model_version=model_version)


@app.post("/predict-batch")
def predict_batch(payloads: List[PredictRequest]) -> dict:
    rows = [
        {
            "location": p.location,
            "area_sqft": p.area_sqft,
            "bedrooms": p.bedrooms,
            "bathrooms": p.bathrooms,
            "amenities_score": p.amenities_score,
        }
        for p in payloads
    ]
    predictions = model.predict(pd.DataFrame(rows))
    return {
        "predictions": [round(float(x), 2) for x in predictions],
        "model_version": model_version,
    }
