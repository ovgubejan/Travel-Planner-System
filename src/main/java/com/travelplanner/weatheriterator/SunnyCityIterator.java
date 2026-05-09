package com.travelplanner.weatheriterator;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;

import java.util.List;

public class SunnyCityIterator extends WeatherCityIterator {
    public SunnyCityIterator(List<City> cities) {
        super(cities, WeatherState.SUNNY);
    }
}

