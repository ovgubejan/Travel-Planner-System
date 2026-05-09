package com.travelplanner.planner;

public class MuseumVisit extends ActivityPlanDecorator {
    public MuseumVisit(CityPlan wrappedPlan) {
        super(wrappedPlan);
    }

    @Override
    protected String getActivityName() {
        return "Museum Visit";
    }

    @Override
    protected double getActivityCost() {
        return 35.0;
    }

    @Override
    protected double getActivityHours() {
        return 2.0;
    }
}

