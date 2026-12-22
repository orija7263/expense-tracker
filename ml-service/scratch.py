import re
import pandas as pd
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
print(clean_text("UBER   *TRIP"))
print(clean_text("LYFT *1 RIDE 10-22"))
print(clean_text("TACO BELL #4421"))
chase =pd.read_csv("data/chase_account1.csv")
print("the no of rows before filtering: ", len(chase))
print(chase["Type"].value_counts())
chase=chase[chase["Type"]=="Sale"]
print("the no of rows after filtering: ",len(chase))

capone=pd.read_csv("data/capitalone.csv")
print("The number of rows before filtering: ",len(capone))
print(capone["Category"].value_counts())
capone=capone[capone["Debit"].notna()]
print("The number of rows after filtering: ",len(capone))

print(CATEGORY_MAP["Dining"])
print(CATEGORY_MAP["Travel"])
#takes the bank category column then look up each value in my dictionary and get back you enum name and save the results in label
chase["label"]=chase["Category"].map(CATEGORY_MAP)
capone["label"]=capone["Category"].map(CATEGORY_MAP)
print (chase["label"].value_counts())
print(capone["label"].value_counts())
print("chase unmatched: ", chase["label"].isna().sum())
print("capone unmatched: ",capone["label"].isna().sum())

chase["description"]=chase["Description"].apply(clean_text)
capone["description"]=capone["Description"].apply (clean_text)

chase["amount"]=-chase["Amount"]
capone["amount"]=capone["Debit"]

print(chase[["description","label"]].head())

table_one= chase[["description","amount","label"]]
table_two= capone[["description","amount","label"]]
# stack data on top of each other
data= pd.concat([table_one,table_two])
#saves inside data
data.to_csv("data/labeled.csv",index=False)
print("total rows: ",len (data))
print(data["label"].value_counts())