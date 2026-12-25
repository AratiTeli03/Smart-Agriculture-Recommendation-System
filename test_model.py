import joblib
import numpy as np

model = joblib.load("model/crop_model.pkl")

tests = [
    [90, 42, 43, 20.8, 82, 6.5, 202],
    [20, 60, 20, 25, 80, 6.0, 100],
    [100, 10, 10, 30, 40, 6.5, 80],
    [40, 40, 40, 25, 70, 6.5, 150],
    [10, 10, 10, 20, 50, 5.5, 50]
]

for row in tests:
    prediction = model.predict(np.array([row]))
    print(row, "=>", prediction[0])