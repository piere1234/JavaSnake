import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

public class Board extends JPanel implements ActionListener {
    private final int WIDTH = 600;
    private final int HEIGHT = 600;
    private final int UNIT_SIZE = 25;
    private final int GAME_UNITS = (WIDTH * HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    
    private ArrayList<Integer> snakeX = new ArrayList<>();
    private ArrayList<Integer> snakeY = new ArrayList<>();
    private int appleX;
    private int appleY;
    private int score = 0;
    
    private char direction = 'R'; // R=Right, L=Left, U=Up, D=Down
    private char pendingDirection = 'R';
    private boolean running = false;
    private Timer timer;
    private Random random;
    private int moveDelayMs = 100; // movement step delay
    private BufferedImage appleImg;

    private BufferedImage headImg;
    private BufferedImage bodyImg;
    private BufferedImage cornerImg;
    private BufferedImage tailImg;
    private final String assetDir = "assets/images";

    private File resolvedAssetsDir;
    private File highScoreFile;
    private int highScore = 0;
    
    public Board() {
        random = new Random();
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        try {
            loadAssets();
            loadHighScore();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load assets", e);
        }
        startGame();
    }
    
    public void startGame() {
        restartGame();
    }

    private void restartGame() {
        if (timer != null) {
            timer.stop();
        }

        snakeX.clear();
        snakeY.clear();
        score = 0;
        direction = 'R';
        pendingDirection = 'R';

        // Initial snake position (3 segments)
        snakeX.add(100);
        snakeY.add(100);
        snakeX.add(75);
        snakeY.add(100);
        snakeX.add(50);
        snakeY.add(100);

        newApple();
        running = true;
        timer = new Timer(moveDelayMs, this);
        timer.start();
    }
    
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g) {
        if (running) {
            // Draw apple (use apple.png if provided)
            if (appleImg != null) {
                drawImageScaled(g, appleImg, appleX, appleY);
            } else {
                g.setColor(Color.RED);
                g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);
            }
            
            // Draw snake at current grid positions
            for (int i = 0; i < snakeX.size(); i++) {
                int x = snakeX.get(i);
                int y = snakeY.get(i);

                if (i == 0) {
                    // Draw head based on direction
                    drawHead(g, x, y, direction);
                } else if (i == snakeX.size() - 1) {
                    // Draw tail
                    char tailDir = getDirection(snakeX.get(i), snakeY.get(i), snakeX.get(i-1), snakeY.get(i-1));
                    drawTail(g, x, y, tailDir);
                } else {
                    // Draw body or corner
                    char fromDir = getDirection(x, y, snakeX.get(i-1), snakeY.get(i-1));
                    char toDir = getDirection(x, y, snakeX.get(i+1), snakeY.get(i+1));
                    
                    if (fromDir == toDir || (fromDir == 'U' && toDir == 'D') || (fromDir == 'D' && toDir == 'U') ||
                        (fromDir == 'L' && toDir == 'R') || (fromDir == 'R' && toDir == 'L')) {
                        drawBody(g, x, y, fromDir, toDir);
                    } else {
                        drawCorner(g, x, y, fromDir, toDir);
                    }
                }
            }
            
            // Draw score
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Score: " + score, 20, 30);
            g.drawString("High: " + highScore, WIDTH - 140, 30);
        } else {
            gameOver(g);
        }
    }
    
    public char getDirection(int fromX, int fromY, int toX, int toY) {
        if (toX > fromX) return 'R';
        if (toX < fromX) return 'L';
        if (toY > fromY) return 'D';
        if (toY < fromY) return 'U';
        return 'R';
    }
    
    public void loadAssets() throws IOException {
        resolvedAssetsDir = findAssetsDir();
        File dir = resolvedAssetsDir;
        highScoreFile = new File(dir.getParentFile(), "highscore.txt");

        File headFile = new File(dir, "head.png");
        File bodyFile = new File(dir, "body.png");
        File cornerFile = new File(dir, "corner.png");
        File tailFile = new File(dir, "tail.png");

        headImg = javax.imageio.ImageIO.read(headFile);
        bodyImg = javax.imageio.ImageIO.read(bodyFile);
        cornerImg = javax.imageio.ImageIO.read(cornerFile);
        tailImg = javax.imageio.ImageIO.read(tailFile);

        File appleFile = new File(dir, "apple.png");
        if (appleFile.exists()) {
            appleImg = javax.imageio.ImageIO.read(appleFile);
        }
    }

    private void loadHighScore() {
        if (highScoreFile == null) return;
        try {
            if (highScoreFile.exists()) {
                String txt = Files.readString(highScoreFile.toPath(), StandardCharsets.UTF_8).trim();
                if (!txt.isEmpty()) {
                    highScore = Integer.parseInt(txt);
                }
            }
        } catch (Exception ignored) {
            highScore = 0;
        }
    }

    private void saveHighScore() {
        if (highScoreFile == null) return;
        try {
            File parent = highScoreFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            Files.writeString(highScoreFile.toPath(), Integer.toString(highScore), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            // Persist best-effort; ignore failures
        }
    }

    private File findAssetsDir() throws IOException {
        String[] candidates = {
            assetDir,
            "Java Snake/" + assetDir,
            "Java Snake/Java Snake/" + assetDir
        };

        for (String path : candidates) {
            File dir = new File(path);
            if (!dir.exists()) continue;
            if (hasRequiredImages(dir)) {
                return dir;
            }
        }

        StringBuilder msg = new StringBuilder("assets/images folder with required files not found. Tried:\n");
        for (String path : candidates) {
            msg.append(" - ").append(new File(path).getAbsolutePath()).append("\n");
        }
        throw new IOException(msg.toString());
    }

    private boolean hasRequiredImages(File dir) {
        return new File(dir, "head.png").exists()
            && new File(dir, "body.png").exists()
            && new File(dir, "corner.png").exists()
            && new File(dir, "tail.png").exists();
    }

    public void drawHead(Graphics g, int x, int y, char dir) {
        if (headImg == null) return;
        double angle;
        switch (dir) {
            case 'U': angle = Math.PI; break;        // up
            case 'L': angle = Math.PI / 2; break;    // left
            case 'R': angle = -Math.PI / 2; break;   // right
            default: angle = 0; break;               // down
        }
        drawRotatedImage(g, headImg, x, y, angle);
    }
    
    public void drawBody(Graphics g, int x, int y, char fromDir, char toDir) {
        if (bodyImg == null) return;
        boolean vertical = (fromDir == 'U' || fromDir == 'D' || toDir == 'U' || toDir == 'D');
        // body.png is vertical by default; rotate for horizontal stretches
        double angle = vertical ? 0 : Math.PI / 2;
        drawRotatedImage(g, bodyImg, x, y, angle);
    }
    
    public void drawCorner(Graphics g, int x, int y, char fromDir, char toDir) {
        if (cornerImg == null) return;
        double angle = cornerAngle(fromDir, toDir);
        drawRotatedImage(g, cornerImg, x, y, angle);
    }

    public void drawTail(Graphics g, int x, int y, char dir) {
        if (tailImg == null) return;
        double angle;
        switch (dir) {
            case 'U': angle = Math.PI; break;
            case 'L': angle = Math.PI / 2; break;
            case 'R': angle = -Math.PI / 2; break;
            default: angle = 0; break;
        }
        drawRotatedImage(g, tailImg, x, y, angle);
    }

    private double cornerAngle(char fromDir, char toDir) {
        // Base orientation of corner.png assumed to connect Up -> Right.
        double angle;
        if ((fromDir == 'U' && toDir == 'R') || (fromDir == 'R' && toDir == 'U')) angle = 0;
        else if ((fromDir == 'R' && toDir == 'D') || (fromDir == 'D' && toDir == 'R')) angle = Math.PI / 2;
        else if ((fromDir == 'D' && toDir == 'L') || (fromDir == 'L' && toDir == 'D')) angle = Math.PI;
        else if ((fromDir == 'L' && toDir == 'U') || (fromDir == 'U' && toDir == 'L')) angle = -Math.PI / 2;
        else angle = 0;
        return angle - Math.PI / 2; // rotate every corner 90° left
    }

    public void drawImageScaled(Graphics g, BufferedImage img, int x, int y) {
        if (img == null) return;
        g.drawImage(img, x, y, UNIT_SIZE, UNIT_SIZE, null);
    }

    public void drawRotatedImage(Graphics g, Image img, int x, int y, double angle) {
        if (img == null) return;
        Graphics2D g2d = (Graphics2D) g;
        AffineTransform old = g2d.getTransform();
        int cx = x + UNIT_SIZE / 2;
        int cy = y + UNIT_SIZE / 2;
        g2d.rotate(angle, cx, cy);
        g2d.drawImage(img, x, y, UNIT_SIZE, UNIT_SIZE, this);
        g2d.setTransform(old);
    }

    public void newApple() {
        appleX = random.nextInt((int)(WIDTH / UNIT_SIZE)) * UNIT_SIZE;
        appleY = random.nextInt((int)(HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
    }
    
    public void move() {
        // Add new head
        int newHeadX = snakeX.get(0);
        int newHeadY = snakeY.get(0);
        
        switch(direction) {
            case 'U':
                newHeadY -= UNIT_SIZE;
                break;
            case 'D':
                newHeadY += UNIT_SIZE;
                break;
            case 'L':
                newHeadX -= UNIT_SIZE;
                break;
            case 'R':
                newHeadX += UNIT_SIZE;
                break;
        }

        // Check self collision against current body before removing tail
        for (int i = 0; i < snakeX.size(); i++) {
            if (snakeX.get(i) == newHeadX && snakeY.get(i) == newHeadY) {
                running = false;
                timer.stop();
                return;
            }
        }

        snakeX.add(0, newHeadX);
        snakeY.add(0, newHeadY);

        // Remove tail (unless eating apple)
        if (newHeadX == appleX && newHeadY == appleY) {
            score++;
            if (score > highScore) {
                highScore = score;
                saveHighScore();
            }
            newApple();
        } else {
            snakeX.remove(snakeX.size() - 1);
            snakeY.remove(snakeY.size() - 1);
        }
    }
    
    public void checkCollision() {
        // Check if head hits body
        for (int i = 1; i < snakeX.size(); i++) {
            if (snakeX.get(0) == snakeX.get(i) && snakeY.get(0) == snakeY.get(i)) {
                running = false;
            }
        }
        
        // Check if head hits walls
        if (snakeX.get(0) < 0 || snakeX.get(0) >= WIDTH ||
            snakeY.get(0) < 0 || snakeY.get(0) >= HEIGHT) {
            running = false;
        }
        
        if (!running) {
            timer.stop();
        }
    }
    
    public void gameOver(Graphics g) {
        // Game Over text
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        FontMetrics metrics = getFontMetrics(g.getFont());
        g.drawString("Game Over", (WIDTH - metrics.stringWidth("Game Over")) / 2, HEIGHT / 2);
        
        // Score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        metrics = getFontMetrics(g.getFont());
        g.drawString("Score: " + score, (WIDTH - metrics.stringWidth("Score: " + score)) / 2, HEIGHT / 2 + 50);

        g.setColor(Color.YELLOW);
        g.drawString("High: " + highScore, (WIDTH - metrics.stringWidth("High: " + highScore)) / 2, HEIGHT / 2 + 90);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        metrics = getFontMetrics(g.getFont());
        g.drawString("Press R to restart", (WIDTH - metrics.stringWidth("Press R to restart")) / 2, HEIGHT / 2 + 130);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            direction = pendingDirection; // apply buffered input once per tick
            move();
            checkCollision();
        }
        repaint();
    }
    
    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            char newDir = direction;
            switch(e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    newDir = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                    newDir = 'R';
                    break;
                case KeyEvent.VK_UP:
                    newDir = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    newDir = 'D';
                    break;
                case KeyEvent.VK_R:
                    restartGame();
                    return;
            }
            // Ignore inputs that would instantly reverse the current movement
            if (!isOpposite(newDir, direction) && newDir != direction) {
                pendingDirection = newDir;
            }
        }
    }
    
    private boolean isOpposite(char a, char b) {
        return (a == 'U' && b == 'D') || (a == 'D' && b == 'U') || (a == 'L' && b == 'R') || (a == 'R' && b == 'L');
    }
}
