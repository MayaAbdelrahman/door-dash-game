package game.gui;

import game.engine.Board;
import game.engine.cards.Card;
import game.engine.cells.*;
import game.engine.exceptions.*;
import game.engine.monsters.*;
import java.util.*;

public class GameController {
    private GameModel model;
    private MainGUI   mainGUI;

    public GameController(GameModel model, MainGUI mainGUI) {
        this.model   = model;
        this.mainGUI = mainGUI;
    }

    public MainGUI getMainGUI() { return mainGUI; }

    public void handlePowerup(GameView view) {
        Monster cur  = model.getCurrent();
        String  type = getMonsterType(cur);
        try {
            model.usePowerup();
            String effect;
            switch (type) {
            case "Dynamo":
                Monster dOpp = cur == model.getPlayer() ? model.getOpponent() : model.getPlayer();
                effect = "Opponent FROZEN for 1 turn! (" + dOpp.getName() + " skips next turn)"; break;
            case "Dasher":
                effect = "MOMENTUM RUSH activated! " + ((Dasher) cur).getMomentumTurns() + " turns of 3x speed remaining!"; break;
            case "MultiTasker":
                effect = "FOCUS MODE activated! " + ((MultiTasker) cur).getNormalSpeedTurns() + " turns of normal speed remaining!"; break;
            case "Schemer":
                effect = "CHAIN ATTACK — stole energy from all enemies!"; break;
                default:            effect = "Powerup activated!";
            }
            view.setStatus("Powerup used by " + cur.getName() + " [" + type + "]: " + effect);
            view.refresh();
        } catch (OutOfEnergyException ex) {
            mainGUI.popup("Not Enough Energy", "Not enough energy: " + ex.getMessage());
            view.setStatus("Not enough energy: " + ex.getMessage());
        } catch (GameActionException ex) {
            mainGUI.popup("Action Error", "Action error: " + ex.getMessage());
            view.setStatus("Action error: " + ex.getMessage());
        }
    }

    public void handleRoll(GameView view) {
        Monster cur            = model.getCurrent();
        Monster opp            = cur == model.getPlayer() ? model.getOpponent() : model.getPlayer();
        boolean wasFrozen      = cur.isFrozen();
        int     posBefore      = cur.getPosition();
        int     deckBefore     = Board.getCards().size();
        int     energyBefore   = cur.getEnergy();
        int     oppEnergyBefore = opp.getEnergy();
        boolean curShieldBefore = cur.isShielded();
        boolean oppShieldBefore = opp.isShielded();

        Map<Monster, Integer> stationedEnergyBefore = new HashMap<>();
        Map<Monster, Boolean>  stationedShieldBefore = new HashMap<>();
        for (Monster sm : Board.getStationedMonsters()) {
            stationedEnergyBefore.put(sm, sm.getEnergy());
            stationedShieldBefore.put(sm, sm.isShielded());
        }
        Card topCard = Board.getCards().isEmpty() ? null : Board.getCards().get(0);

        try {
            model.playTurn();
            
        } catch (InvalidMoveException ex) {
            mainGUI.popup("Invalid Move", ex.getMessage());
            view.setStatus("Invalid move: " + ex.getMessage());
            view.refresh();
            return;
        }

        Monster moved    = cur == model.getPlayer() ? model.getPlayer() : model.getOpponent();
        int     posAfter = moved.getPosition();
        int     steps    = (posAfter - posBefore + 100) % 100;

        StringBuilder msg = new StringBuilder();

        if (wasFrozen) {
            msg.append("FROZEN! ").append(cur.getName()).append("'s turn was SKIPPED.");
        } else {
            Cell   landed   = model.getBoard().getBoardCells()[posAfter / 10][posAfter % 10];
            String cellType = "Normal Cell";
            if      (landed instanceof CardCell)          cellType = "Card Cell";
            else if (landed instanceof MonsterCell)       cellType = "Monster Cell";
            else if (landed instanceof DoorCell)          cellType = "Door Cell";
            else if (landed instanceof ConveyorBelt)      cellType = "Conveyor Belt";
            else if (landed instanceof ContaminationSock) cellType = "Contamination Sock";

            msg.append("Rolled: +").append(steps)
               .append(" -> landed on cell ").append(posAfter)
               .append(" (").append(cellType).append(").");

            int eChg = moved.getEnergy() - energyBefore;
            if      (eChg > 0) msg.append("\nCell effect: +").append(eChg).append(" energy.");
            else if (eChg < 0) msg.append("\nCell effect: ").append(eChg).append(" energy.");

            
            if (Board.getCards().size() < deckBefore && topCard != null) {
                msg.append("\nCard drawn: [").append(topCard.getName())
                   .append("] - ").append(topCard.getDescription());

                // Show what actually happened
                int posAfterCard = moved.getPosition();
                if (posAfterCard != posAfter)
                    msg.append("\n-> Position changed to cell ").append(posAfterCard).append("!");

                int energyAfterCard = moved.getEnergy() - energyBefore;
                int oppEnergyAfterCard = opp.getEnergy() - oppEnergyBefore;
                if (energyAfterCard > 0)
                    msg.append("\n-> ").append(moved.getName()).append(" gained ").append(energyAfterCard).append(" energy!");
                else if (energyAfterCard < 0)
                    msg.append("\n-> ").append(moved.getName()).append(" lost ").append(Math.abs(energyAfterCard)).append(" energy!");
                if (oppEnergyAfterCard > 0)
                    msg.append("\n-> ").append(opp.getName()).append(" gained ").append(oppEnergyAfterCard).append(" energy!");
                else if (oppEnergyAfterCard < 0)
                    msg.append("\n-> ").append(opp.getName()).append(" lost ").append(Math.abs(oppEnergyAfterCard)).append(" energy!");
            }
            
            int oppChg = opp.getEnergy() - oppEnergyBefore;
            if      (oppChg > 0) msg.append("\n").append(opp.getName()).append(" energy: +").append(oppChg);
            else if (oppChg < 0) msg.append("\n").append(opp.getName()).append(" energy: ").append(oppChg);

            for (Monster sm : Board.getStationedMonsters()) {
                int d = sm.getEnergy() - stationedEnergyBefore.get(sm);
                if      (d > 0) msg.append("\n").append(sm.getName()).append(" energy: +").append(d);
                else if (d < 0) msg.append("\n").append(sm.getName()).append(" energy: ").append(d);
            }

            if (curShieldBefore && !moved.isShielded())
                msg.append("\n").append(moved.getName()).append("'s shield blocked an energy loss!");
            if (oppShieldBefore && !opp.isShielded())
                msg.append("\n").append(opp.getName()).append("'s shield blocked an energy loss!");
            for (Monster sm : Board.getStationedMonsters())
                if (stationedShieldBefore.get(sm) && !sm.isShielded())
                    msg.append("\n").append(sm.getName()).append("'s shield blocked an energy loss!");

            if (moved.isConfused())
                msg.append("\n⚠ ").append(moved.getName()).append(" is ROLE-CONFUSED! Acting as: ").append(moved.getRole());
            if (opp.isConfused())
                msg.append("\n⚠ ").append(opp.getName()).append(" is ROLE-CONFUSED! Acting as: ").append(opp.getRole());
        }

        view.setStatus(msg.toString());
        view.refresh();

        if (model.getWinner() != null)
            mainGUI.showGameOver(model.getWinner());
    }

    public String getMonsterType(Monster m) {
        if (m instanceof Dynamo)      return "Dynamo";
        if (m instanceof Dasher)      return "Dasher";
        if (m instanceof MultiTasker) return "MultiTasker";
        if (m instanceof Schemer)     return "Schemer";
        return "?";
    }
 // ... your existing code ...

    public void handleCheatWin(GameView view) {
        Monster cur = model.getCurrent();
        // Move the current monster directly to the winning cell (99)
        cur.setPosition(99);
        
        view.setStatus("CHEAT CODE: Moved " + cur.getName() + " directly to cell 99!");
        view.refresh();

        // Check if this move triggered the game over screen
        if (model.getWinner() != null) {
            mainGUI.showGameOver(model.getWinner());
        } else {
            mainGUI.popup("Cheat Activated", cur.getName() + " moved to cell 99.");
        }
    }

    public void handleCheatEnergy(GameView view) {
        Monster cur = model.getCurrent();
        
        int boost = 500;
        cur.setEnergy(cur.getEnergy() + boost);
        
        view.setStatus("CHEAT CODE: Gave " + cur.getName() + " +" + boost + " energy!");
        view.refresh();
    }
} 