# SecureAuthService

A Spring Boot backend for user authentication and management. Includes signup, login, JWT token handling, rate limiting, logging, error handling, and a chart endpoint for recent activity.

## Main Features
- User signup and login
- JWT access and refresh tokens
- Rate limiting on login (by IP and userId)
- Centralized logging to CSV (`logs/events.csv`)
- Error handling for all endpoints
- Activity chart endpoint (`/api/chart/activity`) showing last 5 min signups/logins
- Swagger UI for API docs (`/swagger-ui.html`)

## Endpoints
| Endpoint                | Method | Description                      |
|-------------------------|--------|----------------------------------|
| `/api/signup`           | POST   | Register a new user              |
| `/api/auth/login`       | POST   | Login and get tokens             |
| `/api/auth/refresh`     | POST   | Refresh tokens                   |
| `/api/auth/logout`      | POST   | Logout and invalidate token      |
| `/api/chart/activity`   | GET    | User activity chart (last 5 min) |

## How to Run
1. Install dependencies: `./gradlew build`
2. Start the app: `./gradlew bootRun`
3. Open Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## Quick Notes
- All important events are logged in `logs/events.csv`.
- Chart endpoint visualizes recent user activity.
- Rate limiting helps prevent brute-force login attempts.
- JWT tokens are used for authentication and refresh.
