"""
Generates the synthetic loan-application dataset used to train CreditWise.

The data is synthetic (no real customer data), but the relationships follow common
credit-risk logic: low credit score, high debt-to-income and past delinquencies raise
the chance of default, while higher income and longer employment lower it.

Usage:  python notebooks/generate_dataset.py
Output: src/main/resources/data/credit_data.csv
"""
from pathlib import Path

import numpy as np
import pandas as pd

SEED = 42
N_ROWS = 10_000
OUT = Path(__file__).resolve().parent.parent / "src" / "main" / "resources" / "data" / "credit_data.csv"


def generate(n: int = N_ROWS, seed: int = SEED) -> pd.DataFrame:
    rng = np.random.default_rng(seed)

    age = rng.integers(21, 66, n)
    employment_years = np.clip(np.round(rng.normal((age - 21) * 0.45, 3)), 0, 40).astype(int)
    annual_income = np.round(rng.lognormal(mean=13.3, sigma=0.55, size=n), -3)          # INR, median ~6 LPA
    loan_amount = np.round(annual_income * rng.uniform(0.1, 1.5, n), -3)
    loan_term_months = rng.choice([12, 24, 36, 48, 60], n)
    credit_score = np.clip(np.round(rng.normal(700, 80, n)), 300, 900).astype(int)    # CIBIL-style
    debt_to_income = np.round(np.clip(rng.beta(2.2, 5, n), 0, 0.95), 3)
    num_open_loans = rng.poisson(1.6, n)
    past_delinquencies = rng.poisson(0.5, n)

    # Ground-truth risk (log-odds) plus noise.
    logit = (
        -2.2
        - 0.018 * (credit_score - 700)
        + 4.0 * (debt_to_income - 0.3)
        + 0.55 * past_delinquencies
        + 0.18 * num_open_loans
        - 0.5 * np.log(annual_income / 600_000)
        + 0.6 * (loan_amount / annual_income)
        + 0.012 * (loan_term_months - 36)
        - 0.03 * employment_years
        - 0.01 * (age - 35)
        + rng.normal(0, 0.6, n)
    )
    default = (rng.uniform(0, 1, n) < 1 / (1 + np.exp(-logit))).astype(int)

    return pd.DataFrame({
        "age": age,
        "annual_income": annual_income.astype(int),
        "loan_amount": loan_amount.astype(int),
        "loan_term_months": loan_term_months,
        "credit_score": credit_score,
        "debt_to_income": debt_to_income,
        "employment_years": employment_years,
        "num_open_loans": num_open_loans,
        "past_delinquencies": past_delinquencies,
        "default": default,
    })


if __name__ == "__main__":
    df = generate()
    OUT.parent.mkdir(parents=True, exist_ok=True)
    df.to_csv(OUT, index=False)
    print(f"Wrote {len(df):,} rows to {OUT}")
    print(f"Default rate: {df['default'].mean():.1%}")
