import glob
import pandas as pd

files = glob.glob("data/*.csv")   # every .csv file in the data folder
print("found files:", files)

chase_tables = []
capone_tables = []

for path in files:
    df = pd.read_csv(path)
    if "Debit" in df.columns:
        capone_tables.append(df)
    elif "Amount" in df.columns:
        chase_tables.append(df)
    else:
        print("unknown format, skipping:", path)

chase = pd.concat(chase_tables)     # stack all Chase files into one table
capone = pd.concat(capone_tables)   # same for Capital One

for name, df in [("Chase", chase), ("Capital One", capone)]:
    print(f"===== {name} =====")
    print("rows:", len(df))
    print(df["Category"].value_counts())
    print()

print("Chase 'Type' values:")
print(chase["Type"].value_counts())
print("Top merchants in Chase 'Travel':")
travel = chase[chase["Category"] == "Travel"]
print(travel["Description"].value_counts().head(15))