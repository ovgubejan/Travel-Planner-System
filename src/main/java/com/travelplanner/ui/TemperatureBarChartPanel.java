package com.travelplanner.ui;

import com.travelplanner.model.City;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

public class TemperatureBarChartPanel extends JPanel {
    private static final Color BAR_COLOR = new Color(65, 130, 196);
    private static final Color NEGATIVE_BAR_COLOR = new Color(98, 151, 120);
    private static final Color AXIS_COLOR = new Color(74, 80, 90);
    private static final Color GRID_COLOR = new Color(226, 230, 236);
    private List<City> cities = List.of();

    public TemperatureBarChartPanel() {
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
        int width = getWidth();
        int height = getHeight();
        int left = 42;
        int right = 16;
        int top = 16;
        int bottom = 42;
        int chartWidth = Math.max(1, width - left - right);
        int chartHeight = Math.max(1, height - top - bottom);
        int zeroY = top + chartHeight;

        g2.setColor(GRID_COLOR);
        for (int i = 0; i <= 4; i++) {
            int y = top + (chartHeight * i / 4);
            g2.drawLine(left, y, left + chartWidth, y);
        }

        if (cities.isEmpty()) {
            drawCentered(g2, "No city data", width, height);
            return;
        }

        double minTemperature = cities.stream().mapToDouble(City::getCurrentTemperature).min().orElse(0.0);
        double maxTemperature = cities.stream().mapToDouble(City::getCurrentTemperature).max().orElse(0.0);
        double low = Math.min(0.0, minTemperature);
        double high = Math.max(0.0, maxTemperature);
        double range = Math.max(1.0, high - low);
        zeroY = top + (int) Math.round((high / range) * chartHeight);

        g2.setColor(AXIS_COLOR);
        g2.drawLine(left, top, left, top + chartHeight);
        g2.drawLine(left, zeroY, left + chartWidth, zeroY);
        g2.drawString("%.0f C".formatted(high), 4, top + 8);
        g2.drawString("%.0f C".formatted(low), 4, top + chartHeight);

        int gap = 5;
        int barSlot = Math.max(1, chartWidth / cities.size());
        int barWidth = Math.max(8, barSlot - gap);
        FontMetrics metrics = g2.getFontMetrics();

        for (int i = 0; i < cities.size(); i++) {
            City city = cities.get(i);
            double temperature = city.getCurrentTemperature();
            int x = left + i * barSlot + Math.max(0, (barSlot - barWidth) / 2);
            int y = top + (int) Math.round(((high - temperature) / range) * chartHeight);
            int barTop = Math.min(y, zeroY);
            int barHeight = Math.max(2, Math.abs(zeroY - y));

            g2.setColor(temperature < 0 ? NEGATIVE_BAR_COLOR : BAR_COLOR);
            g2.fillRoundRect(x, barTop, barWidth, barHeight, 6, 6);

            String label = city.getName().length() > 3 ? city.getName().substring(0, 3) : city.getName();
            int labelX = x + (barWidth - metrics.stringWidth(label)) / 2;
            g2.setColor(AXIS_COLOR);
            g2.drawString(label, labelX, height - 18);
        }
    }

    private void drawCentered(Graphics2D g2, String text, int width, int height) {
        FontMetrics metrics = g2.getFontMetrics();
        int x = (width - metrics.stringWidth(text)) / 2;
        int y = (height + metrics.getAscent()) / 2;
        g2.setColor(AXIS_COLOR);
        g2.drawString(text, x, y);
    }
}

