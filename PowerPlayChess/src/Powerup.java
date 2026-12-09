import java.util.List;

public interface Powerup
{
    String getName();

    String getDescription();

    // Is this a legal thing to click on right now?
    boolean canActivate(Game game, Position target);

    void activate(Game game, Position target);

    // Lets the powerup add or remove moves for a piece.
    List<Move> modifyMoves(Piece piece, List<Move> moves, Board board);

    boolean blocksCapture(Piece piece);

    boolean isExpired();

    void onTurnEnd();

    // Used for saving and loading.
    Piece getTarget();

    int getTurnsLeft();

    void restore(Piece target, int turnsLeft);

    // Swap needs two clicks.
    default boolean needsAnotherTarget()
    {
        return false;
    }

    // Swap uses up the whole turn.
    default boolean consumesTurn()
    {
        return false;
    }

    default void cancel()
    {
    }
}
