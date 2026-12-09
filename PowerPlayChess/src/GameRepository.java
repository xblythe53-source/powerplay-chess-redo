import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GameRepository
{
    private final Path saveDirectory;

    public GameRepository()
    {
        this(Paths.get(System.getProperty("user.home"), ".powerplay-chess"));
    }

    public GameRepository(Path saveDirectory)
    {
        this.saveDirectory = saveDirectory;
    }

    public boolean saveExists(String name)
    {
        return Files.exists(saveDirectory.resolve(name + ".json"));
    }

    public void saveGame(Game game, String name) throws IOException
    {
        Board board = game.getBoard();
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("currentPlayer", game.getCurrentPlayer().getColor().name());
        root.put("timeLimit", game.getSettings().getTimeLimitSeconds());

        Map<String, Object> clock = new LinkedHashMap<>();
        clock.put("WHITE", game.getClock().getTimeRemaining(Color.WHITE));
        clock.put("BLACK", game.getClock().getTimeRemaining(Color.BLACK));
        root.put("clock", clock);

        Position ep = board.getEnPassantTarget();
        if (ep == null)
        {
            root.put("enPassant", null);
        }
        else
        {
            List<Object> epList = new ArrayList<>();
            epList.add(ep.getRow());
            epList.add(ep.getCol());
            root.put("enPassant", epList);
        }

        List<Object> pieces = new ArrayList<>();
        for (Color color : Color.values())
        {
            for (Piece p : board.getPieces(color))
            {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("type", String.valueOf(p.getSymbol()));
                m.put("color", color.name());
                m.put("row", p.getPosition().getRow());
                m.put("col", p.getPosition().getCol());
                m.put("moved", p.hasMoved());
                pieces.add(m);
            }
        }
        root.put("pieces", pieces);

        Map<String, Object> inventory = new LinkedHashMap<>();
        for (Color color : Color.values())
        {
            List<Object> names = new ArrayList<>();
            for (Powerup p : game.getPlayer(color).getInventory())
            {
                names.add(p.getName());
            }
            inventory.put(color.name(), names);
        }
        root.put("inventory", inventory);

        List<Object> active = new ArrayList<>();
        for (Powerup p : game.getPowerupManager().getActivePowerups())
        {
            if (p.getTarget() == null)
            {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", p.getName());
            m.put("row", p.getTarget().getPosition().getRow());
            m.put("col", p.getTarget().getPosition().getCol());
            m.put("turnsLeft", p.getTurnsLeft());
            active.add(m);
        }
        root.put("active", active);

        Files.createDirectories(saveDirectory);
        Files.writeString(saveDirectory.resolve(name + ".json"), Json.write(root));
    }

    @SuppressWarnings("unchecked")
    public Game loadGame(String name) throws IOException
    {
        String text = Files.readString(saveDirectory.resolve(name + ".json"));
        Map<String, Object> root = (Map<String, Object>) Json.parse(text);

        Board board = new Board();
        for (Object o : (List<Object>) root.get("pieces"))
        {
            Map<String, Object> m = (Map<String, Object>) o;
            Position pos = new Position(num(m.get("row")), num(m.get("col")));
            Piece piece = Board.createPiece(((String) m.get("type")).charAt(0), Color.valueOf((String) m.get("color")), pos);
            piece.setHasMoved((Boolean) m.get("moved"));
            board.placePiece(piece, pos);
        }
        List<Object> ep = (List<Object>) root.get("enPassant");
        if (ep != null)
        {
            board.setEnPassantTarget(new Position(num(ep.get(0)), num(ep.get(1))));
        }

        GameSettings settings = new GameSettings(num(root.get("timeLimit")));
        Game game = new Game(settings, board);

        Map<String, Object> inventory = (Map<String, Object>) root.get("inventory");
        for (Color color : Color.values())
        {
            for (Object powerupName : (List<Object>) inventory.get(color.name()))
            {
                game.getPlayer(color).addPowerup(PowerupManager.create((String) powerupName));
            }
        }

        for (Object o : (List<Object>) root.get("active"))
        {
            Map<String, Object> m = (Map<String, Object>) o;
            Powerup p = PowerupManager.create((String) m.get("name"));
            Piece target = board.getPiece(new Position(num(m.get("row")), num(m.get("col"))));
            p.restore(target, num(m.get("turnsLeft")));
            game.getPowerupManager().addActive(p);
        }

        Map<String, Object> clock = (Map<String, Object>) root.get("clock");
        game.restoreTurn(Color.valueOf((String) root.get("currentPlayer")), num(clock.get("WHITE")), num(clock.get("BLACK")));
        return game;
    }

    private static int num(Object o)
    {
        return ((Number) o).intValue();
    }

    public void saveStats(PlayerStats stats) throws IOException
    {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("whiteWins", stats.getWhiteWins());
        root.put("blackWins", stats.getBlackWins());
        root.put("draws", stats.getDraws());
        root.put("powerupsUsed", new LinkedHashMap<String, Object>(stats.getPowerupsUsed()));
        Files.createDirectories(saveDirectory);
        Files.writeString(saveDirectory.resolve("stats.json"), Json.write(root));
    }

    @SuppressWarnings("unchecked")
    public PlayerStats loadStats()
    {
        PlayerStats stats = new PlayerStats();
        Path file = saveDirectory.resolve("stats.json");
        if (!Files.exists(file))
        {
            return stats;
        }
        try
        {
            Map<String, Object> root = (Map<String, Object>) Json.parse(Files.readString(file));
            stats.set(num(root.get("whiteWins")), num(root.get("blackWins")), num(root.get("draws")));
            Map<String, Object> used = (Map<String, Object>) root.get("powerupsUsed");
            for (Map.Entry<String, Object> e : used.entrySet())
            {
                stats.getPowerupsUsed().put(e.getKey(), num(e.getValue()));
            }
        }
        catch (Exception e)
        {
            return new PlayerStats();
        }
        return stats;
    }
}
