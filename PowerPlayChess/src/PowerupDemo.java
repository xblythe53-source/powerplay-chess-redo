import java.util.ArrayList;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

// Plays a scripted demo of every powerup on the real board.
public class PowerupDemo
{
    private static class Step
    {
        final String caption;
        final int delay;
        final Runnable action;

        Step(String caption, int delay, Runnable action)
        {
            this.caption = caption;
            this.delay = delay;
            this.action = action;
        }
    }

    private final ChessView frame;
    private final List<Step> steps = new ArrayList<>();
    private Game game;
    private int index;

    public PowerupDemo(ChessView frame)
    {
        this.frame = frame;

        Powerup shield = new Shield();
        Powerup doubleStep = new DoubleStep();
        Powerup leap = new KnightsLeap();
        Powerup swap = new Swap();

        // 1. Shield
        add("Demo: Shield. White's queen on d1 is attacked by Black's rook on d8.", 2800, () ->
        {
            newScene("Kg1 Qd1", "Kg8 Rd8");
            give(Color.WHITE, shield);
        });
        add("White uses Shield on the queen...", 2200, () -> use(shield, "d1"));
        add("...and then moves the king to h1.", 2200, () -> move("g1", "h1"));
        add("Black's rook (green squares) can NOT capture the shielded queen.", 3200, () -> frame.showMoves(Position.fromString("d8")));
        add("Black moves the rook to d7. The Shield is used up.", 2200, () -> move("d8", "d7"));

        // 2. Double Step
        add("Demo: Double Step. Normally the knight on b1 can only go to a3, c3 or d2.", 3000, () ->
        {
            newScene("Kg1 Nb1", "Kg8 Pa7");
            give(Color.WHITE, doubleStep);
            frame.showMoves(Position.fromString("b1"));
        });
        add("White uses Double Step on the knight.", 2000, () -> use(doubleStep, "b1"));
        add("Now the knight can move twice in one turn (green squares).", 3000, () -> frame.showMoves(Position.fromString("b1")));
        add("The knight goes b1 -> c3 -> e4 in a single turn.", 2400, () -> move("b1", "e4"));

        // 3. Knight's Leap
        add("Demo: Knight's Leap. A bishop can't normally reach Black's rook on d3.", 3000, () ->
        {
            newScene("Kg1 Bc1", "Kg8 Rd3");
            give(Color.WHITE, leap);
            frame.showMoves(Position.fromString("c1"));
        });
        add("White uses Knight's Leap on the bishop.", 2000, () -> use(leap, "c1"));
        add("Now the bishop can also move like a knight (green squares).", 3000, () -> frame.showMoves(Position.fromString("c1")));
        add("The bishop leaps to d3 and captures the rook! (Captures also earn a powerup.)", 3000, () -> move("c1", "d3"));

        // 4. Swap
        add("Demo: Swap. White can swap two of its own pieces. This uses the whole turn.", 3000, () ->
        {
            newScene("Kg1 Ra1 Bc4", "Kh8 Pa7");
            give(Color.WHITE, swap);
        });
        add("White swaps the rook on a1 with the bishop on c4.", 2600, () -> use(swap, "a1", "c4"));
        add("The bishop on a1 now gives check down the long diagonal!", 2800, () -> frame.clearSelection());
        add("Black has to answer the check: king to g8.", 2400, () -> move("h8", "g8"));
    }

    private void add(String caption, int delay, Runnable action)
    {
        steps.add(new Step(caption, delay, action));
    }

    public void start()
    {
        frame.setDemoRunning(true);
        index = 0;
        next();
    }

    private void next()
    {
        if (index >= steps.size())
        {
            frame.clearSelection();
            frame.setCaption("Demo finished. Press New Game to play a real game.");
            frame.setDemoRunning(false);
            return;
        }
        Step step = steps.get(index);
        index++;
        frame.setCaption(step.caption);
        step.action.run();
        PauseTransition pause = new PauseTransition(Duration.millis(step.delay));
        pause.setOnFinished(e -> next());
        pause.play();
    }

    // pieces like "Kg1 Qd1"
    private void newScene(String whitePieces, String blackPieces)
    {
        Board board = new Board();
        place(board, whitePieces, Color.WHITE);
        place(board, blackPieces, Color.BLACK);
        game = new Game(new GameSettings(0), board);
        frame.setGame(game);
        frame.setDemoRunning(true);
    }

    private void place(Board board, String pieces, Color color)
    {
        for (String text : pieces.split(" "))
        {
            Position pos = Position.fromString(text.substring(1));
            board.placePiece(Board.createPiece(text.charAt(0), color, pos), pos);
        }
    }

    private void give(Color color, Powerup powerup)
    {
        game.getPlayer(color).addPowerup(powerup);
        frame.setGame(game);
        frame.setDemoRunning(true);
    }

    private void use(Powerup powerup, String... squares)
    {
        frame.clearSelection();
        for (String square : squares)
        {
            game.activatePowerup(powerup, Position.fromString(square));
        }
    }

    private void move(String from, String to)
    {
        frame.clearSelection();
        Position target = Position.fromString(to);
        for (Move m : game.getLegalMoves(Position.fromString(from)))
        {
            if (m.getTo().equals(target))
            {
                game.makeMove(m);
                return;
            }
        }
    }
}
