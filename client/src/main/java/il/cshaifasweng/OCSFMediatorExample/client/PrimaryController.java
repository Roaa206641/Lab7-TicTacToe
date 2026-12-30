package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;

public class PrimaryController {

	@FXML
	private Label statusLabel;

	@FXML
	private GridPane boardGrid;

	private Button[][] buttons = new Button[3][3];
	private char mySymbol = ' ';
	private char currentTurn = ' ';
	private boolean gameActive = false;

	@FXML
	public void initialize() {
		EventBus.getDefault().register(this);

		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 3; c++) {
				Button btn = new Button("");
				btn.setPrefSize(100, 100);
				btn.setStyle("-fx-font-size: 36px; -fx-font-weight: bold;");
				final int row = r;
				final int col = c;
				btn.setOnAction(e -> handleCellClick(row, col));
				buttons[r][c] = btn;
				boardGrid.add(btn, c, r);
			}
		}
	}

	private void handleCellClick(int row, int col) {
		if (!gameActive || mySymbol != currentTurn || !buttons[row][col].getText().isEmpty()) {
			return;
		}
		try {
			SimpleClient.getClient().sendToServer(new GameMessage("MOVE", row, col));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@Subscribe
	public void onGameEvent(GameEvent event) {
		GameMessage msg = event.getGameMessage();
		Platform.runLater(() -> {
			statusLabel.setText(msg.getMessage());

			if (msg.getBoard() != null) {
				char[][] board = msg.getBoard();
				for (int r = 0; r < 3; r++) {
					for (int c = 0; c < 3; c++) {
						buttons[r][c].setText(board[r][c] == ' ' ? "" : String.valueOf(board[r][c]));
					}
				}
			}

			switch (msg.getType()) {
				case "WAITING":
					gameActive = false;
					break;
				case "START":
					mySymbol = msg.getSymbol();
					currentTurn = msg.getCurrentTurn();
					gameActive = true;
					break;
				case "UPDATE":
					currentTurn = msg.getCurrentTurn();
					gameActive = true;
					break;
				case "GAME_OVER":
				case "OPPONENT_LEFT":
					gameActive = false;
					break;
			}
		});
	}
}