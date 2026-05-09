package com.travelplanner.sorting;

import com.travelplanner.model.City;

import java.util.Comparator;
import java.util.List;

public class NameSortStrategy implements CitySortStrategy {
    @Override
    public String getDisplayName() {
        return "Sort by name";
    }

    @Override
    public List<City> sort(List<City> cities) {
        return cities.stream()
                .sorted(Comparator.comparing(City::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}

