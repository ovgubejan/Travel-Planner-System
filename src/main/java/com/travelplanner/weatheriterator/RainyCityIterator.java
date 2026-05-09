package com.travelplanner.weatheriterator;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;

import java.util.List;

public class RainyCityIterator extends WeatherCityIterator {
    public RainyCityIterator(List<City> cities) {
        super(cities, WeatherState.RAINY);
    }
}

