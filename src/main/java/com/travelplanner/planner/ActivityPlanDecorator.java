package com.travelplanner.planner;

import com.travelplanner.model.City;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class ActivityPlanDecorator implements CityPlan {
    private final CityPlan wrappedPlan;

    protected ActivityPlanDecorator(CityPlan wrappedPlan) {
        this.wrappedPlan = Objects.requireNonNull(wrappedPlan, "wrappedPlan");
    }

    @Override
    public City getCity() {
        return wrappedPlan.getCity();
    }

    @Override
    public String getDescription() {
        return wrappedPlan.getDescription() + " + " + getActivityName();
    }

    @Override
    public double getCost() {
        return wrappedPlan.getCost() + getActivityCost();
    }

    @Override
    public double getRequiredHours() {
        return wrappedPlan.getRequiredHours() + getActivityHours();
    }

    @Override
    public List<String> getActivities() {
        List<String> activities = new ArrayList<>(wrappedPlan.getActivities());
        activities.add("%s - $%.2f, %.1f hours".formatted(getActivityName(), getActivityCost(), getActivityHours()));
        return List.copyOf(activities);
    }

    protected abstract String getActivityName();

    protected abstract double getActivityCost();

    protected abstract double getActivityHours();
}

