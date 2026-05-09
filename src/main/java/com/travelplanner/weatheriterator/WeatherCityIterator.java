package com.travelplanner.weatheriterator;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public abstract class WeatherCityIterator implements Iterator<City> {
    private final List<City> cities;
    private final WeatherState targetWeatherState;
    private int currentIndex;
    private City nextCity;
    private boolean nextCityReady;

    protected WeatherCityIterator(List<City> cities, WeatherState targetWeatherState) {
        this.cities = List.copyOf(Objects.requireNonNull(cities, "cities"));
        this.targetWeatherState = Objects.requireNonNull(targetWeatherState, "targetWeatherState");
    }

    @Override
    public boolean hasNext() {
        prepareNextCity();
        return nextCityReady;
    }

    @Override
    public City next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more cities with weather state " + targetWeatherState);
        }

        City city = nextCity;
        nextCity = null;
        nextCityReady = false;
        return city;
    }

    public WeatherState getTargetWeatherState() {
        return targetWeatherState;
    }

    private void prepareNextCity() {
        if (nextCityReady) {
            return;
        }

        while (currentIndex < cities.size()) {
            City candidate = cities.get(currentIndex);
            currentIndex++;

            if (candidate.getCurrentWeatherState() == targetWeatherState) {
                nextCity = candidate;
                nextCityReady = true;
                return;
            }
        }
    }
}

