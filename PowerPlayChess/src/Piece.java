import java.util.List;

public abstract class Piece
{
    private final Color color;
    private Position position;
    private boolean hasMoved;

    public Piece(Color color, Position position)
    {
        this.color = color;
        this.position = position;
    }

    // Normal chess moves, not checking if the king is left in check. No castling.
    public abstract List<Move> getCandidateMoves(Board board);

    public abstract char getSymbol();

    public abstract Piece copy();

    public Color getColor()
    {
        return color;
    }

    public Position getPosition()
    {
        return position;
    }

    public void setPosition(Position position)
    {
        this.position = position;
    }

    public boolean hasMoved()
    {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved)
    {
        this.hasMoved = hasMoved;
    }

    protected Piece withState(Piece copy)
    {
        copy.hasMoved = hasMoved;
        return copy;
    }

    protected void addStep(Board board, List<Move> moves, int dRow, int dCol)
    {
        Position to = new Position(position.getRow() + dRow, position.getCol() + dCol);
        if (!to.isOnBoard())
        {
            return;
        }
        Piece target = board.getPiece(to);
        if (target == null)
        {
            moves.add(new Move(position, to, this, null, MoveType.NORMAL));
        }
        else if (target.getColor() != color)
        {
            moves.add(new Move(position, to, this, target, MoveType.CAPTURE));
        }
    }

    protected void addSlide(Board board, List<Move> moves, int dRow, int dCol)
    {
        int row = position.getRow() + dRow;
        int col = position.getCol() + dCol;
        while (new Position(row, col).isOnBoard())
        {
            Position to = new Position(row, col);
            Piece target = board.getPiece(to);
            if (target == null)
            {
                moves.add(new Move(position, to, this, null, MoveType.NORMAL));
            }
            else
            {
                if (target.getColor() != color)
                {
                    moves.add(new Move(position, to, this, target, MoveType.CAPTURE));
                }
                break;
            }
            row += dRow;
            col += dCol;
        }
    }
}
