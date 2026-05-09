package com.travelplanner.planner;

public class CityCenterVisit extends ActivityPlanDecorator {
    public CityCenterVisit(CityPlan wrappedPlan) {
        super(wrappedPlan);
    }

    @Override
    protected String getActivityName() {
        return "Historic City Center Visit";
    }

    @Override
    protected double getActivityCost() {
        return 25.0;
    }

    @Override
    protected double getActivityHours() {
        return 2.5;
    }
}

