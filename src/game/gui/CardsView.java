package game.gui;

import game.engine.Board;
import game.engine.cards.Card;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.ArrayList;

public class CardsView {
    private MainGUI mainGUI;

    public CardsView(MainGUI mainGUI) {
        this.mainGUI = mainGUI;
    }

    public VBox build() {
        Label title = new Label("Cards Loaded for This Game");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label subtitle = new Label(
            "25 shuffled cards are ready. They will be drawn when you land on Card Cells.");
        subtitle.setWrapText(true);

        ArrayList<Card> cards = Board.getCards();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            sb.append(i + 1)
              .append(". [").append(c.isLucky() ? "LUCKY  " : "UNLUCKY").append("] ")
              .append(c.getName()).append("\n")
              .append("   ").append(c.getDescription()).append("\n\n");
        }

        TextArea cardArea = new TextArea(sb.toString());
        cardArea.setEditable(false);
        cardArea.setWrapText(true);
        VBox.setVgrow(cardArea, Priority.ALWAYS);

        Button continueBtn = new Button("Continue to Game →");
        continueBtn.setStyle("-fx-font-size: 14px;");
        continueBtn.setOnAction(e -> mainGUI.showGame());

        VBox layout = new VBox(10, title, subtitle, cardArea, continueBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 20;");
        VBox.setVgrow(layout, Priority.ALWAYS);
        return layout;
    }
}
