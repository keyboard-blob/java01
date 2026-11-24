package OnlineGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel implements KeyListener, MouseListener {

    private int mapWidth = 20;
    private int mapHeigh = 20;
    private double playerX = 10;
    private double playerY = 3;
    private double speed = 0.2;
    private double velocityY = 0;
    private final double GRAVITY = 0.05;
    private final double JUMP_POWER = -0.4;
    private boolean up, down, left, right;
    private boolean isJumping = false;
    private int blockSize = 30;
    private int playerWidth = (int) (0.5 * blockSize);
    private int playerHeight = (int) (1.9 * blockSize);
    private GameMap gameMap;
    private Color brown = new Color(139, 69, 19);
    private Color skyBlue = new Color(135, 206, 235);
    private Color darkGray = new Color(50, 50, 50);

    public GamePanel() {
        gameMap = new GameMap(mapWidth, mapHeigh);
        this.setFocusable(true);
        this.addKeyListener(this);

        new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateGame();
                repaint();
            }
        }).start();
    }

    private void drawBlockOutline(Graphics g, int x, int y, int width, int heigh) {
        g.setColor(darkGray);
        g.drawRect((x * blockSize) - 1, (y * blockSize) - 1, width, heigh);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeigh; y++) {
                if (gameMap.getBlock(x, y) == GameMap.DIRT) {
                    g.setColor(brown);
                    g.fillRect(x * blockSize, y * blockSize, blockSize, blockSize);
                    drawBlockOutline(g, x, y, blockSize, blockSize);
                } else if (gameMap.getBlock(x, y) == GameMap.GRASSBLOCK) {
                    g.setColor(brown);
                    g.fillRect(x * blockSize, y * blockSize, blockSize, blockSize);
                    g.setColor(Color.green);
                    g.fillRect(x * blockSize, y * blockSize, blockSize, blockSize / 3);
                    drawBlockOutline(g, x, y, blockSize, blockSize);
                } else if (gameMap.getBlock(x, y) == GameMap.AIR) {
                    g.setColor(skyBlue);
                    g.fillRect(x * blockSize, y * blockSize, blockSize, blockSize);
                }
            }
        }
        g.setColor(Color.RED);
        int pixelX = (int) (playerX * blockSize);
        int pixelY = (int) ((playerY - 1.9) * blockSize);
        g.fillRect(pixelX, pixelY, playerWidth, playerHeight);
    }

    private void updateGame() {
//        if (up) playerY -= speed;
//        if (down) playerY += speed;
        if (left) playerX -= speed;
        if (right) playerX += speed;

        if (playerX < 0) playerX = 0;
        if (playerY < 0) playerY = 0;
        if (playerX > mapWidth - 1) playerX = mapWidth - 1;


        velocityY += GRAVITY;
        playerY += velocityY;
        int footGridY = (int) playerY;
        if (gameMap.getBlock((int) playerX, footGridY) != GameMap.AIR) {
            playerY = footGridY;
            velocityY = 0;
            isJumping = false;
        } else {
            isJumping = true;
        }
    }

    public static void main(String[] args) {
        JFrame jFrame = new JFrame("2D Minecraft - 测试");
        jFrame.setDefaultCloseOperation(3);
        jFrame.add(new GamePanel());
        jFrame.setSize(612, 635);
        jFrame.setLocationRelativeTo(null);

        jFrame.setVisible(true);
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
//        if (key == KeyEvent.VK_W) {
//            up = true;
//        }
//        if (key == KeyEvent.VK_S) {
//            down = true;
//        }
        if (key == KeyEvent.VK_A) {
            left = true;
        }
        if (key == KeyEvent.VK_D) {
            right = true;
        }
        if (key == KeyEvent.VK_SPACE && !isJumping) {
            velocityY = JUMP_POWER; // 给一个向上的力
            isJumping = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
//        if (key == KeyEvent.VK_W) {
//            up = false;
//        }
//        if (key == KeyEvent.VK_S) {
//            down = false;
//        }
        if (key == KeyEvent.VK_A) {
            left = false;
        }
        if (key == KeyEvent.VK_D) {
            right = false;
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        int mouse = e.getButton();
        int mouseX=e.getX();
        int mouseY=e.getY();
//        if (mouse==MouseEvent.)
    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}