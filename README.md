# Auth Redis Service

## Project Description

This project is an authentication and authorization service built with Spring Boot, utilizing JWT (JSON Web Tokens) for security and Redis for session token management. It offers robust functionalities for user registration, login, token renewal, and role-based access control (Admin and User).

## Features

*   **User Registration**: Allows new user registration with email and CPF(brazilian document) validation.
*   **Authentication (Login)**: Authenticates users and generates access and refresh JWTs.
*   **Token Renewal**: Enables access token renewal using refresh tokens, ensuring continuous sessions without the need for re-login.
*   **Role-Based Authorization**: Implements access control with `ROLE_USER` and `ROLE_ADMIN` roles using Spring Security.
*   **Token Management with Redis**: Uses Redis to store and invalidate session tokens, providing enhanced control and security.
*   **Default Admin User**: Creates a default administrator user upon application startup if one does not already exist.
*   **Global Exception Handling**: Centralized error management for standardized API responses.

## Technologies Used

*   **Spring Boot**: Framework for building Java applications.
*   **Spring Security**: Security framework for authentication and authorization.
*   **JWT (JSON Web Tokens)**: Standard for creating access tokens.
*   **Redis**: In-memory data store, used for storing and managing session tokens. Its possible to use Valkey isntead of Redis.
*   **PostgreSQL**: Relational database for user data persistence.
*   **Lombok**: Library to reduce boilerplate code.
*   **MapStruct**: Code generator for object mapping.
*   **Maven**: Build automation tool.
*   **JUnit 5 & Mockito**: For unit testing.

## Getting Started

These instructions will help you set up and run the project on your local machine for development and testing purposes.

### Prerequisites

You will need to have the following installed on your machine:

*   Java Development Kit (JDK) 17 or higher
*   Apache Maven 3.6.x or higher
*   Docker and Docker Compose (to run PostgreSQL and Redis locally)

### Installation

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/your-username/auth_redis_service.git
    cd auth_redis_service
    ```
2.  **Build the project with Maven:**
    ```bash
    mvn clean install
    ```

### Environment Configuration

This project uses environment variables for sensitive and environment-specific configurations.

*   **`application.yml`**: Configured to use environment variables with default values.

For local development, you can use `application-dev.yml`. For other environments, define the following environment variables:

```
SPRING_PROFILES_ACTIVE=dev # or prod, test, etc.
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/ms_auth_redis_service?ApplicationName=auth_redis_service
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_database_password
SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379
SERVER_PORT=8081
APP_JWT_SECRET=your_256_bit_or_longer_jwt_secret
APP_TOKEN_DURATION=1800000 # 30 minutes in ms
APP_REFRESH_TOKEN_DURATION=604800000 # 7 days in ms
APP_AUTH_DEFAULT_EMAIL=admin@example.com
APP_AUTH_DEFAULT_PASSWORD=your_secure_admin_password
REDIS_DURATION=1800 # 30 minutes in seconds
```

### Running PostgreSQL and Redis with Docker Compose

In the project root, you might have a `docker-compose.yml` file to start the database and Redis services. If not, create one similar to this:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:13
    environment:
      POSTGRES_DB: ms_auth_redis_service
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: your_database_password
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  redis:
    image: redis:6-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data

volumes:
  postgres_data:
  redis_data:
```

To start the services:

```bash
docker-compose up -d
```

### Running the Application

You can run the Spring Boot application in several ways:

1.  **Via Maven:**
    ```bash
    mvn spring-boot:run
    ```
2.  **Executing the JAR:**
    ```bash
    java -jar target/auth_redis_service-0.0.1-SNAPSHOT.jar
    ```
    (Make sure to replace `auth_redis_service-0.0.1-SNAPSHOT.jar` with the correct name of your generated JAR file).

## API Endpoints

The API will be available at `http://localhost:8081/api` (or your configured port).

### Authentication

*   `POST /auth/login`: Performs user login and returns JWT tokens.
*   `POST /auth/refresh`: Renews the access token using a refresh token.

### Users

*   `POST /user/register`: Registers a new user (requires `ROLE_ADMIN`).
*   `GET /user/all`: Lists all users (requires `ROLE_ADMIN`).
*   `GET /user/{id}`: Retrieves details of a specific user (requires `ROLE_USER` or `ROLE_ADMIN`).
*   `PUT /user/{uuid}`: Updates an existing user (requires `ROLE_ADMIN`).
*   `DELETE /user/{id}`: Deletes a user (requires `ROLE_ADMIN`).

### Redis (Example)

*   `GET /redis/token/{uuid}`: Retrieves a token from Redis by UUID (requires `ROLE_ADMIN`).

## Default Admin User

Upon the first run of the application, if a user with the email configured in `APP_AUTH_DEFAULT_EMAIL` does not exist, an administrator user will be automatically created with the credentials defined in `APP_AUTH_DEFAULT_EMAIL` and `APP_AUTH_DEFAULT_PASSWORD`.

## Contribution

Contributions are welcome! Feel free to open issues and pull requests.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for more details.

## Contact

If you have any questions or suggestions, please contact:
*   [André Zanlorensi] - [contact@zanlorensi.dev.br]
