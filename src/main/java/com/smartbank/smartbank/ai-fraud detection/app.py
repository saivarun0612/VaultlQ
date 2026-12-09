
from fastapi import FastAPI
from pydantic import BaseModel
import joblib
import pandas as pd

app = FastAPI(title="Smart Bank Fraud Detection API")

# Load trained Random Forest model
model = joblib.load("fraud_model.pkl")


class Transaction(BaseModel):
    amount: float
    transaction_count: int


@app.get("/")
def home():
    return {
        "message": "Smart Bank AI Fraud Detection API is running"
    }


@app.post("/predict")
def predict_fraud(transaction: Transaction):

    data = pd.DataFrame([{
        "amount": transaction.amount,
        "transaction_count": transaction.transaction_count
    }])

    # Predict transaction
    prediction = model.predict(data)[0]

    # Calculate fraud probability
    fraud_class_index = list(model.classes_).index(1)

    fraud_probability = model.predict_proba(data)[0][fraud_class_index]

    probability_percentage = round(
        float(fraud_probability) * 100, 2
    )

    result = "Suspicious" if prediction == 1 else "Normal"

    return {
        "amount": transaction.amount,
        "prediction": result,
        "fraud_probability": probability_percentage
    }
