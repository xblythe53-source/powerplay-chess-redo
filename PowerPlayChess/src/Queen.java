import java.util.ArrayList;
import java.util.List;

public class Queen extends Piece
{
    public Queen(Color color, Position position)
    {
        super(color, position);
    }

    @Override
    public char getSymbol()
    {
        return 'Q';
    }

    @Override
    public Piece copy()
    {
        return withState(new Queen(getColor(), getPosition()));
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
                    addSlide(board, moves, dRow, dCol);
                }
            }
        }
        return moves;
    }
}
