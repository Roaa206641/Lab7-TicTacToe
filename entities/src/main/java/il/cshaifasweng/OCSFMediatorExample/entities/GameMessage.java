package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class GameMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private String type;        // "WAITING", "START", "MOVE", "UPDATE", "GAME_OVER", "OPPONENT_LEFT"
    private int row;
    private int col;
    private char symbol;        // 'X' or 'O'
    private char currentTurn;   // 'X' or 'O'
    private char[][] board;     // 3x3 board
    private String message;     // Status text to display on screen

    public GameMessage(String type, String message) {
        this.type = type;
        this.message = message;
    }

    public GameMessage(String type, int row, int col) {
        this.type = type;
        this.row = row;
        this.col = col;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }

    public int getCol() { return col; }
    public void setCol(int col) { this.col = col; }

    public char getSymbol() { return symbol; }
    public void setSymbol(char symbol) { this.symbol = symbol; }

    public char getCurrentTurn() { return currentTurn; }
    public void setCurrentTurn(char currentTurn) { this.currentTurn = currentTurn; }

    public char[][] getBoard() { return board; }
    public void setBoard(char[][] board) { this.board = board; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}