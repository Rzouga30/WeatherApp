package com.weather.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient;

public class WeatherService {

    private static final String API_KEY = "0f380efac22585cf02e973fa0659c9d1"; // Replace with your actual API key
    private static final String BASE_URL = "http://api.weatherstack.com/forecast?access_key=";

    // Fetch weather data for a specific city
    public JsonNode getWeatherData(String city, String country) throws Exception {
        String url = BASE_URL + API_KEY + "&query=" + city + "," + country;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        // Send the request and get the response
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Parse the response body to JSON
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readTree(response.body());  // Returns JSON response
    }
}
