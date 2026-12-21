package gui;

import algorithm.LCS;
import algorithm.LCS1D;
import model.MatchResult;
import javafx.animation.*;
import javafx.stage.*;
import javafx.scene.Scene;
import javafx.scene.input.*;
import javafx.concurrent.Task;
import javafx.geometry.*;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.util.Duration;
import java.util.function.IntConsumer;

public class DPVisualizer extends VBox {
    private final ComboBox<String> choice = new ComboBox<>();
    private final Button prev = new Button("← Back"), next = new Button("Next →"),
            play = new Button("Play"), finish = new Button("Finish"), reset = new Button("Reset");
    private final CheckBox path = new CheckBox("Trace LCS");
    private final Label info = new Label(), stepLabel = new Label(), rate = new Label();
    private final TextField answer = new TextField();
    private final ProgressBar progress = new ProgressBar(0);
    private final Canvas canvas = new Canvas();
    private final ScrollBar horizontal = new ScrollBar(), vertical = new ScrollBar();
    private final Timeline timer = new Timeline();
    private MatchResult[] rows;
    private String x, y;
    private LCS table;
    private LCS1D rolling;
    private final CheckBox full = new CheckBox("Full table (2D)");
    private final Label axes = new Label();
    private final Label legend = new Label("1D • Two rolling rows");
    private IntConsumer selectRow;
    private long step, total;
    private int index = -1, version;
    private int[] leftPath, rightPath;
    private int W = 42, H = 32;
    private int[] traceRow, traceCol, collected;
    private int traceCount;
    private String sequence;
    private boolean fit = true;
    private double zoom = 1;
    private final Label zoomText = new Label();
    private final Label bases = new Label(), rule = new Label(), details = new Label();
    private final CheckBox followCell = new CheckBox("Auto follow");
    private final Button fullscreen = new Button("Full screen");

    public void show(Stage owner, String dna, MatchResult[] matches, int selected, IntConsumer onSelect) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("HELIX — LCS walkthrough");
        stage.getIcons().addAll(owner.getIcons());
        stage.setMinWidth(940);
        stage.setMinHeight(610);
        Scene scene = new Scene(this,1100,700);
        scene.getStylesheets().add(Main.class.getResource("/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setMaximized(true);
        fullscreen.setOnAction(e -> stage.setFullScreen(!stage.isFullScreen()));
        stage.fullScreenProperty().addListener((o,a,b) ->
                fullscreen.setText(b ? "Exit full screen" : "Full screen"));
        stage.setOnHidden(e -> clear());
        setData(dna,matches,onSelect);
        stage.show();
        open(selected);
    }

    public DPVisualizer() {
        super(9);
        getStyleClass().add("walk");
        choice.setPrefWidth(245);
        choice.setOnAction(e -> {
            int n = choice.getSelectionModel().getSelectedIndex();
            if (n >= 0 && rows != null && n != index) load(n);
        });
        Slider speed = new Slider(1, 12, 4);
        speed.setPrefWidth(105);
        speed.valueProperty().addListener((o,a,b) -> setSpeed(b.intValue()));
        timer.setCycleCount(Animation.INDEFINITE);
        setSpeed(4);
        play.getStyleClass().add("primary");
        play.setOnAction(e -> {
            if (timer.getStatus() == Animation.Status.RUNNING) pause();
            else { timer.play(); play.setText("Pause"); }
        });
        prev.setOnAction(e -> jump(step-1));
        next.setOnAction(e -> jump(step+1));
        finish.setOnAction(e -> jump(limit()));
        reset.setOnAction(e -> jump(0));
        full.setOnAction(e -> {
            if (index >= 0) load(index);
        });
        axes.setWrapText(true);
        legend.setWrapText(true);
        path.setOnAction(e -> jump(path.isSelected() ? 0 : total));
        HBox controls = line(reset, prev, play, next, finish, new Label("Speed"), speed, rate, path);
        HBox sample = line(new Label("Suspect"), choice, stepLabel, progress, fullscreen);
        HBox.setHgrow(progress, Priority.ALWAYS);
        progress.setMaxWidth(Double.MAX_VALUE);
        info.getStyleClass().add("note");
        info.setMaxWidth(Double.MAX_VALUE);
        info.setWrapText(true);
        answer.setEditable(false);
        answer.setPromptText("Finish to reveal the longest common subsequence");
        HBox.setHgrow(answer, Priority.ALWAYS);
        Pane surface = new Pane(canvas);
        surface.setMinSize(0,0);
        canvas.setManaged(false);
        canvas.widthProperty().bind(surface.widthProperty());
        canvas.heightProperty().bind(surface.heightProperty());
        vertical.setOrientation(Orientation.VERTICAL);
        BorderPane matrix = new BorderPane(surface,null,vertical,horizontal,null);
        matrix.setMinSize(0,100);
        VBox.setVgrow(matrix,Priority.ALWAYS);
        canvas.widthProperty().addListener(o -> layoutMatrix());
        canvas.heightProperty().addListener(o -> layoutMatrix());
        vertical.valueProperty().addListener(o -> draw());
        horizontal.valueProperty().addListener(o -> draw());
        canvas.setOnScroll(e -> {
            ScrollBar bar = e.isShiftDown() || Math.abs(e.getDeltaX()) > Math.abs(e.getDeltaY())
                    ? horizontal : vertical;
            double delta = Math.abs(e.getDeltaX()) > Math.abs(e.getDeltaY()) ? e.getDeltaX() : e.getDeltaY();
            bar.setValue(Math.max(0, Math.min(bar.getMax(), bar.getValue()-Math.signum(delta)*3)));
            e.consume();
        });
        Button minus = new Button("−"), plus = new Button("+"), auto = new Button("Fit");
        minus.setOnAction(e -> scale(zoom-0.15));
        plus.setOnAction(e -> scale(zoom+0.15));
        auto.setOnAction(e -> { fit = true; layoutMatrix(); });
        followCell.setSelected(true);
        Label title = new Label("Step inspector");
        title.getStyleClass().add("title");
        bases.getStyleClass().add("score");
        rule.setWrapText(true);
        details.setWrapText(true);
        VBox inspector = new VBox(13,title,details,bases,rule,info,new Separator(),
                key("#007970","Current cell"), key("#bbdafe","Source cells"),
                key("#d4f4de","Matching bases"), legend);
        inspector.getStyleClass().add("inspector");
        inspector.setPrefWidth(264);
        ScrollPane panel = new ScrollPane(inspector);
        panel.setFitToWidth(true);
        panel.setPrefWidth(276);
        panel.setMinWidth(245);
        panel.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        HBox middle = line(matrix,panel);
        middle.setMinHeight(120);
        panel.setMinHeight(0);
        HBox.setHgrow(matrix,Priority.ALWAYS);
        VBox.setVgrow(middle,Priority.ALWAYS);
        Button copy = new Button("Copy LCS");
        copy.disableProperty().bind(answer.textProperty().isEmpty());
        copy.setOnAction(e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(answer.getText());
            Clipboard.getSystemClipboard().setContent(content);
        });
        getChildren().addAll(sample, new Separator(),
                line(full,axes,minus,zoomText,plus,auto,followCell),
                middle,controls,line(new Label("LCS"),answer,copy));
        lock(true);
    }

    private HBox key(String color, String text) {
        Region swatch = new Region();
        swatch.setPrefSize(13,13);
        swatch.setMaxHeight(13);
        swatch.setStyle("-fx-background-radius: 3; -fx-background-color: "+color);
        return line(swatch,new Label(text));
    }

    private void scale(double value) {
        fit = false;
        zoom = Math.max(.62,Math.min(1.8,value));
        layoutMatrix();
    }

    private HBox line(javafx.scene.Node... nodes) {
        HBox box = new HBox(10,nodes);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void setSpeed(int speed) {
        boolean playing = timer.getStatus() == Animation.Status.RUNNING;
        timer.stop();
        rate.setText(speed + " / s");
        timer.getKeyFrames().setAll(new KeyFrame(Duration.millis(1000.0/speed), e -> move(step+1)));
        if (playing) timer.play();
    }

    public void pause() {
        timer.stop();
        play.setText("Play");
    }

    public void clear() {
        pause();
        version++;
        index = -1;
        rows = null;
        rolling = null;
        table = null;
        leftPath = rightPath = null;
        choice.getItems().clear();
        answer.clear();
        draw();
    }

    public void setData(String dna, MatchResult[] results, IntConsumer select) {
        clear();
        x = dna;
        rows = results;
        selectRow = select;
        for (MatchResult item : rows) {
            choice.getItems().add("#" + item.getRank() + "   " + item.getSuspect().getId()
                    + "   ·   " + TableFactory.percent(item));
        }
    }

    public void open(int selected) {
        if (rows == null || rows.length == 0) return;
        int n = Math.max(0,selected);
        choice.getSelectionModel().select(n);
        if (n != index) load(n);
        layoutMatrix();
    }

    private void lock(boolean locked) {
        for (Control c : new Control[]{reset,prev,play,next,finish,path}) c.setDisable(locked);
    }

    // Compute once, then replay cells in the same row-major order as buildTable.
    private void load(int n) {
        pause();
        int ticket = ++version;
        index = n;
        selectRow.accept(n);
        y = rows[n].getSuspect().getDnaSequence();
        String first = x, second = y;
        total = (long)x.length()*y.length();
        table = null;
        rolling = null;
        step = 0;
        choice.setDisable(true);
        details.setText("Crime sample: "+x.length()+" bases\nSuspect: "+y.length()+" bases\nSimilarity: "+TableFactory.percent(rows[n]));
        bases.setText("");
        rule.setText("");
        path.setSelected(false);
        answer.clear();
        draw();
        lock(true);
        progress.setProgress(-1);
        stepLabel.setText("");
        if (!full.isSelected()) {
            rolling = new LCS1D(x, y);
            axes.setText(x.length() >= y.length() ? "Rows: Crime   Columns: Suspect"
                    : "Rows: Suspect   Columns: Crime");
            legend.setText("1D • Previous and current rows");
            choice.setDisable(false);
            lock(false);
            path.setDisable(true);
            path.setTooltip(new Tooltip("Select Full table (2D) to trace the LCS."));
            layoutMatrix();
            move(0);
            return;
        }
        axes.setText("Rows: Crime   Columns: Suspect");
        legend.setText("Gold • LCS path");
        path.setTooltip(null);
        info.setText("Preparing the DP table…");
        Task<LCS> task = new Task<>() {
            @Override protected LCS call() {
                LCS result = new LCS(first,second);
                result.buildTable();
                return result;
            }
        };
        task.setOnSucceeded(e -> {
            if (ticket != version) return;
            table = task.getValue();
            choice.setDisable(false);
            sequence = table.reconstructLCS();
            trace();
            lock(false);
            layoutMatrix();
            move(0);
        });
        task.setOnFailed(e -> {
            if (ticket != version) return;
            info.setText("Could not build this table. Choose another sample.");
            choice.setDisable(false);
            progress.setProgress(0);
            index = -1;
        });
        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    // Each row of the backtracking path occupies a continuous interval.
    private void trace() {
        int i = x.length(), j = y.length();
        leftPath = new int[i+1];
        rightPath = new int[i+1];
        traceCount = 0;
        traceRow = new int[i+j];
        traceCol = new int[i+j];
        collected = new int[i+j];
        int length = 0;
        while (i > 0 && j > 0) {
            traceRow[traceCount] = i;
            traceCol[traceCount] = j;
            if (table.isMatch(i,j)) length++;
            collected[traceCount++] = length;
            leftPath[i] = j;
            if (rightPath[i] == 0) rightPath[i] = j;
            if (table.isMatch(i,j)) { i--; j--; }
            else if (table.getValue(i-1,j) >= table.getValue(i,j-1)) i--;
            else j--;
        }
    }

    private void jump(long target) {
        pause();
        move(target);
    }

    private long limit() { return path.isSelected() ? traceCount : total; }

    private void move(long target) {
        if (rolling != null) {
            moveRows(Math.max(0, Math.min(total, target)));
            return;
        }
        step = Math.max(0,Math.min(limit(),target));
        boolean end = step == limit();
        if (end) pause();
        prev.setDisable(step == 0);
        next.setDisable(end);
        play.setDisable(end);
        finish.setDisable(end);
        progress.setProgress((double)step/limit());
        boolean tracing = path.isSelected();
        stepLabel.setText((tracing ? "Trace " : "Step ") + step + " / " + limit());
        String shown = "";
        answer.setPromptText(tracing ? "Matching bases are prepended here" : "Finish to reveal the common sequence");
        if (step == 0) {
            bases.setText(tracing ? "Backtracking" : "Base case");
            rule.setText(tracing ? "Start at the bottom right. Follow the arrows toward the empty prefix."
                    : "The first row and column are zero because one prefix is empty.");
            info.setText(tracing ? "Press Play or Next to trace the optimal path." : "DP[i][0] = DP[0][j] = 0");
            vertical.setValue(tracing ? vertical.getMax() : 0);
            horizontal.setValue(tracing ? horizontal.getMax() : 0);
        } else {
            int i = currentRow(), j = currentColumn();
            boolean same = table.isMatch(i,j);
            bases.setText(x.charAt(i-1) + (same ? "  =  " : "  ≠  ") + y.charAt(j-1));
            int up = table.getValue(i-1,j), left = table.getValue(i,j-1);
            String formula = same ? "↖ " + table.getValue(i-1,j-1) + " + 1"
                    : "max(↑ " + up + ", ← " + left + ")";
            rule.setText(same ? "Match. Add one to the diagonal." :
                    "Mismatch. Take the larger neighbor. Move " + (up>=left ? "up." : "left."));
            info.setText("DP[" + i + "][" + j + "]\n= " + formula + " = " + table.getValue(i,j));
            if (followCell.isSelected()) {
                follow(vertical,i,visibleRows());
                follow(horizontal,j,visibleCols());
            }
            if (tracing) shown = sequence.substring(sequence.length()-collected[(int)step-1]);
            if (end) {
                shown = sequence;
                info.setText(info.getText()+"\nLCS length: "+table.getLength());
                if (shown.isEmpty()) answer.setPromptText("No common bases");
            }
        }
        answer.setText(shown);
        answer.positionCaret(0);
        draw();
    }

    // A previous step may need a row that has already been overwritten.
    private void moveRows(long target) {
        if (target == 0) {
            rolling = new LCS1D(x, y);
        } else if (target == step + 1) {
            rolling.nextCell();
        } else if (target != step) {
            pause();
            lock(true);
            choice.setDisable(true);
            full.setDisable(true);
            info.setText("Replaying rolling rows…");
            int ticket = ++version;
            String first = x, second = y;
            Task<LCS1D> replay = new Task<>() {
                @Override protected LCS1D call() {
                    LCS1D state = new LCS1D(first, second);
                    for (long k = 0; k < target; k++) state.nextCell();
                    return state;
                }
            };
            replay.setOnSucceeded(e -> {
                if (version != ticket) return;
                rolling = replay.getValue();
                choice.setDisable(false);
                full.setDisable(false);
                lock(false);
                path.setDisable(true);
                showRows(target);
            });
            replay.setOnFailed(e -> {
                if (version != ticket) return;
                full.setDisable(false);
                choice.setDisable(false);
                lock(false);
                path.setDisable(true);
                showRows(step);
                info.setText("Could not replay these rows.");
            });
            Thread worker = new Thread(replay);
            worker.setDaemon(true);
            worker.start();
            return;
        }
        showRows(target);
    }

    private void showRows(long target) {
        step = target;
        boolean end = step == total;
        if (end) pause();
        prev.setDisable(step == 0);
        next.setDisable(end);
        finish.setDisable(end);
        play.setDisable(end);
        progress.setProgress(total == 0 ? 1 : (double)step / total);
        stepLabel.setText("Step " + step + " / " + total);
        answer.setPromptText("Select Full table (2D) for the sequence and Trace LCS");
        int i = rolling.getRow(), j = rolling.getColumn();
        if (step == 0) {
            horizontal.setValue(0);
            bases.setText("Base case");
            rule.setText("Previous starts at zero. Current[0] stays zero.");
            info.setText("Next fills one cell. At the next row, the two arrays swap roles.");
        } else {
            char a = rolling.getRows().charAt(i-1), b = rolling.getColumns().charAt(j-1);
            bases.setText(a + (a == b ? " = " : " ≠ ") + b);
            rule.setText(a == b ? "Match: previous[j−1] + 1"
                    : "Mismatch: max(previous[j], current[j−1])");
            String formula = a == b ? rolling.getPrevious(j-1) + " + 1"
                    : "max(" + rolling.getPrevious(j) + ", " + rolling.getCurrent(j-1) + ")";
            info.setText("Row " + i + ", column " + j + "\ncurrent[" + j + "] = "
                    + formula + " = " + rolling.getCurrent(j)
                    + (end ? "\nLCS length: " + rolling.getCurrent(j)
                    : j == rolling.getColumns().length() ? "\nNext swaps the rows." : ""));
            if (followCell.isSelected()) follow(horizontal, j, visibleCols());
        }
        draw();
    }

    private int currentRow() {
        if (step == 0) return 0;
        return path.isSelected() ? traceRow[(int)step-1] : (int)((step-1)/y.length())+1;
    }

    private int currentColumn() {
        if (step == 0) return 0;
        return path.isSelected() ? traceCol[(int)step-1] : (int)((step-1)%y.length())+1;
    }
    private int visibleRows() { return Math.max(2,(int)canvas.getHeight()/H-1); }
    private int visibleCols() {
        if (rolling != null) return Math.max(1, (int)((canvas.getWidth()-135)/W));
        return Math.max(2,(int)canvas.getWidth()/W-1);
    }

    private void follow(ScrollBar bar,int position,int count) {
        if (position < bar.getValue()+1 || position >= bar.getValue()+count)
            bar.setValue(Math.max(0,Math.min(bar.getMax(),position-count/2)));
    }

    private void layoutMatrix() {
        if (rolling != null) {
            int width = rolling.getColumns().length()+1;
            if (fit) zoom = Math.max(.62, Math.min(1.5,(canvas.getWidth()-135)/(42.0*width)));
            W = (int)(42*zoom);
            H = (int)(32*zoom);
            zoomText.setText(Math.round(100*zoom)+"%");
            configure(vertical, 2, 2);
            configure(horizontal, width, visibleCols());
            draw();
            return;
        }
        if (table == null) return;
        if (fit) {
            double sx = canvas.getWidth() / (42.0*(y.length()+2));
            double sy = canvas.getHeight() / (32.0*(x.length()+2));
            zoom = Math.max(.62,Math.min(1.8,Math.min(sx,sy)));
        }
        W = (int)(42*zoom);
        H = (int)(32*zoom);
        zoomText.setText(Math.round(100*zoom)+"%");
        configure(vertical,x.length()+1,visibleRows());
        configure(horizontal,y.length()+1,visibleCols());
        draw();
    }

    private void configure(ScrollBar bar,int length,int count) {
        bar.setMax(Math.max(0,length-count));
        bar.setValue(Math.min(bar.getValue(),bar.getMax()));
        bar.setVisibleAmount(count);
        bar.setBlockIncrement(count-1);
        bar.setVisible(length > count);
        bar.setManaged(length > count);
    }

    // Draw only visible cells. Keep both sequence headers on screen.
    private void draw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0,0,canvas.getWidth(),canvas.getHeight());
        if (rolling != null) {
            drawRows(g);
            return;
        }
        if (table == null) return;
        int a = (int)vertical.getValue(), b = (int)horizontal.getValue();
        int i = currentRow(), j = currentColumn();
        int lastRow = Math.min(x.length(),a+visibleRows()-1);
        int lastCol = Math.min(y.length(),b+visibleCols()-1);
        boolean match = step>0 && table.isMatch(i,j);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.setFont(Font.font("Segoe UI",FontWeight.BOLD,Math.max(10,Math.min(17,H*.43))));
        g.save();
        g.translate(Math.max(0,(canvas.getWidth()-(lastCol-b+2)*W)/2),
                Math.max(0,(canvas.getHeight()-(lastRow-a+2)*H)/2));
        for (int c=b;c<=lastCol;c++)
            paint(g,c-b+1,0,c==0?"∅":""+y.charAt(c-1),
                    c==0 ? "#183954" : baseColor(y.charAt(c-1)),true);
        for (int r=a;r<=lastRow;r++) {
            paint(g,0,r-a+1,r==0?"∅":""+x.charAt(r-1),
                    r==0 ? "#183954" : baseColor(x.charAt(r-1)),true);
            for (int c=b;c<=lastCol;c++) {
                boolean base = r==0 || c==0;
                boolean known = path.isSelected() || base || (long)(r-1)*y.length()+c<=step;
                String color = base ? "#e2eaf4" : known ? "#eef4f9" : "#f6f8fa";
                String text = known ? ""+table.getValue(r,c) : "";
                if (known && !base) {
                    if (table.isMatch(r,c)) { text="↖ "+text; color="#d4f4de"; }
                    else text=(table.getValue(r-1,c)>=table.getValue(r,c-1)?"↑ ":"← ")+text;
                }
                boolean source = match ? r==i-1 && c==j-1
                        : (r==i-1 && c==j)||(r==i && c==j-1);
                if (step>0 && source) color="#bbdafe";
                if (path.isSelected() && step>0 && (r>i || (r==i && c>=j)) && !base && c>=leftPath[r] && c<=rightPath[r])
                    color=table.isMatch(r,c)?"#ffbd45":"#ffebbd";
                boolean current = step>0 && r==i && c==j ;
                paint(g,c-b+1,r-a+1,text,current?"#007970":color,current);
            }
        }
        g.restore();
    }

    private void drawRows(GraphicsContext g) {
        int i = rolling.getRow(), j = rolling.getColumn();
        String cols = rolling.getColumns();
        int start = (int)horizontal.getValue();
        int end = Math.min(cols.length(), start + visibleCols()-1);
        boolean match = j > 0 && rolling.getRows().charAt(i-1) == cols.charAt(j-1);
        g.save();
        g.translate(135 + Math.max(0,(canvas.getWidth()-135-(end-start+1)*W)/2),
                Math.max(0,(canvas.getHeight()-3*H)/2));
        g.setTextBaseline(VPos.CENTER);
        g.setTextAlign(TextAlignment.RIGHT);
        g.setFill(Color.web("#193951"));
        g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        g.fillText("Previous · " + (i-1), -10, H*1.5, 120);
        g.fillText("Current · " + i + " (" + rolling.getRows().charAt(i-1) + ")", -10, H*2.5, 120);
        g.setTextAlign(TextAlignment.CENTER);
        g.setFont(Font.font("Segoe UI",FontWeight.BOLD,Math.max(10,Math.min(17,H*.43))));
        for (int c=start; c<=end; c++) {
            int pos = c-start;
            paint(g,pos,0,c==0?"∅":""+cols.charAt(c-1),
                    c==0?"#183954":baseColor(cols.charAt(c-1)),true);
            boolean source = j>0 && c==(match ? j-1 : j);
            paint(g,pos,1,""+rolling.getPrevious(c),source?"#bbdafe":"#e2eaf4",false);
            boolean active = j>0 && c==j;
            String color = active ? "#007970" : c>j ? "#f6f8fa"
                    : !match && c==j-1 ? "#bbdafe"
                    : c>0 && rolling.getRows().charAt(i-1)==cols.charAt(c-1) ? "#d4f4de" : "#eef4f9";
            paint(g,pos,2,c<=j?""+rolling.getCurrent(c):"",color,active);
        }
        g.restore();
    }

    private String baseColor(char base) {
        return switch(base) {
            case 'A' -> "#127557";
            case 'C' -> "#2563a9";
            case 'G' -> "#aa5506";
            default -> "#ac3753";
        };
    }

    private void paint(GraphicsContext g,int c,int r,String text,String bg,boolean white) {
        g.setFill(Color.web(bg));
        g.fillRoundRect(c*W,r*H,W-2,H-2,6,6);
        g.setFill(white?Color.WHITE:Color.web("#193951"));
        g.fillText(text,c*W+W/2.0-1,r*H+H/2.0-1,W-5);
    }
}
