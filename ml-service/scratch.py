import re
def clean_text(text):
    text=text.lower()
    text=re.sub(r"[^a-z]"," ",text)
    text=re.sub(r"\s+"," ",text)
    text=text.strip()

    return text
print(clean_text("UBER   *TRIP"))
print(clean_text("LYFT *1 RIDE 10-22"))
print(clean_text("TACO BELL #4421"))