package gui;

import algorithm.LCS;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.MatchResult;

import java.util.function.Consumer;

public class TopMatchesView extends VBox {

    private static final int PAGE_SIZE = 4;

    private final Label heading = new Label("Top matches");
    private final Label pageLabel = new Label();

    private final Button firstButton = new Button("«");
    private final Button previousButton = new Button("‹");
    private final Button nextButton = new Button("›");
    private final Button lastButton = new Button("»");

    private final HBox cards = new HBox(10);
    private final HBox navigation = new HBox(6);

    private MatchResult[] results;
    private String sampleDNA;
    private String[] sequences;
    private Task<Void> loading;

    private int count;
    private int currentPage;
    private int totalPages;

    private Consumer<MatchResult> select;

    public TopMatchesView() {

        super(8);

        heading.getStyleClass().add("title");
        heading.setMinWidth(0);

        // Create pagination controls
        setupNavigation();

        Region space = new Region();

        HBox.setHgrow(space, Priority.ALWAYS);

        HBox header = new HBox(10,
                heading, space, navigation);

        header.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(header, cards);

        clear();
    }

    // Initialize pagination buttons
    private void setupNavigation() {

        navigation.setAlignment(Pos.CENTER);

        pageLabel.setAlignment(Pos.CENTER);
        pageLabel.setMinWidth(75);

        pageLabel.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: #183954;"
        );

        // Configure buttons
        configureButton(firstButton, "First page");
        configureButton(previousButton, "Previous page");
        configureButton(nextButton, "Next page");
        configureButton(lastButton, "Last page");

        // Navigation actions
        firstButton.setOnAction(e -> showPage(1));

        previousButton.setOnAction(e ->
                showPage(currentPage - 1));

        nextButton.setOnAction(e ->
                showPage(currentPage + 1));

        lastButton.setOnAction(e ->
                showPage(totalPages));

        navigation.getChildren().addAll(
                firstButton,
                previousButton,
                pageLabel,
                nextButton,
                lastButton
        );
    }

    // Apply the same style to navigation buttons
    private void configureButton(Button button, String tooltip) {

        button.setPrefSize(36, 32);
        button.setMinSize(36, 32);

        button.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 2 8 2 8;" +
                        "-fx-background-radius: 7;"
        );

        button.setTooltip(new Tooltip(tooltip));
    }

    // Clear previous results
    public void clear() {

        if (loading != null) loading.cancel();
        loading = null;
        navigation.setDisable(false);
        results = null;
        sequences = null;
        sampleDNA = null;
        count = 0;

        currentPage = 0;
        totalPages = 0;

        select = null;

        cards.getChildren().clear();

        heading.setText("Top matches");

        setManaged(false);
        setVisible(false);
    }

    // Display top matches including ties
    public void display(MatchResult[] rows, int count, String sampleDNA,
                        Consumer<MatchResult> select) {

        clear();

        if (count == 0) {
            return;
        }

        this.results = rows;
        this.sampleDNA = sampleDNA;
        sequences = new String[count];
        this.count = count;
        this.select = select;

        // Calculate total number of pages
        totalPages = (count - 1) / PAGE_SIZE + 1;

        // Hide navigation if only one page exists
        navigation.setVisible(totalPages > 1);
        navigation.setManaged(totalPages > 1);

        showPage(1);

        setManaged(true);
        setVisible(true);
    }

    // Display only the current page
    private void showPage(int pageNumber) {

        if (pageNumber < 1 || pageNumber > totalPages) {
            return;
        }

        currentPage = pageNumber;

        int start = (currentPage - 1) * PAGE_SIZE;

        int end = Math.min(start + PAGE_SIZE, count);

        // Update section title
        String title = "Top matches";

        if (count > 3) {

            title += "   ·   Tie at rank "
                    + results[count - 1].getRank();
        }

        if (totalPages > 1) {

            title += "   ·   " + (start + 1)
                    + "–" + end + " of " + count;
        }

        heading.setText(title);

        // Remove previous cards
        cards.getChildren().clear();

        updateNavigation();
        if (sequences[start] != null) {
            showCards(start, end);
            return;
        }

        // Reconstruct only this page, one table at a time.
        navigation.setDisable(true);
        cards.getChildren().add(new Label("Preparing sequences…"));
        MatchResult[] rows = results;
        String dna = sampleDNA;
        String[] cache = sequences;
        Task<Void> task = new Task<>() {
            @Override protected Void call() {
                for (int i = start; i < end && !isCancelled(); i++) {
                    cache[i] = sequenceFor(dna, rows[i]);
                }
                return null;
            }
        };
        loading = task;
        task.setOnSucceeded(e -> {
            if (loading != task) return;
            loading = null;
            navigation.setDisable(false);
            showCards(start, end);
        });
        task.setOnFailed(e -> {
            if (loading != task) return;
            loading = null;
            navigation.setDisable(false);
            cache[start] = null;
            cards.getChildren().setAll(new Label("Could not reconstruct this page. Rankings are still available."));
        });
        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    static String sequenceFor(String dna, MatchResult result) {
        if (result.getLcsSequence() != null) return result.getLcsSequence();
        String other = result.getSuspect().getDnaSequence();
        if (result.getLcsLength() == dna.length()) return dna;
        if (result.getLcsLength() == other.length()) return other;
        LCS table = new LCS(dna, other);
        table.buildTable();
        return table.reconstructLCS();
    }

    private void showCards(int start, int end) {
        cards.getChildren().clear();
        for (int i = start; i < end; i++) {
            cards.getChildren().add(createCard(results[i], sequences[i]));
        }
    }

    // Update page number and button states
    private void updateNavigation() {

        pageLabel.setText(currentPage + " / " + totalPages);

        firstButton.setDisable(currentPage == 1);
        previousButton.setDisable(currentPage == 1);

        nextButton.setDisable(currentPage == totalPages);
        lastButton.setDisable(currentPage == totalPages);
    }

    // Create a single result card
    private VBox createCard(MatchResult result, String lcs) {

        Label name = new Label(
                "#" + result.getRank()
                        + "    " + result.getSuspect().getId());

        name.setTooltip(new Tooltip(
                result.getSuspect().getId()));

        // Similarity percentage
        Label score = new Label(
                TableFactory.percent(result));

        score.getStyleClass().add("score");

        // Read-only LCS sequence
        TextField sequence = new TextField(
                lcs);

        sequence.setPromptText("No common bases");
        sequence.setEditable(false);
        sequence.setMinWidth(0);

        sequence.getStyleClass().add("sequence");

        sequence.setTooltip(new Tooltip(
                lcs));

        // Card layout
        VBox card = new VBox(4, name, score, sequence);

        card.setMinWidth(0);
        card.setPrefWidth(215);
        card.setMaxWidth(380);

        HBox.setHgrow(card, Priority.ALWAYS);

        card.getStyleClass().add("card");

        // Select corresponding table row
        card.setOnMouseClicked(e ->
                select.accept(result));

        return card;
    }
}