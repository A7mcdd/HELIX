package gui;

import algorithm.DNAMatcher;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import model.MatchResult;
import java.util.Locale;

public class PerformanceView extends VBox {
    public PerformanceView() {
        super(16);
        getStyleClass().add("workspace");
    }

    private VBox metric(String name, String value) {
        Label number = new Label(value);
        number.getStyleClass().add("metric");
        VBox tile = new VBox(6, new Label(name), number);
        tile.getStyleClass().add("card");
        tile.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tile, Priority.ALWAYS);
        return tile;
    }

    public void display(DNAMatcher matcher, int m, MatchResult[] rows) {
        long cells = 0;
        for (MatchResult r : rows) cells += (long)m * r.getSuspect().getLength();
        double match = matcher.getMatchingTime()/1e6;
        double sort = matcher.getSortingTime()/1e6;
        double total = matcher.getTotalTime()/1e6;
        HBox metrics = new HBox(10, metric("Comparisons", ""+rows.length),
                metric("DP cells", String.format(Locale.US,"%,d",cells)),
                metric("Mean match", String.format(Locale.US,"%.4f ms",match/rows.length)),
                metric("Total",String.format(Locale.US,"%.3f ms",total)));
        CategoryAxis names = new CategoryAxis();
        NumberAxis time = new NumberAxis();
        time.setLabel("Milliseconds");
        BarChart<String,Number> chart = new BarChart<>(names,time);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setMinHeight(140);
        XYChart.Series<String,Number> series = new XYChart.Series<>();
        addBar(series,"Matching",match);
        addBar(series,"Sorting",sort);
        addBar(series,"Ranking",Math.max(0,total-match-sort));
        chart.getData().add(series);
        VBox.setVgrow(chart,Priority.ALWAYS);
        Label notes = new Label("1D matching: O(m × n) time, O(min(m, n)) space    •    Merge sort: O(k log k) time, O(k) space\n"
                + "m, n = sequence lengths   /   k = suspects. Cell count excludes the zero borders.\n"
                + "Timing excludes file I/O and display. On-demand 2D tables use O(m × n) space per pair.");
        notes.setWrapText(true);
        getChildren().setAll(metrics,chart,notes);
    }

    private void addBar(XYChart.Series<String,Number> series,String label,double value) {
        series.getData().add(new XYChart.Data<>(String.format(Locale.US,"%s  %.3f",label,value),value));
    }
}
