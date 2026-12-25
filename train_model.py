import pandas as pd
import joblib

from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import accuracy_score

# Step 1: Load Dataset
data = pd.read_csv("dataset/Crop_recommendation.csv")

print("Dataset Loaded Successfully!")
print(data.head())

# Step 2: Separate Input and Output
X = data.drop("label", axis=1)
y = data["label"]

# Step 3: Split Dataset
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42
)

# Step 4: Create Model
model = RandomForestClassifier(
    n_estimators=100,
    random_state=42
)

# Step 5: Train Model
model.fit(X_train, y_train)

# Step 6: Test Model
y_pred = model.predict(X_test)

accuracy = accuracy_score(y_test, y_pred)

print("Model Training Completed!")
print("Model Accuracy:", accuracy * 100, "%")

# Step 7: Save Model
joblib.dump(model, "model/crop_model.pkl")

print("Model Saved Successfully!")