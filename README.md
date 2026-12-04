# Place temperature (Java / Spring Boot)

A Spring Boot command-line application that prompts for a place, resolves it with Open-Meteo Geocoding, and prints its current temperature from the Forecast API. No API key is required.

## Requirements and run

Java 17+ and Maven:

```sh
mvn spring-boot:run
```

The app URL-encodes user input and applies connection/read timeouts. It does not include intentionally vulnerable code or dependencies.
