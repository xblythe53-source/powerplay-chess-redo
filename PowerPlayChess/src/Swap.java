import java.util.List;

public class Swap implements Powerup
{
    private Piece first;
    private boolean done;

    @Override
    public String getName()
    {
        return "Swap";
    }

    @Override
    public String getDescription()
    {
        return "Click two of your pieces (not the king) to swap them. This uses your whole turn.";
    }

    @Override
    public boolean canActivate(Game game, Position pos)
    {
        Board board = game.getBoard();
        Color me = game.getCurrentPlayer().getColor();
        Piece piece = board.getPiece(pos);
        if (piece == null || piece.getColor() != me || piece instanceof King)
        {
            return false;
        }
        if (first == null)
        {
            return true;
        }
        if (piece == first)
        {
            return false;
        }
        if (badPawnSquare(first, pos) || badPawnSquare(piece, first.getPosition()))
        {
            return false;
        }
        Board copy = board.copy();
        copy.swapPieces(first.getPosition(), pos);
        Position king = copy.findKing(me);
        return king == null || !copy.isAttacked(king, me.opposite());
    }

    // pawns can't be moved onto the first or last row
    private boolean badPawnSquare(Piece piece, Position to)
    {
        return piece instanceof Pawn && (to.getRow() == 0 || to.getRow() == 7);
    }

    @Override
    public void activate(Game game, Position pos)
    {
        Piece piece = game.getBoard().getPiece(pos);
        if (first == null)
        {
            first = piece;
        }
        else
        {
            game.getBoard().swapPieces(first.getPosition(), pos);
            done = true;
        }
    }

    @Override
    public List<Move> modifyMoves(Piece piece, List<Move> moves, Board board)
    {
        return moves;
    }

    @Override
    public boolean blocksCapture(Piece piece)
    {
        return false;
    }

    @Override
    public boolean isExpired()
    {
        return done;
    }

    @Override
    public void onTurnEnd()
    {
    }

    @Override
    public Piece getTarget()
    {
        return null;
    }

    @Override
    public int getTurnsLeft()
    {
        return 0;
    }

    @Override
    public void restore(Piece target, int turnsLeft)
    {
    }

    @Override
    public boolean needsAnotherTarget()
    {
        return first != null && !done;
    }

    @Override
    public boolean consumesTurn()
    {
        return true;
    }

    @Override
    public void cancel()
    {
        if (!done)
        {
            first = null;
        }
    }
}
