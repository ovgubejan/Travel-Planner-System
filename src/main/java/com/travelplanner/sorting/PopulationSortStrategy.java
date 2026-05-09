package com.travelplanner.sorting;

import com.travelplanner.model.City;

import java.util.Comparator;
import java.util.List;

public class PopulationSortStrategy implements CitySortStrategy {
    @Override
    public String getDisplayName() {
        return "Sort by population";
    }

    @Override
    public List<City> sort(List<City> cities) {
        return cities.stream()
                .sorted(Comparator.comparingInt(City::getPopulation).reversed())
                .toList();
    }
}

