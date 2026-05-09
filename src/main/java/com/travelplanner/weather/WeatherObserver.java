package com.travelplanner.weather;

import com.travelplanner.model.City;

import java.util.List;

public interface WeatherObserver {
    void onWeatherUpdated(List<City> cities, City changedCity);
}

