# Film Rental System

Spring Boot film workspace for the Sakila sample database. The home page stays static; Utkarsh's card opens a searchable, paginated film table. Selecting a film shows its cast, categories, synopsis, and copy availability by store location.

## Requirements

- JDK 17 or newer
- Maven
- MySQL 8 with the Sakila schema loaded

## Database connection

The app reads DB_URL, DB_USERNAME, and DB_PASSWORD from the environment. Defaults point to jdbc:mysql://localhost:3306/sakila and user root; no password is committed.

In PowerShell on the backend device, set its MySQL credentials and the frontend device's exact origin, then start the film-only branch build from the project root:

    $env:DB_URL = "jdbc:mysql://localhost:3306/sakila"
    $env:DB_USERNAME = "root"
    $env:DB_PASSWORD = "your-local-password"
    $env:FRONTEND_ORIGIN = "http://192.168.1.25:5500"
    mvn -Putkarsh-film-only clean spring-boot:run

Replace 192.168.1.25:5500 with the frontend device's actual address and port. Find the backend device's LAN IPv4 address with ipconfig. On the frontend device, call the API at http://<backend-ip>:8080/api/films; localhost would point back to the frontend device. Allow inbound TCP port 8080 on the backend device's private network firewall if needed.

The film-only profile excludes the unfinished CustomerController in this feature branch until its owner merges the customer service and shared response types. Remove the profile once the full team backend is integrated.

The provided database/schema/sakila.sql includes DROP SCHEMA IF EXISTS sakila and recreates that schema. Run it only if replacing the local Sakila database is intended; back up any data first. Use a database account with SELECT permission for the read-only film backend.

## Utkarsh film feature

- GET /films?search=matrix&page=0&size=10 — HTML workspace
- GET /api/films?search=matrix&page=0&size=10 — searchable, paginated JSON
- GET /api/films/{filmId} — film details
- GET /api/films/{filmId}/actors — linked actor names
- GET /api/films/{filmId}/categories — linked categories
- GET /api/films/{filmId}/inventory — copy counts and availability by city

All routes are read-only. The web page shows descriptive values instead of database keys; API routes keep keys where needed to request one record. The API accepts browser requests only from the configured frontend origin.
