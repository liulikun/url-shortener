# URL Shortener API

A simple Spring Boot URL shortener service with a versioned REST API for creating and looking up short URLs.

## Requirements

- Java 21
- Gradle

## Running the Application

Start the app with:

```bash
./gradlew bootRun
```

By default, the application runs on `http://localhost:8080`.

## API Overview

Base API prefix for REST endpoints:

```text
/api/v1
```

Available endpoints:

- `POST /api/v1/urls` creates a shortened URL
- `GET /api/v1/urls/{code}` returns metadata for a shortened URL
- `GET /{code}` redirects to the original URL

## 1. Create Short URL

`POST /api/v1/urls`

Request body:

```json
{
  "url": "https://spring.io/projects/spring-boot"
}
```

Example:

```bash
curl -X POST http://localhost:8080/api/v1/urls \
  -H "Content-Type: application/json" \
  -d '{"url":"https://spring.io/projects/spring-boot"}'
```

Successful response:

- Status: `201 Created`

```json
{
  "code": "Ab12Cd",
  "shortUrl": "http://localhost:8080/Ab12Cd",
  "originalUrl": "https://spring.io/projects/spring-boot",
  "createdAt": "2026-03-25T10:15:30.00Z"
}
```

Notes:

- Only `http` and `https` URLs are accepted
- Re-submitting the same original URL returns the existing mapping

## 2. Get URL Info

`GET /api/v1/urls/{code}`

Example:

```bash
curl http://localhost:8080/api/v1/urls/Ab12Cd
```

Successful response:

- Status: `200 OK`

```json
{
  "code": "Ab12Cd",
  "shortUrl": "http://localhost:8080/Ab12Cd",
  "originalUrl": "https://spring.io/projects/spring-boot",
  "createdAt": "2026-03-25T10:15:30.00Z"
}
```

## 3. Redirect to Original URL

`GET /{code}`

Example:

```bash
curl -i http://localhost:8080/Ab12Cd
```

Successful response:

- Status: `302 Found`
- Header: `Location: https://spring.io/projects/spring-boot`

## Error Responses

Validation and lookup errors return JSON with a timestamp and message.

Example invalid URL response:

- Status: `400 Bad Request`

```json
{
  "timestamp": "2026-03-25T10:15:30.00Z",
  "message": "URL must be a valid http or https URL"
}
```

Example missing code response:

- Status: `404 Not Found`

```json
{
  "timestamp": "2026-03-25T10:15:30.00Z",
  "message": "Short URL not found for code: missing1"
}
```
