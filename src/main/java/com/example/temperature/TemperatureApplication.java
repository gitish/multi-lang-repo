package com.example.temperature;

import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import com.fasterxml.jackson.databind.JsonNode;

@SpringBootApplication
public class TemperatureApplication {
    private static final String GEOCODING_API = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String WEATHER_API = "https://api.open-meteo.com/v1/forecast";

    public static void main(String[] args) {
        SpringApplication.run(TemperatureApplication.class, args);
    }

    @Bean
    RestClient restClient() {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5_000);
        requestFactory.setReadTimeout(10_000);
        return RestClient.builder().requestFactory(requestFactory).build();
    }

    @Bean
    CommandLineRunner temperatureCli(RestClient restClient) {
        return args -> {
            try (var scanner = new Scanner(System.in)) {
                System.out.print("Enter a place name: ");
                String place = scanner.nextLine().trim();
                if (place.isEmpty()) {
                    System.out.println("Please enter a non-empty place name.");
                    return;
                }

                JsonNode geocoding = restClient.get()
                    .uri(UriComponentsBuilder.fromUriString(GEOCODING_API)
                        .queryParam("name", "{place}")
                        .queryParam("count", 1)
                        .queryParam("language", "en")
                        .queryParam("format", "json")
                        .encode()
                        .buildAndExpand(place)
                        .toUri())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(JsonNode.class);

                JsonNode results = geocoding == null ? null : geocoding.path("results");
                if (results == null || !results.isArray() || results.isEmpty()) {
                    System.out.printf("No matching place found for \"%s\".%n", place);
                    return;
                }
                JsonNode location = results.get(0);
                String latitude = location.path("latitude").asText();
                String longitude = location.path("longitude").asText();

                JsonNode weather = restClient.get()
                    .uri(UriComponentsBuilder.fromUriString(WEATHER_API)
                        .queryParam("latitude", latitude)
                        .queryParam("longitude", longitude)
                        .queryParam("current", "temperature_2m")
                        .queryParam("temperature_unit", "celsius")
                        .queryParam("timezone", "auto")
                        .build()
                        .encode()
                        .toUri())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(JsonNode.class);

                JsonNode current = weather == null ? null : weather.path("current");
                JsonNode temperature = current == null ? null : current.get("temperature_2m");
                if (temperature == null || !temperature.isNumber()) {
                    throw new IllegalStateException("The weather service did not return a current temperature.");
                }

                StringBuilder area = new StringBuilder(location.path("name").asText());
                appendLocationPart(area, location.path("admin1").asText());
                appendLocationPart(area, location.path("country").asText());
                String unit = weather.path("current_units").path("temperature_2m").asText("°C");
                System.out.printf("Current temperature in %s: %s%s%n", area, temperature.asText(), unit);
            } catch (Exception exception) {
                System.err.println("Could not get the temperature: " + exception.getMessage());
            }
        };
    }

    private static void appendLocationPart(StringBuilder area, String part) {
        if (part != null && !part.isBlank()) {
            area.append(", ").append(part);
        }
    }
}
