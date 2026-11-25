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
    private int mapWidth = 20;
    private int mapHeigh = 20;
    private int blockSize = 30;
    private int playerWidth = (int) (0.5 * blockSize);
    private int playerHeight = (int) (1.9 * blockSize);
    private int breakTargetX = -1;
    private int breakTargetY = -1;
    private int breakProgress = 0;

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

    private final int MIN_MAX_BREAK_PROGRESS = 1;
    private final int LOW_MAX_BREAK_PROGRESS = 20;
    private final int MED_MAX_BREAK_PROGRESS = 40;
    private final int HIG_MAX_BREAK_PROGRESS = 60;
    private final int PRO_MAX_BREAK_PROGRESS = 120;
    private final int MAX_MAX_BREAK_PROGRESS = 600;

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

        Color blockColor = Color.BLACK;

        if (blockType == GameMap.DIRT) {
            if (layer == 0) blockColor = new Color(139, 69, 19);
            else if (layer == 1) blockColor = new Color(110, 55, 15);
            else if (layer == 2) blockColor = new Color(90, 45, 10);

            g.setColor(blockColor);
            g.fillRect(x * blockSize, y * blockSize, blockSize, blockSize);

            if (layer == 0&&currentLayer==0) {
                g.setColor(darkGray);
            }else if (layer==1&&currentLayer==1){
                g.setColor(darkGray);
            } else if (layer == 1) {
                g.setColor(transGray);
            } else {
                g.setColor(veryTransGray);
            }
            g.drawRect((x * blockSize), (y * blockSize), blockSize, blockSize);

        } else if (blockType == GameMap.GRASSBLOCK) {
            if (layer == 0) blockColor = new Color(139, 69, 19);
            else if (layer == 1) blockColor = new Color(110, 55, 15);
            else if (layer == 2) blockColor = new Color(90, 45, 10);

            g.setColor(blockColor);
            g.fillRect(x * blockSize, y * blockSize, blockSize, blockSize);

            Color grassColor = Color.BLACK;
            if (layer == 0) grassColor = Color.green;
            else if (layer == 1) grassColor = new Color(0, 130, 0);
            else if (layer == 2) grassColor = new Color(0, 100, 0);

            g.setColor(grassColor);
            g.fillRect(x * blockSize, y * blockSize, blockSize, blockSize / 3);

            if (layer == 0&&currentLayer==0) {
                g.setColor(darkGray);
            }else if (layer==1&&currentLayer==1){
                g.setColor(darkGray);
            } else if (layer == 1) {
                g.setColor(transGray);
            } else {
                g.setColor(veryTransGray);
            }
            g.drawRect((x * blockSize), (y * blockSize), blockSize, blockSize);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(skyBlue);
        g.fillRect(0, 0, getWidth(), getHeight());

        for (int layer = 2; layer >= 0; layer--) {
            for (int x = 0; x < mapWidth; x++) {
                for (int y = 0; y < mapHeigh; y++) {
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
                g.fillRect(breakTargetX * blockSize, breakTargetY * blockSize, blockSize, blockSize);
            }
        }

        g.setColor(Color.RED);
        int pixelX = (int) (playerX * blockSize);
        int pixelY = (int) ((playerY - 1.9) * blockSize);
        g.fillRect(pixelX, pixelY, playerWidth, playerHeight);

        if (isValidGrid(mouseX / blockSize, mouseY / blockSize)) {
            int gridX = mouseX / blockSize;
            int gridY = mouseY / blockSize;

            if (currentLayer == 0) {
                g.setColor(Color.white);
            } else if (gameMap.getBlock(gridX, gridY, 0) != GameMap.AIR) {
                g.setColor(Color.red);
            } else {
                g.setColor(new Color(255, 255, 0, 180));
            }
            g.drawRect(((mouseX / blockSize) * blockSize), ((mouseY / blockSize) * blockSize), blockSize, blockSize);
        }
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
            int currentGridX = mouseX / blockSize;
            int currentGridY = mouseY / blockSize;

            int targetBlock = gameMap.getBlock(currentGridX, currentGridY, currentLayer);

            if (!isValidGrid(currentGridX, currentGridY) || targetBlock == GameMap.AIR) {
                breakProgress = 0;
                breakTargetX = -1;
                return;
            }

            if (currentLayer == 1 && gameMap.getBlock(currentGridX, currentGridY, 0) != GameMap.AIR) {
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
            int gridX = mouseX / blockSize;
            int gridY = mouseY / blockSize;

            if (!isValidGrid(gridX, gridY)) return;

            if (currentLayer == 1 && gameMap.getBlock(gridX, gridY, 0) != GameMap.AIR) {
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
            currentLayer = (currentLayer == 0) ? 1 : 0;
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