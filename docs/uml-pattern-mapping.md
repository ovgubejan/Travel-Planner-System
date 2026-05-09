# UML Pattern Mapping

The image file `uml-class-diagram.svg` is the UML class diagram artifact for submission.

## Pattern Roles

- Singleton: `CityRepository`
- Strategy: `CitySortStrategy`, `NameSortStrategy`, `PopulationSortStrategy`, `AreaSortStrategy`, `CitySorter`
- Iterator: `WeatherCityIterator`, `SunnyCityIterator`, `CloudyCityIterator`, `RainyCityIterator`, `SnowyCityIterator`, `WeatherIteratorFactory`
- Observer: `WeatherSubject`, `WeatherObserver`, `WeatherReportProvider`, `TravelPlannerFrame`
- Decorator: `CityPlan`, `BaseCityPlan`, `ActivityPlanDecorator`, `MuseumVisit`, `ShoppingMallVisit`, `ParkVisit`, `CityCenterVisit`

