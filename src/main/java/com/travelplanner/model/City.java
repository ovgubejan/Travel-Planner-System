package com.travelplanner.model;

import java.util.Objects;

public class City {
    private final String name;
    private final int population;
    private final double area;
    private double currentTemperature;
    private WeatherState currentWeatherState;

    public City(String name, int population, double area, double currentTemperature, WeatherState currentWeatherState) {
        this.name = Objects.requireNonNull(name, "name");
        this.population = population;
        this.area = area;
        this.currentTemperature = currentTemperature;
        this.currentWeatherState = Objects.requireNonNull(currentWeatherState, "currentWeatherState");
    }

    public String getName() {
        return name;
    }

    public int getPopulation() {
        return population;
    }

    public double getArea() {
        return area;
    }

    public double getCurrentTemperature() {
        return currentTemperature;
    }

    public void setCurrentTemperature(double currentTemperature) {
        this.currentTemperature = currentTemperature;
    }

    public WeatherState getCurrentWeatherState() {
        return currentWeatherState;
    }

    public void setCurrentWeatherState(WeatherState currentWeatherState) {
        this.currentWeatherState = Objects.requireNonNull(currentWeatherState, "currentWeatherState");
    }

    @Override
    public String toString() {
        return "%s | population: %,d | area: %.1f km2 | %.1f C | %s".formatted(
                name,
                population,
                area,
                currentTemperature,
                currentWeatherState
        );
    }
}

