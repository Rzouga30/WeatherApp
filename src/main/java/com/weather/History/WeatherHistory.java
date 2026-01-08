package com.weather.History;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WeatherHistory {
    private String city;
    private String country;
    private String temperature;
    private String condition;
    private String timestamp;

    public WeatherHistory(String city, String country, String temperature, String condition) {
        this.city = city;
        this.country = country;
        this.temperature = temperature;
        this.condition = condition;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));;
    }

    // Getters and setters
    public String getCity() { return city; }
   

    public String getCountry() { return country; }


    public String getTemperature() { return temperature; }
    

    public String getCondition() { return condition; }


    public String getTimestamp() { return timestamp; }
   
}