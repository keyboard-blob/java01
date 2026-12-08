package OnlineGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

//游戏主面板，负责渲染、移动、挖放方块和状态栏
public class GamePanel extends JPanel implements KeyListener, MouseListener, MouseMotionListener, MouseWheelListener {

    private GameMap gameMap;

    //血量、饥饿、护甲
    private int hp = 20;
    private int maxHp = 20;
    private int hg = 20;
    private int maxHg = 20;
    private int am = 0;
    private int maxAm = 20;
    private int plantBlockType = GameMap.AIR;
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
    private int selectedSlot = 0;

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

    //天空
    private static final Color SKY_BLUE = new Color(135, 206, 235);

    //泥土
    private static final Color COLOR_DIRT_FG = new Color(139, 69, 19);
    private static final Color COLOR_DIRT_MID = new Color(110, 55, 15);
    private static final Color COLOR_DIRT_BG = new Color(90, 45, 10);
    private static final Color COLOR_DIRT_FAR = new Color(70, 35, 8);

    //草方块的草部分
    private static final Color COLOR_GRASS_FG = Color.green;
    private static final Color COLOR_GRASS_MID = new Color(0, 130, 0);
    private static final Color COLOR_GRASS_BG = new Color(0, 100, 0);
    private static final Color COLOR_GRASS_FAR = new Color(0, 72, 0);

    //石头
    private static final Color COLOR_STONE_FG = new Color(130, 130, 130);
    private static final Color COLOR_STONE_MID = new Color(90, 90, 90);
    private static final Color COLOR_STONE_BG = new Color(60, 60, 60);
    private static final Color COLOR_STONE_FAR = new Color(35, 35, 35);

    //木头
    private static final Color COLOR_WOOD_FG = new Color(101, 67, 33);
    private static final Color COLOR_WOOD_MID = new Color(70, 45, 20);
    private static final Color COLOR_WOOD_BG = new Color(50, 30, 10);
    private static final Color COLOR_WOOD_FAR = new Color(38, 25, 10);

    //树叶
    private static final Color COLOR_LEAVES_FG = new Color(34, 139, 34);
    private static final Color COLOR_LEAVES_MID = new Color(25, 110, 25);
    private static final Color COLOR_LEAVES_BG = new Color(18, 78, 18);
    private static final Color COLOR_LEAVES_FAR = new Color(13, 59, 13);

    //木板
    private static final Color COLOR_PLANKS_FG = new Color(184, 148, 95);
    private static final Color COLOR_PLANKS_MID = new Color(143, 110, 66);
    private static final Color COLOR_PLANKS_BG = new Color(99, 78, 45);
    private static final Color COLOR_PLANKS_FAR = new Color(70, 65, 40);

    //方块描边
    private static final Color COLOR_LINE_DARK = new Color(50, 50, 50);
    private static final Color COLOR_LINE_TRANS = new Color(50, 50, 50, 50);
    private static final Color COLOR_LINE_VERY_TRANS = new Color(50, 50, 50, 75);
    private static final Color COLOR_LINE_VERY_VERY_TRANS = new Color(50, 50, 50, 90);

    //描边查表，行是当前选中层，列是方块所在层，越远越淡
    private static final Color[][] LINE_TABLE = {
            {COLOR_LINE_DARK, COLOR_LINE_TRANS, COLOR_LINE_VERY_TRANS, COLOR_LINE_VERY_VERY_TRANS},
            {COLOR_LINE_TRANS, COLOR_LINE_DARK, COLOR_LINE_TRANS, COLOR_LINE_VERY_TRANS},
            {COLOR_LINE_VERY_TRANS, COLOR_LINE_TRANS, COLOR_LINE_DARK, COLOR_LINE_TRANS},
    };

    //快捷栏九格，每格最多堆64个
    private static ItemStack[] hotbar = new ItemStack[9];

    private final int MIN_MAX_BREAK_PROGRESS = 1;
    private final int LOW_MAX_BREAK_PROGRESS = 20;
    private final int MED_MAX_BREAK_PROGRESS = 40;
    private final int HIG_MAX_BREAK_PROGRESS = 60;
    private final int PRO_MAX_BREAK_PROGRESS = 120;
    private final int MAX_MAX_BREAK_PROGRESS = 600;

    //玩家能操作方块的最远距离（格）
    private final double REACH_DISTANCE = 6.0;

    //屏幕像素换成网格坐标，要加回摄像机偏移
    private int getGridX(int screenPixelX) {
        return (int) (screenPixelX / (double) blockSize + cameraX);
    }

    private int getGridY(int screenPixelY) {
        return (int) (screenPixelY / (double) blockSize + cameraY);
    }

    //16毫秒一帧，先更新再重画
    public GamePanel() {
        gameMap = new GameMap(mapWidth, mapHeigh);
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);
        this.addMouseWheelListener(this);

        hotbar[0]=new ItemStack(GameMap.DIRT,64);
        hotbar[1]=new ItemStack(GameMap.DIRT,64);

        new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateGame();
                repaint();
            }
        }).start();
    }

    //先堆到已有的那一堆，堆满再找空格
    private void addItemToInventory(int type) {
        if (type == GameMap.AIR) return;

        for (ItemStack i : hotbar) {
            if (i != null && i.type == type && i.count != 64) {
                i.count++;
                return;
            }
        }

        for (int i = 0; i < 9; i++) {
            if (hotbar[i] == null) {
                hotbar[i] = new ItemStack(type, 1);
                return;
            }
        }
    }

    private boolean isSolid(int gridX, int gridY) {
        return gameMap.getBlock(gridX, gridY) != GameMap.AIR;
    }

    //左上角三条状态，底部快捷栏
    private void drawHUD(Graphics g) {
        g.setColor(Color.black);
        int x = 20;
        int y = 20;
        for (int i = 0; i < maxHp; i++) {
            x = 20 + i * 20;
            g.fillRoundRect(x, y, 16, 16, 4, 4);
        }

        g.setColor(Color.red);
        x = 20;
        for (int i = 0; i < hp; i++) {
            x = 20 + i * 20;
            g.fillRoundRect(x, y, 16, 16, 4, 4);
        }

        g.setColor(Color.black);
        x = 20;
        y = 40;
        for (int i = 0; i < maxHg; i++) {
            x = 20 + i * 20;
            g.fillRect(x, y, 16, 16);
        }

        g.setColor(Color.yellow);
        x = 20;
        for (int i = 0; i < hg; i++) {
            x = 20 + i * 20;
            g.fillRect(x, y, 16, 16);
        }

        g.setColor(Color.white);
        x = 20;
        y = 60;
        for (int i = 0; i < am; i++) {
            x = 20 + i * 20;
            g.fillRect(x, y, 16, 16);
        }

        int slotSize = 40;
        int hotbarWidth = slotSize * 9;
        int startX = (getWidth() - hotbarWidth) / 2;
        int startY = getHeight() - slotSize - 10;

        for (int i = 0; i < 9; i++) {
            x = startX + i * slotSize;
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(x, startY, slotSize, slotSize);

            if (i == selectedSlot) {
                g.setColor(Color.WHITE);
                g.drawRect(x, startY, slotSize, slotSize);
                g.drawRect(x + 1, startY + 1, slotSize - 2, slotSize - 2);
            } else {
                g.setColor(Color.GRAY);
                g.drawRect(x, startY, slotSize, slotSize);
            }
        }

        for (int i = 0; i < 9; i++) {
            ItemStack stack = hotbar[i];
            if (stack == null || stack.type == GameMap.AIR) continue;

            int slotX = startX + i * slotSize;

            int padding = 4;
            int drawSize = slotSize - padding * 2;
            int drawX = slotX + padding;
            int drawY = startY + padding;

            if (setBlockColor(g, 0, stack.type, false)) {
                g.fillRect(drawX, drawY, drawSize, drawSize);

                if (stack.type == GameMap.GRASS_BLOCK) {
                    setBlockColor(g, 0, stack.type, true);
                    g.fillRect(drawX, drawY, drawSize, drawSize / 3);
                }
            }
            if (stack.count > 0) {
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 14));

                g.drawString(String.valueOf(stack.count), slotX + slotSize - 18, startY + slotSize - 4);
            }
        }

    }

    private void drawBlock(Graphics g, int x, int y, int layer, int blockType) {
        if (blockType == GameMap.AIR) return;

        //世界坐标减摄像机偏移才是屏幕坐标
        int screenX = x * blockSize - (int) (cameraX * blockSize);
        int screenY = y * blockSize - (int) (cameraY * blockSize);

        //先按方块种类把画笔换成底色，认不出的方块直接不画
        if (!setBlockColor(g, layer, blockType, false)) return;
        g.fillRect(screenX, screenY, blockSize, blockSize);

        //草方块上面那一条单独上色
        if (blockType == GameMap.GRASS_BLOCK) {
            setBlockColor(g, layer, blockType, true);
            g.fillRect(screenX, screenY, blockSize, blockSize / 3);
        }

        setLineColor(g, layer);
        g.drawRect(screenX, screenY, blockSize, blockSize);
    }

    //按方块种类和所在层给画笔上色，top 为 true 时取草方块顶上那一条
    private boolean setBlockColor(Graphics g, int layer, int blockType, boolean top) {
        if (top) {
            if (layer == 0) g.setColor(COLOR_GRASS_FG);
            else if (layer == 1) g.setColor(COLOR_GRASS_MID);
            else if (layer == 2) g.setColor(COLOR_GRASS_BG);
            else g.setColor(COLOR_GRASS_FAR);
            return true;
        }

        if (blockType == GameMap.DIRT || blockType == GameMap.GRASS_BLOCK) {
            if (layer == 0) g.setColor(COLOR_DIRT_FG);
            else if (layer == 1) g.setColor(COLOR_DIRT_MID);
            else if (layer == 2) g.setColor(COLOR_DIRT_BG);
            else g.setColor(COLOR_DIRT_FAR);

        } else if (blockType == GameMap.STONE) {
            if (layer == 0) g.setColor(COLOR_STONE_FG);
            else if (layer == 1) g.setColor(COLOR_STONE_MID);
            else if (layer == 2) g.setColor(COLOR_STONE_BG);
            else g.setColor(COLOR_STONE_FAR);

        } else if (blockType == GameMap.WOOD) {
            if (layer == 0) g.setColor(COLOR_WOOD_FG);
            else if (layer == 1) g.setColor(COLOR_WOOD_MID);
            else if (layer == 2) g.setColor(COLOR_WOOD_BG);
            else g.setColor(COLOR_WOOD_FAR);

        } else if (blockType == GameMap.LEAVES) {
            if (layer == 0) g.setColor(COLOR_LEAVES_FG);
            else if (layer == 1) g.setColor(COLOR_LEAVES_MID);
            else if (layer == 2) g.setColor(COLOR_LEAVES_BG);
            else g.setColor(COLOR_LEAVES_FAR);

        } else if (blockType == GameMap.PLANKS) {
            if (layer == 0) g.setColor(COLOR_PLANKS_FG);
            else if (layer == 1) g.setColor(COLOR_PLANKS_MID);
            else if (layer == 2) g.setColor(COLOR_PLANKS_BG);
            else g.setColor(COLOR_PLANKS_FAR);

        } else {
            return false;
        }
        return true;
    }

    //描边颜色，行是当前选中层、列是方块所在层，离选中层越远越淡
    private void setLineColor(Graphics g, int layer) {
        g.setColor(LINE_TABLE[currentLayer][layer]);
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

        g.setColor(SKY_BLUE);
        g.fillRect(0, 0, getWidth(), getHeight());

        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                //一列只画最上面那层，空了才往下翻
                int fgBlock = gameMap.getBlock(x, y, 0);
                if (fgBlock != GameMap.AIR) {
                    drawBlock(g, x, y, 0, fgBlock);
                    continue;
                }

                int midBlock = gameMap.getBlock(x, y, 1);
                if (midBlock != GameMap.AIR) {
                    drawBlock(g, x, y, 1, midBlock);
                    continue;
                }

                int bgBlock = gameMap.getBlock(x, y, 2);
                if (bgBlock != GameMap.AIR) {
                    drawBlock(g, x, y, 2, bgBlock);
                    continue;
                }

                int farBlock = gameMap.getBlock(x, y, 3);
                if (farBlock != GameMap.AIR) {
                    drawBlock(g, x, y, 3, farBlock);
                }
            }
        }

        //挖掘进度，越挖越黑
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

        //玩家先画个红块顶着
        g.setColor(Color.RED);
        int pixelX = (int) ((playerX - cameraX) * blockSize);
        int pixelY = (int) ((playerY - cameraY - 1.9) * blockSize);
        g.fillRect(pixelX, pixelY, playerWidth, playerHeight);

        if (isValidGrid(gridX, gridY)) {
            boolean reachable = isWithinReach(gridX, gridY);

            if (!reachable) {
                g.setColor(Color.RED);              //够不着
            } else if (currentLayer > 0 && hasBlockBelow(gridX, gridY, currentLayer)) {
                g.setColor(Color.red);              //被下层挡住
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

            //够不着的时候再打个叉，和「被挡住」区分开
            if (!reachable) {
                g.drawLine(screenX, screenY, screenX + blockSize, screenY + blockSize);
                g.drawLine(screenX + blockSize, screenY, screenX, screenY + blockSize);
            }

            drawHUD(g);
        }
    }

    //检查目标方块是否在玩家的交互距离内
    private boolean isWithinReach(int targetX, int targetY) {
        //玩家中心点（X 加半格，Y 减去身高的一半）
        double pCenterX = playerX + 0.25;
        double pCenterY = playerY - 0.95;

        //目标方块中心点（网格坐标加半格）
        double tCenterX = targetX + 0.5;
        double tCenterY = targetY + 0.5;

        double distance = Math.sqrt(Math.pow(tCenterX - pCenterX, 2) + Math.pow(tCenterY - pCenterY, 2));

        return distance <= REACH_DISTANCE;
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

    //越硬挖得越久，返回-1就是挖不动
    private int blockHardness(int mouseCurrentBlockType) {
        if (mouseCurrentBlockType == GameMap.DIRT) return LOW_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.GRASS_BLOCK) return LOW_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.STONE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.WOOD) return MED_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.LEAVES) return MIN_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.PLANKS) return MED_MAX_BREAK_PROGRESS;

        return -1;
    }

    //按住左键，钉子钉在同一个格子才累积进度
    private void breakBlock() {
        if (isLeftMouseDown) {
            boolean isBreak = false;
            int currentGridX = getGridX(mouseX);
            int currentGridY = getGridY(mouseY);

            int targetBlock = gameMap.getBlock(currentGridX, currentGridY, currentLayer);

            if (!isValidGrid(currentGridX, currentGridY) || targetBlock == GameMap.AIR
                    || !isWithinReach(currentGridX, currentGridY)) {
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
                int brokenType = gameMap.getBlock(currentGridX, currentGridY, currentLayer);
                gameMap.setBlock(currentGridX, currentGridY, currentLayer, GameMap.AIR);

                addItemToInventory(brokenType);

                breakProgress = 0;
                breakTargetX = -1;
            }
        } else {
            breakProgress = 0;
        }
    }

    //右键放方块，放完扣数量
    private void plantBlock() {
        if (isRightMouseDown) {
            int gridX = getGridX(mouseX);
            int gridY = getGridY(mouseY);

            if (!isValidGrid(gridX, gridY) || !isWithinReach(gridX, gridY)) return;

            if (currentLayer > 0 && hasBlockBelow(gridX, gridY, currentLayer)) return;

            ItemStack currentItem = hotbar[selectedSlot];
            if (currentItem == null || currentItem.count <= 0) return;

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
                gameMap.setBlock(gridX, gridY, currentLayer, currentItem.type);
                hotbar[selectedSlot].count--;
                if (hotbar[selectedSlot].count <= 0) hotbar[selectedSlot] = null;
            }
        }
    }

    private void playerMove() {

        int bodyGridY = (int) (playerY - 0.5);
        int headGridY = (int) (playerY - 1.5);

        //左右分开判，下一个格子实心就不动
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


        //竖直先算目的地，头顶撞到就贴住天花板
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

        //脚下任意一只踩实就算落地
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

        //摄像机追着玩家跑，乘0.1留一点延迟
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

    //每帧的顺序，先挖放再移动
    private void updateGame() {
        breakBlock();
        plantBlock();
        playerMove();
    }

    //W跳、空格切层、数字键选格子
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_A) {
            left = true;
        }
        if (key == KeyEvent.VK_D) {
            right = true;
        }
        if (key == KeyEvent.VK_W && !isJumping) {
            velocityY = JUMP_POWER;
            isJumping = true;
        }

        if (key == KeyEvent.VK_SPACE) {
            currentLayer++;
            if (currentLayer > 2) {
                currentLayer = 0;
            }
        }
        if (key == KeyEvent.VK_1) selectedSlot = 0;
        if (key == KeyEvent.VK_2) selectedSlot = 1;
        if (key == KeyEvent.VK_3) selectedSlot = 2;
        if (key == KeyEvent.VK_4) selectedSlot = 3;
        if (key == KeyEvent.VK_5) selectedSlot = 4;
        if (key == KeyEvent.VK_6) selectedSlot = 5;
        if (key == KeyEvent.VK_7) selectedSlot = 6;
        if (key == KeyEvent.VK_8) selectedSlot = 7;
        if (key == KeyEvent.VK_9) selectedSlot = 8;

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
        } else if (mouse == MouseEvent.BUTTON3) {

            isRightMouseDown = true;
        }
    }

    //滚轮换快捷栏
    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        int rotation = e.getWheelRotation();

        if (rotation > 0) {
            selectedSlot++;
            if (selectedSlot > 8) {
                selectedSlot = 0;
            }
        } else if (rotation < 0) {
            selectedSlot--;
            if (selectedSlot <= 0) {
                selectedSlot = 8;
            }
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
        JFrame jFrame = new JFrame("2.5D 沙盒游戏 - 测试");
        jFrame.setDefaultCloseOperation(3);
        jFrame.add(new GamePanel());
        jFrame.setSize(612, 635);
        jFrame.setLocationRelativeTo(null);

        jFrame.setVisible(true);
    }
}

//快捷栏里的一格，类型加数量
class ItemStack {
    int type;
    int count;

    public ItemStack(int type, int count) {
        this.type = type;
        this.count = count;
    }
}