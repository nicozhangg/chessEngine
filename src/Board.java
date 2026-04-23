public class Board {

    // ── Índices de piezas ──────────────────────────────────────────────────────
    public static final int WHITE = 0;
    public static final int BLACK = 1;

    public static final int PAWN   = 0;
    public static final int KNIGHT = 1;
    public static final int BISHOP = 2;
    public static final int ROOK   = 3;
    public static final int QUEEN  = 4;
    public static final int KING   = 5;

    // ── 12 bitboards: [color][pieza] ──────────────────────────────────────────
    // Bit N = casilla N (0=a1, 7=h1, 8=a2, ..., 63=h8)
    public long[][] pieces = new long[2][6];

    // ── Estado extra ──────────────────────────────────────────────────────────
    public int  sideToMove     = WHITE;
    public int  enPassantSq    = -1;   // -1 = no hay en passant
    public int  castlingRights = 0b1111; // KQkq: bit3=K, bit2=Q, bit1=k, bit0=q

    // ── Constantes de casillas ────────────────────────────────────────────────
    public static final int A1=0,  B1=1,  C1=2,  D1=3,  E1=4,  F1=5,  G1=6,  H1=7;
    public static final int A8=56, B8=57, C8=58, D8=59, E8=60, F8=61, G8=62, H8=63;

    // ── Máscaras de columnas ──────────────────────────────────────────────────
    public static final long FILE_A = 0x0101010101010101L;
    public static final long FILE_H = 0x8080808080808080L;

    // ── Máscaras de filas ─────────────────────────────────────────────────────
    public static final long RANK_1 = 0x00000000000000FFL;
    public static final long RANK_8 = 0xFF00000000000000L;

    // ── Constructor: posición inicial ─────────────────────────────────────────
    public Board() {
        setStartPosition();
    }

    public void setStartPosition() {
        // Peones
        pieces[WHITE][PAWN]   = 0x000000000000FF00L; // fila 2
        pieces[BLACK][PAWN]   = 0x00FF000000000000L; // fila 7

        // Caballos
        pieces[WHITE][KNIGHT] = 0x0000000000000042L; // b1, g1
        pieces[BLACK][KNIGHT] = 0x4200000000000000L; // b8, g8

        // Alfiles
        pieces[WHITE][BISHOP] = 0x0000000000000024L; // c1, f1
        pieces[BLACK][BISHOP] = 0x2400000000000000L; // c8, f8

        // Torres
        pieces[WHITE][ROOK]   = 0x0000000000000081L; // a1, h1
        pieces[BLACK][ROOK]   = 0x8100000000000000L; // a8, h8

        // Reinas
        pieces[WHITE][QUEEN]  = 0x0000000000000008L; // d1
        pieces[BLACK][QUEEN]  = 0x0800000000000000L; // d8

        // Reyes
        pieces[WHITE][KING]   = 0x0000000000000010L; // e1
        pieces[BLACK][KING]   = 0x1000000000000000L; // e8

        sideToMove     = WHITE;
        enPassantSq    = -1;
        castlingRights = 0b1111;
    }

    // ── Helpers de bitboard ───────────────────────────────────────────────────

    /** Todas las piezas de un color. */
    public long occupancy(int color) {
        long bb = 0;
        for (int p = 0; p < 6; p++) bb |= pieces[color][p];
        return bb;
    }

    /** Todas las piezas en el tablero. */
    public long allOccupancy() {
        return occupancy(WHITE) | occupancy(BLACK);
    }

    /** Bit de una casilla como long. */
    public static long sq(int index) {
        return 1L << index;
    }

    // ── Visualización ─────────────────────────────────────────────────────────
    public void printBoard() {
        char[] symbols = { 'P', 'N', 'B', 'R', 'Q', 'K' };

        System.out.println("  +---+---+---+---+---+---+---+---+");
        for (int rank = 7; rank >= 0; rank--) {
            System.out.print((rank + 1) + " |");
            for (int file = 0; file < 8; file++) {
                int sq = rank * 8 + file;
                long bit = 1L << sq;
                char c = '.';
                outer:
                for (int color = 0; color < 2; color++) {
                    for (int piece = 0; piece < 6; piece++) {
                        if ((pieces[color][piece] & bit) != 0) {
                            c = symbols[piece];
                            if (color == BLACK) c = Character.toLowerCase(c);
                            break outer;
                        }
                    }
                }
                System.out.print(" " + c + " |");
            }
            System.out.println();
            System.out.println("  +---+---+---+---+---+---+---+---+");
        }
        System.out.println("    a   b   c   d   e   f   g   h");
        System.out.println("Turno: " + (sideToMove == WHITE ? "Blancas" : "Negras"));
    }

    // ── Main de prueba ────────────────────────────────────────────────────────
    public static void main(String[] args) {
        Board board = new Board();
        board.printBoard();
    }
}
