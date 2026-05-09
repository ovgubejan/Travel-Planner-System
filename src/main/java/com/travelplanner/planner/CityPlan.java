package com.travelplanner.planner;

import com.travelplanner.model.City;

import java.util.List;

public interface CityPlan {
    City getCity();

    String getDescription();

    double getCost();

    double getRequiredHours();

    List<String> getActivities();
}

