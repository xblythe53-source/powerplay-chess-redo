import java.util.ArrayList;
import java.util.List;

public class KnightsLeap implements Powerup
{
    private static final int[][] JUMPS = { {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1} };

    private Piece target;
    private int turnsLeft;

    @Override
    public String getName()
    {
        return "Knight's Leap";
    }

    @Override
    public String getDescription()
    {
        return "Pick one of your pieces. This turn it can also move like a knight.";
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
        int lastRow = piece.getColor() == Color.WHITE ? 0 : 7;
        Position from = piece.getPosition();
        for (int[] j : JUMPS)
        {
            Position to = new Position(from.getRow() + j[0], from.getCol() + j[1]);
            if (!to.isOnBoard() || Move.hasDestination(result, to))
            {
                continue;
            }
            Piece other = board.getPiece(to);
            MoveType type = MoveType.NORMAL;
            if (other != null)
            {
                if (other.getColor() == piece.getColor() || other instanceof King)
                {
                    continue;
                }
                type = MoveType.CAPTURE;
            }
            if (piece instanceof Pawn && to.getRow() == lastRow)
            {
                type = MoveType.PROMOTION;
            }
            result.add(new Move(from, to, piece, other, type));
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
