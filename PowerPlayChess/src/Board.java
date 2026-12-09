import java.util.ArrayList;
import java.util.List;

public class Board
{
    private final Piece[][] grid = new Piece[8][8];
    private Position enPassantTarget;

    public static Board startingPosition()
    {
        Board board = new Board();
        String backRank = "RNBQKBNR";
        for (int col = 0; col < 8; col++)
        {
            board.placePiece(createPiece(backRank.charAt(col), Color.BLACK, null), new Position(0, col));
            board.placePiece(new Pawn(Color.BLACK, null), new Position(1, col));
            board.placePiece(new Pawn(Color.WHITE, null), new Position(6, col));
            board.placePiece(createPiece(backRank.charAt(col), Color.WHITE, null), new Position(7, col));
        }
        return board;
    }

    public static Piece createPiece(char symbol, Color color, Position pos)
    {
        switch (symbol)
        {
            case 'P':
                return new Pawn(color, pos);
            case 'N':
                return new Knight(color, pos);
            case 'B':
                return new Bishop(color, pos);
            case 'R':
                return new Rook(color, pos);
            case 'Q':
                return new Queen(color, pos);
            case 'K':
                return new King(color, pos);
            default:
                throw new IllegalArgumentException("Unknown piece: " + symbol);
        }
    }

    public Piece getPiece(Position pos)
    {
        return grid[pos.getRow()][pos.getCol()];
    }

    public void placePiece(Piece piece, Position pos)
    {
        grid[pos.getRow()][pos.getCol()] = piece;
        piece.setPosition(pos);
    }

    public void removePiece(Position pos)
    {
        grid[pos.getRow()][pos.getCol()] = null;
    }

    public Position getEnPassantTarget()
    {
        return enPassantTarget;
    }

    public void setEnPassantTarget(Position pos)
    {
        enPassantTarget = pos;
    }

    public List<Piece> getPieces(Color color)
    {
        List<Piece> pieces = new ArrayList<>();
        for (int row = 0; row < 8; row++)
        {
            for (int col = 0; col < 8; col++)
            {
                Piece p = grid[row][col];
                if (p != null && p.getColor() == color)
                {
                    pieces.add(p);
                }
            }
        }
        return pieces;
    }

    public void applyMove(Move move)
    {
        Position from = move.getFrom();
        Position to = move.getTo();
        Piece piece = getPiece(from);

        if (move.getType() == MoveType.EN_PASSANT)
        {
            removePiece(new Position(from.getRow(), to.getCol()));
        }
        removePiece(from);
        placePiece(piece, to);
        piece.setHasMoved(true);

        if (move.getType() == MoveType.CASTLE)
        {
            int row = from.getRow();
            int rookFrom = to.getCol() > from.getCol() ? 7 : 0;
            int rookTo = to.getCol() > from.getCol() ? 5 : 3;
            Piece rook = getPiece(new Position(row, rookFrom));
            removePiece(new Position(row, rookFrom));
            placePiece(rook, new Position(row, rookTo));
            rook.setHasMoved(true);
        }

        int lastRow = piece.getColor() == Color.WHITE ? 0 : 7;
        if (piece instanceof Pawn && to.getRow() == lastRow)
        {
            Piece queen = new Queen(piece.getColor(), to);
            queen.setHasMoved(true);
            placePiece(queen, to);
        }

        if (piece instanceof Pawn && from.getCol() == to.getCol() && Math.abs(to.getRow() - from.getRow()) == 2)
        {
            enPassantTarget = new Position((from.getRow() + to.getRow()) / 2, from.getCol());
        }
        else
        {
            enPassantTarget = null;
        }
    }

    public void swapPieces(Position a, Position b)
    {
        Piece first = getPiece(a);
        Piece second = getPiece(b);
        placePiece(first, b);
        placePiece(second, a);
        first.setHasMoved(true);
        second.setHasMoved(true);
        enPassantTarget = null;
    }

    public Board copy()
    {
        Board copy = new Board();
        for (int row = 0; row < 8; row++)
        {
            for (int col = 0; col < 8; col++)
            {
                Piece p = grid[row][col];
                if (p != null)
                {
                    copy.placePiece(p.copy(), new Position(row, col));
                }
            }
        }
        copy.enPassantTarget = enPassantTarget;
        return copy;
    }

    public Position findKing(Color color)
    {
        for (Piece p : getPieces(color))
        {
            if (p instanceof King)
            {
                return p.getPosition();
            }
        }
        return null;
    }

    // Is this square attacked by any piece of the given color?
    public boolean isAttacked(Position pos, Color attacker)
    {
        for (Piece p : getPieces(attacker))
        {
            if (p instanceof Pawn)
            {
                int dir = attacker == Color.WHITE ? -1 : 1;
                Position pp = p.getPosition();
                if (pos.getRow() == pp.getRow() + dir && Math.abs(pos.getCol() - pp.getCol()) == 1)
                {
                    return true;
                }
            }
            else
            {
                for (Move m : p.getCandidateMoves(this))
                {
                    if (m.getTo().equals(pos))
                    {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
