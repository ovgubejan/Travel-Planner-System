package com.travelplanner.planner;

public class ParkVisit extends ActivityPlanDecorator {
    public ParkVisit(CityPlan wrappedPlan) {
        super(wrappedPlan);
    }

    @Override
    protected String getActivityName() {
        return "Park Visit";
    }

    @Override
    protected double getActivityCost() {
        return 10.0;
    }

    @Override
    protected double getActivityHours() {
        return 1.5;
    }
}

