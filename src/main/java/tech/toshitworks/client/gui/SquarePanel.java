package tech.toshitworks.client.gui;

import tech.toshitworks.common.ChessPiece;

import javax.swing.*;
import java.awt.*;

public class SquarePanel extends JPanel {

    private static final Color LIGHT_SQUARE   = new Color(240, 217, 181);
    private static final Color DARK_SQUARE    = new Color(181, 136, 99);
    private static final Color SELECTED       = new Color(106, 168, 79, 180);
    private static final Color LEGAL_MOVE     = new Color(106, 168, 79, 100);
    private static final Color LAST_MOVE      = new Color(205, 210, 106, 160);
    private static final Color CHECK_COLOR    = new Color(220, 50, 50, 180);

    private final int row, col;
    private ChessPiece piece;
    private boolean isSelected   = false;
    private boolean isLegalMove  = false;
    private boolean isLastMove   = false;
    private boolean isInCheck    = false;

    public SquarePanel(int row, int col) {
        this.row = row;
        this.col = col;
        setPreferredSize(new Dimension(80, 80));
        setLayout(new BorderLayout());
    }

    public void setPiece(ChessPiece piece)    { this.piece       = piece; }
    public void setSelected(boolean v)        { this.isSelected  = v;    }
    public void setLegalMove(boolean v)       { this.isLegalMove = v;    }
    public void setLastMove(boolean v)        { this.isLastMove  = v;    }
    public void setInCheck(boolean v)         { this.isInCheck   = v;    }
    public int  getRow()                      { return row;               }
    public int  getCol()                      { return col;               }
    public ChessPiece getPiece()              { return piece;             }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Base square color
        Color base = ((row + col) % 2 == 0) ? LIGHT_SQUARE : DARK_SQUARE;
        g2.setColor(base);
        g2.fillRect(0, 0, w, h);

        // Overlays
        if (isLastMove) {
            g2.setColor(LAST_MOVE);
            g2.fillRect(0, 0, w, h);
        }
        if (isInCheck) {
            g2.setColor(CHECK_COLOR);
            g2.fillRect(0, 0, w, h);
        }
        if (isSelected) {
            g2.setColor(SELECTED);
            g2.fillRect(0, 0, w, h);
        }
        if (isLegalMove) {
            if (piece == null || piece == ChessPiece.EMPTY) {
                // Draw dot for empty squares
                g2.setColor(LEGAL_MOVE);
                int d = w / 3;
                g2.fillOval((w - d) / 2, (h - d) / 2, d, d);
            } else {
                // Draw ring for capture squares
                g2.setColor(LEGAL_MOVE);
                g2.setStroke(new BasicStroke(5));
                g2.drawOval(4, 4, w - 8, h - 8);
            }
        }

        // Draw piece
        if (piece != null && piece != ChessPiece.EMPTY) {
            String symbol = getPieceSymbol(piece);
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(symbol)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();

            // Shadow
            g2.setColor(new Color(0, 0, 0, 60));
            g2.drawString(symbol, x + 2, y + 2);

            // Piece
            g2.setColor(Color.BLACK);
            g2.drawString(symbol, x, y);
        }

        // Coordinate labels (a-h, 1-8)
        g2.setFont(new Font("Arial", Font.BOLD, 11));
        if (col == 0) {
            g2.setColor(((row + col) % 2 == 0) ? DARK_SQUARE : LIGHT_SQUARE);
            g2.drawString(String.valueOf(8 - row), 3, 14);
        }
        if (row == 7) {
            g2.setColor(((row + col) % 2 == 0) ? DARK_SQUARE : LIGHT_SQUARE);
            String letter = String.valueOf((char)('a' + col));
            g2.drawString(letter, w - 12, h - 3);
        }
    }

    private String getPieceSymbol(ChessPiece piece) {
        return switch (piece) {
            case WHITE_KING   -> "♔";
            case WHITE_QUEEN  -> "♕";
            case WHITE_ROOK   -> "♖";
            case WHITE_BISHOP -> "♗";
            case WHITE_KNIGHT -> "♘";
            case WHITE_PAWN   -> "♙";
            case BLACK_KING   -> "♚";
            case BLACK_QUEEN  -> "♛";
            case BLACK_ROOK   -> "♜";
            case BLACK_BISHOP -> "♝";
            case BLACK_KNIGHT -> "♞";
            case BLACK_PAWN   -> "♟";
            default           -> "";
        };
    }
}
