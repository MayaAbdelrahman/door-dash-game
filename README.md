# DoorDasH

A JavaFX board game where players race across a 10x10 grid, dodging monsters and using special cards to reach the exit before running out of energy.

## Gameplay

- Players move across a 100-cell board (positions 0–99) from a starting cell to the winning cell.
- Certain cells trigger effects when landed on:
  - **Monster cells** — encounter a monster (Dasher, Dynamo, MultiTasker, or Schemer), each with its own ability.
  - **Conveyor belts** — move you automatically.
  - **Contamination socks** — apply a slip penalty.
  - **Card cells** — draw a card (Shield, Swapper, Confusion, Energy Steal, or Start Over) that changes the state of play.
- Players manage an energy resource; running out of energy or getting stopped by a monster can end the game.
- Power-ups can be activated at a cost, and reaching the final cell with energy remaining wins the game.

Board layout, monster stats, and card data are configured via `cells.csv`, `monsters.csv`, and `cards.csv`, and loaded by `DataLoader` at runtime.

## Project structure

```
DoorDash/
├── src/game/
│   ├── engine/          # Core game logic (board, cells, cards, monsters, exceptions)
│   ├── gui/              # JavaFX UI (MainGUI, GameView, GameController, GameModel, etc.)
│   └── tests/            # JUnit test suites
├── cards.csv
├── cells.csv
├── monsters.csv
├── .classpath / .project # Eclipse project files
└── .gitignore
```

## Requirements

- Java SE 8 (JDK 1.8) or later
- [JavaFX SDK](https://openjfx.io/) (not bundled with modern JDKs — you'll need to download it separately and add it to your build/run path)
- JUnit 4 (only needed to run the test suite)

## Running it

### From Eclipse
1. Import the project: `File → Import → Existing Projects into Workspace`, select the `DoorDash` folder.
2. Add the JavaFX SDK to your project's build path / VM arguments (Eclipse needs `--module-path` and `--add-modules` pointing at your JavaFX `lib` folder).
3. Run `game.gui.MainGUI` as a Java Application.

### From the command line
```bash
javac -d bin --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -cp src $(find src -name "*.java")
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -cp bin game.gui.MainGUI
```

## Running tests

The `game.tests` package contains JUnit 4 test suites (`Milestone2PublicTests`, `Milestone2PrivateTests`) covering the game engine. Run them from Eclipse's built-in JUnit runner, or via command line with JUnit 4 and Hamcrest on the classpath.

## Notes

- `bin/` (compiled `.class` files) is intentionally excluded from version control — see `.gitignore`. Rebuild locally after cloning.
