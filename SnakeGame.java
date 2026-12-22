import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public final class SnakeGame {
    private static final int GRID_SIZE = 20;
    private static final int CELL_SIZE = 24;
    private static final int TICK_MS = 140;

    private final Random random = new Random();
    private SnakeEngine.State state = SnakeEngine.createInitialState(GRID_SIZE, random);

    private final JLabel scoreLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();
    private final BoardPanel boardPanel = new BoardPanel();
    private final Timer timer;

    private SnakeGame() {
        timer = new Timer(TICK_MS, this::onTick);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SnakeGame().start());
    }

    private void start() {
        JFrame frame = new JFrame("Snake");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));

        JPanel topBar = new JPanel(new GridLayout(2, 2, 8, 4));
        JButton pauseButton = new JButton("Pause / Resume (Space)");
        JButton restartButton = new JButton("Restart (R)");

        pauseButton.addActionListener((ActionEvent e) -> {
            state = SnakeEngine.togglePause(state);
            render();
        });

        restartButton.addActionListener((ActionEvent e) -> restart());

        topBar.add(scoreLabel);
        topBar.add(statusLabel);
        topBar.add(pauseButton);
        topBar.add(restartButton);

        frame.add(topBar, BorderLayout.NORTH);
        frame.add(boardPanel, BorderLayout.CENTER);
        installKeyBindings(frame);

        render();
        timer.start();

        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void installKeyBindings(JFrame frame) {
        InputMap inputMap = frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = frame.getRootPane().getActionMap();

        bindDirection(inputMap, actionMap, "UP", SnakeEngine.Direction.UP);
        bindDirection(inputMap, actionMap, "W", SnakeEngine.Direction.UP);
        bindDirection(inputMap, actionMap, "DOWN", SnakeEngine.Direction.DOWN);
        bindDirection(inputMap, actionMap, "S", SnakeEngine.Direction.DOWN);
        bindDirection(inputMap, actionMap, "LEFT", SnakeEngine.Direction.LEFT);
        bindDirection(inputMap, actionMap, "A", SnakeEngine.Direction.LEFT);
        bindDirection(inputMap, actionMap, "RIGHT", SnakeEngine.Direction.RIGHT);
        bindDirection(inputMap, actionMap, "D", SnakeEngine.Direction.RIGHT);

        inputMap.put(KeyStroke.getKeyStroke("SPACE"), "togglePause");
        actionMap.put("togglePause", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                state = SnakeEngine.togglePause(state);
                render();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke("R"), "restart");
        actionMap.put("restart", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                restart();
            }
        });
    }

    private void bindDirection(InputMap inputMap, ActionMap actionMap, String keyStroke, SnakeEngine.Direction direction) {
        String actionKey = "direction-" + keyStroke;
        inputMap.put(KeyStroke.getKeyStroke(keyStroke), actionKey);
        actionMap.put(actionKey, new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                state = SnakeEngine.setDirection(state, direction);
                render();
            }
        });
    }

    private void onTick(ActionEvent ignored) {
        state = SnakeEngine.tick(state, random);
        render();
    }

    private void restart() {
        state = SnakeEngine.createInitialState(GRID_SIZE, random);
        render();
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    private void render() {
        scoreLabel.setText("Score: " + state.score);
        statusLabel.setText("Status: " + formatStatus(state.status));
        boardPanel.repaint();
    }

    private static String formatStatus(SnakeEngine.Status status) {
        if (status == SnakeEngine.Status.GAME_OVER) {
            return "Game Over";
        }
        if (status == SnakeEngine.Status.PAUSED) {
            return "Paused";
        }
        return "Running";
    }

    private final class BoardPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        BoardPanel() {
            setPreferredSize(new Dimension(GRID_SIZE * CELL_SIZE, GRID_SIZE * CELL_SIZE));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Set<String> snakeCells = new HashSet<String>();
            for (SnakeEngine.Point part : state.snake) {
                snakeCells.add(part.x + "," + part.y);
            }

            for (int y = 0; y < GRID_SIZE; y++) {
                for (int x = 0; x < GRID_SIZE; x++) {
                    int px = x * CELL_SIZE;
                    int py = y * CELL_SIZE;
                    g.setColor(new Color(237, 237, 237));
                    g.drawRect(px, py, CELL_SIZE, CELL_SIZE);

                    String key = x + "," + y;
                    if (state.food != null && state.food.x == x && state.food.y == y) {
                        g.setColor(new Color(197, 48, 48));
                        g.fillRect(px + 1, py + 1, CELL_SIZE - 1, CELL_SIZE - 1);
                    }

                    if (snakeCells.contains(key)) {
                        boolean isHead = state.snake.get(0).x == x && state.snake.get(0).y == y;
                        g.setColor(isHead ? new Color(39, 103, 73) : new Color(47, 133, 90));
                        g.fillRect(px + 1, py + 1, CELL_SIZE - 1, CELL_SIZE - 1);
                    }
                }
            }

            if (state.status == SnakeEngine.Status.GAME_OVER) {
                g.setColor(new Color(0, 0, 0, 170));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Color.WHITE);
                g.setFont(g.getFont().deriveFont(Font.BOLD, 24f));
                g.drawString("Game Over", (getWidth() / 2) - 70, getHeight() / 2 - 8);
                g.setFont(g.getFont().deriveFont(Font.PLAIN, 14f));
                g.drawString("Press R or Restart", (getWidth() / 2) - 65, getHeight() / 2 + 18);
            }
        }
    }
}
