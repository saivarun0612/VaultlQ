
import os
import glob
import pandas as pd
import joblib

from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, classification_report

# Get the current script folder
BASE_DIR = os.path.dirname(os.path.abspath(__file__))

print("Loading PaySim dataset...")

# Find CSV dataset automatically
csv_files = glob.glob(os.path.join(BASE_DIR, "*.csv"))

if not csv_files:
    raise FileNotFoundError("CSV dataset not found in AI folder!")

DATASET_PATH = csv_files[0]
print("Dataset found:", DATASET_PATH)

# Load required columns
df = pd.read_csv(
    DATASET_PATH,
    usecols=["amount", "nameOrig", "isFraud"]
)

print("Dataset loaded:", df.shape)

# Calculate transaction count
print("Calculating transaction counts...")

sender_counts = df["nameOrig"].value_counts()
df["transaction_count"] = df["nameOrig"].map(sender_counts)

# Keep all fraud transactions
fraud_data = df[df["isFraud"] == 1]

# Sample normal transactions
normal_data = df[df["isFraud"] == 0].sample(
    n=min(150000, len(df[df["isFraud"] == 0])),
    random_state=42
)

# Combine datasets
df = pd.concat(
    [fraud_data, normal_data],
    ignore_index=True
)

print("Training dataset:", df.shape)
print("Fraud transactions:", len(fraud_data))
print("Normal transactions:", len(normal_data))

# Features and target
X = df[["amount", "transaction_count"]]
y = df["isFraud"]

# Split dataset
X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.2,
    random_state=42,
    stratify=y
)

print("Training Random Forest model...")

# Optimized Random Forest
model = RandomForestClassifier(
    n_estimators=40,
    max_depth=18,
    min_samples_leaf=5,
    max_features="sqrt",
    random_state=42,
    class_weight="balanced_subsample",
    n_jobs=-1
)

# Train model
model.fit(X_train, y_train)

# Evaluate model
predictions = model.predict(X_test)

print("\nModel Training Completed!")
print("Accuracy:", accuracy_score(y_test, predictions))

print("\nClassification Report:")
print(classification_report(
    y_test,
    predictions,
    zero_division=0
))

# Save compressed model in the same folder
MODEL_PATH = os.path.join(BASE_DIR, "fraud_model.pkl")

joblib.dump(model, MODEL_PATH, compress=3)

print("\nFraud detection model saved successfully!")

# Display model size
model_size = os.path.getsize(MODEL_PATH) / (1024 * 1024)

print(f"Model size: {model_size:.2f} MB")
