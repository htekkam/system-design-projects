# URL Shortener — Java 17 / Spring Boot

## Run in IntelliJ
1. Extract the ZIP. Open the `url-shortener` folder or its `pom.xml` in IntelliJ IDEA as a Maven project.
2. Set Project SDK to JDK 17 or 21. Allow Maven to download dependencies (internet required on first import).
3. Run `UrlShortenerApplication.main()` from `src/main/java/com/example/shortener`.
4. Open http://localhost:8080 and submit an HTTP(S) URL. Click the returned link.

Alternatively, with Maven installed: `mvn spring-boot:run`. Run tests with `mvn test`.

## API
POST http://localhost:8080/api/v1/shorten with JSON `{"longUrl":"https://example.com/products"}` and Content-Type application/json. Returns HTTP 201 with `shortUrl`. GET the returned URL to receive HTTP 302 and Location header. Missing key returns 404; invalid URL returns 400.

## Debugging order
Set breakpoints in UrlController.shorten, UrlService.createShortUrl, Base62Encoder.encode, UrlController.redirect and UrlService.getOriginalUrl. Watch the database ID, shortKey, originalUrl and baseUrl. The database inserts the original URL, generates an ID, then updates the short key in the same transaction. The initial nullable key permits the first insert. The configured domain is appended only when returning the URL. The redirect uses a database lookup, not decoding.

## Database
Open http://localhost:8080/h2-console. JDBC URL: `jdbc:h2:file:./data/urlshortener`; username `sa`; empty password. Run `SELECT * FROM URL_MAPPING;`. The database persists in the working directory under data/. SQL is logged in the IntelliJ console.

## Scope
Local educational project, not a production deployment. Each submission creates a new key. IDs are predictable and links are public. The example uses two writes per creation, no expiry, Redis, Kafka, distributed ID generation, authentication or abuse protection. H2 console and detailed errors must be disabled before public deployment. The configured localhost domain works locally; a real deployment needs a domain, DNS, TLS and routing. Do not expose this demo publicly. Maven integration tests are included but were not executed in the packaging environment (Maven unavailable).
