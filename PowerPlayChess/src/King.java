import java.util.ArrayList;
import java.util.List;

public class King extends Piece
{
    public King(Color color, Position position)
    {
        super(color, position);
    }

    @Override
    public char getSymbol()
    {
        return 'K';
    }

    @Override
    public Piece copy()
    {
        return withState(new King(getColor(), getPosition()));
    }

    @Override
    public List<Move> getCandidateMoves(Board board)
    {
        List<Move> moves = new ArrayList<>();
        for (int dRow = -1; dRow <= 1; dRow++)
        {
            for (int dCol = -1; dCol <= 1; dCol++)
            {
                if (dRow != 0 || dCol != 0)
                {
                    addStep(board, moves, dRow, dCol);
                }
            }
        }
        return moves;
    }

    public List<Move> getCastlingMoves(Board board)
    {
        List<Move> moves = new ArrayList<>();
        Position pos = getPosition();
        int row = getColor() == Color.WHITE ? 7 : 0;
        if (hasMoved() || pos.getRow() != row || pos.getCol() != 4)
        {
            return moves;
        }
        Color enemy = getColor().opposite();
        if (board.isAttacked(pos, enemy))
        {
            return moves;
        }
        if (canCastle(board, row, 7, new int[] {5, 6}, new int[] {5, 6}, enemy))
        {
            moves.add(new Move(pos, new Position(row, 6), this, null, MoveType.CASTLE));
        }
        if (canCastle(board, row, 0, new int[] {1, 2, 3}, new int[] {2, 3}, enemy))
        {
            moves.add(new Move(pos, new Position(row, 2), this, null, MoveType.CASTLE));
        }
        return moves;
    }

    private boolean canCastle(Board board, int row, int rookCol, int[] mustBeEmpty, int[] mustBeSafe, Color enemy)
    {
        Piece rook = board.getPiece(new Position(row, rookCol));
        if (!(rook instanceof Rook) || rook.getColor() != getColor() || rook.hasMoved())
        {
            return false;
        }
        for (int col : mustBeEmpty)
        {
            if (board.getPiece(new Position(row, col)) != null)
            {
                return false;
            }
        }
        for (int col : mustBeSafe)
        {
            if (board.isAttacked(new Position(row, col), enemy))
            {
                return false;
            }
        }
        return true;
    }
}
