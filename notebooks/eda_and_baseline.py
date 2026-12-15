"""
Exploratory data analysis and baseline models for CreditWise (Python side).

Compares Logistic Regression and Random Forest with scikit-learn on the same
80/20 stratified split the Java service uses, so the Java model can be checked
against a well-known library.

Usage:  pip install pandas scikit-learn
        python notebooks/eda_and_baseline.py
"""
from pathlib import Path

import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (accuracy_score, f1_score, precision_score,
                             recall_score, roc_auc_score)
from sklearn.model_selection import train_test_split
from sklearn.pipeline import make_pipeline
from sklearn.preprocessing import StandardScaler

DATA = Path(__file__).resolve().parent.parent / "src" / "main" / "resources" / "data" / "credit_data.csv"
TARGET = "default"


def eda(df: pd.DataFrame) -> None:
    print("=== Shape ===")
    print(df.shape)
    print("\n=== Missing values ===")
    print(int(df.isna().sum().sum()))
    print("\n=== Class balance ===")
    print(df[TARGET].value_counts(normalize=True).round(3))
    print("\n=== Correlation with default ===")
    print(df.corr(numeric_only=True)[TARGET].drop(TARGET).sort_values().round(3))


def evaluate(name, model, X_test, y_test) -> dict:
    proba = model.predict_proba(X_test)[:, 1]
    pred = (proba >= 0.5).astype(int)
    return {
        "model": name,
        "accuracy": accuracy_score(y_test, pred),
        "precision": precision_score(y_test, pred),
        "recall": recall_score(y_test, pred),
        "f1": f1_score(y_test, pred),
        "roc_auc": roc_auc_score(y_test, proba),
    }


def main() -> None:
    df = pd.read_csv(DATA)
    eda(df)

    X, y = df.drop(columns=[TARGET]), df[TARGET]
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, stratify=y, random_state=42)

    logreg = make_pipeline(StandardScaler(), LogisticRegression(max_iter=1000))
    forest = RandomForestClassifier(n_estimators=300, max_depth=8, random_state=42, n_jobs=-1)
    logreg.fit(X_train, y_train)
    forest.fit(X_train, y_train)

    results = pd.DataFrame([
        evaluate("Logistic Regression (scikit-learn)", logreg, X_test, y_test),
        evaluate("Random Forest (scikit-learn)", forest, X_test, y_test),
    ]).set_index("model").round(3)
    print("\n=== Test-set metrics (threshold 0.5) ===")
    print(results.to_string())

    importances = pd.Series(forest.feature_importances_, index=X.columns).sort_values(ascending=False)
    print("\n=== Random Forest feature importance ===")
    print(importances.round(3).to_string())


if __name__ == "__main__":
    main()
