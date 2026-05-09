package com.travelplanner.sorting;

import com.travelplanner.model.City;

import java.util.Comparator;
import java.util.List;

public class AreaSortStrategy implements CitySortStrategy {
    @Override
    public String getDisplayName() {
        return "Sort by area";
    }

    @Override
    public List<City> sort(List<City> cities) {
        return cities.stream()
                .sorted(Comparator.comparingDouble(City::getArea).reversed())
                .toList();
    }
}

