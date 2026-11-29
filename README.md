# Place temperature (.NET)

A .NET 8 command-line app that prompts for a place name, looks up coordinates using Open-Meteo Geocoding, and prints the current temperature using its Forecast API. No API key or external package is needed.

## Run

With the .NET 8 SDK installed:

```sh
dotnet run
```

The app URL-encodes the user-provided place, uses a bounded HTTP timeout, and does not invoke a shell. It does not include intentionally vulnerable code or dependencies.
