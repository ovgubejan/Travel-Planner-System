# Travel Planner System

SENG 324 / Software Design Patterns term project implemented in Java Swing.

## Features

- Loads city data from `cities.json`
- Displays all cities in a sortable list
- Sorts cities by name, population, or area using the Strategy pattern
- Filters cities by sunny, cloudy, rainy, or snowy weather using the Iterator pattern
- Updates random city weather every 3 seconds using the Observer pattern
- Shows a live temperature bar chart and weather distribution pie chart
- Builds city activity plans using the Decorator pattern
- Calculates total activity cost and total required time

## Implemented Design Patterns

- Singleton: `CityRepository`
- Strategy: `CitySortStrategy` and concrete sorting strategies
- Iterator: weather-specific city iterators
- Observer: `WeatherReportProvider`, `WeatherSubject`, `WeatherObserver`
- Decorator: `CityPlan`, `ActivityPlanDecorator`, and visit decorators

## Build

From the project root:

```powershell
cd C:\Users\Lenovo\Desktop\TravelPlannerSystem
```

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
```

This creates:

```text
dist\TravelPlanner.jar
```

## Run

Open the GUI:

```powershell
java -jar .\dist\TravelPlanner.jar
```

If rebuilding fails because `TravelPlanner.jar` is being used, close the Travel Planner window and run the build command again.

Run console smoke tests instead of the GUI:

```powershell
java "-Djava.awt.headless=true" -jar .\dist\TravelPlanner.jar
```

## Package For Submission

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\package.ps1
```

This creates:

```text
dist\TravelPlanner.jar
dist\TravelPlannerSystem-source.zip
```

## User Manual

1. Build and run the jar.
2. Use the Sort combo box to order the all-cities list by name, population, or area.
3. Use the Weather combo box to filter the second city list by weather state.
4. Select a city from either list.
5. In the Activity Planner panel, check any combination of activities.
6. Review the calculated total cost and total duration.
7. Watch the charts and city lists update as the weather provider changes data every 3 seconds.

## Submission Files

- Source code: `src`
- Runnable jar: `dist\TravelPlanner.jar`
- UML image: `docs\uml-class-diagram.svg`
- UML role notes: `docs\uml-pattern-mapping.md`
- Contribution report: `CONTRIBUTION_REPORT.md`
- User manual: this `README.md`
