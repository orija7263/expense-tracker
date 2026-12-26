import re
import pandas as pd
import glob
CATEGORY_MAP={
    # ----- Chase -----
    "Travel": "TRANSPORTATION",
    "Gas": "TRANSPORTATION",
    "Food & Drink": "FOOD",
    "Groceries": "GROCERIES",
    "Shopping": "SHOPPING",
    "Education": "EDUCATION",
    "Entertainment": "ENTERTAINMENT",
    "Health & Wellness": "HEALTH",
    "Personal": "PERSONAL_CARE",
    "Professional Services": "OTHER",

    # ----- Capital One -----
    "Dining": "FOOD",
    "Gas/Automotive": "TRANSPORTATION",
    "Other Travel": "TRANSPORTATION",
    "Merchandise": "SHOPPING",
    "Health Care": "HEALTH",
    "Other": "OTHER",
    "Other Services": "OTHER",
    # "Entertainment" is already above, since both banks use the same name
}
def clean_text(text):
    text=text.lower()
    text=re.sub(r"[^a-z]"," ",text)
    text=re.sub(r"\s+"," ",text)
    text=text.strip()

    return text
tables=[] # an empty list,where we add the cleaned file
for path in glob.glob("data/*.csv"):
        if path.endswith("labeled.csv"):
            continue  # skipping our own output file
        df=pd.read_csv(path)
        print ("reading",path,"rows:",len(df))

        if "Type"in df.columns:
            df=df[df["Type"]=="Sale"]
            df["amount"]=-df["Amount"]
        else:
            df=df[df["Debit"].notna()]
            df["amount"]=df["Debit"]

        df["label"] =df["Category"].map(CATEGORY_MAP)
        df["description"]=df["Description"].apply(clean_text)
        tables.append(df[["description", "amount", "label"]])

data = pd.concat(tables)
# the two banks label these stores differently, so make them consistent
is_whole= data["description"].str.contains("wholefds")
data.loc[is_whole,"label"]="GROCERIES"

is_desi=data["description"].str.contains("desi indian grocery")
data.loc[is_desi,"label"]="GROCERIES"

is_mymav=data["description"].str.contains("mymav")
data.loc[is_mymav,"label"]="EDUCATION"

is_kroger = data["description"].str.contains("kroger")
data.loc[is_kroger,"label"]="GROCERIES"

is_india= data["description"].str.contains("india bazaar")
data.loc[is_india,"label"]="GROCERIES"

data.to_csv("data/labeled.csv", index=False)
print("total rows:", len(data))
print(data["label"].value_counts())
print("unmatched:", data["label"].isna().sum())
