package game.gui;

import game.engine.monsters.Monster;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainGUI extends Application {

    private BorderPane     root       = new BorderPane();
    private GameModel      model      = new GameModel();
    private GameController controller;

   
    @Override
    public void start(Stage stage) {
        controller = new GameController(model, this);
        
        // Change from automatic maximized layout to a standard stable resolution
        Scene scene = new Scene(root, 1100, 800); 
        stage.setScene(scene);
        stage.setTitle("DoorDasH");
        
        // Ensure it doesn't default force full-screen utility scaling
        stage.setMaximized(false); 
        stage.setResizable(true);
        
        stage.show();
        showStart();
    }
    public void showStart()             { root.setTop(null); root.setBottom(null); root.setCenter(new StartView(model, controller).build()); }
    public void showCards()             { root.setTop(null); root.setBottom(null); root.setCenter(new CardsView(this).build()); }
    public void showGame()              { root.setTop(null); root.setBottom(null); root.setCenter(new GameView(model, controller).build()); }
    public void showGameOver(Monster w) { root.setTop(null); root.setBottom(null); root.setCenter(new GameOverView(w, model, this).build()); }

    public void popup(String title, String msg) {
        Stage d = new Stage();
        d.setTitle(title);
        Label lbl = new Label(msg);
        lbl.setWrapText(true);
        lbl.setStyle("-fx-font-size: 13px; -fx-padding: 10;");
        Button ok = new Button("OK");
        ok.setOnAction(e -> d.close());
        VBox box = new VBox(12, lbl, ok);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-padding: 20; -fx-background-color: #FFF8E1;");
        d.setScene(new Scene(box, 420, 160));
        d.setResizable(false);
        d.showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}
