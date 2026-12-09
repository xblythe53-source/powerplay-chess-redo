import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GameSettings
{
    private int timeLimitSeconds;
    private final List<String> enabledPowerups = new ArrayList<>(Arrays.asList("Shield", "Double Step", "Knight's Leap", "Swap"));

    public GameSettings(int timeLimitSeconds)
    {
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public int getTimeLimitSeconds()
    {
        return timeLimitSeconds;
    }

    public void setTimeLimitSeconds(int timeLimitSeconds)
    {
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public boolean isEnabled(String powerupName)
    {
        return enabledPowerups.contains(powerupName);
    }

    public List<String> getEnabledPowerups()
    {
        return new ArrayList<>(enabledPowerups);
    }
}
