package com.travelplanner.ui;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;
import com.travelplanner.planner.BaseCityPlan;
import com.travelplanner.planner.CityCenterVisit;
import com.travelplanner.planner.CityPlan;
import com.travelplanner.planner.MuseumVisit;
import com.travelplanner.planner.ParkVisit;
import com.travelplanner.planner.ShoppingMallVisit;
import com.travelplanner.sorting.AreaSortStrategy;
import com.travelplanner.sorting.CitySortStrategy;
import com.travelplanner.sorting.CitySorter;
import com.travelplanner.sorting.NameSortStrategy;
import com.travelplanner.sorting.PopulationSortStrategy;
import com.travelplanner.weather.WeatherObserver;
import com.travelplanner.weather.WeatherReportProvider;
import com.travelplanner.weatheriterator.WeatherIteratorFactory;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TravelPlannerFrame extends JFrame implements WeatherObserver {
    private final List<City> cities;
    private final WeatherReportProvider weatherReportProvider;
    private final CitySorter sorter;
    private final DefaultListModel<City> allCitiesModel = new DefaultListModel<>();
    private final DefaultListModel<City> filteredCitiesModel = new DefaultListModel<>();
    private final JComboBox<CitySortStrategy> sortComboBox;
    private final JComboBox<WeatherState> weatherComboBox;
    private final JList<City> allCitiesList = new JList<>(allCitiesModel);
    private final JList<City> filteredCitiesList = new JList<>(filteredCitiesModel);
    private final JLabel weatherStatusLabel = new JLabel("Weather updates start after 3 seconds.");
    private final TemperatureBarChartPanel temperatureBarChartPanel = new TemperatureBarChartPanel();
    private final WeatherPieChartPanel weatherPieChartPanel = new WeatherPieChartPanel();
    private final JCheckBox museumVisitCheckBox = new JCheckBox("Museum Visit ($35, 2.0h)");
    private final JCheckBox shoppingMallVisitCheckBox = new JCheckBox("Shopping Mall Visit ($60, 3.0h)");
    private final JCheckBox parkVisitCheckBox = new JCheckBox("Park Visit ($10, 1.5h)");
    private final JCheckBox cityCenterVisitCheckBox = new JCheckBox("Historic City Center Visit ($25, 2.5h)");
    private final JTextArea plannerSummaryTextArea = new JTextArea();
    private final JLabel plannerTotalLabel = new JLabel("Select a city to plan activities.");

    public TravelPlannerFrame(List<City> cities, WeatherReportProvider weatherReportProvider) {
        super("Travel Planner System");
        this.cities = cities;
        this.weatherReportProvider = weatherReportProvider;
        this.sorter = new CitySorter(new NameSortStrategy());
        this.sortComboBox = new JComboBox<>(new CitySortStrategy[]{
                new NameSortStrategy(),
                new PopulationSortStrategy(),
                new AreaSortStrategy()
        });
        this.weatherComboBox = new JComboBox<>(WeatherState.values());

        configureLookAndFeel();
        configureFrame();
        setContentPane(createContentPane());
        wireEvents();
        refreshCityLists();
        this.weatherReportProvider.addObserver(this);
        this.weatherReportProvider.start();
    }

    private void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException exception) {
            System.err.println("Using default Swing look and feel.");
        }
    }

    private void configureFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 700));
        setLocationByPlatform(true);
    }

    private JPanel createContentPane() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createMainSplitPane(), BorderLayout.CENTER);
        return root;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 8));
        JPanel titlePanel = new JPanel(new BorderLayout(4, 4));
        JLabel title = new JLabel("Travel Planner System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        weatherStatusLabel.setForeground(new Color(92, 98, 108));
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(weatherStatusLabel, BorderLayout.SOUTH);
        header.add(titlePanel, BorderLayout.WEST);
        header.add(createControlPanel(), BorderLayout.EAST);
        return header;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 214, 220)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        sortComboBox.setRenderer(new SortStrategyRenderer());
        weatherComboBox.setRenderer(new WeatherStateRenderer());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(0, 0, 0, 8);
        constraints.gridy = 0;

        constraints.gridx = 0;
        panel.add(new JLabel("Sort"), constraints);

        constraints.gridx = 1;
        sortComboBox.setPreferredSize(new Dimension(170, 28));
        panel.add(sortComboBox, constraints);

        constraints.gridx = 2;
        panel.add(new JSeparator(SwingConstants.VERTICAL), constraints);

        constraints.gridx = 3;
        panel.add(new JLabel("Weather"), constraints);

        constraints.gridx = 4;
        constraints.insets = new Insets(0, 0, 0, 0);
        weatherComboBox.setPreferredSize(new Dimension(130, 28));
        panel.add(weatherComboBox, constraints);

        return panel;
    }

    private JSplitPane createMainSplitPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createListPanel(), createRightPanel());
        splitPane.setResizeWeight(0.45);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        return splitPane;
    }

    private JPanel createListPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.add(createCityListSection("All Cities", allCitiesList));
        panel.add(createCityListSection("Weather Filter", filteredCitiesList));
        return panel;
    }

    private JPanel createCityListSection(String title, JList<City> list) {
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new CityListCellRenderer());
        list.setFixedCellHeight(58);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 0, 12));
        panel.add(createPlannerPanel());
        panel.add(createChartPanel("Temperatures", temperatureBarChartPanel));
        panel.add(createChartPanel("Weather Distribution", weatherPieChartPanel));
        return panel;
    }

    private JPanel createPlannerPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Activity Planner"));

        JPanel activityPanel = new JPanel(new GridLayout(2, 2, 8, 2));
        activityPanel.add(museumVisitCheckBox);
        activityPanel.add(shoppingMallVisitCheckBox);
        activityPanel.add(parkVisitCheckBox);
        activityPanel.add(cityCenterVisitCheckBox);

        plannerSummaryTextArea.setEditable(false);
        plannerSummaryTextArea.setFocusable(false);
        plannerSummaryTextArea.setLineWrap(true);
        plannerSummaryTextArea.setWrapStyleWord(true);
        plannerSummaryTextArea.setText("Select a city to prepare activities.");

        plannerTotalLabel.setFont(plannerTotalLabel.getFont().deriveFont(Font.BOLD));

        panel.add(activityPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(plannerSummaryTextArea), BorderLayout.CENTER);
        panel.add(plannerTotalLabel, BorderLayout.SOUTH);
        setPlannerControlsEnabled(false);
        return panel;
    }

    private JPanel createChartPanel(String title, JPanel chartPanel) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }

    private void wireEvents() {
        sortComboBox.addActionListener(event -> refreshCityLists());
        weatherComboBox.addActionListener(event -> refreshFilteredCities(getSortedCities()));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                weatherReportProvider.removeObserver(TravelPlannerFrame.this);
                weatherReportProvider.stop();
            }
        });

        allCitiesList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                if (!allCitiesList.isSelectionEmpty()) {
                    filteredCitiesList.clearSelection();
                }
                updatePlanner();
            }
        });

        filteredCitiesList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                if (!filteredCitiesList.isSelectionEmpty()) {
                    allCitiesList.clearSelection();
                }
                updatePlanner();
            }
        });

        museumVisitCheckBox.addActionListener(event -> updatePlanner());
        shoppingMallVisitCheckBox.addActionListener(event -> updatePlanner());
        parkVisitCheckBox.addActionListener(event -> updatePlanner());
        cityCenterVisitCheckBox.addActionListener(event -> updatePlanner());
    }

    private void refreshCityLists() {
        City selectedCity = getSelectedPlannerCity();
        boolean selectedFromFilteredList = filteredCitiesList.getSelectedValue() != null;
        List<City> sortedCities = getSortedCities();
        replaceListContents(allCitiesModel, sortedCities);
        refreshFilteredCities(sortedCities);
        refreshCharts(sortedCities);
        restoreCitySelection(selectedCity, selectedFromFilteredList);
        updatePlanner();
    }

    private void refreshCharts(List<City> sortedCities) {
        temperatureBarChartPanel.setCities(sortedCities);
        weatherPieChartPanel.setCities(cities);
    }

    private List<City> getSortedCities() {
        CitySortStrategy selectedStrategy = (CitySortStrategy) sortComboBox.getSelectedItem();
        if (selectedStrategy != null) {
            sorter.setStrategy(selectedStrategy);
        }
        return sorter.sort(cities);
    }

    private void refreshFilteredCities(List<City> sourceCities) {
        WeatherState selectedWeather = (WeatherState) weatherComboBox.getSelectedItem();
        if (selectedWeather == null) {
            return;
        }

        List<City> filteredCities = new ArrayList<>();
        Iterator<City> iterator = WeatherIteratorFactory.createIterator(selectedWeather, sourceCities);
        while (iterator.hasNext()) {
            filteredCities.add(iterator.next());
        }
        replaceListContents(filteredCitiesModel, filteredCities);
    }

    private void replaceListContents(DefaultListModel<City> model, List<City> replacement) {
        model.clear();
        for (City city : replacement) {
            model.addElement(city);
        }
    }

    private void restoreCitySelection(City selectedCity, boolean preferFilteredList) {
        if (selectedCity == null) {
            return;
        }

        if (preferFilteredList && selectCity(filteredCitiesList, filteredCitiesModel, selectedCity)) {
            return;
        }

        selectCity(allCitiesList, allCitiesModel, selectedCity);
    }

    private boolean selectCity(JList<City> list, DefaultListModel<City> model, City selectedCity) {
        for (int i = 0; i < model.size(); i++) {
            if (model.get(i) == selectedCity) {
                list.setSelectedIndex(i);
                list.ensureIndexIsVisible(i);
                return true;
            }
        }
        return false;
    }

    private void updatePlanner() {
        City selectedCity = getSelectedPlannerCity();
        if (selectedCity == null) {
            clearPlannerSelection();
            return;
        }

        setPlannerControlsEnabled(true);
        CityPlan plan = buildDecoratedPlan(selectedCity);
        List<String> activities = plan.getActivities();
        if (activities.isEmpty()) {
            plannerSummaryTextArea.setText(selectedCity.getName() + " selected.\nChoose activities for this trip.");
        } else {
            plannerSummaryTextArea.setText(plan.getDescription() + "\n\n" + String.join("\n", activities));
        }
        plannerTotalLabel.setText("%s | Total cost: $%.2f | Total duration: %.1f hours".formatted(
                selectedCity.getName(),
                plan.getCost(),
                plan.getRequiredHours()
        ));
    }

    private City getSelectedPlannerCity() {
        City selectedCity = allCitiesList.getSelectedValue();
        if (selectedCity != null) {
            return selectedCity;
        }
        return filteredCitiesList.getSelectedValue();
    }

    private CityPlan buildDecoratedPlan(City selectedCity) {
        CityPlan plan = new BaseCityPlan(selectedCity);
        if (museumVisitCheckBox.isSelected()) {
            plan = new MuseumVisit(plan);
        }
        if (shoppingMallVisitCheckBox.isSelected()) {
            plan = new ShoppingMallVisit(plan);
        }
        if (parkVisitCheckBox.isSelected()) {
            plan = new ParkVisit(plan);
        }
        if (cityCenterVisitCheckBox.isSelected()) {
            plan = new CityCenterVisit(plan);
        }
        return plan;
    }

    private void clearPlannerSelection() {
        setPlannerControlsEnabled(false);
        plannerSummaryTextArea.setText("Select a city to prepare activities.");
        plannerTotalLabel.setText("Select a city to plan activities.");
    }

    private void setPlannerControlsEnabled(boolean enabled) {
        museumVisitCheckBox.setEnabled(enabled);
        shoppingMallVisitCheckBox.setEnabled(enabled);
        parkVisitCheckBox.setEnabled(enabled);
        cityCenterVisitCheckBox.setEnabled(enabled);
    }

    private static class SortStrategyRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof CitySortStrategy strategy) {
                setText(strategy.getDisplayName());
            }
            return this;
        }
    }

    private static class WeatherStateRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof WeatherState weatherState) {
                setText(formatWeatherState(weatherState));
            }
            return this;
        }

        private String formatWeatherState(WeatherState weatherState) {
            String lowerCaseName = weatherState.name().toLowerCase();
            return Character.toUpperCase(lowerCaseName.charAt(0)) + lowerCaseName.substring(1);
        }
    }

    private static class CityListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof City city) {
                setText("""
                        <html><strong>%s</strong><br><span style='color:#666666;'>%,d people | %.1f km2 | %.1f C | %s</span></html>
                        """.formatted(
                        city.getName(),
                        city.getPopulation(),
                        city.getArea(),
                        city.getCurrentTemperature(),
                        city.getCurrentWeatherState()
                ));
            }
            return this;
        }
    }

    @Override
    public void onWeatherUpdated(List<City> updatedCities, City changedCity) {
        SwingUtilities.invokeLater(() -> {
            refreshCityLists();
            if (changedCity != null) {
                weatherStatusLabel.setText("Latest update: " + changedCity.getName()
                        + " is now " + changedCity.getCurrentWeatherState()
                        + " at " + String.format("%.1f C", changedCity.getCurrentTemperature()));
            }
        });
    }
}
