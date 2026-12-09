import java.util.ArrayList;
import java.util.List;

public class Knight extends Piece
{
    private static final int[][] JUMPS = { {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1} };

    public Knight(Color color, Position position)
    {
        super(color, position);
    }

    @Override
    public char getSymbol()
    {
        return 'N';
    }

    @Override
    public Piece copy()
    {
        return withState(new Knight(getColor(), getPosition()));
    }

    @Override
    public List<Move> getCandidateMoves(Board board)
    {
        List<Move> moves = new ArrayList<>();
        for (int[] j : JUMPS)
        {
            addStep(board, moves, j[0], j[1]);
        }
        return moves;
    }
}
