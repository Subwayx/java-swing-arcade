import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class SnakeEngine {
    public static final int DEFAULT_GRID_SIZE = 20;

    public enum Status {
        RUNNING,
        PAUSED,
        GAME_OVER
    }

    public enum Direction {
        UP(0, -1),
        DOWN(0, 1),
        LEFT(-1, 0),
        RIGHT(1, 0);

        final int dx;
        final int dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }

        boolean isOpposite(Direction other) {
            return this.dx + other.dx == 0 && this.dy + other.dy == 0;
        }
    }

    public static final class Point {
        public final int x;
        public final int y;

        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        Point move(Direction direction) {
            return new Point(x + direction.dx, y + direction.dy);
        }

        String key() {
            return x + "," + y;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof Point)) {
                return false;
            }
            Point other = (Point) obj;
            return x == other.x && y == other.y;
        }

        @Override
        public int hashCode() {
            return 31 * x + y;
        }
    }

    public static final class State {
        public final int gridSize;
        public final List<Point> snake;
        public final Direction direction;
        public final Direction pendingDirection;
        public final Point food;
        public final int score;
        public final Status status;

        public State(
            int gridSize,
            List<Point> snake,
            Direction direction,
            Direction pendingDirection,
            Point food,
            int score,
            Status status
        ) {
            this.gridSize = gridSize;
            this.snake = Collections.unmodifiableList(new ArrayList<Point>(snake));
            this.direction = direction;
            this.pendingDirection = pendingDirection;
            this.food = food;
            this.score = score;
            this.status = status;
        }
    }

    private SnakeEngine() {
    }

    public static State createInitialState() {
        return createInitialState(DEFAULT_GRID_SIZE, new Random());
    }

    public static State createInitialState(int gridSize, Random random) {
        int mid = gridSize / 2;
        List<Point> snake = new ArrayList<Point>();
        snake.add(new Point(mid, mid));
        snake.add(new Point(mid - 1, mid));
        snake.add(new Point(mid - 2, mid));

        return new State(
            gridSize,
            snake,
            Direction.RIGHT,
            Direction.RIGHT,
            spawnFood(snake, gridSize, random),
            0,
            Status.RUNNING
        );
    }

    public static State setDirection(State state, Direction nextDirection) {
        if (state.status != Status.RUNNING) {
            return state;
        }
        if (state.direction.isOpposite(nextDirection)) {
            return state;
        }

        return new State(
            state.gridSize,
            state.snake,
            state.direction,
            nextDirection,
            state.food,
            state.score,
            state.status
        );
    }

    public static State togglePause(State state) {
        if (state.status == Status.GAME_OVER) {
            return state;
        }

        Status nextStatus = state.status == Status.RUNNING ? Status.PAUSED : Status.RUNNING;
        return new State(
            state.gridSize,
            state.snake,
            state.direction,
            state.pendingDirection,
            state.food,
            state.score,
            nextStatus
        );
    }

    public static State tick(State state, Random random) {
        if (state.status != Status.RUNNING) {
            return state;
        }

        Direction direction = state.pendingDirection;
        Point nextHead = state.snake.get(0).move(direction);
        boolean ateFood = state.food != null && nextHead.equals(state.food);

        List<Point> bodyForCollision = new ArrayList<Point>(state.snake);
        if (!ateFood && !bodyForCollision.isEmpty()) {
            bodyForCollision.remove(bodyForCollision.size() - 1);
        }

        if (isOutOfBounds(nextHead, state.gridSize) || hasCollision(nextHead, bodyForCollision)) {
            return new State(
                state.gridSize,
                state.snake,
                direction,
                direction,
                state.food,
                state.score,
                Status.GAME_OVER
            );
        }

        List<Point> nextSnake = new ArrayList<Point>();
        nextSnake.add(nextHead);
        nextSnake.addAll(state.snake);
        if (!ateFood) {
            nextSnake.remove(nextSnake.size() - 1);
        }

        Point nextFood = ateFood ? spawnFood(nextSnake, state.gridSize, random) : state.food;
        Status nextStatus = (ateFood && nextFood == null) ? Status.GAME_OVER : Status.RUNNING;

        return new State(
            state.gridSize,
            nextSnake,
            direction,
            direction,
            nextFood,
            ateFood ? state.score + 1 : state.score,
            nextStatus
        );
    }

    public static Point spawnFood(List<Point> snake, int gridSize, Random random) {
        Set<String> occupied = new HashSet<String>();
        for (Point point : snake) {
            occupied.add(point.key());
        }

        List<Point> free = new ArrayList<Point>();
        for (int y = 0; y < gridSize; y++) {
            for (int x = 0; x < gridSize; x++) {
                Point point = new Point(x, y);
                if (!occupied.contains(point.key())) {
                    free.add(point);
                }
            }
        }

        if (free.isEmpty()) {
            return null;
        }

        int index = (int) Math.floor(random.nextDouble() * free.size());
        if (index >= free.size()) {
            index = free.size() - 1;
        }
        return free.get(index);
    }

    private static boolean isOutOfBounds(Point point, int gridSize) {
        return point.x < 0 || point.y < 0 || point.x >= gridSize || point.y >= gridSize;
    }

    private static boolean hasCollision(Point head, List<Point> snake) {
        for (Point point : snake) {
            if (point.equals(head)) {
                return true;
            }
        }
        return false;
    }
}
