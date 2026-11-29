# Place temperature CLI

A small Node.js command-line app that asks for a place name, looks up its coordinates, and prints its current temperature in Celsius using the free [Open-Meteo](https://open-meteo.com/) Geocoding and Forecast APIs. No API key is required.

## Requirements

- Node.js 18 or newer
- Internet access

## Run

```sh
npm start
```

Enter a city or other place name when prompted. If multiple places have the same name, the first match returned by the geocoding service is used.
