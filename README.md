# Airline Management System

A full-stack web application for managing airline flights, built with Spring Boot and React.

## Tech Stack

### Backend (API)
- **Framework**: Spring Boot 3.5.7
- **Language**: Java 24
- **Database**: PostgreSQL 18
- **Security**: Spring Security with JWT authentication
- **Build Tool**: Maven

### Frontend
- **Framework**: React 18 with TypeScript
- **Build Tool**: Vite
- **Styling**: CSS Modules
- **HTTP Client**: Axios
- **Testing**: Vitest + React Testing Library

## Features

- ✅ User Authentication (JWT-based)
- ✅ Flight Search with filters
  - Flight Number
  - Date
  - Departure Airport
  - Arrival Airport
- ✅ Pagination support
- ✅ Responsive UI

## Prerequisites

- Java 24 or later
- Node.js 18 or later
- PostgreSQL 18
- Maven 3.9.11 or later

## Database Setup

1. Create a PostgreSQL database named `airline_db`
2. Update database credentials in `api/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/airline_db
   spring.datasource.username=postgres
   spring.datasource.password=your_password
   ```

## Running the Application

### Backend (API)

```bash
cd api
./mvnw spring-boot:run
```

The API will start on `http://localhost:9090`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend will start on `http://localhost:3000`

## Default Login Credentials

- **Employee ID**: `SALES001`
- **Password**: `password123`

## API Endpoints

### Authentication
- `POST /api/auth/login` - Login with employee credentials

### Flights
- `GET /api/flights/search` - Search flights with filters
  - Query Parameters: `flightNumber`, `date`, `departureAirport`, `arrivalAirport`, `page`, `limit`

### Health Check
- `GET /health` - Check API health status

## Project Structure

```
AIDev2025/
├── api/                          # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/airline/api/
│   │   │   │       ├── config/        # Security configuration
│   │   │   │       ├── controller/    # REST controllers
│   │   │   │       ├── dto/          # Data Transfer Objects
│   │   │   │       ├── entity/       # JPA entities
│   │   │   │       ├── repository/   # Data repositories
│   │   │   │       ├── security/     # JWT & security
│   │   │   │       └── service/      # Business logic
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/                     # Unit tests
│   └── pom.xml
│
└── frontend/                     # React frontend
    ├── src/
    │   ├── context/             # React Context (Auth)
    │   ├── pages/               # Page components
    │   ├── test/                # Test setup
    │   ├── App.tsx
    │   └── main.tsx
    ├── package.json
    └── vite.config.ts
```

## Testing

### Backend
```bash
cd api
./mvnw test
```

### Frontend
```bash
cd frontend
npm test
```

## Building for Production

### Backend
```bash
cd api
./mvnw clean package
```

The JAR file will be in `target/api-0.0.1-SNAPSHOT.jar`

### Frontend
```bash
cd frontend
npm run build
```

The production build will be in `dist/` directory

## License

This project is for educational purposes.
