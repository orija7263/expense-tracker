
import pandas as pd
data = pd.read_csv("data/labeled.csv")
data["store"]=data["description"].str.split().str[0]

label_counts= data.groupby("store")["label"].nunique()
conflicts= label_counts[label_counts>1]
print(conflicts)

#shows the rows for the conflicting stores only
suspects= data[data["store"].isin(conflicts.index)]
print(suspects[["store","description","label"]].drop_duplicates().sort_values("store"))

kroger = data[data["description"].str.contains("kroger")]
print(kroger[["description", "label"]].drop_duplicates())