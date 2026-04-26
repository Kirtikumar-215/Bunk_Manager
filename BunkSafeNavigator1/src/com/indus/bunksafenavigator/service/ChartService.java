package com.indus.bunksafenavigator.service;

import java.awt.BasicStroke;
import java.awt.Color;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import com.indus.bunksafenavigator.model.AttendanceHistoryPoint;
import com.indus.bunksafenavigator.model.BunkStatus;
import com.indus.bunksafenavigator.model.SubjectRecord;
import com.indus.bunksafenavigator.util.ThemeUtil;

public class ChartService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM");

    public JFreeChart createAttendanceBarChart(List<SubjectRecord> subjects, AttendanceAnalyticsService analyticsService) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (SubjectRecord subject : subjects) {
            dataset.addValue(analyticsService.calculateAttendancePercentage(subject), "Attendance", subject.getName());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Attendance by Subject",
                "",
                "Percentage",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(ThemeUtil.PANEL);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(ThemeUtil.BORDER);
        plot.getDomainAxis().setTickLabelPaint(ThemeUtil.TEXT);
        plot.getRangeAxis().setTickLabelPaint(ThemeUtil.TEXT);
        plot.getRangeAxis().setLabelPaint(ThemeUtil.TEXT);

        BarRenderer renderer = new BarRenderer() {
            @Override
            public java.awt.Paint getItemPaint(int row, int column) {
                Number value = dataset.getValue(row, column);
                BunkStatus status = analyticsService.determineStatus(value == null ? 0.0 : value.doubleValue());
                return ThemeUtil.getStatusColor(status);
            }
        };
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setMaximumBarWidth(0.14);
        plot.setRenderer(renderer);

        styleChart(chart);
        return chart;
    }

    public JFreeChart createTrendChart(List<SubjectRecord> subjects) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        Map<LocalDate, List<Double>> trendMap = new TreeMap<LocalDate, List<Double>>();

        for (SubjectRecord subject : subjects) {
            for (AttendanceHistoryPoint point : subject.getHistory()) {
                if (!trendMap.containsKey(point.getDate())) {
                    trendMap.put(point.getDate(), new ArrayList<Double>());
                }
                trendMap.get(point.getDate()).add(Double.valueOf(point.getPercentage()));
            }
        }

        if (trendMap.isEmpty()) {
            dataset.addValue(0.0, "Overall", DATE_FORMAT.format(LocalDate.now()));
        } else {
            for (Map.Entry<LocalDate, List<Double>> entry : trendMap.entrySet()) {
                double total = 0.0;
                for (Double value : entry.getValue()) {
                    total += value.doubleValue();
                }
                double average = total / entry.getValue().size();
                dataset.addValue(average, "Overall", DATE_FORMAT.format(entry.getKey()));
            }
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Overall Attendance Trend",
                "",
                "Percentage",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(ThemeUtil.PANEL);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(ThemeUtil.BORDER);
        plot.getDomainAxis().setTickLabelPaint(ThemeUtil.TEXT);
        plot.getRangeAxis().setTickLabelPaint(ThemeUtil.TEXT);
        plot.getRangeAxis().setLabelPaint(ThemeUtil.TEXT);

        LineAndShapeRenderer renderer = new LineAndShapeRenderer(true, true);
        renderer.setSeriesPaint(0, ThemeUtil.ACCENT);
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        plot.setRenderer(renderer);

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setRange(0.0, 100.0);
        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setMaximumCategoryLabelLines(2);

        styleChart(chart);
        return chart;
    }

    private void styleChart(JFreeChart chart) {
        chart.setBackgroundPaint(ThemeUtil.PANEL);
        chart.getTitle().setPaint(ThemeUtil.TEXT);
        chart.getTitle().setFont(chart.getTitle().getFont().deriveFont(16f));
        if (chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(ThemeUtil.PANEL);
            chart.getLegend().setItemPaint(ThemeUtil.TEXT);
        }
    }
}
