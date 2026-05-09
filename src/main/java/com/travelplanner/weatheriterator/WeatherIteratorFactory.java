package com.travelplanner.weatheriterator;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;

import java.util.Iterator;
import java.util.List;

public final class WeatherIteratorFactory {
    private WeatherIteratorFactory() {
    }

    public static Iterator<City> createIterator(WeatherState weatherState, List<City> cities) {
        return switch (weatherState) {
            case SUNNY -> new SunnyCityIterator(cities);
            case CLOUDY -> new CloudyCityIterator(cities);
            case RAINY -> new RainyCityIterator(cities);
            case SNOWY -> new SnowyCityIterator(cities);
        };
    }
}

