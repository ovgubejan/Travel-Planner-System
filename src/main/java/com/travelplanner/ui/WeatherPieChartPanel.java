package com.travelplanner.ui;

import com.travelplanner.model.City;
import com.travelplanner.model.WeatherState;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class WeatherPieChartPanel extends JPanel {
    private static final Map<WeatherState, Color> WEATHER_COLORS = Map.of(
            WeatherState.SUNNY, new Color(232, 177, 64),
            WeatherState.CLOUDY, new Color(126, 137, 150),
            WeatherState.RAINY, new Color(63, 125, 177),
            WeatherState.SNOWY, new Color(128, 184, 205)
    );
    private List<City> cities = List.of();

    public WeatherPieChartPanel() {
        setPreferredSize(new Dimension(360, 170));
        setBackground(Color.WHITE);
    }

    public void setCities(List<City> cities) {
        this.cities = List.copyOf(cities);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintChart(g2);
        } finally {
            g2.dispose();
        }
    }

    private void paintChart(Graphics2D g2) {
        if (cities.isEmpty()) {
            drawCentered(g2, "No city data", getWidth(), getHeight());
            return;
        }

        Map<WeatherState, Integer> counts = countWeatherStates();
        int total = cities.size();
        int diameter = Math.min(getHeight() - 32, getWidth() / 2 - 24);
        diameter = Math.max(80, diameter);
        int x = 22;
        int y = (getHeight() - diameter) / 2;
        int startAngle = 90;

        for (WeatherState state : WeatherState.values()) {
            int count = counts.getOrDefault(state, 0);
            if (count == 0) {
                continue;
            }
            int arcAngle = (int) Math.round(count * 360.0 / total);
            g2.setColor(WEATHER_COLORS.get(state));
            g2.fillArc(x, y, diameter, diameter, startAngle, -arcAngle);
            startAngle -= arcAngle;
        }

        g2.setColor(new Color(74, 80, 90));
        g2.drawOval(x, y, diameter, diameter);

        drawLegend(g2, counts, total, x + diameter + 24, 22);
    }

    private Map<WeatherState, Integer> countWeatherStates() {
        Map<WeatherState, Integer> counts = new EnumMap<>(WeatherState.class);
        for (WeatherState state : WeatherState.values()) {
            counts.put(state, 0);
        }
        for (City city : cities) {
            counts.computeIfPresent(city.getCurrentWeatherState(), (state, count) -> count + 1);
        }
        return counts;
    }

    private void drawLegend(Graphics2D g2, Map<WeatherState, Integer> counts, int total, int x, int y) {
        FontMetrics metrics = g2.getFontMetrics();
        int rowHeight = Math.max(22, metrics.getHeight() + 6);
        for (WeatherState state : WeatherState.values()) {
            int count = counts.getOrDefault(state, 0);
            int percent = (int) Math.round(count * 100.0 / total);
            g2.setColor(WEATHER_COLORS.get(state));
            g2.fillRoundRect(x, y + 3, 14, 14, 4, 4);
            g2.setColor(new Color(54, 60, 70));
            g2.drawString("%s %d%% (%d)".formatted(formatState(state), percent, count), x + 22, y + 15);
            y += rowHeight;
        }
    }

    private String formatState(WeatherState state) {
        String lowerCaseName = state.name().toLowerCase();
        return Character.toUpperCase(lowerCaseName.charAt(0)) + lowerCaseName.substring(1);
    }

    private void drawCentered(Graphics2D g2, String text, int width, int height) {
        FontMetrics metrics = g2.getFontMetrics();
        int x = (width - metrics.stringWidth(text)) / 2;
        int y = (height + metrics.getAscent()) / 2;
        g2.setColor(new Color(74, 80, 90));
        g2.drawString(text, x, y);
    }
}

