import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece
{
    public Pawn(Color color, Position position)
    {
        super(color, position);
    }

    @Override
    public char getSymbol()
    {
        return 'P';
    }

    @Override
    public Piece copy()
    {
        return withState(new Pawn(getColor(), getPosition()));
    }

    @Override
    public List<Move> getCandidateMoves(Board board)
    {
        List<Move> moves = new ArrayList<>();
        Position pos = getPosition();
        boolean white = getColor() == Color.WHITE;
        int dir = white ? -1 : 1;
        int startRow = white ? 6 : 1;
        int lastRow = white ? 0 : 7;
        int row = pos.getRow();
        int col = pos.getCol();

        Position one = new Position(row + dir, col);
        if (one.isOnBoard() && board.getPiece(one) == null)
        {
            moves.add(new Move(pos, one, this, null, one.getRow() == lastRow ? MoveType.PROMOTION : MoveType.NORMAL));
            Position two = new Position(row + 2 * dir, col);
            if (row == startRow && board.getPiece(two) == null)
            {
                moves.add(new Move(pos, two, this, null, MoveType.NORMAL));
            }
        }

        for (int dCol = -1; dCol <= 1; dCol += 2)
        {
            Position diag = new Position(row + dir, col + dCol);
            if (!diag.isOnBoard())
            {
                continue;
            }
            Piece target = board.getPiece(diag);
            if (target != null && target.getColor() != getColor())
            {
                MoveType type = diag.getRow() == lastRow ? MoveType.PROMOTION : MoveType.CAPTURE;
                moves.add(new Move(pos, diag, this, target, type));
            }
            else if (target == null && diag.equals(board.getEnPassantTarget()))
            {
                Piece victim = board.getPiece(new Position(row, col + dCol));
                if (victim instanceof Pawn && victim.getColor() != getColor())
                {
                    moves.add(new Move(pos, diag, this, victim, MoveType.EN_PASSANT));
                }
            }
        }
        return moves;
    }
}
