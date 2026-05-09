package com.travelplanner.sorting;

import com.travelplanner.model.City;

import java.util.List;
import java.util.Objects;

public class CitySorter {
    private CitySortStrategy strategy;

    public CitySorter(CitySortStrategy strategy) {
        setStrategy(strategy);
    }

    public void setStrategy(CitySortStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public CitySortStrategy getStrategy() {
        return strategy;
    }

    public List<City> sort(List<City> cities) {
        return strategy.sort(cities);
    }
}

