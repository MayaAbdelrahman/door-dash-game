package game.gui;

import game.engine.monsters.*;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class GameOverView {
    private Monster   winner;
    private GameModel model;
    private MainGUI   mainGUI;

    public GameOverView(Monster winner, GameModel model, MainGUI mainGUI) {
        this.winner  = winner;
        this.model   = model;
        this.mainGUI = mainGUI;
    }

    public VBox build() {
        boolean won   = winner == model.getPlayer();
        Monster loser = won ? model.getOpponent() : model.getPlayer();

        Label titleLbl = new Label(won ? "🏆 YOU WIN!" : "💀 YOU LOSE!");
        titleLbl.setStyle("-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: "
            + (won ? "green" : "red") + ";");

        Label winnerLbl = new Label(
            winner.getName()
            + " [" + getType(winner) + " / " + winner.getOriginalRole() + "]"
            + " wins with " + winner.getEnergy() + " energy!");
        winnerLbl.setStyle("-fx-font-size: 22px;");

        Label loserLbl = new Label(
            loser.getName()
            + " [" + getType(loser) + " / " + loser.getOriginalRole() + "]"
            + " finished with " + loser.getEnergy() + " energy.");
        loserLbl.setStyle("-fx-font-size: 18px; -fx-text-fill: gray;");

        Button restartBtn = new Button("Play Again");
        restartBtn.setStyle("-fx-font-size: 16px;");
        restartBtn.setOnAction(e -> mainGUI.showStart());

        VBox layout = new VBox(20, titleLbl, winnerLbl, loserLbl, restartBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 40; -fx-background-color: #F0F0F0;");
        return layout;
    }

    private String getType(Monster m) {
        if (m instanceof Dynamo)      return "Dynamo";
        if (m instanceof Dasher)      return "Dasher";
        if (m instanceof MultiTasker) return "MultiTasker";
        if (m instanceof Schemer)     return "Schemer";
        return "?";
    }
}