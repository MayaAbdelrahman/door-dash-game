package game.gui;

import game.engine.*;
import game.engine.cards.Card;
import game.engine.exceptions.*;
import game.engine.monsters.*;
import java.io.IOException;

public class GameModel {
    private Game game;
    private int turnNumber = 0;

    public void initGame(Role role) throws IOException, InvalidCSVFormat {
        game = new Game(role);
        turnNumber = 0;
    }

    public Game    getGame()        { return game; }
    public int     getTurnNumber()  { return turnNumber; }
    public void    incrementTurn()  { turnNumber++; }
    public Monster getPlayer()      { return game.getPlayer(); }
    public Monster getOpponent()    { return game.getOpponent(); }
    public Monster getCurrent()     { return game.getCurrent(); }
    public Monster getWinner()      { return game.getWinner(); }
    public Board   getBoard()       { return game.getBoard(); }

    public void playTurn() throws InvalidMoveException {
        game.playTurn();
        turnNumber++;
    }

    public void usePowerup() throws OutOfEnergyException, GameActionException {
        game.usePowerup();
    }
}