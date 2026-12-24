package game.gui;

import game.engine.Board;
import game.engine.Role;
import game.engine.cells.*;
import game.engine.cells.Cell;
import game.engine.monsters.*;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class GameView {
    private GameModel      model;
    private GameController controller;

    private GridPane boardGrid    = new GridPane();
    private Label    statusLabel  = new Label("");
    private Label    turnLabel    = new Label();
    private Label    currentLabel = new Label();
    private Label    playerLabel  = new Label();
    private Label    oppLabel     = new Label();
    private Label    deckLabel    = new Label();

    public GameView(GameModel model, GameController controller) {
        this.model      = model;
        this.controller = controller;
    }

    public BorderPane build() {
        Button powerupBtn = new Button("Use Powerup (costs 500 energy)");
        Button rollBtn    = new Button("Roll Dice");
        powerupBtn.setOnAction(e -> controller.handlePowerup(this));
        rollBtn.setOnAction(e    -> controller.handleRoll(this));

        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #333;");
        statusLabel.setMinHeight(80);

        VBox infoBox = new VBox(4,
            turnLabel, currentLabel, playerLabel, oppLabel, deckLabel,
            statusLabel, powerupBtn, rollBtn
        );
        infoBox.setStyle("-fx-padding: 8; -fx-background-color: #EEEEEE;");

        BorderPane pane = new BorderPane();
        pane.setTop(infoBox);
        
        // SET THIS BACK TO boardGrid DIRECTLY (No ScrollPane)
        pane.setCenter(boardGrid); 

        // Listen for keyboard shortcut cheat codes (W and E)
        pane.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case W:
                    controller.handleCheatWin(this);
                    break;
                case E:
                    controller.handleCheatEnergy(this);
                    break;
                default:
                    break;
            }
        });

        // Ensure the pane can capture keyboard focus when clicked
        pane.setFocusTraversable(true);
        boardGrid.setOnMouseClicked(e -> pane.requestFocus());

        // Draw board AFTER pane is constructed so cell sizes are correct
        javafx.application.Platform.runLater(() -> refresh());

        return pane;
    }

    public void setStatus(String msg) { statusLabel.setText(msg); }

    public void refresh() { refreshLabels(); drawBoard(); }

    private void refreshLabels() {
        Monster p = model.getPlayer();
        Monster o = model.getOpponent();
        Monster c = model.getCurrent();

        turnLabel.setText("Turn: " + model.getTurnNumber());
        turnLabel.setStyle("-fx-font-weight: bold;");

        boolean myTurn = (c == p);
        currentLabel.setText("Current: " + (myTurn
            ? "YOUR TURN (" + p.getName() + ")"
            : "OPPONENT TURN (" + o.getName() + ")"));
        currentLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (myTurn ? "green" : "red") + ";");

        playerLabel.setText(monsterInfo(p, "YOU"));
        playerLabel.setStyle("-fx-font-size: 12px;"
            + (p.isConfused() ? " -fx-text-fill: orangered; -fx-font-weight: bold;" : ""));

        oppLabel.setText(monsterInfo(o, "OPP"));
        oppLabel.setStyle("-fx-font-size: 12px;"
            + (o.isConfused() ? " -fx-text-fill: orangered; -fx-font-weight: bold;" : ""));

        deckLabel.setText("Cards in deck: " + Board.getCards().size());
    }

    private String monsterInfo(Monster m, String tag) {
        String type = controller.getMonsterType(m);
        StringBuilder sb = new StringBuilder();
        sb.append(tag).append("  [").append(type).append("]");
        sb.append("  OrigRole: ").append(m.getOriginalRole());
        if (m.isConfused()) sb.append(" -> ").append(m.getRole()).append(" [CONFUSED]");
        sb.append(" | Cell: ").append(m.getPosition());
        sb.append(" | Energy: ").append(m.getEnergy());
        if (m.isFrozen())   sb.append(" | FROZEN");
        if (m.isShielded()) sb.append(" | SHIELDED");
        if (m.isConfused()) sb.append(" | CONFUSED(").append(m.getConfusionTurns()).append("t)");
        if (m instanceof Dasher && ((Dasher) m).getMomentumTurns() > 0)
            sb.append(" | MOMENTUM RUSH: ").append(((Dasher) m).getMomentumTurns()).append("t left");
        if (m instanceof MultiTasker && ((MultiTasker) m).getNormalSpeedTurns() > 0)
            sb.append(" | FOCUS MODE: ").append(((MultiTasker) m).getNormalSpeedTurns()).append("t left");
        return sb.toString();
    }

    private void drawBoard() {
        boardGrid.getChildren().clear();
        boardGrid.setHgap(0);
        boardGrid.setVgap(0);

        Cell[][]  cells  = model.getBoard().getBoardCells();
        Monster  player = model.getPlayer();
        Monster  opp    = model.getOpponent();

        // CHANGE THESE TWO VALUES HERE:
        double cellW   = 105.0; // Fits the width of the 1100px window perfectly
        double cellH   = 52.0;  // Shrunk slightly so all 10 rows fit the 800px height cleanly

        for (int i = 0; i < 100; i++) {
            int row = i / 10;
            int col = i % 10;
            if (row % 2 == 1) col = 9 - col;

            Cell   cell = cells[row][col];
            String bg   = "white";
            String text = "";

            if (cell instanceof CardCell) {
                bg   = "#9FC5E8";
                text = "CARD";
            } else if (cell instanceof MonsterCell) {
                bg = "#B4A7D6";
                Monster m = ((MonsterCell) cell).getCellMonster();
                text = "[" + controller.getMonsterType(m) + "]"
                     + "\n" + m.getName()
                     + "\n" + m.getOriginalRole()
                     + (m.isConfused() ? "->" + m.getRole() : "")
                     + "\nE:" + m.getEnergy();
            } else if (cell instanceof DoorCell) {
                DoorCell dc = (DoorCell) cell;
                if (dc.isActivated()) {
                    bg   = "#CCCCCC";
                    text = (dc.getRole() == Role.SCARER ? "SCR" : "LGH") + "\nEXHAUSTED";
                } else {
                    bg   = dc.getRole() == Role.SCARER ? "#F4CCCC" : "#CFE2F3";
                    text = (dc.getRole() == Role.SCARER ? "SCR" : "LGH") + "\nE:" + dc.getEnergy();
                }
            } else if (cell instanceof ConveyorBelt) {
                bg   = "#B6D7A8";
                text = "BELT\n+" + ((ConveyorBelt) cell).getEffect();
            } else if (cell instanceof ContaminationSock) {
                bg   = "#FFF2CC";
                text = "SOCK\n" + ((ContaminationSock) cell).getEffect() + "\n-100E";
            }

            boolean pHere = player.getPosition() == i;
            boolean oHere = opp.getPosition()    == i;
            
            if (pHere) text += "\n>" + (player.isConfused()
                ? "YOU⚠[" + player.getRole() + "]" : "YOU[" + player.getRole() + "]");
            if (oHere) text += "\n>" + (opp.isConfused()
                ? "OPP⚠[" + opp.getRole() + "]" : "OPP[" + opp.getRole() + "]");
            
            String borderColor;
            String borderWidth;
            if (pHere && oHere) {
                borderColor = "gold";
                borderWidth = "3";
            } else if (pHere) {
                borderColor = player.isConfused() ? "orangered" : "green";
                borderWidth = "2";
            } else if (oHere) {
                borderColor = opp.isConfused() ? "orangered" : "red";
                borderWidth = "2";
            } else {
                borderColor = "black";
                borderWidth = "1";
            }

            Label lbl = new Label(i + "\n" + text.trim());
            lbl.setMinSize(cellW, cellH);
            lbl.setMaxSize(cellW, cellH);
            lbl.setAlignment(Pos.TOP_CENTER);
            lbl.setWrapText(true);
            lbl.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: " + borderWidth + ";" +
                "-fx-font-size: 10px;" +
                "-fx-alignment: center;"
            );

            boardGrid.add(lbl, col, row);
        }
    }
}