from fastapi import FastAPI
from pydantic import BaseModel
import joblib
from text_utils import clean_text

app = FastAPI()

#load once, when the server starts
vectorizer = joblib.load("model/vectorizer.joblib")
model= joblib.load ("model/model.joblib")

#what the request body must look like
class ExpenseText (BaseModel):
    description: str


@app.get("/hello")
def hello():
    return {"message": "hello from the ML service"}

@app.post("/predict")
def predict(expense: ExpenseText):
    cleaned = clean_text(expense.description)
    X = vectorizer.transform([cleaned])
    category = model.predict(X)[0]
    confidence = model.predict_proba(X).max()

    return {"category": str(category), "confidence": float(confidence)}
