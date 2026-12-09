import java.util.ArrayList;
import java.util.List;

public class Bishop extends Piece
{
    public Bishop(Color color, Position position)
    {
        super(color, position);
    }

    @Override
    public char getSymbol()
    {
        return 'B';
    }

    @Override
    public Piece copy()
    {
        return withState(new Bishop(getColor(), getPosition()));
    }

    @Override
    public List<Move> getCandidateMoves(Board board)
    {
        List<Move> moves = new ArrayList<>();
        addSlide(board, moves, -1, -1);
        addSlide(board, moves, -1, 1);
        addSlide(board, moves, 1, -1);
        addSlide(board, moves, 1, 1);
        return moves;
    }
}
