# Connect Four (Compose HTML)

A web-based version of the classic "Connect Four" game built using **Kotlin Multiplatform** and **Compose HTML**.

## Features

- **Configurable Game Board**: Change the number of rows and columns to create custom field sizes (e.g., 10x10, 15x15).
- **Configurable Win Condition**: Set the number of pieces required to connect (e.g., Connect 4, Connect 5, up to Connect 10).
- **Gameplay Logic**:
    - Standard "gravity" rules (pieces stack from the bottom).
    - Two-player local support (alternating turns: RED and YELLOW).
    - Win and Draw detection.
- **Responsive UI**: The layout adapts to both Desktop and Mobile browsers using CSS Grid and Flexbox.
- **Animations**: Smooth CSS transitions for pieces "falling" into their slots.
- **Persistence**: Game state is automatically saved to `LocalStorage`, allowing you to resume after a browser refresh.
- **Unit Tests**: Core game logic is verified with a suite of unit tests.

## Tech Stack

- **Kotlin Multiplatform**: Shared logic and JS target.
- **Compose HTML**: Declarative UI for the web.
- **Kotlinx Serialization**: For state persistence.
- **Gradle**: Build automation.

## Getting Started

### Prerequisites

- JDK 11 or higher installed.

### Running the Application

To run the application in development mode with hot-reload:

```bash
./gradlew jsBrowserDevelopmentRun
```

The application will be available at `http://localhost:8080` (or the port specified in the console).

### Building for Production

To generate the production distribution:

```bash
./gradlew jsBrowserDistribution
```

The output will be located in `build/dist/js/productionExecutable`.

### Running Tests

To run the unit tests using Node.js:

```bash
./gradlew jsNodeTest
```

## How to Play

1. Adjust the **Rows**, **Cols**, and **Win** condition in the controls section (optional). Changing settings will reset the current game.
2. Click on any column to drop your piece.
3. The game alternates between RED and YELLOW players.
4. Connect the required number of pieces horizontally, vertically, or diagonally to win!
5. Use the **Reset Game** button to start over at any time.
