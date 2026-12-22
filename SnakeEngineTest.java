import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public final class SnakeEngineTest {
    private SnakeEngineTest() {
    }

    public static void main(String[] args) {
        testMovesOneCell();
        testGrowsWhenEating();
        testWallCollision();
        testSelfCollision();
        testReverseDirectionIgnored();
        testFoodSpawnsInFreeCell();
        System.out.println("All SnakeEngine tests passed.");
    }

    private static void testMovesOneCell() {
        SnakeEngine.State state = new SnakeEngine.State(
            10,
            Arrays.asList(
                new SnakeEngine.Point(4, 4),
                new SnakeEngine.Point(3, 4),
                new SnakeEngine.Point(2, 4)
            ),
            SnakeEngine.Direction.RIGHT,
            SnakeEngine.Direction.RIGHT,
            new SnakeEngine.Point(9, 9),
            0,
            SnakeEngine.Status.RUNNING
        );

        SnakeEngine.State next = SnakeEngine.tick(state, new FixedRandom(0.0));
        assertEquals(next.snake.get(0), new SnakeEngine.Point(5, 4), "head should move right");
        assertEquals(next.snake.size(), 3, "snake length should stay same");
    }

    private static void testGrowsWhenEating() {
        SnakeEngine.State state = new SnakeEngine.State(
            10,
            Arrays.asList(
                new SnakeEngine.Point(4, 4),
                new SnakeEngine.Point(3, 4),
                new SnakeEngine.Point(2, 4)
            ),
            SnakeEngine.Direction.RIGHT,
            SnakeEngine.Direction.RIGHT,
            new SnakeEngine.Point(5, 4),
            0,
            SnakeEngine.Status.RUNNING
        );

        SnakeEngine.State next = SnakeEngine.tick(state, new FixedRandom(0.0));
        assertEquals(next.snake.size(), 4, "snake should grow on eat");
        assertEquals(next.score, 1, "score should increment");
    }

    private static void testWallCollision() {
        SnakeEngine.State state = new SnakeEngine.State(
            6,
            Arrays.asList(
                new SnakeEngine.Point(5, 1),
                new SnakeEngine.Point(4, 1),
                new SnakeEngine.Point(3, 1)
            ),
            SnakeEngine.Direction.RIGHT,
            SnakeEngine.Direction.RIGHT,
            new SnakeEngine.Point(0, 0),
            0,
            SnakeEngine.Status.RUNNING
        );

        SnakeEngine.State next = SnakeEngine.tick(state, new FixedRandom(0.0));
        assertEquals(next.status, SnakeEngine.Status.GAME_OVER, "wall hit should end game");
    }

    private static void testSelfCollision() {
        SnakeEngine.State state = new SnakeEngine.State(
            8,
            Arrays.asList(
                new SnakeEngine.Point(3, 3),
                new SnakeEngine.Point(3, 4),
                new SnakeEngine.Point(2, 4),
                new SnakeEngine.Point(2, 3),
                new SnakeEngine.Point(2, 2)
            ),
            SnakeEngine.Direction.RIGHT,
            SnakeEngine.Direction.DOWN,
            new SnakeEngine.Point(0, 0),
            0,
            SnakeEngine.Status.RUNNING
        );

        SnakeEngine.State next = SnakeEngine.tick(state, new FixedRandom(0.0));
        assertEquals(next.status, SnakeEngine.Status.GAME_OVER, "self collision should end game");
    }

    private static void testReverseDirectionIgnored() {
        SnakeEngine.State state = SnakeEngine.createInitialState(10, new FixedRandom(0.0));
        SnakeEngine.State next = SnakeEngine.setDirection(state, SnakeEngine.Direction.LEFT);
        assertEquals(next.pendingDirection, SnakeEngine.Direction.RIGHT, "reverse should be ignored");
    }

    private static void testFoodSpawnsInFreeCell() {
        List<SnakeEngine.Point> snake = new ArrayList<SnakeEngine.Point>();
        snake.add(new SnakeEngine.Point(0, 0));
        snake.add(new SnakeEngine.Point(1, 0));
        snake.add(new SnakeEngine.Point(2, 0));

        SnakeEngine.Point food = SnakeEngine.spawnFood(snake, 3, new FixedRandom(0.0));
        assertEquals(food, new SnakeEngine.Point(0, 1), "food should spawn in first free cell");
    }

    private static void assertEquals(Object actual, Object expected, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " | expected=" + expected + " actual=" + actual);
        }
    }

    private static final class FixedRandom extends Random {
        private static final long serialVersionUID = 1L;
        private final double value;

        FixedRandom(double value) {
            this.value = value;
        }

        @Override
        public double nextDouble() {
            return value;
        }
    }
}
