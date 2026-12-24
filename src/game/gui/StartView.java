package game.gui;

import game.engine.Role;
import game.engine.exceptions.InvalidCSVFormat;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.io.IOException;

public class StartView {
    private GameModel      model;
    private GameController controller;

    public StartView(GameModel model, GameController controller) {
        this.model      = model;
        this.controller = controller;
    }

    public VBox build() {
        Label title = new Label("DoorDasH Game");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TextArea instructions = new TextArea(
            "HOW TO PLAY:\n" +
            "- 100 cells (0-99). Both monsters start at cell 0 with their starting energy.\n" +
            "- Roll dice each turn to move forward.\n" +
            "- You may use your powerup BEFORE rolling (costs 500 energy).\n" +
            "- Reach cell 99 with 1000+ energy to win!\n\n" +
            "CELL TYPES:\n" +
            "- SCARER Door  (pink)   : boosts SCARER team energy\n" +
            "- LAUGHER Door (blue)   : boosts LAUGHER team energy\n" +
            "- Monster Cell (purple) : ally triggers powerup | enemy swaps energy\n" +
            "- Card Cell    (cyan)   : draw a card — name and effect shown immediately\n" +
            "- Conveyor Belt(green)  : move forward by shown steps\n" +
            "- Contam. Sock (yellow) : move back + lose 100 energy\n" +
            "- Normal Cell  (white)  : nothing happens\n\n" +
            "MONSTER TYPES:\n" +
            "- Dynamo      : powerup freezes opponent 1 turn; doubles energy gains\n" +
            "- Dasher      : powerup gives 3x speed for 3 turns; always moves 2x\n" +
            "- MultiTasker : powerup gives normal speed for 2 turns; always +200 energy bonus\n" +
            "- Schemer     : powerup steals energy from all enemies\n\n" +
            "25 shuffled cards are loaded at game start.\n" +
            "Win: land on cell 99 AND have at least 1000 energy."
        );
        instructions.setEditable(false);
        instructions.setWrapText(true);
        instructions.setPrefSize(600, 300);

        ToggleGroup group      = new ToggleGroup();
        RadioButton scarerBtn  = new RadioButton("SCARER");
        RadioButton laugherBtn = new RadioButton("LAUGHER");
        scarerBtn.setToggleGroup(group);
        laugherBtn.setToggleGroup(group);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        Button startBtn = new Button("Start Game");
        startBtn.setOnAction(e -> {
            RadioButton sel = (RadioButton) group.getSelectedToggle();
            if (sel == null) { errorLabel.setText("Please select a side!"); return; }
            Role role = sel.getText().equals("SCARER") ? Role.SCARER : Role.LAUGHER;
            try {
                model.initGame(role);
                controller.getMainGUI().showCards();
            } catch (InvalidCSVFormat ex) {
                errorLabel.setText("CSV error: " + ex.getMessage());
            } catch (IOException ex) {
                errorLabel.setText("File error: " + ex.getMessage());
            }
        });

        VBox layout = new VBox(12, title, instructions, scarerBtn, laugherBtn, startBtn, errorLabel);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 20;");
        return layout;
    }
}