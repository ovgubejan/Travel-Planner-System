package com.travelplanner;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;
import com.travelplanner.planner.BaseCityPlan;
import com.travelplanner.planner.CityCenterVisit;
import com.travelplanner.planner.CityPlan;
import com.travelplanner.planner.MuseumVisit;
import com.travelplanner.planner.ParkVisit;
import com.travelplanner.planner.ShoppingMallVisit;
import com.travelplanner.repository.CityRepository;
import com.travelplanner.sorting.AreaSortStrategy;
import com.travelplanner.sorting.CitySortStrategy;
import com.travelplanner.sorting.CitySorter;
import com.travelplanner.sorting.NameSortStrategy;
import com.travelplanner.sorting.PopulationSortStrategy;
import com.travelplanner.ui.TravelPlannerFrame;
import com.travelplanner.weather.WeatherReportProvider;
import com.travelplanner.weatheriterator.WeatherIteratorFactory;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.util.Iterator;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        CityRepository repository = CityRepository.getInstance();
        List<City> cities = repository.getCities();

        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> {
                WeatherReportProvider weatherReportProvider = new WeatherReportProvider(cities);
                TravelPlannerFrame frame = new TravelPlannerFrame(cities, weatherReportProvider);
                frame.pack();
                frame.setVisible(true);
            });
            return;
        }

        runSmokeTests(cities);
    }

    private static void runSmokeTests(List<City> cities) {
        CitySorter sorter = new CitySorter(new NameSortStrategy());
        List<CitySortStrategy> strategies = List.of(
                new NameSortStrategy(),
                new PopulationSortStrategy(),
                new AreaSortStrategy()
        );

        System.out.println("Travel Planner System");
        System.out.println("Loaded " + cities.size() + " cities from JSON:");
        for (City city : cities) {
            System.out.println(" - " + city);
        }

        System.out.println();
        System.out.println("Strategy sorting smoke test:");
        for (CitySortStrategy strategy : strategies) {
            sorter.setStrategy(strategy);
            System.out.println(strategy.getDisplayName() + ":");
            for (City city : sorter.sort(cities)) {
                System.out.println(" - " + city.getName());
            }
        }

        System.out.println();
        System.out.println("Iterator weather filtering smoke test:");
        for (WeatherState weatherState : WeatherState.values()) {
            Iterator<City> iterator = WeatherIteratorFactory.createIterator(weatherState, cities);
            System.out.println(weatherState + ":");
            while (iterator.hasNext()) {
                City city = iterator.next();
                System.out.println(" - " + city.getName() + " (" + city.getCurrentWeatherState() + ")");
            }
        }

        System.out.println();
        System.out.println("Observer weather update smoke test:");
        WeatherReportProvider weatherReportProvider = new WeatherReportProvider(cities);
        weatherReportProvider.addObserver((updatedCities, changedCity) -> {
            System.out.println("Observer notified after update:");
            System.out.println(" - Changed city: " + changedCity);
            System.out.println(" - City count in update: " + updatedCities.size());
        });
        weatherReportProvider.updateWeatherOnce();

        System.out.println();
        System.out.println("Decorator activity planner smoke test:");
        CityPlan plan = new CityCenterVisit(
                new ParkVisit(
                        new ShoppingMallVisit(
                                new MuseumVisit(
                                        new BaseCityPlan(cities.get(0))
                                )
                        )
                )
        );
        System.out.println("Plan: " + plan.getDescription());
        System.out.println("Activities: " + plan.getActivities().size());
        System.out.println("Total cost: $%.2f".formatted(plan.getCost()));
        System.out.println("Total duration: %.1f hours".formatted(plan.getRequiredHours()));
    }
}
