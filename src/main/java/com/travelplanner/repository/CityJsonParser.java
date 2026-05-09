package com.travelplanner.repository;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class CityJsonParser {
    private static final Pattern OBJECT_PATTERN = Pattern.compile("\\{([^}]*)}", Pattern.DOTALL);
    private static final Pattern NAME_PATTERN = stringField("name");
    private static final Pattern POPULATION_PATTERN = numberField("population");
    private static final Pattern AREA_PATTERN = numberField("area");
    private static final Pattern TEMPERATURE_PATTERN = numberField("currentTemperature");
    private static final Pattern WEATHER_PATTERN = stringField("currentWeatherState");

    private CityJsonParser() {
    }

    static List<City> parseCities(String json) {
        List<City> cities = new ArrayList<>();
        Matcher objectMatcher = OBJECT_PATTERN.matcher(json);

        while (objectMatcher.find()) {
            String objectBody = objectMatcher.group(1);
            cities.add(new City(
                    requiredString(NAME_PATTERN, objectBody, "name"),
                    requiredInt(POPULATION_PATTERN, objectBody, "population"),
                    requiredDouble(AREA_PATTERN, objectBody, "area"),
                    requiredDouble(TEMPERATURE_PATTERN, objectBody, "currentTemperature"),
                    WeatherState.valueOf(requiredString(WEATHER_PATTERN, objectBody, "currentWeatherState"))
            ));
        }

        if (cities.isEmpty()) {
            throw new IllegalArgumentException("No city objects found in JSON input.");
        }

        return List.copyOf(cities);
    }

    private static Pattern stringField(String fieldName) {
        return Pattern.compile("\"" + fieldName + "\"\\s*:\\s*\"([^\"]+)\"");
    }

    private static Pattern numberField(String fieldName) {
        return Pattern.compile("\"" + fieldName + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
    }

    private static String requiredString(Pattern pattern, String input, String fieldName) {
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Missing string field: " + fieldName);
        }
        return matcher.group(1);
    }

    private static int requiredInt(Pattern pattern, String input, String fieldName) {
        return Integer.parseInt(requiredNumber(pattern, input, fieldName));
    }

    private static double requiredDouble(Pattern pattern, String input, String fieldName) {
        return Double.parseDouble(requiredNumber(pattern, input, fieldName));
    }

    private static String requiredNumber(Pattern pattern, String input, String fieldName) {
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Missing numeric field: " + fieldName);
        }
        return matcher.group(1);
    }
}

