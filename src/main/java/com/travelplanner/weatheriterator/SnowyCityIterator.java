package com.travelplanner.weatheriterator;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;

import java.util.List;

public class SnowyCityIterator extends WeatherCityIterator {
    public SnowyCityIterator(List<City> cities) {
        super(cities, WeatherState.SNOWY);
    }
}

