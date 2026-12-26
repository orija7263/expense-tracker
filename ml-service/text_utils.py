import re
def clean_text(text):
    text=text.lower()
    text=re.sub(r"[^a-z]"," ",text)
    text=re.sub(r"\s+"," ",text)
    text=text.strip()

    return text
