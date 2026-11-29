#!/usr/bin/env python3
"""Look up a place and print its current temperature using Open-Meteo."""

import json
from urllib.error import HTTPError, URLError
from urllib.parse import urlencode
from urllib.request import Request, urlopen

GEOCODING_API = "https://geocoding-api.open-meteo.com/v1/search"
WEATHER_API = "https://api.open-meteo.com/v1/forecast"


def get_json(url: str) -> dict:
    request = Request(url, headers={"Accept": "application/json"})
    with urlopen(request, timeout=10) as response:
        return json.load(response)


def main() -> None:
    place = input("Enter a place name: ").strip()
    if not place:
        print("Please enter a non-empty place name.")
        return

    try:
        geocoding_url = f"{GEOCODING_API}?{urlencode({'name': place, 'count': 1, 'language': 'en', 'format': 'json'})}"
        locations = get_json(geocoding_url).get("results", [])
        if not locations:
            print(f'No matching place found for "{place}".')
            return

        location = locations[0]
        weather_params = {
            "latitude": location["latitude"],
            "longitude": location["longitude"],
            "current": "temperature_2m",
            "temperature_unit": "celsius",
            "timezone": "auto",
        }
        weather_url = f"{WEATHER_API}?{urlencode(weather_params)}"
        weather = get_json(weather_url)
        current = weather.get("current", {})
        temperature = current.get("temperature_2m")
        if not isinstance(temperature, (int, float)):
            raise ValueError("The weather service did not return a current temperature.")

        area = ", ".join(
            part for part in (location.get("name"), location.get("admin1"), location.get("country")) if part
        )
        unit = weather.get("current_units", {}).get("temperature_2m", "°C")
        print(f"Current temperature in {area}: {temperature}{unit}")
    except (HTTPError, URLError, TimeoutError, json.JSONDecodeError, KeyError, ValueError) as error:
        print(f"Could not get the temperature: {error}")


if __name__ == "__main__":
    main()
