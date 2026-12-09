import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Game
{
    private final GameSettings settings;
    private final Board board;
    private final Player[] players;
    private Player currentPlayer;
    private GameStatus status;
    private final List<Move> moveHistory = new ArrayList<>();
    private final List<GameListener> listeners = new CopyOnWriteArrayList<>();
    private final PowerupManager powerups;
    private final ChessClock clock;
    private boolean powerupUsedThisTurn;

    // normal game: starting position, each player begins with one powerup
    public Game(GameSettings settings)
    {
        this(settings, Board.startingPosition());
        for (Player p : players)
        {
            powerups.awardRandom(p);
        }
    }

    // custom position (used by the demo and for loading)
    public Game(GameSettings settings, Board board)
    {
        this.settings = settings;
        this.board = board;
        this.players = new Player[] { new Player("White", Color.WHITE), new Player("Black", Color.BLACK) };
        this.currentPlayer = players[0];
        this.status = GameStatus.IN_PROGRESS;
        this.powerups = new PowerupManager(settings);
        this.clock = new ChessClock(settings.getTimeLimitSeconds(), this::timeOut, (color, secs) -> fireClockTick(color, secs));
    }

    public void start()
    {
        if (!isOver())
        {
            clock.start(currentPlayer.getColor());
        }
    }

    public void close()
    {
        clock.shutdown();
    }

    public void addListener(GameListener listener)
    {
        listeners.add(listener);
    }

    public Board getBoard()
    {
        return board;
    }

    public Player getCurrentPlayer()
    {
        return currentPlayer;
    }

    public Player getPlayer(Color color)
    {
        return players[color.ordinal()];
    }

    public GameStatus getStatus()
    {
        return status;
    }

    public ChessClock getClock()
    {
        return clock;
    }

    public GameSettings getSettings()
    {
        return settings;
    }

    public PowerupManager getPowerupManager()
    {
        return powerups;
    }

    public List<Move> getMoveHistory()
    {
        return Collections.unmodifiableList(moveHistory);
    }

    public boolean isOver()
    {
        return status == GameStatus.CHECKMATE || status == GameStatus.STALEMATE || status == GameStatus.TIME_OUT;
    }

    public Color getWinner()
    {
        if (status == GameStatus.CHECKMATE || status == GameStatus.TIME_OUT)
        {
            return currentPlayer.getColor().opposite();
        }
        return null;
    }

    public synchronized List<Move> getLegalMoves(Position pos)
    {
        List<Move> legal = new ArrayList<>();
        if (isOver())
        {
            return legal;
        }
        Piece piece = board.getPiece(pos);
        if (piece == null || piece.getColor() != currentPlayer.getColor())
        {
            return legal;
        }
        List<Move> moves = new ArrayList<>(piece.getCandidateMoves(board));
        if (piece instanceof King)
        {
            moves.addAll(((King) piece).getCastlingMoves(board));
        }
        moves = powerups.applyModifiers(piece, moves, board);
        for (Move m : moves)
        {
            if (leavesKingSafe(m))
            {
                legal.add(m);
            }
        }
        return legal;
    }

    private boolean leavesKingSafe(Move move)
    {
        Board copy = board.copy();
        copy.applyMove(move);
        Color me = currentPlayer.getColor();
        Position king = copy.findKing(me);
        return king == null || !copy.isAttacked(king, me.opposite());
    }

    public boolean isInCheck(Color color)
    {
        Position king = board.findKing(color);
        return king != null && board.isAttacked(king, color.opposite());
    }

    private boolean hasAnyLegalMove()
    {
        for (Piece p : board.getPieces(currentPlayer.getColor()))
        {
            if (!getLegalMoves(p.getPosition()).isEmpty())
            {
                return true;
            }
        }
        return false;
    }

    public synchronized boolean makeMove(Move move)
    {
        Move legal = null;
        for (Move m : getLegalMoves(move.getFrom()))
        {
            if (m.getTo().equals(move.getTo()))
            {
                legal = m;
            }
        }
        if (legal == null)
        {
            return false;
        }
        board.applyMove(legal);
        moveHistory.add(legal);
        powerups.awardPowerup(currentPlayer, legal);
        endTurn();
        return true;
    }

    // For Swap this gets called twice (once for each piece).
    public synchronized boolean activatePowerup(Powerup powerup, Position target)
    {
        if (isOver() || powerupUsedThisTurn || !currentPlayer.getInventory().contains(powerup))
        {
            return false;
        }
        if (!powerup.canActivate(this, target))
        {
            return false;
        }
        powerup.activate(this, target);
        if (powerup.needsAnotherTarget())
        {
            return true;
        }
        currentPlayer.removePowerup(powerup);
        powerups.addActive(powerup);
        powerupUsedThisTurn = true;
        for (GameListener l : listeners)
        {
            l.onPowerupActivated(powerup);
        }
        if (powerup.consumesTurn())
        {
            endTurn();
        }
        else
        {
            fireBoardChanged();
        }
        return true;
    }

    private void endTurn()
    {
        powerups.endOfTurn();
        powerupUsedThisTurn = false;
        currentPlayer = getPlayer(currentPlayer.getColor().opposite());
        updateStatus();
        if (isOver())
        {
            clock.stop();
        }
        else
        {
            clock.switchTo(currentPlayer.getColor());
        }
        fireBoardChanged();
        if (isOver())
        {
            fireGameOver();
        }
    }

    private void updateStatus()
    {
        boolean check = isInCheck(currentPlayer.getColor());
        if (!hasAnyLegalMove())
        {
            status = check ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        }
        else
        {
            status = check ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
        }
    }

    // called from the clock thread
    private synchronized void timeOut()
    {
        if (isOver())
        {
            return;
        }
        status = GameStatus.TIME_OUT;
        clock.stop();
        fireBoardChanged();
        fireGameOver();
    }

    // used when loading a saved game
    public synchronized void restoreTurn(Color current, int whiteSeconds, int blackSeconds)
    {
        currentPlayer = getPlayer(current);
        clock.setTimeRemaining(Color.WHITE, whiteSeconds);
        clock.setTimeRemaining(Color.BLACK, blackSeconds);
        updateStatus();
        fireBoardChanged();
    }

    private void fireBoardChanged()
    {
        for (GameListener l : listeners)
        {
            l.onBoardChanged();
        }
    }

    private void fireClockTick(Color color, int seconds)
    {
        for (GameListener l : listeners)
        {
            l.onClockTick(color, seconds);
        }
    }

    private void fireGameOver()
    {
        for (GameListener l : listeners)
        {
            l.onGameOver(status);
        }
    }
}
