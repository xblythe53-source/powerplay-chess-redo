import java.util.List;

public class Move
{
    private final Position from;
    private final Position to;
    private final Piece piece;
    private final Piece captured;
    private final MoveType type;

    public Move(Position from, Position to, Piece piece, Piece captured, MoveType type)
    {
        this.from = from;
        this.to = to;
        this.piece = piece;
        this.captured = captured;
        this.type = type;
    }

    public Position getFrom()
    {
        return from;
    }

    public Position getTo()
    {
        return to;
    }

    public Piece getPiece()
    {
        return piece;
    }

    public Piece getCaptured()
    {
        return captured;
    }

    public MoveType getType()
    {
        return type;
    }

    public static boolean hasDestination(List<Move> moves, Position to)
    {
        for (Move m : moves)
        {
            if (m.getTo().equals(to))
            {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString()
    {
        return from + "-" + to;
    }
}
