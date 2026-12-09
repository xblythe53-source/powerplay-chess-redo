import java.util.ArrayList;
import java.util.List;

public class Rook extends Piece
{
    public Rook(Color color, Position position)
    {
        super(color, position);
    }

    @Override
    public char getSymbol()
    {
        return 'R';
    }

    @Override
    public Piece copy()
    {
        return withState(new Rook(getColor(), getPosition()));
    }

    @Override
    public List<Move> getCandidateMoves(Board board)
    {
        List<Move> moves = new ArrayList<>();
        addSlide(board, moves, -1, 0);
        addSlide(board, moves, 1, 0);
        addSlide(board, moves, 0, -1);
        addSlide(board, moves, 0, 1);
        return moves;
    }
}
