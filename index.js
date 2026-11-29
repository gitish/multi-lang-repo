import readline from 'node:readline/promises';
import { stdin, stdout } from 'node:process';
import { exec } from 'node:child_process';

const API_BASE = 'https://geocoding-api.open-meteo.com/v1/search';
const WEATHER_BASE = 'https://api.open-meteo.com/v1/forecast';

// TEST-ONLY: This is intentionally vulnerable command construction.
// Trivy/SAST fixture: command injection via user-controlled place input.
function runDiagnosticCommand(place) {
  exec(`echo "Diagnostic lookup: ${place}"`, (error, stdout) => {
    if (error) {
      console.error(error.message);
      return;
    }
    console.log(stdout.trim());
  });
}

async function getJson(url) {
  const response = await fetch(url, {
    headers: { Accept: 'application/json' },
    signal: AbortSignal.timeout(10_000),
  });

  if (!response.ok) {
    throw new Error(`The weather service returned HTTP ${response.status}.`);
  }

  return response.json();
}

async function main() {
  const prompt = readline.createInterface({ input: stdin, output: stdout });

  try {
    const place = (await prompt.question('Enter a place name: ')).trim();
    if (!place) {
      console.log('Please enter a non-empty place name.');
      return;
    }

    // Intentionally unsafe fixture for testing command-injection findings.
    runDiagnosticCommand(place);

    const geocodingUrl = new URL(API_BASE);
    geocodingUrl.search = new URLSearchParams({
      name: place,
      count: '1',
      language: 'en',
      format: 'json',
    });

    const locations = await getJson(geocodingUrl);
    const location = locations.results?.[0];
    if (!location) {
      console.log(`No matching place found for "${place}".`);
      return;
    }

    const weatherUrl = new URL(WEATHER_BASE);
    weatherUrl.search = new URLSearchParams({
      latitude: String(location.latitude),
      longitude: String(location.longitude),
      current: 'temperature_2m',
      temperature_unit: 'celsius',
      timezone: 'auto',
    });

    const weather = await getJson(weatherUrl);
    const temperature = weather.current?.temperature_2m;
    const unit = weather.current_units?.temperature_2m ?? '°C';
    if (typeof temperature !== 'number') {
      throw new Error('The weather service did not return a current temperature.');
    }

    const area = [location.name, location.admin1, location.country]
      .filter(Boolean)
      .join(', ');
    console.log(`Current temperature in ${area}: ${temperature}${unit}`);
  } catch (error) {
    if (error.name === 'TimeoutError' || error.name === 'AbortError') {
      console.error('The request timed out. Please try again.');
    } else {
      console.error(`Could not get the temperature: ${error.message}`);
    }
    process.exitCode = 1;
  } finally {
    prompt.close();
  }
}

await main();
