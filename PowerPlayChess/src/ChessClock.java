import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

public class ChessClock
{
    private final Map<Color, Integer> timeRemaining = new EnumMap<>(Color.class);
    private Color activeColor = Color.WHITE;
    private boolean running;
    private final boolean enabled;
    private final ScheduledExecutorService scheduler;
    private final Runnable onTimeUp;
    private final BiConsumer<Color, Integer> onTick;

    public ChessClock(int secondsPerPlayer, Runnable onTimeUp, BiConsumer<Color, Integer> onTick)
    {
        this.enabled = secondsPerPlayer > 0;
        this.onTimeUp = onTimeUp;
        this.onTick = onTick;
        timeRemaining.put(Color.WHITE, secondsPerPlayer);
        timeRemaining.put(Color.BLACK, secondsPerPlayer);
        if (enabled)
        {
            scheduler = Executors.newSingleThreadScheduledExecutor(r ->
            {
                Thread t = new Thread(r, "chess-clock");
                t.setDaemon(true);
                return t;
            });
            scheduler.scheduleAtFixedRate(this::tick, 1, 1, TimeUnit.SECONDS);
        }
        else
        {
            scheduler = null;
        }
    }

    public boolean isEnabled()
    {
        return enabled;
    }

    public synchronized void start(Color color)
    {
        activeColor = color;
        running = enabled;
    }

    public synchronized void switchTo(Color color)
    {
        activeColor = color;
    }

    public synchronized void stop()
    {
        running = false;
    }

    public synchronized int getTimeRemaining(Color color)
    {
        return timeRemaining.get(color);
    }

    public synchronized void setTimeRemaining(Color color, int seconds)
    {
        timeRemaining.put(color, seconds);
    }

    public void shutdown()
    {
        stop();
        if (scheduler != null)
        {
            scheduler.shutdownNow();
        }
    }

    // runs on the clock thread once a second
    private void tick()
    {
        Color color;
        int left;
        boolean timeIsUp = false;
        synchronized (this)
        {
            if (!running)
            {
                return;
            }
            color = activeColor;
            left = timeRemaining.get(color) - 1;
            timeRemaining.put(color, left);
            if (left <= 0)
            {
                running = false;
                timeIsUp = true;
            }
        }
        onTick.accept(color, left);
        if (timeIsUp)
        {
            onTimeUp.run();
        }
    }
}
