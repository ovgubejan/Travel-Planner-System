package com.travelplanner.planner;

public class ShoppingMallVisit extends ActivityPlanDecorator {
    public ShoppingMallVisit(CityPlan wrappedPlan) {
        super(wrappedPlan);
    }

    @Override
    protected String getActivityName() {
        return "Shopping Mall Visit";
    }

    @Override
    protected double getActivityCost() {
        return 60.0;
    }

    @Override
    protected double getActivityHours() {
        return 3.0;
    }
}

