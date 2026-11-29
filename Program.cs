using System.Text.Json;

const string geocodingApi = "https://geocoding-api.open-meteo.com/v1/search";
const string weatherApi = "https://api.open-meteo.com/v1/forecast";

Console.Write("Enter a place name: ");
var place = (Console.ReadLine() ?? string.Empty).Trim();
if (place.Length == 0)
{
    Console.WriteLine("Please enter a non-empty place name.");
    return;
}

using var http = new HttpClient { Timeout = TimeSpan.FromSeconds(10) };
try
{
    var geocodingUrl = $"{geocodingApi}?name={Uri.EscapeDataString(place)}&count=1&language=en&format=json";
    using var geocodingResponse = await http.GetAsync(geocodingUrl);
    geocodingResponse.EnsureSuccessStatusCode();
    await using var geocodingStream = await geocodingResponse.Content.ReadAsStreamAsync();
    using var geocoding = await JsonDocument.ParseAsync(geocodingStream);

    if (!geocoding.RootElement.TryGetProperty("results", out var results) || results.GetArrayLength() == 0)
    {
        Console.WriteLine($"No matching place found for \"{place}\".");
        return;
    }

    var location = results[0];
    var latitude = location.GetProperty("latitude").GetDouble();
    var longitude = location.GetProperty("longitude").GetDouble();
    var weatherUrl = $"{weatherApi}?latitude={latitude.ToString(System.Globalization.CultureInfo.InvariantCulture)}" +
                     $"&longitude={longitude.ToString(System.Globalization.CultureInfo.InvariantCulture)}" +
                     "&current=temperature_2m&temperature_unit=celsius&timezone=auto";

    using var weatherResponse = await http.GetAsync(weatherUrl);
    weatherResponse.EnsureSuccessStatusCode();
    await using var weatherStream = await weatherResponse.Content.ReadAsStreamAsync();
    using var weather = await JsonDocument.ParseAsync(weatherStream);

    if (!weather.RootElement.TryGetProperty("current", out var current) ||
        !current.TryGetProperty("temperature_2m", out var temperature) ||
        !temperature.TryGetDouble(out var value))
    {
        throw new InvalidOperationException("The weather service did not return a current temperature.");
    }

    var area = new List<string> { location.GetProperty("name").GetString() ?? place };
    foreach (var optionalField in new[] { "admin1", "country" })
    {
        if (location.TryGetProperty(optionalField, out var item) && !string.IsNullOrWhiteSpace(item.GetString()))
            area.Add(item.GetString()!);
    }

    var unit = weather.RootElement.GetProperty("current_units").GetProperty("temperature_2m").GetString() ?? "°C";
    Console.WriteLine($"Current temperature in {string.Join(", ", area)}: {value}{unit}");
}
catch (Exception exception) when (exception is HttpRequestException or TaskCanceledException or JsonException or InvalidOperationException or KeyNotFoundException)
{
    Console.Error.WriteLine($"Could not get the temperature: {exception.Message}");
    Environment.ExitCode = 1;
}
