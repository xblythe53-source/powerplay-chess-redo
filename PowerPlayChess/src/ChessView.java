import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ChessView implements GameListener
{
    private static final String LIGHT = "#f0d9b5";
    private static final String DARK = "#b58863";
    private static final String SELECTED = "#f6f669";
    private static final String MOVE = "#82c882";
    private static final String CHECK = "#eb6464";

    private static final String SYMBOLS = "KQRBNP";
    private static final String WHITE_GLYPHS = "\u2654\u2655\u2656\u2657\u2658\u2659";
    private static final String BLACK_GLYPHS = "\u265A\u265B\u265C\u265D\u265E\u265F";
    private static final String SAVE_NAME = "quicksave";

    private final Button[][] squares = new Button[8][8];
    private final Label statusLabel = new Label(" ");
    private final Label infoLabel = new Label(" ");
    private final Label whiteClockLabel = new Label(" ");
    private final Label blackClockLabel = new Label(" ");
    private final Label activeLabel = new Label(" ");
    private final Label statsLabel = new Label(" ");
    private final Label captionLabel = new Label(" ");
    private final VBox whitePanel = new VBox(4);
    private final VBox blackPanel = new VBox(4);
    private final ComboBox<String> clockChoice = new ComboBox<>();
    private final Button newGameButton = new Button("New Game");
    private final Button saveButton = new Button("Save");
    private final Button loadButton = new Button("Load");
    private final Button demoButton = new Button("Run Powerup Demo");

    private final GameRepository repository = new GameRepository();
    private final PlayerStats stats;
    private Game game;
    private Position selected;
    private List<Move> selectedMoves = new ArrayList<>();
    private Powerup pendingPowerup;
    private boolean demoRunning;

    public ChessView(Stage stage)
    {
        stats = repository.loadStats();

        GridPane boardGrid = new GridPane();
        for (int row = 0; row < 8; row++)
        {
            for (int col = 0; col < 8; col++)
            {
                Button b = new Button();
                b.setMinSize(68, 68);
                b.setPrefSize(68, 68);
                b.setMaxSize(68, 68);
                final int r = row;
                final int c = col;
                b.setOnAction(e -> squareClicked(r, c));
                squares[row][col] = b;
                boardGrid.add(b, col, row);
            }
        }

        statusLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
        infoLabel.setWrapText(true);
        infoLabel.setPrefWidth(240);
        activeLabel.setWrapText(true);
        activeLabel.setPrefWidth(240);
        clockChoice.getItems().addAll("No clock", "5 minutes", "10 minutes");
        clockChoice.getSelectionModel().select(0);
        for (Button b : new Button[] {newGameButton, saveButton, loadButton, demoButton})
        {
            b.setMaxWidth(Double.MAX_VALUE);
        }
        clockChoice.setMaxWidth(Double.MAX_VALUE);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox side = new VBox(6);
        side.setPadding(new Insets(8));
        side.setPrefWidth(270);
        side.getChildren().addAll(statusLabel, whiteClockLabel, blackClockLabel, whitePanel, blackPanel,
            activeLabel, infoLabel, spacer, statsLabel, clockChoice, newGameButton, saveButton, loadButton, demoButton);

        captionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        captionLabel.setWrapText(true);
        captionLabel.setPadding(new Insets(6, 10, 6, 10));
        captionLabel.setMinHeight(40);

        BorderPane root = new BorderPane();
        root.setCenter(boardGrid);
        root.setRight(side);
        root.setBottom(captionLabel);

        newGameButton.setOnAction(e -> newGame());
        saveButton.setOnAction(e -> saveGame());
        loadButton.setOnAction(e -> loadGame());
        demoButton.setOnAction(e -> new PowerupDemo(this).start());

        newGame();
        stage.setTitle("PowerPlay Chess");
        stage.setScene(new Scene(root));
        stage.setResizable(false);
    }

    // ---- game setup ----

    public void setGame(Game newGame)
    {
        if (game != null)
        {
            game.close();
        }
        game = newGame;
        game.addListener(this);
        clearSelection();
        if (pendingPowerup != null)
        {
            pendingPowerup.cancel();
        }
        pendingPowerup = null;
        info(" ");
        refresh();
    }

    private void newGame()
    {
        int[] seconds = {0, 300, 600};
        Game g = new Game(new GameSettings(seconds[clockChoice.getSelectionModel().getSelectedIndex()]));
        setGame(g);
        g.start();
        setCaption(" ");
    }

    private void saveGame()
    {
        try
        {
            repository.saveGame(game, SAVE_NAME);
            info("Game saved.");
        }
        catch (IOException e)
        {
            info("Could not save the game.");
        }
    }

    private void loadGame()
    {
        if (!repository.saveExists(SAVE_NAME))
        {
            info("There is no saved game yet.");
            return;
        }
        try
        {
            Game g = repository.loadGame(SAVE_NAME);
            setGame(g);
            g.start();
            info("Game loaded.");
        }
        catch (Exception e)
        {
            info("Could not load the saved game.");
        }
    }

    // ---- used by the demo ----

    public Game getGame()
    {
        return game;
    }

    public void setCaption(String text)
    {
        captionLabel.setText(text);
    }

    public void showMoves(Position pos)
    {
        selected = pos;
        selectedMoves = game.getLegalMoves(pos);
        refresh();
    }

    public void clearSelection()
    {
        selected = null;
        selectedMoves = new ArrayList<>();
    }

    public void setDemoRunning(boolean running)
    {
        demoRunning = running;
        refresh();
    }

    // ---- clicks ----

    private void squareClicked(int row, int col)
    {
        if (demoRunning || game.isOver())
        {
            return;
        }
        Position pos = new Position(row, col);

        if (pendingPowerup != null)
        {
            if (game.activatePowerup(pendingPowerup, pos))
            {
                if (pendingPowerup.needsAnotherTarget())
                {
                    info("Swap: now click the second piece.");
                }
                else
                {
                    info(pendingPowerup.getName() + " is active!");
                    pendingPowerup = null;
                }
            }
            else
            {
                info("You can't use " + pendingPowerup.getName() + " there.");
            }
            clearSelection();
            refresh();
            return;
        }

        if (selected != null)
        {
            for (Move m : selectedMoves)
            {
                if (m.getTo().equals(pos))
                {
                    clearSelection();
                    info(" ");
                    game.makeMove(m);
                    refresh();
                    return;
                }
            }
        }

        Piece piece = game.getBoard().getPiece(pos);
        if (piece != null && piece.getColor() == game.getCurrentPlayer().getColor())
        {
            showMoves(pos);
        }
        else
        {
            clearSelection();
            refresh();
        }
    }

    private void powerupClicked(Powerup p)
    {
        if (pendingPowerup != null)
        {
            pendingPowerup.cancel();
        }
        if (pendingPowerup == p)
        {
            pendingPowerup = null;
            info(" ");
        }
        else
        {
            pendingPowerup = p;
            info(p.getName() + ": " + p.getDescription());
        }
        clearSelection();
        refresh();
    }

    private void info(String text)
    {
        infoLabel.setText(text);
    }

    // ---- drawing ----

    private String glyph(Piece p)
    {
        int index = SYMBOLS.indexOf(p.getSymbol());
        String glyphs = p.getColor() == Color.WHITE ? WHITE_GLYPHS : BLACK_GLYPHS;
        return String.valueOf(glyphs.charAt(index));
    }

    private String statusText()
    {
        String turn = game.getCurrentPlayer().getName();
        switch (game.getStatus())
        {
            case CHECK:
                return turn + " to move - CHECK!";
            case CHECKMATE:
                return "Checkmate! " + game.getWinner().name() + " wins";
            case STALEMATE:
                return "Stalemate - it's a draw";
            case TIME_OUT:
                return "Time's up! " + game.getWinner().name() + " wins";
            default:
                return turn + " to move";
        }
    }

    private String clockText(Color color)
    {
        String name = color == Color.WHITE ? "White" : "Black";
        if (!game.getClock().isEnabled())
        {
            return name + ": --:--";
        }
        int secs = game.getClock().getTimeRemaining(color);
        return String.format("%s: %d:%02d", name, secs / 60, secs % 60);
    }

    private void updateClocks()
    {
        whiteClockLabel.setText(clockText(Color.WHITE));
        blackClockLabel.setText(clockText(Color.BLACK));
    }

    private void fillPowerups(VBox panel, Color color)
    {
        panel.getChildren().clear();
        String name = color == Color.WHITE ? "White" : "Black";
        panel.getChildren().add(new Label(name + " powerups:"));
        boolean myTurn = game.getCurrentPlayer().getColor() == color && !game.isOver() && !demoRunning;
        for (Powerup p : game.getPlayer(color).getInventory())
        {
            Button b = new Button(p == pendingPowerup ? "> " + p.getName() + " <" : p.getName());
            b.setMaxWidth(Double.MAX_VALUE);
            b.setDisable(!myTurn);
            b.setOnAction(e -> powerupClicked(p));
            panel.getChildren().add(b);
        }
        if (panel.getChildren().size() == 1)
        {
            panel.getChildren().add(new Label("(none - capture a piece to get one)"));
        }
    }

    private void refresh()
    {
        Board board = game.getBoard();
        Position checkedKing = null;
        if (game.getStatus() == GameStatus.CHECK || game.getStatus() == GameStatus.CHECKMATE)
        {
            checkedKing = board.findKing(game.getCurrentPlayer().getColor());
        }
        for (int row = 0; row < 8; row++)
        {
            for (int col = 0; col < 8; col++)
            {
                Position pos = new Position(row, col);
                Piece p = board.getPiece(pos);
                Button b = squares[row][col];
                b.setText(p == null ? "" : glyph(p));
                String bg = (row + col) % 2 == 0 ? LIGHT : DARK;
                if (pos.equals(checkedKing))
                {
                    bg = CHECK;
                }
                if (pos.equals(selected))
                {
                    bg = SELECTED;
                }
                for (Move m : selectedMoves)
                {
                    if (m.getTo().equals(pos))
                    {
                        bg = MOVE;
                    }
                }
                b.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 0; -fx-padding: 0;"
                    + " -fx-font-size: 38px; -fx-text-fill: black;");
            }
        }
        statusLabel.setText(statusText());
        updateClocks();
        fillPowerups(whitePanel, Color.WHITE);
        fillPowerups(blackPanel, Color.BLACK);

        List<Powerup> active = game.getPowerupManager().getActivePowerups();
        StringBuilder text = new StringBuilder("Active: ");
        for (Powerup p : active)
        {
            text.append(p.getName()).append("  ");
        }
        activeLabel.setText(active.isEmpty() ? "Active: none" : text.toString());

        statsLabel.setText(String.format("Wins - White: %d  Black: %d  Draws: %d",
            stats.getWhiteWins(), stats.getBlackWins(), stats.getDraws()));

        newGameButton.setDisable(demoRunning);
        saveButton.setDisable(demoRunning);
        loadButton.setDisable(demoRunning);
        demoButton.setDisable(demoRunning);
        clockChoice.setDisable(demoRunning);
    }

    // ---- GameListener (can be called from the clock thread, so use runLater) ----

    @Override
    public void onBoardChanged()
    {
        Platform.runLater(this::refresh);
    }

    @Override
    public void onPowerupActivated(Powerup powerup)
    {
        if (!demoRunning)
        {
            stats.recordPowerup(powerup);
        }
    }

    @Override
    public void onClockTick(Color color, int secondsLeft)
    {
        Platform.runLater(this::updateClocks);
    }

    @Override
    public void onGameOver(GameStatus status)
    {
        Platform.runLater(() ->
        {
            if (demoRunning)
            {
                return;
            }
            stats.recordResult(status, game.getWinner());
            try
            {
                repository.saveStats(stats);
            }
            catch (IOException e)
            {
                // not a big deal
            }
            refresh();
            new Alert(Alert.AlertType.INFORMATION, statusText()).show();
        });
    }
}
