# Place temperature (Python)

A Python command-line app that prompts for a place name, uses Open-Meteo's Geocoding API to find its coordinates, and prints its current temperature from the Forecast API. No API key or third-party package is required.

## Run

Python 3.9 or newer:

```sh
python3 temperature.py
```

The app URL-encodes user input and uses a bounded network timeout. It does not execute shell commands or include intentionally vulnerable code or dependencies.
