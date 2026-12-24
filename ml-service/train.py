import pandas as pd
from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import CountVectorizer
#load the clean data
data =pd.read_csv("data/labeled.csv")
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