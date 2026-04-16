# Football Duel

A top-down 2D football game built with JavaFX. Play against a friend locally or challenge the AI in easy or hard mode. First to 5 goals wins.

## Features

- **Two-Player Local Mode**: Player 1 uses WASD + Space, Player 2 uses Arrow Keys + Enter
- **AI Opponents**: Easy mode (defensive, nerfed stats) and Hard mode (aggressive, full capabilities)
- **Physics-Based Gameplay**: Velocity-based ball movement with drag, wall bounces, and circle collision handling
- **Smooth Player Movement**: Acceleration and drag system for responsive, natural-feeling controls
- **Animated Overlays**: Goal and winner announcements with pop/fade animations
- **Full Match Flow**: Kick-off, goal resets, score tracking, and win condition
- **Menu System**: File menu (restart, quit, mode select) and Help menu (controls, about)

## How to Play

1. Launch the game and select a mode from the main menu
2. **Player 1**: WASD to move, Space to kick
3. **Player 2** (or AI): Arrow keys to move, Enter to kick
4. Score by kicking the ball fully across the opponent's goal line
5. After each goal, players and ball reset for the next kick-off
6. First to 5 goals wins the match

## Design

- **OOP Structure**: An abstract `GameObject` class is shared by anything that moves and gets drawn. `Player` and `Ball` both extend it with their own update and draw methods
- **Encapsulation**: `Pitch` handles boundaries and goal detection; `CollisionMath` keeps collision calculations separate from the main game loop
- **AI**: Rule-based AI with two difficulty levels. Easy AI stays in its own half with reduced kick power; Hard AI plays aggressively across the full pitch
- **Game Loop**: Uses `AnimationTimer` following the standard pattern of reading input, updating state, and drawing the result

## Project Structure

| File | Description |
|------|-------------|
| `Game.java` | Main application class with UI, game loop, menus, and overlays |
| `Player.java` | Player entity with movement, kicking, and AI logic |
| `Ball.java` | Ball physics, movement, and rendering |
| `Pitch.java` | Pitch boundaries and goal detection |
| `GameObject.java` | Abstract base class for moveable, drawable entities |
| `AIController.java` | AI decision-making for easy and hard modes |
| `CollisionMath.java` | Circle collision detection and resolution |
| `Vector2.java` | 2D vector utility class |

## Known Issues and Future Improvements

- The ball's visual spin doesn't affect its trajectory (no curving shots)
- AI is rule-based rather than using a state machine, which can lead to awkward behaviour in corner situations
- Local-only play on one keyboard can feel cramped for two players; networked multiplayer would be a good addition
- Sound effects and a more polished HUD would improve the experience

## Running

Run the pre-built JAR:

```bash
java -jar FootyApp.jar
```

Or compile and run from source (requires JavaFX):

```bash
javac --module-path <javafx-path> --add-modules javafx.controls *.java
java --module-path <javafx-path> --add-modules javafx.controls Game
```

## Technologies

- Java
- JavaFX

## Authors

Shael Kumar and 3 other developers
