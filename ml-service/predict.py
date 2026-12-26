import joblib
vectorizer= joblib.load("model/vectorizer.joblib")
model =joblib.load("model/model.joblib")

examples = ["uber trip", "taco bell", "walmart"]
print(model.predict(vectorizer.transform(examples)))