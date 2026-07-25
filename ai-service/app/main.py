from fastapi import FastAPI
from pydantic import BaseModel
import pickle
import numpy as np
import os

app = FastAPI(title="SmartCommerce AI Service")

class OrderData(BaseModel):
    amount: float
    customer_history_score: float
    time_of_day: int
    category_risk: float

model_path = os.path.join(os.path.dirname(__file__), "model.pkl")

try:
    with open(model_path, "rb") as f:
        model = pickle.load(f)
except FileNotFoundError:
    model = None

@app.post("/predict/failure-risk")
def predict_failure_risk(data: OrderData):
    if model is None:
        return {"risk_score": 0.5, "message": "Model not trained yet."}
    
    features = np.array([[
        data.amount,
        data.customer_history_score,
        data.time_of_day,
        data.category_risk
    ]])
    
    risk_prob = model.predict_proba(features)[0][1]
    return {"risk_score": float(risk_prob)}
