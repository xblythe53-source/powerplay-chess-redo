public interface GameListener
{
    void onBoardChanged();

    void onPowerupActivated(Powerup powerup);

    void onClockTick(Color color, int secondsLeft);

    void onGameOver(GameStatus status);
}
