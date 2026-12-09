import java.util.ArrayList;
import java.util.List;

public class Player
{
    public static final int MAX_POWERUPS = 3;

    private final String name;
    private final Color color;
    private final List<Powerup> inventory = new ArrayList<>();

    public Player(String name, Color color)
    {
        this.name = name;
        this.color = color;
    }

    public String getName()
    {
        return name;
    }

    public Color getColor()
    {
        return color;
    }

    public void addPowerup(Powerup powerup)
    {
        if (inventory.size() < MAX_POWERUPS)
        {
            inventory.add(powerup);
        }
    }

    public void removePowerup(Powerup powerup)
    {
        inventory.remove(powerup);
    }

    public List<Powerup> getInventory()
    {
        return new ArrayList<>(inventory);
    }
}
