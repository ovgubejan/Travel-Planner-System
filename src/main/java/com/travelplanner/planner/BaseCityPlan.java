package com.travelplanner.planner;

import com.travelplanner.model.City;

import java.util.List;
import java.util.Objects;

public class BaseCityPlan implements CityPlan {
    private final City city;

    public BaseCityPlan(City city) {
        this.city = Objects.requireNonNull(city, "city");
    }

    @Override
    public City getCity() {
        return city;
    }

    @Override
    public String getDescription() {
        return city.getName() + " trip plan";
    }

    @Override
    public double getCost() {
        return 0.0;
    }

    @Override
    public double getRequiredHours() {
        return 0.0;
    }

    @Override
    public List<String> getActivities() {
        return List.of();
    }
}

