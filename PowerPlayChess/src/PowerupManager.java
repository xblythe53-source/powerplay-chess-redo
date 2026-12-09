import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PowerupManager
{
    private final GameSettings settings;
    private final List<Powerup> activePowerups = new ArrayList<>();
    private final Random random = new Random();

    public PowerupManager(GameSettings settings)
    {
        this.settings = settings;
    }

    public static Powerup create(String name)
    {
        switch (name)
        {
            case "Shield":
                return new Shield();
            case "Double Step":
                return new DoubleStep();
            case "Knight's Leap":
                return new KnightsLeap();
            case "Swap":
                return new Swap();
            default:
                throw new IllegalArgumentException("Unknown powerup: " + name);
        }
    }

    public void awardRandom(Player player)
    {
        List<String> names = settings.getEnabledPowerups();
        if (!names.isEmpty())
        {
            player.addPowerup(create(names.get(random.nextInt(names.size()))));
        }
    }

    // players earn a powerup whenever they capture something
    public void awardPowerup(Player player, Move move)
    {
        if (move.getCaptured() != null)
        {
            awardRandom(player);
        }
    }

    public void addActive(Powerup powerup)
    {
        activePowerups.add(powerup);
    }

    public List<Powerup> getActivePowerups()
    {
        return new ArrayList<>(activePowerups);
    }

    public List<Move> applyModifiers(Piece piece, List<Move> moves, Board board)
    {
        List<Move> result = new ArrayList<>(moves);
        for (Powerup p : activePowerups)
        {
            result = p.modifyMoves(piece, result, board);
        }
        List<Move> allowed = new ArrayList<>();
        for (Move m : result)
        {
            if (m.getCaptured() == null || !isProtected(m.getCaptured()))
            {
                allowed.add(m);
            }
        }
        return allowed;
    }

    public boolean isProtected(Piece piece)
    {
        for (Powerup p : activePowerups)
        {
            if (p.blocksCapture(piece))
            {
                return true;
            }
        }
        return false;
    }

    public void endOfTurn()
    {
        for (Powerup p : activePowerups)
        {
            p.onTurnEnd();
        }
        activePowerups.removeIf(Powerup::isExpired);
    }
}
