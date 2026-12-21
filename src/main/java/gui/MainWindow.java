package gui;

import algorithm.DNAMatcher1D;
import datastructures.SuspectList;
import file.*;
import model.*;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import java.io.File;
import javafx.scene.image.*;
import javafx.scene.input.*;
import java.nio.file.Files;
import java.io.BufferedWriter;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class MainWindow {
    private final Stage stage;
    private final DNAMatcher1D matcher = new DNAMatcher1D();
    private SuspectList suspects = new SuspectList();
    private String crimeDNA = "";
    private boolean busy;

    private final TextArea input = new TextArea();
    private final Label length = new Label();
    private final Label summary = new Label("No database loaded");
    private final Label status = new Label("Ready");
    private final Label timing = new Label();
    private final Button sample = new Button("Load DNA file");
    private final Button database = new Button("Import CSV or TXT");
    private final Button errors = new Button("View rejected records");
    private final Button run = new Button("Start matching");
    private final Button clear = new Button("Clear all");
    private final Button visualize = new Button("Visualize selected  →");
    private final ProgressIndicator progress = new ProgressIndicator();
    private final TableView<Suspect> originals = TableFactory.createSuspectsTable();
    private final TableView<MatchResult> results = TableFactory.createResultsTable();
    private final TopMatchesView top = new TopMatchesView();
    private final Tab ranked = new Tab("Ranked results", results);
    private final Tab data = new Tab("Suspects", originals);
    private final PerformanceView performance = new PerformanceView();
    private final Tab stats = new Tab("Performance", performance);
    private final TabPane tabs = new TabPane(ranked, data, stats);
    private final Button export = new Button("Export all CSV");
    private final TextField search = new TextField();
    private final Label found = new Label();
    private final ImageView animation = new ImageView();
    private final Label empty = new Label("Load both samples to start matching.");
    private MatchResult[] matches;
    private String rejected = "";

    public MainWindow(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        Label title = new Label("HELIX  —  Forensic DNA Analysis");
        Image icon = new Image(Main.class.getResource("/images/Helix-Static.png").toExternalForm());
        stage.getIcons().add(icon);
        ImageView mark = new ImageView(icon);
        mark.setFitWidth(42);
        mark.setPreserveRatio(true);
        animation.setFitHeight(132);
        animation.setPreserveRatio(true);
        VBox placeholder = new VBox(12, animation, empty);
        placeholder.setAlignment(Pos.CENTER);
        results.setPlaceholder(placeholder);
        animation.fitHeightProperty().bind(javafx.beans.binding.Bindings.min(132,
                javafx.beans.binding.Bindings.max(0, results.heightProperty().subtract(100))));
        title.getStyleClass().add("brand");
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        progress.setMaxSize(20, 20);
        HBox header = new HBox(12, mark, title, gap, progress, status);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");

        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        tabs.setMinHeight(125);
        tabs.setMinWidth(0);
        top.setMinWidth(0);
        timing.setWrapText(true);
        visualize.getStyleClass().add("primary");
        search.setPromptText("Search by ID");
        search.setPrefWidth(165);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox tools = new HBox(9, search, found, spacer, export, visualize);
        tools.setAlignment(Pos.CENTER_LEFT);
        VBox center = new VBox(12, top, tools, tabs, timing);
        center.setMinWidth(0);
        center.getStyleClass().add("workspace");
        VBox sidebar = inputPanel();
        BorderPane root = new BorderPane(center, header, null, null, sidebar);
        stats.setDisable(true);
        stats.selectedProperty().addListener((o,old,active) -> {
            tools.setVisible(!active);
            tools.setManaged(!active);
            timing.setVisible(!active);
            timing.setManaged(!active);
        });
        Scene scene = new Scene(root, 1160, 730);
        scene.getStylesheets().add(Main.class.getResource("/style.css").toExternalForm());
        connectEvents();
        resetResults();
        validateInput();
        stage.setTitle(title.getText());
        stage.setMinWidth(950);
        stage.setMinHeight(660);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private VBox inputPanel() {
        Label dnaTitle = new Label("Crime scene DNA");
        Label dbTitle = new Label("Suspect database");
        dnaTitle.getStyleClass().add("title");
        dbTitle.getStyleClass().add("title");
        input.setPromptText("Enter A, C, G or T");
        input.setPrefRowCount(4);
        input.setWrapText(true);
        summary.setWrapText(true);
        length.setWrapText(true);
        run.getStyleClass().add("primary");
        for (Button b : new Button[]{sample, database, errors, run, clear}) {
            b.setMaxWidth(Double.MAX_VALUE);
        }
        Region gap = new Region();
        VBox.setVgrow(gap, Priority.ALWAYS);
        Button copyDNA = new Button("Copy DNA");
        copyDNA.disableProperty().bind(input.textProperty().isEmpty());
        copyDNA.setOnAction(e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(crimeDNA);
            Clipboard.getSystemClipboard().setContent(content);
        });
        HBox actions = new HBox(6,sample,copyDNA);
        HBox.setHgrow(sample,Priority.ALWAYS);
        VBox panel = new VBox(10, dnaTitle, input, length, actions, new Separator(),
                dbTitle, database, summary, errors, gap, run, clear);
        panel.setPrefWidth(264);
        panel.setMaxWidth(264);
        panel.getStyleClass().add("sidebar");
        return panel;
    }

    private void connectEvents() {
        sample.setOnAction(e -> loadSample());
        database.setOnAction(e -> loadDatabase());
        input.textProperty().addListener((obs, old, value) -> {
            resetResults();
            validateInput();
        });
        errors.setOnAction(e -> message("Rejected records", rejected));
        clear.setOnAction(e -> {
            suspects = new SuspectList();
            originals.getItems().clear();
            data.setText("Suspects");
            summary.setText("No database loaded");
            rejected = "";
            input.clear();
            resetResults();
            tabs.getSelectionModel().select(ranked);
            validateInput();
        });
        run.setOnAction(e -> match());
        results.getSelectionModel().selectedItemProperty().addListener((o,a,b) -> updateButtons());
        tabs.getSelectionModel().selectedItemProperty().addListener((o,a,b) -> {
            search.clear();
            if (!stats.isSelected()) filter();
            updateButtons();
        });
        search.textProperty().addListener((o,a,b) -> filter());
        export.setOnAction(e -> exportAll());
        visualize.setOnAction(e -> openDP());
        results.setOnMouseClicked(e -> {
            if (!busy && e.getClickCount()==2) openDP();
        });
        originals.setOnMouseClicked(e -> {
            Suspect s = originals.getSelectionModel().getSelectedItem();
            if (s != null && e.getClickCount()==2)
                message(s.getId() + "  ·  " + s.getLength() + " bases", s.getDnaSequence());
        });
    }

    private void openDP() {
        MatchResult selected = results.getSelectionModel().getSelectedItem();
        if (selected == null || matches == null) return;
        int index = 0;
        while (index < matches.length && matches[index] != selected) index++;
        if (index == matches.length) return;
        search.clear();
        new DPVisualizer().show(stage, crimeDNA, matches, index, n -> {
            results.getSelectionModel().select(n);
            results.scrollTo(n);
        });
    }

    // Filtering changes only the displayed rows, never the original ranking.
    private void filter() {
        String key = search.getText().trim().toLowerCase(Locale.ROOT);
        if (data.isSelected()) {
            originals.getItems().clear();
            for (int i=0; i<suspects.size(); i++) {
                Suspect s = suspects.get(i);
                if (s.getId().toLowerCase(Locale.ROOT).contains(key)) originals.getItems().add(s);
            }
            found.setText(key.isEmpty() ? "" : originals.getItems().size()+" found");
        } else {
            results.getItems().clear();
            if (matches != null) {
                for (MatchResult r : matches)
                    if (r.getSuspect().getId().toLowerCase(Locale.ROOT).contains(key))
                        results.getItems().add(r);
                results.getSelectionModel().selectFirst();
            }
            found.setText(key.isEmpty() ? "" : results.getItems().size()+" found");
        }
    }

    private void exportAll() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export all ranked results");
        chooser.setInitialFileName("helix-results.csv");
        FileChooser.ExtensionFilter scores = new FileChooser.ExtensionFilter("Rankings only", "*.csv");
        FileChooser.ExtensionFilter full = new FileChooser.ExtensionFilter("Rankings with LCS sequences (slower)", "*.csv");
        chooser.getExtensionFilters().addAll(scores, full);
        chooser.setSelectedExtensionFilter(scores);
        File destination = chooser.showSaveDialog(stage);
        if (destination == null) return;
        boolean includeLCS = chooser.getSelectedExtensionFilter() == full;
        String sampleDNA = crimeDNA;
        MatchResult[] snapshot = matches;
        background("Exporting…", () -> {
            try (BufferedWriter writer = Files.newBufferedWriter(destination.toPath())) {
                writer.write("Rank,Suspect ID,DNA Length,LCS Length,Similarity (%)" + (includeLCS ? ",LCS" : ""));
                writer.newLine();
                for (MatchResult r : snapshot) {
                    String id = r.getSuspect().getId();
                    // Protect spreadsheet readers from formula-like IDs.
                    if ("=+-@".indexOf(id.charAt(0)) >= 0) id = "'" + id;
                    String quoted = "\"" + id.replace("\"", "\"\"") + "\"";
                    writer.write(r.getRank()+","+quoted+","+r.getSuspect().getLength()+","
                            +r.getLcsLength()+","+r.getSimilarity());
                    if (includeLCS) writer.write("," + TopMatchesView.sequenceFor(sampleDNA, r));
                    writer.newLine();
                }
            }
            return destination;
        }, file -> message("Export complete", file.getAbsolutePath()));
    }

    private void validateInput() {
        crimeDNA = DNAValidator.normalizeDNA(input.getText());
        int bad = DNAValidator.findInvalidPosition(crimeDNA);
        length.setText(bad < 0 ? crimeDNA.length() + " bases"
                : "Invalid character at position " + (bad + 1));
        length.setStyle(bad < 0 ? "" : "-fx-text-fill: #bd3c36;");
        updateButtons();
    }

    private void updateButtons() {
        sample.setDisable(busy);
        database.setDisable(busy);
        input.setDisable(busy);
        clear.setDisable(busy);
        errors.setDisable(busy || rejected.isEmpty());
        run.setDisable(busy || suspects.isEmpty() || !DNAValidator.isValidDNA(crimeDNA));
        progress.setVisible(busy);
        export.setDisable(busy || matches == null);
        search.setDisable(busy || (ranked.isSelected() && matches==null));
        stats.setDisable(matches == null);
        boolean showTop = ranked.isSelected() && matches != null;
        top.setVisible(showTop);
        top.setManaged(showTop);
        if (busy || matches != null || !ranked.isSelected()) animation.setImage(null);
        else if (animation.getImage()==null)
            animation.setImage(new Image(Main.class.getResource("/images/Helix-DNA.gif").toExternalForm()));
        empty.setText(matches != null ? "No matching IDs" : busy ? "Working…" : "Load a sample and suspect database to start.");
        visualize.setDisable(busy || !ranked.isSelected()
                || results.getSelectionModel().getSelectedItem() == null);
    }

    private void resetResults() {
        if (stats.isSelected()) tabs.getSelectionModel().select(ranked);
        matches = null;
        search.clear();
        stats.setDisable(true);
        performance.getChildren().clear();
        results.getItems().clear();
        ranked.setText("Ranked results");
        top.clear();
        timing.setText("");
        status.setText("Ready");
    }

    private File choose(boolean dna) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(dna ? "Choose crime scene DNA" : "Choose suspect database");
        chooser.getExtensionFilters().add(dna
                ? new FileChooser.ExtensionFilter("DNA text", "*.txt")
                : new FileChooser.ExtensionFilter("Suspects", "*.csv", "*.txt"));
        File folder = new File("data");
        if (folder.isDirectory()) chooser.setInitialDirectory(folder);
        return chooser.showOpenDialog(stage);
    }

    private void loadSample() {
        File file = choose(true);
        if (file == null) return;
        background("Reading sample…", () -> new FileLoader().loadCrimeScene(file),
                dna -> input.setText(dna));
    }

    private void loadDatabase() {
        File file = choose(false);
        if (file == null) return;
        FileLoader loader = new FileLoader();
        // Replace the current database only after a successful read.
        background("Reading database…", () -> loader.loadSuspects(file), list -> {
            suspects = list;
            rejected = loader.getErrorDetails();
            summary.setText(loader.getLoadSummary());
            search.clear();
            originals.getItems().clear();
            for (int i = 0; i < list.size(); i++) originals.getItems().add(list.get(i));
            data.setText("Suspects (" + list.size() + ")");
            resetResults();
            tabs.getSelectionModel().select(data);
        });
    }

    private void match() {
        String dna = crimeDNA;
        SuspectList list = suspects;
        background("Comparing samples…", () -> matcher.matchAll(dna, list), rows -> {
            search.clear();
            matches = rows;
            results.getItems().setAll(rows);
            ranked.setText("Ranked results (" + rows.length + ")");
            tabs.getSelectionModel().select(ranked);
            results.getSelectionModel().selectFirst();
            results.scrollTo(0);
            top.display(rows, matcher.getTopCount(rows), dna, r -> {
                search.clear();
                results.getSelectionModel().select(r);
                results.scrollTo(r);
            });
            performance.display(matcher, dna.length(), rows);
            timing.setText(String.format(Locale.US,
                    "Matching %.3f ms     •     Sorting %.3f ms     •     Total %.3f ms",
                    matcher.getMatchingTime()/1e6, matcher.getSortingTime()/1e6,
                    matcher.getTotalTime()/1e6));
        });
    }

    // Run file and algorithm work off the JavaFX thread.
    private <T> void background(String text, Callable<T> work, Consumer<T> display) {
        busy = true;
        status.setText(text);
        updateButtons();
        Task<T> task = new Task<>() {
            @Override protected T call() throws Exception { return work.call(); }
        };
        task.setOnSucceeded(e -> {
            busy = false;
            display.accept(task.getValue());
            status.setText("Ready");
            updateButtons();
        });
        task.setOnFailed(e -> {
            busy = false;
            status.setText("Operation failed");
            updateButtons();
            message("Could not complete operation", task.getException().toString());
        });
        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void message(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(stage);
        alert.setTitle(title);
        alert.setHeaderText(title);
        TextArea details = new TextArea(text);
        details.setEditable(false);
        details.setWrapText(true);
        details.setPrefRowCount(8);
        alert.getDialogPane().setContent(details);
        alert.showAndWait();
    }
}
