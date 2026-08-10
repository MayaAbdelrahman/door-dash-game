# DoorDasH

A two-player JavaFX board game built on a custom Java game engine. Two monsters — one **Scarer**, one **Laugher** — race across a 100-cell board, collecting energy and using power cards, with the goal of reaching their team's door with the most energy before their opponent does.

## Table of contents

- [Gameplay overview](#gameplay-overview)
- [Monsters](#monsters)
- [Cards](#cards)
- [Board cells](#board-cells)
- [Project structure](#project-structure)
- [Data files](#data-files)
- [Requirements](#requirements)
- [Running it](#running-it)
- [Running tests](#running-tests)
- [Known constants](#known-constants)

## Gameplay overview

- The board is a 10x10 grid (100 cells, indices 0–99). Each player's monster starts at position 0 and tries to reach position 99.
- Each side belongs to a **Role**: `SCARER` or `LAUGHER`. Role affects how doors, monster cells, and team-wide effects interact with a given monster.
- Every monster tracks: **energy** (its score/resource), **position**, and status flags — `frozen`, `shielded`, and `confusionTurns` (temporary role-swap).
- Landing on a special cell triggers that cell's `onLand()` effect — see [Board cells](#board-cells) below.
- A **shield** blocks the next negative energy effect a monster would take, then breaks.
- **Confusion** temporarily swaps two monsters' roles (and marks both confused) for a set number of turns; roles revert once confusion runs out.
- The `Game` class drives turns; `Board` owns cell layout, the stationed monsters, and the card deck (`Board.drawCard()`).

## Monsters

All monsters extend the abstract `Monster` class and implement `executePowerupEffect()`, triggered when a monster lands on a `MonsterCell` occupied by an ally of the same role.

| Monster | Powerup | Passive/override behavior |
|---|---|---|
| **Dasher** | Momentum Rush — 3x movement speed for the next 3 turns | Normally moves at 2x distance; while Momentum is active, moves at 3x instead |
| **Dynamo** | Freezes the opposing monster | Doubles the *change* in energy on every `setEnergy()` call — energy swings hit twice as hard |
| **MultiTasker** | Focus Mode — reverts to normal movement speed for 2 turns | Normally moves at half distance; gets a flat `MULTITASKER_BONUS` (+200) added to energy on every update |
| **Schemer** | Chain Attack — steals a fixed amount of energy from the opponent *and* every stationed monster on the board | Every `setEnergy()` call adds a flat `SCHEMER_STEAL` (+10) bonus |

Encountering an allied monster on a `MonsterCell` triggers its powerup. Encountering an opposing monster with less energy than yours transfers the energy difference from it to you (respecting shields).

## Cards

Drawn when a monster lands on a `CardCell`. All cards extend the abstract `Card` class (`name`, `description`, `rarity`, `lucky`) and implement `performAction(player, opponent)`.

| Card | Effect |
|---|---|
| **ShieldCard** | Grants the player a shield (blocks the next negative effect); removes the opponent's shield if they had one |
| **SwapperCard** | Swaps board positions with the opponent — only if the player is currently behind |
| **ConfusionCard** | Swaps both monsters' roles for a set duration and marks both as confused |
| **EnergyStealCard** | Steals energy from the opponent and gives it to the player (blocked entirely if the opponent is shielded) |
| **StartOverCard** | Sends either the player or the opponent back to the starting position, depending on whether the card is "lucky" |

## Board cells

All cells extend the base `Cell` class, which tracks occupancy and defines `onLand()`.

- **CardCell** — draws a card from the deck and applies its effect.
- **MonsterCell** — houses a stationary monster; triggers a powerup (ally) or an energy transfer (opponent) as described above.
- **DoorCell** — the win condition. Grants/removes energy based on role match, and propagates the effect to every stationed monster sharing that role. Only fires once per game (`activated` flag).
- **TransportCell** (abstract) — moves a landing monster by a fixed offset (`effect`).
  - **ConveyorBelt** — plain transport, no side effect.
  - **ContaminationSock** — transports *and* applies a flat `SLIP_PENALTY` (-100 energy).

## Project structure

```
DoorDash/
├── src/game/
│   ├── engine/
│   │   ├── Board.java, Game.java, Constants.java, Role.java
│   │   ├── cards/          # Card, ConfusionCard, EnergyStealCard, ShieldCard, StartOverCard, SwapperCard
│   │   ├── cells/          # Cell, CardCell, DoorCell, MonsterCell, TransportCell, ConveyorBelt, ContaminationSock
│   │   ├── monsters/       # Monster, Dasher, Dynamo, MultiTasker, Schemer
│   │   ├── dataloader/     # DataLoader — reads cards.csv / cells.csv / monsters.csv
│   │   └── exceptions/     # Custom checked exceptions (invalid moves, turns, CSV format, out-of-energy, etc.)
│   ├── gui/                # JavaFX front end
│   │   ├── MainGUI.java        # Application entry point, view switching
│   │   ├── GameModel.java      # Game state exposed to the UI
│   │   ├── GameController.java # Wires UI actions to engine logic
│   │   ├── GameView.java       # Main board/gameplay screen
│   │   ├── StartView.java      # Start/setup screen
│   │   ├── CardsView.java      # Card reference/browser screen
│   │   └── GameOverView.java   # End-of-game screen
│   └── tests/               # JUnit test suites (Milestone2PublicTests, Milestone2PrivateTests)
├── cards.csv
├── cells.csv
├── monsters.csv
├── .classpath / .project    # Eclipse project files
└── .gitignore
```

## Data files

The engine is data-driven — `DataLoader` reads these CSVs at startup to build the deck, board layout, and monster roster, rather than hardcoding them in Java:

- **cards.csv** — defines each card's name, description, rarity, and type-specific parameters (e.g. steal amount, confusion duration).
- **cells.csv** — defines the board layout: which of the 100 positions are card cells, monster cells, conveyor belts, contamination socks, or doors.
- **monsters.csv** — defines each monster's name, description, role, and starting energy.

Special cell positions are also fixed in `Constants.java` (see below) — the CSVs and constants together determine the final board.

## Requirements

- Java SE 8 (JDK 1.8) or later
- [JavaFX SDK](https://openjfx.io/) — not bundled with modern JDKs, download separately and add to your build/run path
- JUnit 4 (+ Hamcrest) — only needed to run the test suite

## Running it

### From Eclipse
1. `File → Import → Existing Projects into Workspace`, select the `DoorDash` folder.
2. Add the JavaFX SDK to the project's build path / VM arguments (`--module-path` and `--add-modules` pointing at your JavaFX `lib` folder).
3. Run `game.gui.MainGUI` as a Java Application.

### From the command line
```bash
javac -d bin --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -cp src $(find src -name "*.java")
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -cp bin game.gui.MainGUI
```

## Running tests

`game.tests` contains JUnit 4 suites (`Milestone2PublicTests`, `Milestone2PrivateTests`) covering the engine layer. Run them via Eclipse's built-in JUnit runner, or from the command line with JUnit 4 and Hamcrest on the classpath.

## Known constants

From `Constants.java` — useful for understanding balance and board geometry:

| Constant | Value | Meaning |
|---|---|---|
| `BOARD_SIZE` / `BOARD_ROWS` x `BOARD_COLS` | 100 / 10x10 | Board dimensions |
| `STARTING_POSITION` / `WINNING_POSITION` | 0 / 99 | Start and goal cells |
| `MONSTER_CELL_INDICES` | 2, 18, 34, 54, 82, 88 | Cells with stationed monsters |
| `CONVEYOR_CELL_INDICES` | 6, 22, 44, 52, 66 | Conveyor belt cells |
| `SOCK_CELL_INDICES` | 32, 42, 74, 84, 98 | Contamination sock cells |
| `CARD_CELL_INDICES` | 4, 12, 28, 36, 48, 56, 60, 76, 86, 90 | Card draw cells |
| `WINNING_ENERGY` | 1000 | Energy target |
| `SLIP_PENALTY` | 100 | Contamination sock energy loss |
| `MULTITASKER_BONUS` | 200 | MultiTasker's flat energy bonus |
| `SCHEMER_STEAL` | 10 | Schemer's flat steal amount per target |
| `POWERUP_COST` | 500 | Cost to activate a power-up |

## Notes

- `bin/` (compiled `.class` output) is intentionally excluded from version control — see `.gitignore`. Rebuild locally after cloning.

