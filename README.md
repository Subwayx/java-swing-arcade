# Java Swing Arcade

Two desktop games built with Java Swing. Snake separates game state from drawing so you can test movement, food placement and collisions without opening a window. Tic-Tac-Toe is a local two-player game with a reset button.

## Play

Install JDK 11 or later. From the project directory, compile once and choose a game.

```sh
mkdir -p out
javac -d out *.java
java -cp out SnakeGame
# Or start the two-player board
java -cp out TicTacToeGUI
```

In Snake, steer with the arrows or WASD. Space pauses or resumes and R restarts. In Tic-Tac-Toe, click an empty square to play. X goes first.

## Test

Run `java -cp out SnakeEngineTest` after compiling. The six checks cover movement, growth, wall and body collisions, reversal prevention and food placement.
