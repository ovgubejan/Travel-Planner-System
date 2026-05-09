package com.travelplanner.sorting;

import com.travelplanner.model.City;

import java.util.List;

public interface CitySortStrategy {
    String getDisplayName();

    List<City> sort(List<City> cities);
}

