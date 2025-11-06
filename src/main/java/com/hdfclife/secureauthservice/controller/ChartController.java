package com.hdfclife.secureauthservice.controller;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import org.jfree.chart.axis.NumberAxis;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controller for serving user activity chart as PNG.
 * @author Shriraj
 */
@RestController
@RequestMapping("/api/chart")
public class ChartController {
    private static final String LOG_FILE = "logs/events.csv";
    private static final DateTimeFormatter LOG_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping(value = "/activity", produces = MediaType.IMAGE_PNG_VALUE)
    public void getActivityChart(HttpServletResponse response) {
        LocalDateTime now = LocalDateTime.now();
        Map<String, Map<String, Integer>> timeSeries = new LinkedHashMap<>();
        DateTimeFormatter bucketFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (int i = 4; i >= 0; i--) {
            LocalDateTime minute = now.minusMinutes(i);
            String minuteLabel = minute.format(bucketFormatter);
            timeSeries.put(minuteLabel, new HashMap<>());
            timeSeries.get(minuteLabel).put("Total Signups", 0);
            timeSeries.get(minuteLabel).put("Successful Signups", 0);
            timeSeries.get(minuteLabel).put("Total Logins", 0);
            timeSeries.get(minuteLabel).put("Successful Logins", 0);
        }

        try (BufferedReader br = new BufferedReader(new FileReader(LOG_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 6);
                if (parts.length < 5) continue;
                LocalDateTime logTime = LocalDateTime.parse(parts[0], LOG_DATE_FORMAT);
                String minuteLabel = logTime.format(bucketFormatter);
                if (!timeSeries.containsKey(minuteLabel)) continue;
                String eventType = parts[2].trim();
                if ("SIGNUP_ATTEMPT".equals(eventType)) timeSeries.get(minuteLabel).put("Total Signups", timeSeries.get(minuteLabel).get("Total Signups") + 1);
                if ("SIGNUP_SUCCESS".equals(eventType)) timeSeries.get(minuteLabel).put("Successful Signups", timeSeries.get(minuteLabel).get("Successful Signups") + 1);
                if ("LOGIN_ATTEMPT".equals(eventType)) timeSeries.get(minuteLabel).put("Total Logins", timeSeries.get(minuteLabel).get("Total Logins") + 1);
                if ("LOGIN_SUCCESS".equals(eventType)) timeSeries.get(minuteLabel).put("Successful Logins", timeSeries.get(minuteLabel).get("Successful Logins") + 1);
            }
        } catch (Exception e) {
            // If log file missing or error, chart will show zeros
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (String minuteLabel : timeSeries.keySet()) {
            Map<String, Integer> counts = timeSeries.get(minuteLabel);
            dataset.addValue(counts.get("Total Signups"), "Total Signups", minuteLabel);
            dataset.addValue(counts.get("Successful Signups"), "Successful Signups", minuteLabel);
            dataset.addValue(counts.get("Total Logins"), "Total Logins", minuteLabel);
            dataset.addValue(counts.get("Successful Logins"), "Successful Logins", minuteLabel);
        }

        JFreeChart lineChart = ChartFactory.createLineChart(
                "User Activity (Last 5 Minutes)",
                "Time (yyyy-MM-dd HH:mm)",
                "Count",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);

        // y axis for whole nos
        NumberAxis rangeAxis = (NumberAxis) lineChart.getCategoryPlot().getRangeAxis();
        rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());

        response.setContentType(MediaType.IMAGE_PNG_VALUE);
        try (OutputStream out = response.getOutputStream()) {
            ChartUtils.writeChartAsPNG(out, lineChart, 900, 400);
        } catch (Exception e) {
            // Handle error silently
        }
    }
}
