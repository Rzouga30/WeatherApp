package com.weather.gui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.weather.History.WeatherHistory;
import com.weather.service.WeatherService;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;


public class WeatherController {
    @FXML private VBox mainVBox;
    @FXML private TextField cityInput;  
    @FXML private TextField countryInput; 
    @FXML private Label locationLabel; 
    @FXML private Label tempLabel;    
    @FXML private Label conditionLabel; 
    @FXML private Label windLabel;     
    @FXML private Label humidityLabel; // Linked to humidityLabel in FXML
    @FXML private ImageView WeatherIconView; 
    @FXML private Label forecastLabel;

    @FXML private RadioButton celsiusButton;  // Celsius radio button
    @FXML private RadioButton fahrenheitButton;  // Fahrenheit radio button
    @FXML private RadioButton kmhButton;  // km/h radio button
    @FXML private RadioButton msButton;   // m/s radio button

    @FXML private ToggleGroup tempToggleGroup;  // Temperature ToggleGroup
    @FXML private ToggleGroup windToggleGroup;

    @FXML private ListView<String> historyList;
    @FXML
    private Scene scene;
    private WeatherService weatherService;
    private List<WeatherHistory> searchHistory = new ArrayList<>();
    private static final int MAX_HISTORY_SIZE = 5; // Max history size
    // Initialize method to set up initial values if needed
    @FXML
    public void initialize() {

       weatherService = new WeatherService();
        tempToggleGroup = new ToggleGroup();
        windToggleGroup = new ToggleGroup();

        // Set the ToggleGroups to the radio buttons
        celsiusButton.setToggleGroup(tempToggleGroup);
        fahrenheitButton.setToggleGroup(tempToggleGroup);
        kmhButton.setToggleGroup(windToggleGroup);
        msButton.setToggleGroup(windToggleGroup);
        locationLabel.setText("Enter city for weather data");
        
        tempLabel.setText("");
        conditionLabel.setText("");
        setDynamicBackground();

        historyList.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            // Handle item click in the history list
            loadWeatherFromHistory(newValue);
        });
    }

    // This method will be triggered by the Search button in FXML
    @FXML
    private void searchWeather() {
        String city = cityInput.getText();
        String country = countryInput.getText();
        // Simulating fetching weather data for a city (replace with real API call)
        try {
            if( city.isEmpty() || country.isEmpty() ) {
                locationLabel.setText("Please enter both city and country.");
                return;
            }
            JsonNode weatherData = weatherService.getWeatherData(city , country);
            String location = weatherData.get("location").get("name").asText();
            String temperature = weatherData.get("current").get("temperature").asText();
            String condition = weatherData.get("current").get("weather_descriptions").get(0).asText();
            String windSpeed = weatherData.get("current").get("wind_speed").asText();
            String humidity = weatherData.get("current").get("humidity").asText();
            String iconUrl = weatherData.get("current").get("weather_icons").get(0).asText();
            Image WeatherIcon = new Image(iconUrl);
          
            // Update GUI labels with fetched data
            locationLabel.setText("Location: " + location);
            tempLabel.setText("Temperature: " + temperature + "°C");
            conditionLabel.setText("Condition: " + condition);
            WeatherIconView.setImage(WeatherIcon);
            windLabel.setText("Wind Speed: " + windSpeed + " km/h");
            humidityLabel.setText("Humidity: " + humidity + "%");

            JsonNode forecastData = weatherData.get("forecast");
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String todayStr = today.format(formatter);
        
        JsonNode dayForecast = forecastData.get(todayStr);
        
        if (dayForecast != null) {
            String maxTemp = dayForecast.get("maxtemp").asText();
            String minTemp = dayForecast.get("mintemp").asText();
              // Weather icon for the forecast day
            
            // Display the forecast data
            forecastLabel.setText("Forecast for " + todayStr + ": Max Temp: " + maxTemp + "°C, Min Temp: " + minTemp);
        } else {
            forecastLabel.setText("No forecast data available for " + todayStr);
        }

        


        addToHistory(city, country, temperature, condition);
            
        } catch (Exception e) {
            System.err.println("Error fetching weather data: " + e.getMessage());
            locationLabel.setText("Error fetching weather data.");
        }
    }

     @FXML
    public void convertUnits() {
        // Get current temperature and wind speed from the labels
        String temperatureText = tempLabel.getText();
        String windText = windLabel.getText();
       
        // Handle temperature conversion between Celsius and Fahrenheit
        if (celsiusButton.isSelected() && !temperatureText.isEmpty()) {
            System.out.println("Converting to Celsius");
            System.out.println("Current temperature text: " + temperatureText);
            System.out.println("Current wind text: " + windText);

            try {
                if (temperatureText.contains("°F")) {
                    // Extract Fahrenheit temperature
                    double tempFahrenheit = Double.parseDouble(temperatureText.split(" ")[1].replace("°F", "").trim());
                    System.err.println("Extracted Fahrenheit temperature: " + tempFahrenheit);
                    double tempCelsius = (tempFahrenheit - 32) * 5 / 9;
                    tempLabel.setText("temperature: " + String.format("%.1f °C", tempCelsius));  // Set converted value
                }
            } catch (NumberFormatException e) {
                // Handle potential parsing errors
                System.out.println("Error converting temperature to Celsius: " + e.getMessage());
            }
           
           
        } else if (fahrenheitButton.isSelected() && !temperatureText.isEmpty()) {
            try {
                if (temperatureText.contains("°C")) {
               
                    // Extract Celsius temperature
                    double tempCelsius = Double.parseDouble(temperatureText.split(" ")[1].replace("°C", "").trim());
                    System.err.println("Extracted Celsius temperature: " + tempCelsius);
                    double tempFahrenheit = (tempCelsius * 9 / 5) + 32;
                    tempLabel.setText("temperature: " + String.format("%.1f °F", tempFahrenheit));  // Set converted value
                } 
            } catch (Exception e) {
                System.out.println("An error occurred during temperature conversion to Fahrenheit: " + e.getMessage());
            }
            
        }

        // Handle wind speed conversion between km/h and m/s
        if (kmhButton.isSelected() && !windText.isEmpty()) {
            try {
                if (windText.contains("m/s")) {
                
                    double windMps = Double.parseDouble(windText.split(" ")[2].replace("m/s", "").trim());
                    double windKmh = windMps * 3.6;  // 1 m/s = 3.6 km/h
                    windLabel.setText("Wind Speed: " + String.format("%.1f km/h", windKmh));  // Set converted value
                }
                
            } catch (NumberFormatException e) {
                // Handle potential parsing errors
                System.out.println("Error converting wind speed to km/h: " + e.getMessage());
            }
        } else if (msButton.isSelected() && !windText.isEmpty()) {
            try {
                // Convert wind speed to m/s
                if (windText.contains("km/h")) {
             
                    double windKmh = Double.parseDouble(windText.split(" ")[2].replace("km/h", "").trim());
                    System.err.println("Extracted wind speed in km/h: " + windKmh);
                    double windMps = windKmh / 3.6;  // 1 km/h = 1/3.6 m/s
                    windLabel.setText("Wind Speed: " + String.format("%.1f m/s", windMps));  // Set converted value
                }

            } catch (NumberFormatException e) {
                // Handle potential parsing errors
                System.out.println("Error converting wind speed to m/s: " + e.getMessage());
            }
        }
    }

    private void addToHistory(String city, String country, String temperature, String condition) {
        // Create a new record for the search with the current timestamp
        WeatherHistory newRecord = new WeatherHistory(city, country, temperature, condition);

        // Add the new record to the history list
        if (searchHistory.size() >= MAX_HISTORY_SIZE) {
            searchHistory.remove(0);  // Remove the oldest entry if the history exceeds the max size
        }
        searchHistory.add(newRecord);

        // Update the UI with the new history
        updateHistoryListView();
    }

    private void updateHistoryListView() {
        List<String> citiesWithTimestamp = new ArrayList<>();
        for (WeatherHistory record : searchHistory) {
            citiesWithTimestamp.add(record.getCity() + ", " + record.getCountry() + " - " + record.getTimestamp());
        }
        historyList.getItems().setAll(citiesWithTimestamp);  // Set the cities with timestamp in the ListView
    }

    private void loadWeatherFromHistory(String historyEntry) {
        for (WeatherHistory record : searchHistory) {
            if (historyEntry.contains(record.getCity()) && historyEntry.contains(record.getCountry())) {
                locationLabel.setText("Location: " + record.getCity() + ", " + record.getCountry());
                tempLabel.setText("Temperature: " + record.getTemperature() + "°C");
                conditionLabel.setText("Condition: " + record.getCondition());
                break;
            }
        }
    } 
   
    private void setDynamicBackground() {
        // Get current time
        LocalTime currentTime = LocalTime.now();

        // Time-based background selection
        String backgroundImagePath = "";

        if (currentTime.isAfter(LocalTime.of(6, 0)) && currentTime.isBefore(LocalTime.of(12, 0))) {
            backgroundImagePath = getClass().getResource("/morning.jpg").toExternalForm();
        } else if (currentTime.isAfter(LocalTime.of(12, 0)) && currentTime.isBefore(LocalTime.of(18, 0))) {
            backgroundImagePath = getClass().getResource("/afternoon.jpeg").toExternalForm();
        } else if (currentTime.isAfter(LocalTime.of(18, 0)) && currentTime.isBefore(LocalTime.of(21, 0))) {
            backgroundImagePath = getClass().getResource("/sunset.jpeg").toExternalForm();
        } else {
            backgroundImagePath = getClass().getResource("/night.jpeg").toExternalForm();
        }

        // Set the background image for the VBox
          Image backgroundImage = new Image(backgroundImagePath);
    BackgroundImage background = new BackgroundImage(backgroundImage,
            BackgroundRepeat.NO_REPEAT, 
            BackgroundRepeat.NO_REPEAT, 
            BackgroundPosition.CENTER,
            new BackgroundSize(100, 100, true, true, true, true));  // Scale image to cover the whole VBox

    mainVBox.setBackground(new Background(background));  // Set the background on the VBox
    }

}  

    

 
    


