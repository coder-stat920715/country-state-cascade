# Country–State Cascading Dropdown

Full-stack demo for banking/insurance customer onboarding.

## Stack
- Java 21, Spring Boot 3.5.16, Spring Web, Spring Data JPA, Bean Validation
- H2 in-memory database (demo profile)
- Angular 21, standalone components, Reactive Forms, Signals, RxJS
- Maven and npm

## Prerequisites
- JDK 21
- Maven 3.9+
- Node.js compatible with Angular 21 (Node 22 recommended)
- npm

## Run backend
```bash
cd backend
mvn spring-boot:run
```
Backend: http://localhost:8080  
H2 console: http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:mem:countrydb`, username `sa`, blank password.

## Run frontend
In another terminal:
```bash
cd frontend
npm install
npm start
```
Frontend: http://localhost:4200

## API
- `GET /api/v1/countries`
- `GET /api/v1/countries/{countryId}/states`
- `POST /api/v1/customer-addresses`

Example POST:
```json
{
  "customerName": "John Smith",
  "addressLine": "123 Banking Street",
  "countryId": 1,
  "stateId": 1
}
```
Use IDs returned by the GET endpoints; generated IDs are not guaranteed.

## Design notes
- Angular `valueChanges` observes country changes.
- `switchMap` ensures only the latest country selection updates the state list.
- The dependent state control is cleared and disabled while loading.
- Backend validates that the chosen state belongs to the chosen country.
- H2 is configured for a disposable local demo. For production, use PostgreSQL, Flyway/Liquibase, authentication/authorization, environment-specific CORS, and appropriate observability.

## Tests
```bash
cd backend
mvn test
```
