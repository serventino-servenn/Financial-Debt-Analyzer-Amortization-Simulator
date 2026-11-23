
# Financial Debt Analyzer - Entity Relationship Diagram

This diagram represents the initial database structure for the Financial Debt Analyzer.

It contains two entities:

- **Users:** Stores application user information.
- **Loans:** Stores auto loan information belonging to users.

A user can own zero or more loans. Each loan must belong to exactly one user.

## Database Diagram

```mermaid
erDiagram
    USERS ||--o{ LOANS : owns

    USERS {
        BIGINT id PK
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR email UK
        VARCHAR password_hash
        TIMESTAMP created_at
    }

    LOANS {
        BIGINT id PK
        BIGINT user_id FK
        DECIMAL original_principal
        DECIMAL current_principal_balance
        DECIMAL annual_interest_rate
        DECIMAL monthly_payment
        INTEGER original_term_months
        DATE loan_start_date
        TIMESTAMP created_at
    }
```
