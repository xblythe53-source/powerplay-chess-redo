import java.util.List;

public class Shield implements Powerup
{
    private Piece target;
    private int turnsLeft;

    @Override
    public String getName()
    {
        return "Shield";
    }

    @Override
    public String getDescription()
    {
        return "Pick one of your pieces. It can't be captured on your opponent's next turn.";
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
        turnsLeft = 2;
    }

    @Override
    public List<Move> modifyMoves(Piece piece, List<Move> moves, Board board)
    {
        return moves;
    }

    @Override
    public boolean blocksCapture(Piece piece)
    {
        return piece == target && turnsLeft > 0;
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
