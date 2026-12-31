FROM python:3.12-slim

WORKDIR /app

# install everything, including pandas (needed to train the demo model)
COPY requirements.txt requirements-dev.txt ./
RUN pip install --no-cache-dir -r requirements-dev.txt

# copy the code (data/ and .venv/ are excluded by .dockerignore)
COPY . .

# use the real model if it exists (my laptop); otherwise train the demo one (server, CI)
RUN test -f model/model.joblib || python train.py demo/sample.csv

CMD ["uvicorn", "app:app", "--host", "0.0.0.0", "--port", "8000"]