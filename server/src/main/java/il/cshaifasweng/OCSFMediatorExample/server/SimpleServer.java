package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

import java.io.IOException;
import java.util.Random;

public class SimpleServer extends AbstractServer {

	private ConnectionToClient player1 = null;
	private ConnectionToClient player2 = null;
	private char symbol1;
	private char symbol2;
	private char currentTurn;
	private char[][] board = new char[3][3];
	private boolean gameActive = false;

	public SimpleServer(int port) {
		super(port);
		resetBoard();
	}

	private void resetBoard() {
		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 3; c++) {
				board[r][c] = ' ';
			}
		}
	}

	private char[][] copyBoard() {
		char[][] copy = new char[3][3];
		for (int r = 0; r < 3; r++) {
			System.arraycopy(board[r], 0, copy[r], 0, 3);
		}
		return copy;
	}

	@Override
	protected synchronized void clientConnected(ConnectionToClient client) {
		System.out.println("Client connected: " + client);
		if (player1 == null) {
			player1 = client;
			sendSafely(player1, new GameMessage("WAITING", "Waiting for opponent to connect..."));
		} else if (player2 == null) {
			player2 = client;
			startGame();
		}
	}

	private void startGame() {
		resetBoard();
		Random rand = new Random();
		if (rand.nextBoolean()) {
			symbol1 = 'X';
			symbol2 = 'O';
		} else {
			symbol1 = 'O';
			symbol2 = 'X';
		}
		currentTurn = rand.nextBoolean() ? 'X' : 'O';
		gameActive = true;

		GameMessage msg1 = new GameMessage("START",
				currentTurn == symbol1 ? "Game started! Your turn (" + symbol1 + ")" : "Game started! Opponent's turn");
		msg1.setSymbol(symbol1);
		msg1.setCurrentTurn(currentTurn);
		msg1.setBoard(copyBoard());

		GameMessage msg2 = new GameMessage("START",
				currentTurn == symbol2 ? "Game started! Your turn (" + symbol2 + ")" : "Game started! Opponent's turn");
		msg2.setSymbol(symbol2);
		msg2.setCurrentTurn(currentTurn);
		msg2.setBoard(copyBoard());

		sendSafely(player1, msg1);
		sendSafely(player2, msg2);
	}

	@Override
	protected synchronized void handleMessageFromClient(Object msg, ConnectionToClient client) {
		if (!(msg instanceof GameMessage)) return;
		GameMessage incoming = (GameMessage) msg;

		if ("MOVE".equals(incoming.getType()) && gameActive) {
			char playerSymbol = (client == player1) ? symbol1 : symbol2;
			int r = incoming.getRow();
			int c = incoming.getCol();

			if (playerSymbol != currentTurn || r < 0 || r > 2 || c < 0 || c > 2 || board[r][c] != ' ') {
				return;
			}

			board[r][c] = playerSymbol;

			if (checkWin(playerSymbol)) {
				gameActive = false;
				broadcastGameOver(playerSymbol + " wins!");
			} else if (isBoardFull()) {
				gameActive = false;
				broadcastGameOver("It's a draw!");
			} else {
				currentTurn = (currentTurn == 'X') ? 'O' : 'X';
				broadcastUpdate();
			}
		}
	}

	private void broadcastUpdate() {
		GameMessage m1 = new GameMessage("UPDATE",
				currentTurn == symbol1 ? "Your turn (" + symbol1 + ")" : "Opponent's turn");
		m1.setSymbol(symbol1);
		m1.setCurrentTurn(currentTurn);
		m1.setBoard(copyBoard());

		GameMessage m2 = new GameMessage("UPDATE",
				currentTurn == symbol2 ? "Your turn (" + symbol2 + ")" : "Opponent's turn");
		m2.setSymbol(symbol2);
		m2.setCurrentTurn(currentTurn);
		m2.setBoard(copyBoard());

		sendSafely(player1, m1);
		sendSafely(player2, m2);
	}

	private void broadcastGameOver(String statusText) {
		GameMessage msg = new GameMessage("GAME_OVER", statusText);
		msg.setBoard(copyBoard());
		msg.setCurrentTurn(' ');
		sendSafely(player1, msg);
		sendSafely(player2, msg);
	}

	private boolean checkWin(char s) {
		for (int i = 0; i < 3; i++) {
			if (board[i][0] == s && board[i][1] == s && board[i][2] == s) return true;
			if (board[0][i] == s && board[1][i] == s && board[2][i] == s) return true;
		}
		return (board[0][0] == s && board[1][1] == s && board[2][2] == s)
				|| (board[0][2] == s && board[1][1] == s && board[2][0] == s);
	}

	private boolean isBoardFull() {
		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 3; c++) {
				if (board[r][c] == ' ') return false;
			}
		}
		return true;
	}

	@Override
	protected synchronized void clientDisconnected(ConnectionToClient client) {
		gameActive = false;
		if (client == player1) {
			player1 = null;
			if (player2 != null) {
				sendSafely(player2, new GameMessage("OPPONENT_LEFT", "Opponent disconnected."));
			}
		} else if (client == player2) {
			player2 = null;
			if (player1 != null) {
				sendSafely(player1, new GameMessage("OPPONENT_LEFT", "Opponent disconnected."));
			}
		}
	}

	private void sendSafely(ConnectionToClient client, GameMessage msg) {
		if (client == null) return;
		try {
			client.sendToClient(msg);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}