import pandas as pd
import sys
import os
from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import CountVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score
from sklearn.metrics import classification_report

#load the clean data
#data =pd.read_csv("data/labeled.csv")
# which dataset? use the one given in the command, or the real one by default
#if the user typed an extra word,use it as the file.if inot use the real data
data_path = sys.argv[1] if len(sys.argv) > 1 else "data/labeled.csv"
data = pd.read_csv(data_path)
print("training on:", data_path)
#merge personal care category into OTHER
is_personal=data["label"]=="PERSONAL_CARE"
data.loc[is_personal,"label"]="OTHER"
print(data["label"].value_counts())

#input x and answer y
X=data["description"]
y=data["label"]
#split eighty percent train and twenty percent test
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42, stratify=y
)

print("training rows:", len(X_train))
print("test rows:", len(X_test))

# 5. turn descriptions into numbers
vectorizer = CountVectorizer()
X_train_vec = vectorizer.fit_transform(X_train)   # learn vocabulary + convert
X_test_vec = vectorizer.transform(X_test)          # only convert

print("vocabulary size:", len(vectorizer.vocabulary_))
print("training matrix shape:", X_train_vec.shape)
print("test matrix shape:", X_test_vec.shape)

model = LogisticRegression(max_iter=1000)
model.fit(X_train_vec, y_train)

examples = ["uber trip", "taco bell", "walmart"]
print(model.predict(vectorizer.transform(examples)))

y_pred = model.predict(X_test_vec)

accuracy = accuracy_score(y_test, y_pred)
print("accuracy:", accuracy)

print (classification_report(y_test,y_pred))

#putting 3 things side by side we get the description right answer and the model's answer
results = pd.DataFrame({
    "description": X_test,
    "correct": y_test,
    "predicted": y_pred,
})

#to check how confident is the model?
probs = model.predict_proba(X_test_vec)
results["confidence"] = probs.max(axis=1)

#keeping only the wrong row filtering
mistakes = results[results["correct"] != results["predicted"]]
print(mistakes)

right = results[results["correct"] == results["predicted"]]
print("average confidence when RIGHT:", right["confidence"].mean())
print("average confidence when WRONG:", mistakes["confidence"].mean())

threshold = 0.5
unsure = results[results["confidence"] < threshold]
print("rows the app would ask about", len(unsure))
print("  of those, the model was actually wrong:", (unsure["correct"] != unsure["predicted"]).sum())

import joblib
# make sure the model folder exists (on GitHub it doesn't, since it's gitignored)
os.makedirs("model", exist_ok=True)
joblib.dump(vectorizer,"model/vectorizer.joblib")
joblib.dump(model,"model/model.joblib")

