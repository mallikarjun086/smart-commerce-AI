import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestClassifier
import pickle
import os

def train_model():
    print("Generating synthetic data...")
    np.random.seed(42)
    n_samples = 1000
    
    amounts = np.random.exponential(100, n_samples)
    history_scores = np.random.uniform(0, 1, n_samples)
    time_of_day = np.random.randint(0, 24, n_samples)
    category_risks = np.random.uniform(0, 1, n_samples)
    
    labels = []
    for i in range(n_samples):
        risk = (amounts[i] / 500) + (1 - history_scores[i]) + (category_risks[i])
        labels.append(1 if risk > 1.5 else 0)
        
    X = np.column_stack((amounts, history_scores, time_of_day, category_risks))
    y = np.array(labels)
    
    print("Training Random Forest Classifier...")
    model = RandomForestClassifier(n_estimators=100, random_state=42)
    model.fit(X, y)
    
    model_path = os.path.join(os.path.dirname(__file__), "model.pkl")
    print(f"Saving model to {model_path}...")
    with open(model_path, "wb") as f:
        pickle.dump(model, f)
    print("Done!")

if __name__ == "__main__":
    train_model()
