import re
import pandas as pd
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