package com.travelplanner.weather;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class WeatherReportProvider implements WeatherSubject {
    private static final double MIN_TEMPERATURE = -15.0;
    private static final double MAX_TEMPERATURE = 42.0;

    private final List<City> cities;
    private final List<WeatherObserver> observers = new CopyOnWriteArrayList<>();
    private final Random random = new Random();
    private ScheduledExecutorService executorService;
    private City lastChangedCity;

    public WeatherReportProvider(List<City> cities) {
        if (cities.isEmpty()) {
            throw new IllegalArgumentException("Weather provider needs at least one city.");
        }
        this.cities = Objects.requireNonNull(cities, "cities");
    }

    @Override
    public void addObserver(WeatherObserver observer) {
        observers.add(Objects.requireNonNull(observer, "observer"));
    }

    @Override
    public void removeObserver(WeatherObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        List<City> snapshot = List.copyOf(cities);
        for (WeatherObserver observer : observers) {
            observer.onWeatherUpdated(snapshot, lastChangedCity);
        }
    }

    public synchronized void start() {
        if (executorService != null && !executorService.isShutdown()) {
            return;
        }

        executorService = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "weather-report-provider");
            thread.setDaemon(true);
            return thread;
        });
        executorService.scheduleAtFixedRate(this::updateWeatherOnce, 3, 3, TimeUnit.SECONDS);
    }

    public synchronized void stop() {
        if (executorService != null) {
            executorService.shutdownNow();
            executorService = null;
        }
    }

    public void updateWeatherOnce() {
        City changedCity = cities.get(random.nextInt(cities.size()));
        synchronized (changedCity) {
            changedCity.setCurrentTemperature(nextTemperature(changedCity.getCurrentTemperature()));
            changedCity.setCurrentWeatherState(nextWeatherState());
        }

        lastChangedCity = changedCity;
        notifyObservers();
    }

    private double nextTemperature(double currentTemperature) {
        double delta = -3.0 + random.nextDouble() * 6.0;
        double updatedTemperature = currentTemperature + delta;
        double boundedTemperature = Math.max(MIN_TEMPERATURE, Math.min(MAX_TEMPERATURE, updatedTemperature));
        return Math.round(boundedTemperature * 10.0) / 10.0;
    }

    private WeatherState nextWeatherState() {
        WeatherState[] states = WeatherState.values();
        return states[random.nextInt(states.length)];
    }
}

