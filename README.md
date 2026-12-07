# Film Rental System backend

Spring Boot REST API for Utkarsh's film feature. The separate frontend calls this service; this backend branch does not serve the frontend pages.

## Run on the backend device

Requirements: JDK 17+, Maven, and MySQL 8 with the Sakila database available on this device.

In PowerShell from the project root, set your database login and the exact origin used by the frontend server:

    $env:DB_URL = "jdbc:mysql://localhost:3306/sakila"
    $env:DB_USERNAME = "root"
    $env:DB_PASSWORD = "your-local-password"
    $env:FRONTEND_ORIGIN = "http://192.168.1.25:5500"
    mvn -Putkarsh-film-only clean spring-boot:run

Replace the frontend address and port with its actual origin. The backend listens on port 8080 on the device's network interfaces. Find its LAN IPv4 address with ipconfig. Set the frontend's API base URL to http://<backend-ip>:8080; do not use localhost from the frontend device. Allow inbound TCP port 8080 on the backend device's private network firewall if required.

## Utkarsh API

- GET /api/films?search=matrix&page=0&size=10 — search and paginate films
- GET /api/films/{filmId} — film details
- GET /api/films/{filmId}/actors — cast names
- GET /api/films/{filmId}/categories — category names
- GET /api/films/{filmId}/inventory — copy counts and availability by city

All routes are read-only. The API permits browser requests only from FRONTEND_ORIGIN. The film-only Maven profile excludes the unfinished CustomerController until its service and shared response types are integrated.

The supplied database/schema/sakila.sql drops and recreates the sakila schema. Run it only if replacing that database is intended; back up existing data first. Use a database account with SELECT permission.
