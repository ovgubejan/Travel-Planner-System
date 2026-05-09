package com.travelplanner.repository;

import com.travelplanner.model.City;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class CityRepository {
    private static final String DEFAULT_CITY_RESOURCE = "/cities.json";
    private static CityRepository instance;

    private final List<City> cities;

    private CityRepository() {
        this.cities = loadCities(DEFAULT_CITY_RESOURCE);
    }

    public static synchronized CityRepository getInstance() {
        if (instance == null) {
            instance = new CityRepository();
        }
        return instance;
    }

    public List<City> getCities() {
        return cities;
    }

    private List<City> loadCities(String resourcePath) {
        try (InputStream inputStream = CityRepository.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalStateException("Could not find city data resource: " + resourcePath);
            }

            String json = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            return CityJsonParser.parseCities(json);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read city data resource: " + resourcePath, exception);
        }
    }
}

