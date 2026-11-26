package OnlineGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener {

    private GameMap gameMap;

    private int plantBlockType = GameMap.DIRT;
    private int mouseCurrentBlockType = GameMap.AIR;
    private int currentLayer = 0;
    private int mouseX;
    private int mouseY;
    private int mapWidth = 1000;
    private int mapHeigh = 100;
    private int blockSize = 30;
    private int playerWidth = (int) (0.5 * blockSize);
    private int playerHeight = (int) (1.9 * blockSize);
    private int breakTargetX = -1;
    private int breakTargetY = -1;
    private int breakProgress = 0;

    private double cameraX = 0;
    private double cameraY = 0;
    private double playerX = 10;
    private double playerY = 3;
    private double speed = 0.2;
    private double velocityY = 0;
    private final double GRAVITY = 0.05;
    private final double JUMP_POWER = -0.4;

    private boolean left, right;
    private boolean isJumping = false;
    private boolean isLeftMouseDown = false;
    private boolean isRightMouseDown = false;

    private Color skyBlue = new Color(135, 206, 235);
    private Color darkGray = new Color(50, 50, 50);
    private Color transGray = new Color(50, 50, 50, 50);
    private Color veryTransGray = new Color(50, 50, 50, 75);
    private static final Color COLOR_SKY = new Color(135, 206, 235);
    private static final Color COLOR_DIRT_FG = new Color(139, 69, 19);
    private static final Color COLOR_DIRT_MID = new Color(110, 55, 15);
    private static final Color COLOR_DIRT_BG = new Color(90, 45, 10);
    private static final Color COLOR_GRASS_FG = Color.green;
    private static final Color COLOR_GRASS_MID = new Color(0, 130, 0);
    private static final Color COLOR_GRASS_BG = new Color(0, 100, 0);
    private static final Color COLOR_LINE_DARK = new Color(50, 50, 50);
    private static final Color COLOR_LINE_TRANS = new Color(50, 50, 50, 50);
    private static final Color COLOR_LINE_VERY_TRANS = new Color(50, 50, 50, 75);
    private static final Color COLOR_LINE_VERY_VERY_TRANS = new Color(50, 50, 50, 90);
    private static final Color COLOR_DIRT_DEEP = new Color(70, 35, 8);
    private static final Color COLOR_GRASS_DEEP = new Color(0, 72, 0);
    private static final Color COLOR_LINE_DEEP = new Color(40, 20, 5);

    private final int MIN_MAX_BREAK_PROGRESS = 1;
    private final int LOW_MAX_BREAK_PROGRESS = 20;
    private final int MED_MAX_BREAK_PROGRESS = 40;
    private final int HIG_MAX_BREAK_PROGRESS = 60;
    private final int PRO_MAX_BREAK_PROGRESS = 120;
    private final int MAX_MAX_BREAK_PROGRESS = 600;

    private int getGridX(int screenPixelX) {
        return (int) (screenPixelX / (double) blockSize + cameraX);
    }

    private int getGridY(int screenPixelY) {
        return (int) (screenPixelY / (double) blockSize + cameraY);
    }

    public GamePanel() {
        gameMap = new GameMap(mapWidth, mapHeigh);
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);

        new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateGame();
                repaint();
            }
        }).start();
    }

    private boolean isSolid(int gridX, int gridY) {
        return gameMap.getBlock(gridX, gridY) != GameMap.AIR;
    }

    private void drawBlock(Graphics g, int x, int y, int layer, int blockType) {
        if (blockType == GameMap.AIR) return;

        int screenX = x * blockSize - (int) (cameraX * blockSize);
        int screenY = y * blockSize - (int) (cameraY * blockSize);

        if (blockType == GameMap.DIRT) {
            if (layer == 0) g.setColor(COLOR_DIRT_FG);
            else if (layer == 1) g.setColor(COLOR_DIRT_MID);
            else if (layer == 2) g.setColor(COLOR_DIRT_BG);
            else g.setColor(COLOR_DIRT_DEEP);
            g.fillRect(screenX, screenY, blockSize, blockSize);

            if (layer == 0 && currentLayer == 0) g.setColor(COLOR_LINE_DARK);
            else if (layer == 1 && currentLayer == 0) g.setColor(COLOR_LINE_TRANS);
            else if (layer == 2 && currentLayer == 0) g.setColor(COLOR_LINE_VERY_TRANS);
            else if (layer == 3 && currentLayer == 0) g.setColor(COLOR_LINE_VERY_VERY_TRANS);
            else if (layer == 0 && currentLayer == 1) g.setColor(COLOR_LINE_TRANS);
            else if (layer == 1 && currentLayer == 1) g.setColor(COLOR_LINE_DARK);
            else if (layer == 2 && currentLayer == 1) g.setColor(COLOR_LINE_TRANS);
            else if (layer == 3 && currentLayer == 1) g.setColor(COLOR_LINE_VERY_TRANS);
            else if (layer == 0 && currentLayer == 2) g.setColor(COLOR_LINE_VERY_TRANS);
            else if (layer == 1 && currentLayer == 2) g.setColor(COLOR_LINE_TRANS);
            else if (layer == 2 && currentLayer == 2) g.setColor(COLOR_LINE_DARK);
            else if (layer == 3 && currentLayer == 2) g.setColor(COLOR_LINE_TRANS);

            else g.setColor(COLOR_LINE_DEEP);

            g.drawRect(screenX, screenY, blockSize, blockSize);

        } else if (blockType == GameMap.GRASSBLOCK) {
            if (layer == 0) g.setColor(COLOR_DIRT_FG);
            else if (layer == 1) g.setColor(COLOR_DIRT_MID);
            else if (layer == 2) g.setColor(COLOR_DIRT_BG);
            else g.setColor(COLOR_DIRT_DEEP);
            g.fillRect(screenX, screenY, blockSize, blockSize);

            if (layer == 0) g.setColor(COLOR_GRASS_FG);
            else if (layer == 1) g.setColor(COLOR_GRASS_MID);
            else if (layer == 2) g.setColor(COLOR_GRASS_BG);
            else g.setColor(COLOR_GRASS_DEEP);
            g.fillRect(screenX, screenY, blockSize, blockSize / 3);

            if (layer == 0 && currentLayer == 0) g.setColor(COLOR_LINE_DARK);
            else if (layer == 1 && currentLayer == 0) g.setColor(COLOR_LINE_TRANS);
            else if (layer == 2 && currentLayer == 0) g.setColor(COLOR_LINE_VERY_TRANS);
            else if (layer == 3 && currentLayer == 0) g.setColor(COLOR_LINE_VERY_VERY_TRANS);
            else if (layer == 0 && currentLayer == 1) g.setColor(COLOR_LINE_TRANS);
            else if (layer == 1 && currentLayer == 1) g.setColor(COLOR_LINE_DARK);
            else if (layer == 2 && currentLayer == 1) g.setColor(COLOR_LINE_TRANS);
            else if (layer == 3 && currentLayer == 1) g.setColor(COLOR_LINE_VERY_TRANS);
            else if (layer == 0 && currentLayer == 2) g.setColor(COLOR_LINE_VERY_TRANS);
            else if (layer == 1 && currentLayer == 2) g.setColor(COLOR_LINE_TRANS);
            else if (layer == 2 && currentLayer == 2) g.setColor(COLOR_LINE_DARK);
            else if (layer == 3 && currentLayer == 2) g.setColor(COLOR_LINE_TRANS);

            else g.setColor(COLOR_LINE_DEEP);

            g.drawRect(screenX, screenY, blockSize, blockSize);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int gridX = getGridX(mouseX);
        int gridY = getGridY(mouseY);

        int startX = (int) Math.max(0, cameraX);
        int endX = Math.min(mapWidth, (int) (cameraX + getWidth() / (double) blockSize + 1));
        int startY = (int) Math.max(0, cameraY);
        int endY = Math.min(mapHeigh, (int) (cameraY + getHeight() / (double) blockSize + 1));

        g.setColor(skyBlue);
        g.fillRect(0, 0, getWidth(), getHeight());

        for (int layer = GameMap.LAYER_COUNT - 1; layer >= 0; layer--) {
            for (int x = startX; x < endX; x++) {
                for (int y = startY; y < endY; y++) {
                    int blockType = gameMap.getBlock(x, y, layer);
                    drawBlock(g, x, y, layer, blockType);
                }
            }
        }

        if (isLeftMouseDown && breakTargetX != -1 && breakTargetY != -1) {
            int targetBlockType = gameMap.getBlock(breakTargetX, breakTargetY, currentLayer);
            int maxProgress = blockHardness(targetBlockType);

            if (maxProgress != -1 && breakProgress > 0) {
                float percent = (float) breakProgress / maxProgress;
                if (percent > 1.0f) percent = 1.0f;
                g.setColor(new Color(0, 0, 0, (int) (percent * 180)));
                int screenX = (int) ((breakTargetX - cameraX) * blockSize);
                int screenY = (int) ((breakTargetY - cameraY) * blockSize);
                g.fillRect(screenX, screenY, blockSize, blockSize);
            }
        }

        g.setColor(Color.RED);
        int pixelX = (int) ((playerX - cameraX) * blockSize);
        int pixelY = (int) ((playerY - cameraY - 1.9) * blockSize);
        g.fillRect(pixelX, pixelY, playerWidth, playerHeight);

        if (isValidGrid(gridX, gridY)) {
            //下层被挡住的格子不能操作，框先标红
            if (currentLayer > 0 && hasBlockBelow(gridX, gridY, currentLayer)) {
                g.setColor(Color.red);
            } else if (currentLayer == 0) {
                g.setColor(Color.white);
            } else if (currentLayer == 1) {
                g.setColor(new Color(255, 255, 0, 180));
            } else {
                g.setColor(new Color(0, 170, 255, 200));
            }
            int screenX = (int) ((gridX - cameraX) * blockSize);
            int screenY = (int) ((gridY - cameraY) * blockSize);
            g.drawRect(screenX, screenY, blockSize, blockSize);
        }
    }

    //当前层下面任意一层有方块，就说明这一格被挡住了
    private boolean hasBlockBelow(int gridX, int gridY, int layer) {
        for (int i = 0; i < layer; i++) {
            if (gameMap.getBlock(gridX, gridY, i) != GameMap.AIR) return true;
        }
        return false;
    }

    private boolean isValidGrid(int x, int y) {
        return x >= 0 && x < mapWidth && y >= 0 && y < mapHeigh;
    }

    private int blockHardness(int mouseCurrentBlockType) {
        if (mouseCurrentBlockType == GameMap.DIRT) return LOW_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.GRASSBLOCK) return LOW_MAX_BREAK_PROGRESS;

        return -1;
    }

    private void breakBlock() {
        if (isLeftMouseDown) {
            boolean isBreak = false;
            int currentGridX = getGridX(mouseX);
            int currentGridY = getGridY(mouseY);

            int targetBlock = gameMap.getBlock(currentGridX, currentGridY, currentLayer);

            if (!isValidGrid(currentGridX, currentGridY) || targetBlock == GameMap.AIR) {
                breakProgress = 0;
                breakTargetX = -1;
                return;
            }

            if (currentLayer > 0 && hasBlockBelow(currentGridX, currentGridY, currentLayer)) {
                breakProgress = 0;
                breakTargetX = -1;
                return;
            }

            if (currentGridX != breakTargetX || currentGridY != breakTargetY) {
                breakTargetX = currentGridX;
                breakTargetY = currentGridY;
                breakProgress = 0;
            }
            breakProgress++;

            int hardness = blockHardness(targetBlock);
            if (hardness != -1 && breakProgress >= hardness) {
                isBreak = true;
            }

            if (isBreak) {
                gameMap.setBlock(currentGridX, currentGridY, currentLayer, GameMap.AIR);
                breakProgress = 0;
                breakTargetX = -1;
            }
        } else {
            breakProgress = 0;
        }
    }

    private void plantBlock() {
        if (isRightMouseDown) {
            int gridX = getGridX(mouseX);
            int gridY = getGridY(mouseY);

            if (!isValidGrid(gridX, gridY)) return;

            if (currentLayer > 0 && hasBlockBelow(gridX, gridY, currentLayer)) {
                return;
            }

            if (gameMap.getBlock(gridX, gridY, currentLayer) == GameMap.AIR) {

                if (currentLayer == 0) {
                    int pLeft = (int) playerX;
                    int pRight = (int) (playerX + 0.5);
                    int pTop = (int) (playerY - 1.9);
                    int pBottom = (int) playerY;

                    if (gridX >= pLeft && gridX <= pRight && gridY >= pTop && gridY <= pBottom) {
                        return;
                    }
                }
                gameMap.setBlock(gridX, gridY, currentLayer, plantBlockType);
            }
        }
    }

    private void playerMove() {

        int bodyGridY = (int) (playerY - 0.5);
        int headGridY = (int) (playerY - 1.5);

        if (left) {
            int nextGridX = (int) (playerX - speed);

            if (gameMap.getBlock(nextGridX, bodyGridY) == GameMap.AIR && gameMap.getBlock(nextGridX, headGridY) == GameMap.AIR) {
                playerX -= speed;
            }
        }
        if (right) {
            int nextGridX = (int) (playerX + speed + playerWidth / (double) blockSize);

            if (gameMap.getBlock(nextGridX, bodyGridY) == GameMap.AIR && gameMap.getBlock(nextGridX, headGridY) == GameMap.AIR) {
                playerX += speed;
            }
        }

        if (playerX < 0) playerX = 0;
        if (playerY < 0) playerY = 0;
        if (playerX > mapWidth) playerX = mapWidth - 1;


        velocityY += GRAVITY;
        double nextY = playerY + velocityY;

        if (velocityY < 0) {
            int nextHeadGridY = (int) Math.floor(nextY - 1.9);
            int nextLeftGridX = (int) Math.floor(playerX);
            int nextRightGridX = (int) Math.floor(playerX + 0.49);

            if (isSolid(nextLeftGridX, nextHeadGridY) || isSolid(nextRightGridX, nextHeadGridY)) {
                playerY = nextHeadGridY + 1 + 1.9;
                velocityY = 0;
            } else {
                playerY = nextY;
            }
        } else {
            playerY = nextY;
        }

        int footGridY = (int) playerY;

        int leftFootX = (int) playerX;
        int rightFootX = (int) (playerX + 0.49);

        boolean leftOnGround = gameMap.getBlock(leftFootX, footGridY) != GameMap.AIR;
        boolean rightOnGround = gameMap.getBlock(rightFootX, footGridY) != GameMap.AIR;

        if (leftOnGround || rightOnGround) {
            playerY = footGridY;
            velocityY = 0;
            isJumping = false;
        } else {
            isJumping = true;
        }

        double screenGridWidth = getWidth() / (double) blockSize;
        double screenGridHeight = getHeight() / (double) blockSize;

        double targetCameraX = playerX - screenGridWidth / 2.0;
        double targetCameraY = playerY - screenGridHeight / 2.0;

        double maxCameraX = mapWidth - screenGridWidth;
        double maxCameraY = mapHeigh - screenGridHeight;

        if (targetCameraX < 0) targetCameraX = 0;
        if (targetCameraY < 0) targetCameraY = 0;
        if (targetCameraX > maxCameraX) targetCameraX = maxCameraX;
        if (targetCameraY > maxCameraY) targetCameraY = maxCameraY;

        cameraX += (targetCameraX - cameraX) * 0.1;
        cameraY += (targetCameraY - cameraY) * 0.1;

        if (cameraX < 0) cameraX = 0;
        if (cameraY < 0) cameraY = 0;
        if (cameraX > maxCameraX) cameraX = maxCameraX;
        if (cameraY > maxCameraY) cameraY = maxCameraY;
    }

    private void updateGame() {
        breakBlock();
        plantBlock();
        playerMove();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_A) {
            left = true;
        }
        if (key == KeyEvent.VK_D) {
            right = true;
        }
        if ((key == KeyEvent.VK_SPACE || key == KeyEvent.VK_W) && !isJumping) {
            velocityY = JUMP_POWER;
            isJumping = true;
        }
        if (key == KeyEvent.VK_1) {
            plantBlockType = GameMap.DIRT;
        }
        if (key == KeyEvent.VK_2) {
            plantBlockType = GameMap.GRASSBLOCK;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_A) {
            left = false;
        }
        if (key == KeyEvent.VK_D) {
            right = false;
        }
    }


    @Override
    public void mousePressed(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
        int mouse = e.getButton();
        if (mouse == MouseEvent.BUTTON1) {
            isLeftMouseDown = true;
        } else if (mouse == MouseEvent.BUTTON2) {
            //0、1、2 三层可操作，第 3 层是纯背景底板，不参与切换
            currentLayer++;
            if (currentLayer > 2) {
                currentLayer = 0;
            }
        } else if (mouse == MouseEvent.BUTTON3) {
            isRightMouseDown = true;
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        int mouse = e.getButton();
        if (mouse == MouseEvent.BUTTON1) {
            isLeftMouseDown = false;
        } else if (mouse == MouseEvent.BUTTON3) {
            isRightMouseDown = false;
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }


    public static void main(String[] args) {
        JFrame jFrame = new JFrame("2D Minecraft - 测试");
        jFrame.setDefaultCloseOperation(3);
        jFrame.add(new GamePanel());
        jFrame.setSize(612, 635);
        jFrame.setLocationRelativeTo(null);

        jFrame.setVisible(true);
    }
}