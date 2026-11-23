# EuroJackpotJunior

A REST API application built with Java and Spring Boot that simulates a EuroJackpot lottery system. The application allows users to submit lottery tickets, generates winning numbers, processes submitted tickets, and checks lottery results.

The project was developed as a personal learning project to practice Java backend development, REST API design, database integration, application security, automated testing, and working with external services.

## Features

- **User registration** – creating user accounts with encrypted passwords.
- **Authentication** – user authentication and JWT token generation.
- **Lottery ticket submission** – accepting and validating submitted numbers.
- **Winning number generation** – generating and storing lottery draws.
- **Automated draw processing** – scheduled generation and result-checking tasks.
- **Result checking** – checking submitted tickets against winning numbers.
- **Winner classification** – identifying winning combinations based on matched numbers.
- **External API integration** – retrieving random numbers from an external service.
- **Duplicate draw prevention** – avoiding duplicate winning numbers for the same draw date.
- **API documentation** – interactive API documentation using Swagger UI.

## Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Main programming language |
| Spring Boot 3.3.5 | Application framework |
| Spring Web | REST API |
| Spring Data MongoDB | Database integration |
| MongoDB | NoSQL database |
| Spring Security | Application security and authentication |
| JWT | Token-based authentication |
| Maven | Dependency management and build automation |
| JUnit 5 | Automated testing |
| Mockito | Mocking dependencies in unit tests |
| AssertJ | Fluent assertions |
| Testcontainers | Integration testing with MongoDB containers |
| WireMock | Mocking external HTTP services |
| Awaitility | Asynchronous testing support |
| Docker Compose | Local environment setup |
| Swagger / OpenAPI | API documentation |

## Architecture

The application is organized into domain and infrastructure packages.

- **Domain layer** – contains business logic, domain models, repositories, DTOs, validation, and facades.
- **Infrastructure layer** – contains REST controllers, security configuration, HTTP clients, schedulers, and application configuration.

The application uses a facade-based approach to separate business logic from infrastructure concerns.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Registers a new user |
| POST | `/api/auth/token` | Authenticates a user and generates a JWT |
| POST | `/inputNumbers` | Submits lottery numbers |
| GET | `/results/{id}` | Checks results for a submitted ticket |

## Testing

The project includes unit and integration tests.

### Unit tests

Unit tests verify business logic in isolation using Mockito and AssertJ.

```bash
mvn clean test
```

### Integration tests

Integration tests verify cooperation between application components, MongoDB, and HTTP integrations.

The project uses:

- Testcontainers to run MongoDB in a container.
- WireMock to simulate external HTTP services.
- Spring Boot integration testing support.

Run the complete test suite:

```bash
mvn clean verify
```

Maven is configured to execute unit tests separately from integration tests using Surefire and Failsafe.

## Requirements

To run the application locally, you need:

- Java 21
- Maven
- Docker
- Docker Compose

## Configuration

The application uses environment variables for configuration.

Create a `.env` file in the project root based on `.env.example` and provide the required values.

Example:

```dotenv
MONGO_USERNAME=admin
MONGO_PASSWORD=your_mongo_password
MONGO_DATABASE=eurojackpot-web
JWT_SECRET=your_jwt_secret
```

**Never commit your `.env` file or real secrets to the repository.**

When running the Spring Boot application directly from IntelliJ IDEA, configure the required environment variables in the Run Configuration.

## Running the application

### 1. Start MongoDB

Start the database using Docker Compose:

```bash
docker compose up -d mongo
```

### 2. Configure environment variables

Set the required environment variables in IntelliJ IDEA Run Configuration or use the appropriate environment configuration for your setup.

### 3. Run the application

Run `EuroJackpotJuniorSpringBootApplication` from IntelliJ IDEA or use Maven:

```bash
mvn spring-boot:run
```

## API Documentation

After starting the application, Swagger UI is available at:

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

The documentation allows you to explore available endpoints and send API requests.

## Project Status

This is a personal portfolio project developed for learning and demonstrating backend development skills. It is not affiliated with the official EuroJackpot lottery.
