# Financial Debt Analyzer – Auto Loan Amortization Simulator

A Java Spring Boot backend application for modeling auto loan repayment and exploring how additional monthly principal payments affect payoff time and total interest.

The goal is to help borrowers understand their repayment schedules and evaluate how different payment strategies can affect the cost and duration of their loans.

## Project Status

The project has completed its foundation, PostgreSQL database integration, core domain model, and tested auto loan amortization engine.

Spring Security configuration and the user registration API have also been implemented. Authentication and the remaining security features are still under development.

Additional planned functionality includes saved loan profile management, advanced payment simulations, and PDF export.

## Current Features

- Java 21 and Spring Boot application foundation
- PostgreSQL database integration
- Docker Compose configuration for local database development
- User and Loan JPA entities
- Repository operations for users and their loans
- User registration API
- Spring Security foundation with stateless security configuration
- BCrypt password hashing
- Auto loan amortization calculation engine
- Support for zero percent APR
- Optional additional monthly principal payments
- Automatic adjustment of the final payment
- Calculation of total interest, total amount paid, and number of payments
- Unit and repository tests
- GitHub Actions workflow for automated Maven builds and tests

## Technology Stack

- **Language:** Java 21
- **Framework:** Spring Boot 4.1.2
- **Build Tool:** Maven
- **Database:** PostgreSQL
- **Persistence:** Spring Data JPA / Hibernate
- **Security:** Spring Security, BCrypt
- **Validation:** Jakarta Bean Validation
- **Containerization:** Docker and Docker Compose
- **Testing:** JUnit, AssertJ, Spring Boot Test
- **CI/CD:** GitHub Actions
- **Version Control:** Git and GitHub

## Amortization Engine

The calculation engine generates an amortization schedule using a loan's current principal balance, annual interest rate, contractual monthly payment, and optional additional monthly payment.

The engine calculates monthly interest, principal paid, remaining balance, total interest paid, total amount paid, and the number of payments required to pay off the loan.

### Calculation Assumptions

- The simulation begins with the **current principal balance**, not the original loan amount or vehicle purchase price.
- Interest is calculated using a simplified monthly periodic interest method:

  `Monthly Interest = Remaining Principal Balance × (APR / 12)`

  APR is converted from a percentage to a decimal before the calculation.

- Interest is rounded to two decimal places.
- Payments are applied monthly.
- Additional monthly payments are applied toward principal after the monthly interest is calculated.
- The final payment is automatically adjusted so the borrower does not pay more than the remaining balance and interest due.
- The amortization schedule is generated dynamically and is not stored as a separate database record.

**Important:** This is a simplified amortization model. Some auto lenders calculate interest using daily simple interest or other loan-specific methods. Actual lender payoff amounts and schedules may therefore differ from the simulator's results.

## Database Design

The current database model includes two entities:

- **User:** Stores user account information.
- **Loan:** Stores loan information and references its associated user.

Each loan belongs to one user. A user can have multiple loans.

The entity relationship diagram is available at:

`docs/database/entity-relationship-diagram.md`

## Running the Project Locally

### Prerequisites

- Java 21
- Docker Desktop or Docker Engine
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/serventino-servenn/Financial-Debt-Analyzer-Amortization-Simulator.git
cd Financial-Debt-Analyzer-Amortization-Simulator
```

### 2. Configure Environment Variables

Create a `.env` file in the project root.

```properties
POSTGRES_DB=financial_debt_analyzer
POSTGRES_USER=myuser
POSTGRES_PASSWORD=mypassword
```

Use your own credentials if desired. Do not commit `.env` or expose database credentials in version control.

### 3. Start PostgreSQL

```bash
docker compose up -d
```

PostgreSQL is exposed on port `5433` on the host.

### 4. Run the Application

```bash
./mvnw spring-boot:run
```

### 5. Stop PostgreSQL

```bash
docker compose down
```

To remove the database volume and its persisted data as well:

```bash
docker compose down -v
```

Use the last command carefully because it deletes the local database data.

## Running Tests

Run the complete test suite:

```bash
./mvnw clean test
```

The project uses PostgreSQL for repository integration tests. Start the Docker Compose database before running the tests locally.

GitHub Actions also runs the Maven test suite against a PostgreSQL service when changes are pushed or pull requests are opened.

## Planned Enhancements

The following milestones represent the remaining planned development work:

1. **Authentication and Security** – Complete authentication and authorization functionality and protect user-owned resources.
2. **Saved Loan Profile** – Build application functionality for managing saved loan profiles.
3. **PDF Export Engine** – Allow users to export amortization schedules and simulation results.
4. **Surplus and Delinquency Simulation Engine** – Extend simulations to explore additional payment scenarios and delinquency-related situations.

Additional future enhancement:

- **APR Estimation:** Estimate an unknown APR using the current principal balance, monthly payment, and remaining loan term. Any calculated APR will be clearly identified as an estimate, not a lender-confirmed interest rate.

## Project Goals

This project is being developed to demonstrate practical backend engineering skills, including Java, Spring Boot, REST API development, database design, persistence, financial calculations, automated testing, security, and CI/CD.

The long-term goal is to build a maintainable backend application that helps users understand their auto loan repayment and evaluate how different payment strategies can affect their financial outcomes.