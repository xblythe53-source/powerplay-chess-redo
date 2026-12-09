public class Position
{
    private final int row;
    private final int col;

    public Position(int row, int col)
    {
        this.row = row;
        this.col = col;
    }

    // "e4" -> row 4, col 4 (row 0 is the black back rank)
    public static Position fromString(String text)
    {
        int col = text.charAt(0) - 'a';
        int row = 8 - (text.charAt(1) - '0');
        return new Position(row, col);
    }

    public int getRow()
    {
        return row;
    }

    public int getCol()
    {
        return col;
    }

    public boolean isOnBoard()
    {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    @Override
    public boolean equals(Object other)
    {
        if (!(other instanceof Position))
        {
            return false;
        }
        Position p = (Position) other;
        return p.row == row && p.col == col;
    }

    @Override
    public int hashCode()
    {
        return row * 8 + col;
    }

    @Override
    public String toString()
    {
        return "" + (char) ('a' + col) + (8 - row);
    }
}
