# Film Rental System backend

Spring Boot REST API for the Film Rental System. All five modules use the Sakila MySQL database.

The REST controllers, services, repositories, and entity mappings live in `src/main/java/com/filmrental`. The Sakila schema and sample data are in `database/schema/sakila.sql`.

## Run in IntelliJ IDEA

1. Copy [`.env.example`](.env.example) to `.env` and fill in your MySQL JDBC URL, username, and password. For Aiven, use your service's host and port in the URL and keep `sslMode=REQUIRED`. Git ignores `.env`.
2. Open this folder as a Maven project using `pom.xml` and select JDK 17 or newer.
3. Set the working directory for `com.filmrental.FilmRentalApplication` to the folder containing `pom.xml` and `.env`.
4. Run `FilmRentalApplication`. You can also run `mvn spring-boot:run` from that folder.

## Postman requests

Use `http://localhost:5000` on the backend device. From another device, use the backend computer's LAN address and the same port.

Use the `recordKey` from a list response to open a record. Categories use their name. To assign a customer to a store, send the store's `recordKey` as `storeKey`. Use a matching frontend version that reads these fields.

| Module | List request | Related data |
| --- | --- | --- |
| Utkarsh · Films | `GET /api/films?search=matrix&page=0&size=10` | `/{recordKey}`, `/{recordKey}/actors`, `/{recordKey}/categories`, `/{recordKey}/inventory` |
| Janhavi · Actors | `GET /api/actors?page=0&size=10` | `/{recordKey}`, `/{recordKey}/films` |
| Ganesh · Categories | `GET /api/categories?page=0&size=10` | `/{name}`, `/{name}/films` |
| Ranjan · Customers | `GET /api/customers?page=0&size=10` | `/{recordKey}`, `/{recordKey}/details`, `/{recordKey}/rentals`, `/{recordKey}/payments` |
| Vishwanath · Stores | `GET /api/stores?page=0&size=10` | `/{recordKey}`, `/{recordKey}/summary`, `/{recordKey}/inventory`, `/{recordKey}/customers`, `/{recordKey}/rentals` |

Append each related path to its module's API path. Category and Customer write requests require the corresponding MySQL write permissions.

Set `FILM_RENTAL_RECORD_KEY_SECRET` to a private Base64-encoded, randomly generated 32-byte value to keep record links valid across restarts and backend instances. Without it, the backend generates a temporary key on each startup.

`database/schema/sakila.sql` drops and recreates the schema when executed. Use your existing database for API testing.
