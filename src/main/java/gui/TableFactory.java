package gui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.*;
import model.*;
import java.util.Locale;
import java.util.function.Function;

public class TableFactory {
    // Keep the backend order, including ties.
    private static <T> void column(TableView<T> table, String title, int width,
                                   Function<T, String> value) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setSortable(false);
        col.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        table.getColumns().add(col);
    }

    static String percent(MatchResult result) {
        return String.format(Locale.US, "%.2f%%", result.getSimilarity());
    }

    public static TableView<Suspect> createSuspectsTable() {
        TableView<Suspect> table = new TableView<>();
        column(table, "Suspect ID", 145, s -> s.getId());
        column(table, "Length", 100, s -> String.valueOf(s.getLength()));
        column(table, "DNA sequence", 490, s -> s.getDnaSequence());
        setup(table, "Import a CSV or TXT file to see the samples.");
        return table;
    }

    public static TableView<MatchResult> createResultsTable() {
        TableView<MatchResult> table = new TableView<>();
        column(table, "Rank", 80, r -> String.valueOf(r.getRank()));
        column(table, "Suspect ID", 140, r -> r.getSuspect().getId());
        column(table, "DNA length", 120, r -> String.valueOf(r.getSuspect().getLength()));
        column(table, "LCS length", 115, r -> String.valueOf(r.getLcsLength()));
        TableColumn<MatchResult,Number> score = new TableColumn<>("Similarity");
        score.setPrefWidth(175);
        score.setMinWidth(135);
        score.setSortable(false);
        score.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyDoubleWrapper(
                c.getValue().getSimilarity()));
        score.setCellFactory(c -> new TableCell<MatchResult, Number>() {
            private final ProgressBar bar = new ProgressBar();
            private final Label number = new Label();
            private final javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(7, bar, number);
            @Override protected void updateItem(Number value, boolean empty) {
                super.updateItem(value,empty);
                if (empty || value==null) { setGraphic(null); return; }
                box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                bar.setPrefSize(63,8);
                bar.setMinWidth(28);
                number.setMinWidth(65);
                bar.setProgress(value.doubleValue()/100);
                number.setText(String.format(Locale.US,"%.2f%%",value.doubleValue()));
                setGraphic(box);
            }
        });
        table.getColumns().add(score);
        column(table, "LCS", 180, r -> r.getLcsSequence());
        setup(table, "Run matching to see ranked results.");
        return table;
    }

    private static <T> void setup(TableView<T> table, String message) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(38);
        table.setPlaceholder(new Label(message));
    }
}
