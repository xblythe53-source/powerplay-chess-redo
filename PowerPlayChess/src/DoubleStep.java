import java.util.ArrayList;
import java.util.List;

public class DoubleStep implements Powerup
{
    private Piece target;
    private int turnsLeft;

    @Override
    public String getName()
    {
        return "Double Step";
    }

    @Override
    public String getDescription()
    {
        return "Pick one of your pieces. This turn it can move twice in a row (the first move can't capture).";
    }

    @Override
    public boolean canActivate(Game game, Position pos)
    {
        Piece piece = game.getBoard().getPiece(pos);
        return piece != null && piece.getColor() == game.getCurrentPlayer().getColor();
    }

    @Override
    public void activate(Game game, Position pos)
    {
        target = game.getBoard().getPiece(pos);
        turnsLeft = 1;
    }

    @Override
    public List<Move> modifyMoves(Piece piece, List<Move> moves, Board board)
    {
        List<Move> result = new ArrayList<>(moves);
        if (piece != target || turnsLeft <= 0)
        {
            return result;
        }
        for (Move first : moves)
        {
            if (first.getType() != MoveType.NORMAL)
            {
                continue;
            }
            Board copy = board.copy();
            copy.applyMove(first);
            Piece moved = copy.getPiece(first.getTo());
            for (Move second : moved.getCandidateMoves(copy))
            {
                Position to = second.getTo();
                if (second.getType() == MoveType.EN_PASSANT || to.equals(piece.getPosition()) || Move.hasDestination(result, to))
                {
                    continue;
                }
                Piece captured = board.getPiece(to);
                if (captured instanceof King)
                {
                    continue;
                }
                result.add(new Move(piece.getPosition(), to, piece, captured, second.getType()));
            }
        }
        return result;
    }

    @Override
    public boolean blocksCapture(Piece piece)
    {
        return false;
    }

    @Override
    public boolean isExpired()
    {
        return turnsLeft <= 0;
    }

    @Override
    public void onTurnEnd()
    {
        if (turnsLeft > 0)
        {
            turnsLeft--;
        }
    }

    @Override
    public Piece getTarget()
    {
        return target;
    }

    @Override
    public int getTurnsLeft()
    {
        return turnsLeft;
    }

    @Override
    public void restore(Piece target, int turnsLeft)
    {
        this.target = target;
        this.turnsLeft = turnsLeft;
    }
}
