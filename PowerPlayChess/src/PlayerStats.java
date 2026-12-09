import java.util.Map;
import java.util.TreeMap;

public class PlayerStats
{
    private int whiteWins;
    private int blackWins;
    private int draws;
    private final Map<String, Integer> powerupsUsed = new TreeMap<>();

    public void recordResult(GameStatus status, Color winner)
    {
        if (winner == Color.WHITE)
        {
            whiteWins++;
        }
        else if (winner == Color.BLACK)
        {
            blackWins++;
        }
        else if (status == GameStatus.STALEMATE)
        {
            draws++;
        }
    }

    public void recordPowerup(Powerup powerup)
    {
        powerupsUsed.merge(powerup.getName(), 1, Integer::sum);
    }

    public int getWhiteWins()
    {
        return whiteWins;
    }

    public int getBlackWins()
    {
        return blackWins;
    }

    public int getDraws()
    {
        return draws;
    }

    public Map<String, Integer> getPowerupsUsed()
    {
        return powerupsUsed;
    }

    public void set(int whiteWins, int blackWins, int draws)
    {
        this.whiteWins = whiteWins;
        this.blackWins = blackWins;
        this.draws = draws;
    }
}
