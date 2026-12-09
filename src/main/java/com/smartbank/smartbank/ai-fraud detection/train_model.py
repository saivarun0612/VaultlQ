
import pandas as pd
import joblib

from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, classification_report

print("Loading PaySim dataset...")

# Load required columns from the original dataset
df = pd.read_csv(
    "PS_20174392719_1491204439457_log.csv",
    usecols=["amount", "nameOrig", "isFraud"]
)

print("Dataset loaded:", df.shape)

# Calculate transaction count for each sender
print("Calculating transaction counts...")

sender_counts = df["nameOrig"].value_counts()
df["transaction_count"] = df["nameOrig"].map(sender_counts)

# Keep all fraud transactions
fraud_data = df[df["isFraud"] == 1]

# Sample normal transactions to make training manageable
normal_data = df[df["isFraud"] == 0].sample(
    n=min(150000, len(df[df["isFraud"] == 0])),
    random_state=42
)

# Combine fraud and normal transactions
df = pd.concat([fraud_data, normal_data], ignore_index=True)

print("Training dataset:", df.shape)
print("Fraud transactions:", len(fraud_data))
print("Normal transactions:", len(normal_data))

# Input features and target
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

# Train model
model = RandomForestClassifier(
    n_estimators=150,
    random_state=42,
    class_weight="balanced_subsample",
    n_jobs=-1
)

model.fit(X_train, y_train)

# Evaluate model
predictions = model.predict(X_test)

print("\nModel Training Completed!")
print("Accuracy:", accuracy_score(y_test, predictions))
print("\nClassification Report:")
print(classification_report(y_test, predictions, zero_division=0))

# Save trained model
joblib.dump(model, "fraud_model.pkl")

print("\nFraud detection model saved successfully!")
