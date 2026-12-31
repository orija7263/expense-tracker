from fastapi.testclient import TestClient
from app import app
from text_utils import clean_text

client = TestClient(app)

VALID_CATEGORIES = {
    "TRANSPORTATION", "FOOD", "GROCERIES", "PERSONAL_CARE", "OTHER",
    "RENT", "SHOPPING", "EDUCATION", "HEALTH", "ENTERTAINMENT",
}

#checks my cleaning : messy blank texxt should become lowercase letters only.
#this is the fix for the training/serving skew bug(0.84->0.966)
def test_clean_text_removes_symbols_and_numbers():
    assert clean_text("LYFT *1RIDE 12-24") == "lyft ride"

#checks /predict answers properly : 200 OK, a category Spring knows
#and a confidence between 0 and 1. doesnot check the exact category
#because the demo model in CI might guess differently than my real model
def test_predict_returns_category_and_confidence():
    response = client.post("/predict", json={"description": "uber trip"})
    assert response.status_code == 200
    body = response.json()
    assert body["category"] in VALID_CATEGORIES
    assert 0 <= body["confidence"] <= 1

#checks bad input : no description in the body should give 422,
# same idea as @Valid giving 400 in Spring Boot
def test_predict_without_description_returns_422():
    response = client.post("/predict", json={})
    assert response.status_code == 422