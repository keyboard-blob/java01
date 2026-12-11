package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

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
    private int selectedSlot = 0;

    private long lastUpdateTime = System.currentTimeMillis();

    private double cameraX = 0;
    private double cameraY = 0;
    private static final int SPAWN_X = 10;
    private double playerX = SPAWN_X;
    private double playerY = 3;
    private double speed = 0.075;
    private double velocityY = 0;
    //饱和度：比饱食度先被消耗，画成鸡腿外圈的金边
    private double saturation = 5;

    //饥饿值攒到 10 就掉一格饱食度
    private double hungerAccum = 0;
    //饿到 0 之后扣血的计时，秒
    private double starveTimer = 0;

    //水流动的节流计数
    private int waterTick = 0;
    private int grassTick = 0;

    //地上的掉落物
    private final java.util.List<DroppedItem> drops = new java.util.ArrayList<>();

    //所有熔炉的状态，键是 x、y 打包
    private final java.util.Map<Long, FurnaceState> furnaces = new java.util.HashMap<>();

    //正开着哪个熔炉
    private boolean furnaceOpen = false;
    private int furnaceX = -1;
    private int furnaceY = -1;

    //烧一个东西要几秒
    private static final double SMELT_SECONDS = 8;

    //掉落物下落的重力
    private static final double DROP_GRAVITY = 0.02;

    //世界更新用的随机数，别每次都 new
    private final java.util.Random random = new java.util.Random();

    //水只算玩家周围这么远
    private static final int WATER_RADIUS = 56;

    //草的随机刻：范围放大到 40，抽样数按面积同比例放大，密度不变
    private static final int GRASS_RADIUS = 40;
    private static final int GRASS_SAMPLES = 48;

    //氧气：头顶在水里才掉，出水慢慢回
    private int air = 20;
    private static final int MAX_AIR = 20;
    private double airAccum = 0;
    private double airRegenAccum = 0;

    //刚破掉的那颗气泡，闪几帧
    private int airBurstIndex = -1;
    private int airBurstTimer = 0;

    //回血计时，秒
    private double regenTimer = 0;
    //掉饱食度时鸡腿也闪一下
    private int foodFlash = 0;
    //鸡腿外面套一圈金边，满格用厚的，零头用薄的

    //双击同方向键才起跑，300 毫秒内算双击
    private static final long DOUBLE_TAP_MS = 300;
    private long lastATap = 0;
    private long lastDTap = 0;

    //潜行：走得慢，还不会掉下边缘
    private boolean sneaking = false;

    //是否在跑
    private boolean sprinting = false;

    //受伤后血条要闪几帧，0 表示不闪
    private int hurtFlash = 0;

    //空中到过的最高点，落地时算摔落高度
    private double fallPeakY = 0;
    private double breakProgress = 0;
    private final double GRAVITY = 0.015;
    private final double JUMP_POWER = -0.22;

    private boolean left, right;
    //W 有没有按住，水里上浮要看它
    private boolean upHeld = false;
    private boolean isJumping = false;
    private boolean isLeftMouseDown = false;
    //背包或者工作台开着的时候，世界照跑但不挖不放
    private boolean inventoryOpen = false;
    private boolean tableOpen = false;

    //背包上面的三排存储，共 27 格
    private ItemStack[] storage = new ItemStack[27];

    //鼠标上吸附着的那一堆
    private ItemStack cursorStack = null;

    //合成格，大小 2 或 3
    private ItemStack[] craftGrid = new ItemStack[9];
    private int craftSize = 2;

    private static final int SLOT = 40;
    private boolean isRightMouseDown = false;

    //天空
    private static final Color SKY_BLUE = new Color(135, 206, 235);

    //快捷栏九格，每格最多堆64个
    private static ItemStack[] hotbar = new ItemStack[9];

    //deltaTime 是 16 毫秒的倍数，一秒大约 62.5 个进度单位
    private static final double PROGRESS_PER_SECOND = 62.5;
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
        Textures.loadImages();
        Textures.scaleBlockImages(blockSize);

        PlayerRenderer.load("res/player/steve.png");

        //出生点贴到地表上，别从半空往下掉
        setSpawnOnGround();
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);
        this.addMouseWheelListener(this);

        hotbar[0]=new ItemStack(GameMap.diamond_axe,1);

        new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateGame();
                repaint();
            }
        }).start();
    }

    //把玩家放到出生点那一列的地表上
    private void setSpawnOnGround() {
        playerX = SPAWN_X;
        playerY = gameMap.getSurfaceHeight(SPAWN_X);
        velocityY = 0;
        fallPeakY = playerY;
    }

    //往背包里塞，塞不下的把剩下的返回，一个都塞不下就返回原数
    private int addItemToInventory(int type, int count) {
        if (type == GameMap.AIR || count <= 0) return 0;

        //先堆到已有的那一堆，工具不叠
        if (!GameMap.isTool(type)) {
            for (ItemStack i : hotbar) {
                if (i == null || i.type != type) continue;

                int room = 64 - i.count;
                if (room <= 0) continue;

                int put = Math.min(room, count);
                i.count += put;
                count -= put;

                if (count <= 0) return 0;
            }
        }

        //先堆进背包里已有的同类
        if (!GameMap.isTool(type)) {
            for (ItemStack i : storage) {
                if (i == null || i.type != type) continue;

                int room = 64 - i.count;
                if (room <= 0) continue;

                int put = Math.min(room, count);
                i.count += put;
                count -= put;

                if (count <= 0) return 0;
            }
        }

        //再找空格：先快捷栏，再背包
        for (int i = 0; i < 9 && count > 0; i++) {
            if (hotbar[i] != null) continue;

            int put = Math.min(64, count);
            hotbar[i] = new ItemStack(type, put);
            count -= put;
        }

        for (int i = 0; i < 27 && count > 0; i++) {
            if (storage[i] != null) continue;

            int put = Math.min(64, count);
            storage[i] = new ItemStack(type, put);
            count -= put;
        }

        return count;
    }

    private void addItemToInventory(int type) {
        addItemToInventory(type, 1);
    }

    //挡人的方块，水是能走进去的
    private boolean isSolid(int gridX, int gridY) {
        int block = gameMap.getBlock(gridX, gridY, 0);
        return block != GameMap.AIR && block != GameMap.WATER && block != GameMap.TORCH;
    }

    //脚下那格是不是水；按脚判，人才浮得满，不然半身就卡住
    private boolean isInWater() {
        int x1 = (int) Math.floor(playerX);
        int x2 = (int) Math.floor(playerX + 0.49);
        int feet = (int) Math.floor(playerY - 0.2);

        return gameMap.getBlock(x1, feet, 0) == GameMap.WATER
                || gameMap.getBlock(x2, feet, 0) == GameMap.WATER;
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

        BlockRenderer renderer = new BlockRenderer(gameMap, blockSize, cameraX, cameraY,
                currentLayer, hideHighlight);

        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                //先从近处往外找，碰到不透明的就停，后面的都被挡住了
                int from = -1;
                for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
                    int block = gameMap.getBlock(x, y, layer);
                    if (block == GameMap.AIR) continue;

                    from = layer;
                    if (!BlockRenderer.isSeeThrough(block)) break;
                }
                if (from < 0) continue;

                //再从远往近画，叶子的镂空才透得出后面那层
                for (int layer = from; layer >= 0; layer--) {
                    int block = gameMap.getBlock(x, y, layer);
                    if (block == GameMap.AIR) continue;

                    renderer.draw(g, x, y, layer, block, layer == from);
                }
            }
        }

        //地上的掉落物，画在方块上面
        for (DroppedItem d : drops) {
            int dropX = (int) ((d.x - cameraX) * blockSize);
            int dropY = (int) ((d.y - cameraY) * blockSize);
            int dropSize = blockSize / 4;

            //原版那样轻轻上下浮，靠 sin 慢慢晃
            int bob = (int) (Math.sin(d.age * 0.12) * 2.5);
            dropY += bob - 4;

            //底下垫一层半透明白，洞里太黑的时候才看得见
            g.setColor(new Color(255, 255, 255, 90));
            g.fillRect(dropX - 2, dropY - 2, dropSize + 4, dropSize + 4);

            g.setColor(new Color(255, 255, 255, 170));
            g.drawRect(dropX - 2, dropY - 2, dropSize + 4, dropSize + 4);

            HudRenderer.drawItemIcon(g, d.type, d.count, dropX, dropY, dropSize);
        }

        //挖掘进度，越挖越黑
        if (isLeftMouseDown && breakTargetX != -1 && breakTargetY != -1) {
            int targetBlockType = gameMap.getBlock(breakTargetX, breakTargetY, currentLayer);
            double maxProgress = breakNeeded(targetBlockType);

            if (maxProgress != -1 && breakProgress > 0) {
                float percent = (float) (breakProgress / maxProgress);
                if (percent > 1.0f) percent = 1.0f;

                //跟原版一样，用十张裂纹图表示进度
                int stage = (int) (percent * 10);
                if (stage > 9) stage = 9;

                java.awt.image.BufferedImage crack = Textures.breakStages[stage];

                int screenX = (int) ((breakTargetX - cameraX) * blockSize);
                int screenY = (int) ((breakTargetY - cameraY) * blockSize);

                if (crack != null) {
                    g.drawImage(crack, screenX, screenY, blockSize, blockSize, null);
                }
            }
        }

        //玩家：站着看正面，走起来看侧面
        int pixelX = (int) ((playerX - cameraX) * blockSize);
        int pixelY = (int) ((playerY - cameraY - 1.9) * blockSize);

        //只有真按键在游才算动，自己慢慢下沉不算
        boolean moving = left || right || (inWaterState && upHeld);
        //手上拿着的东西，画在图里
        ItemStack heldItem = hotbar[selectedSlot];
        int heldType = (heldItem == null) ? GameMap.AIR : heldItem.type;

        //挥动角度：正弦起落，左右镜像
        double armPose = 0;

        if (swinging) {
            double dir = facingLeft ? 1 : -1;
            armPose = Math.sin(swingTime * Math.PI) * 55 * dir;
        }

        //挥动的时候不管走没走，都侧身对着鼠标打
        boolean sideView = moving || swinging;

        PlayerRenderer.draw(g, pixelX, pixelY, playerWidth, playerHeight,
                sideView, facingLeft, moving, walkPhase, sprinting && !inWaterState,
                heldType, armPose, sneaking);

        //水补画在人后面，泡进去才像是被水包住
        BlockRenderer waterRenderer = new BlockRenderer(gameMap, blockSize, cameraX, cameraY,
                currentLayer, hideHighlight, true);

        for (int wx = startX; wx < endX; wx++) {
            for (int wy = startY; wy < endY; wy++) {
                for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
                    if (gameMap.getBlock(wx, wy, layer) == GameMap.WATER) {
                        waterRenderer.draw(g, wx, wy, layer, GameMap.WATER, true);
                    }
                }
            }
        }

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

            //够不着的时候再打个叉，和“被挡住”区分开
            if (!reachable) {
                g.drawLine(screenX, screenY, screenX + blockSize, screenY + blockSize);
                g.drawLine(screenX + blockSize, screenY, screenX, screenY + blockSize);
            }

            HudRenderer.draw(g, getWidth(), getHeight(),
                hp, maxHp, hg, maxHg, am, maxAm,
                saturation, hurtFlash, foodFlash,
                hotbar, selectedSlot,
                headUnderwater() || air < MAX_AIR, air, airBurstIndex);
        }

        if (inventoryOpen || tableOpen) drawInventory(g);
        if (furnaceOpen) drawFurnacePanel(g);
    }

    //背包和工作台共用一个界面，合成格 2×2 或 3×3
    private void drawInventory(Graphics g) {
        int size = craftSize;
        int px = panelX();
        int py = panelY(size);
        int panelW = panelWidth();
        int panelH = panelHeight(size);

        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(new Color(198, 198, 198));
        g.fillRoundRect(px, py, panelW, panelH, 10, 10);
        g.setColor(Color.DARK_GRAY);
        g.drawRoundRect(px, py, panelW, panelH, 10, 10);

        //合成格
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int x = px + 12 + col * SLOT;
                int y = py + 14 + row * SLOT;
                drawSlot(g, x, y);

                ItemStack stack = craftGrid[row * size + col];
                if (stack != null && stack.type != GameMap.AIR) {
                    HudRenderer.drawItemIcon(g, stack, x + 4, y + 4, SLOT - 8);
                }
            }
        }

        //箭头和产出格
        int arrowX = px + 12 + size * SLOT + 14;
        int arrowY = py + 14 + (size - 1) * SLOT / 2 + 12;
        g.setColor(Color.DARK_GRAY);
        g.setFont(new Font("微软雅黑", Font.BOLD, 18));
        g.drawString("→", arrowX, arrowY + 16);

        int resultX = arrowX + 30;
        int resultY = arrowY - 2;
        drawSlot(g, resultX, resultY);

        ItemStack out = Crafting.result(craftGrid, size);
        if (out != null) {
            HudRenderer.drawItemIcon(g, out.type, out.count, resultX + 4, resultY + 4, SLOT - 8);
        }

        //下面四排存储，最后一排是快捷栏
        int startY = py + 14 + size * SLOT + 16;
        for (int i = 0; i < 36; i++) {
            int col = i % 9;
            int row = i / 9;
            int x = px + 12 + col * SLOT;
            int y = startY + row * SLOT;
            drawSlot(g, x, y);

            ItemStack stack = getSlotItem(i);
            if (stack != null && stack.type != GameMap.AIR) {
                HudRenderer.drawItemIcon(g, stack, x + 4, y + 4, SLOT - 8);
            }

            //最下面一排是快捷栏，标出选中的那格
            if (row == 3 && col == selectedSlot) {
                g.setColor(Color.WHITE);
                g.drawRect(x + 1, y + 1, SLOT - 2, SLOT - 2);
            }
        }

        //吸附在鼠标上的那一堆
        if (cursorStack != null) {
            HudRenderer.drawItemIcon(g, cursorStack, mouseX - 14, mouseY - 14, 28);
        }

    }

    private void drawSlot(Graphics g, int x, int y) {
        g.setColor(new Color(139, 139, 139));
        g.fillRect(x + 1, y + 1, SLOT - 2, SLOT - 2);
        g.setColor(new Color(55, 55, 55));
        g.drawRect(x, y, SLOT, SLOT);
    }

    //把图标放大到指定尺寸，再往外扩一圈同色描边，形状跟着原图走
    //整张图提亮一点，不透明的像素才动，透明的地方保持原样
    //整张图的透明度压一档，水才透得出背后的东西
    //只换颜色，形状和透明度都留着
    private int panelWidth() {
        return 9 * SLOT + 24;
    }

    private int panelHeight(int size) {
        return 14 + size * SLOT + 16 + 4 * SLOT + 14;
    }

    private int panelX() {
        return (getWidth() - panelWidth()) / 2;
    }

    private int panelY(int size) {
        return (getHeight() - panelHeight(size)) / 2;
    }

    //界面开着的时候：点合成格摆材料，点产出格取东西，点最下面一排换快捷栏
    private void clickPanel(int mx, int my, boolean right) {
        int size = craftSize;
        int px = panelX();
        int py = panelY(size);

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int x = px + 12 + col * SLOT;
                int y = py + 14 + row * SLOT;

                if (inside(mx, my, x, y)) {
                    clickCraftSlot(row * size + col, right);
                    return;
                }
            }
        }

        //产出格
        int arrowX = px + 12 + size * SLOT + 14;
        int arrowY = py + 14 + (size - 1) * SLOT / 2 + 12;
        if (inside(mx, my, arrowX + 30, arrowY - 2)) {
            if (shiftHeld) takeCraftResultAll();
            else takeCraftResult();
            return;
        }

        //存储区：36 个格子，0 到 26 是存储，27 到 35 是快捷栏
        int startY = py + 14 + size * SLOT + 16;
        int x = mx - (px + 12);
        int y = my - startY;
        if (x < 0 || y < 0) return;

        int col = x / SLOT;
        int row = y / SLOT;
        if (col < 0 || col > 8 || row < 0 || row > 3) return;

        clickSlot(row * 9 + col, right);
    }

    //把背包某一格整堆挪进合成格：先填同类，再填第一个空位
    private void quickMoveToCraft(int index) {
        ItemStack stack = getSlotItem(index);
        if (stack == null) return;

        int size = craftSize;
        int total = size * size;

        for (int i = 0; i < total && stack.count > 0; i++) {
            ItemStack s = craftGrid[i];
            if (s == null || s.type != stack.type) continue;

            int room = maxStack(s.type) - s.count;
            if (room <= 0) continue;

            int put = Math.min(room, stack.count);
            s.count += put;
            stack.count -= put;
        }

        //第一个空位装剩下的
        for (int i = 0; i < total && stack.count > 0; i++) {
            if (craftGrid[i] != null) continue;

            int put = Math.min(maxStack(stack.type), stack.count);
            craftGrid[i] = new ItemStack(stack.type, put);
            stack.count -= put;
            break;
        }

        if (stack.count <= 0) setSlotItem(index, null);
    }

    //把背包某一格整堆挪进熔炉：能烧的进燃料格，别的进原料格
    private void quickMoveToFurnace(int index) {
        ItemStack stack = getSlotItem(index);
        if (stack == null) return;

        FurnaceState s = furnaceAt(furnaceX, furnaceY);
        boolean isFuel = fuelSeconds(stack.type) > 0;

        ItemStack target = isFuel ? s.fuel : s.input;

        //那一格已经装着别的东西，先不硬塞
        if (target != null && target.type != stack.type) return;

        if (target == null) {
            int put = Math.min(maxStack(stack.type), stack.count);
            ItemStack made = new ItemStack(stack.type, put);

            if (isFuel) s.fuel = made;
            else s.input = made;

            stack.count -= put;
        } else {
            int room = maxStack(target.type) - target.count;
            if (room <= 0) return;

            int put = Math.min(room, stack.count);
            target.count += put;
            stack.count -= put;
        }

        if (stack.count <= 0) setSlotItem(index, null);
    }

    //把背包、合成格、开着的熔炉里所有同种东西吸到手上，最多一组
    private void gatherSame() {
        if (cursorStack == null) return;

        int type = cursorStack.type;
        int max = maxStack(type);

        //背包 36 格
        for (int i = 0; i < 36 && cursorStack.count < max; i++) {
            ItemStack s = getSlotItem(i);
            if (s == null || s.type != type) continue;

            int take = Math.min(max - cursorStack.count, s.count);
            cursorStack.count += take;
            s.count -= take;

            if (s.count <= 0) setSlotItem(i, null);
        }

        //合成格
        for (int i = 0; i < craftGrid.length && cursorStack.count < max; i++) {
            ItemStack s = craftGrid[i];
            if (s == null || s.type != type) continue;

            int take = Math.min(max - cursorStack.count, s.count);
            cursorStack.count += take;
            s.count -= take;

            if (s.count <= 0) craftGrid[i] = null;
        }

        //开着的那个熔炉
        if (!furnaceOpen) return;

        FurnaceState f = furnaceAt(furnaceX, furnaceY);

        cursorStack.count = gatherFrom(f.input, type, cursorStack.count, max);
        if (f.input != null && f.input.count <= 0) f.input = null;

        cursorStack.count = gatherFrom(f.fuel, type, cursorStack.count, max);
        if (f.fuel != null && f.fuel.count <= 0) f.fuel = null;

        cursorStack.count = gatherFrom(f.output, type, cursorStack.count, max);
        if (f.output != null && f.output.count <= 0) f.output = null;
    }

    //从一格往手上挪，返回挪完手上还剩多少
    private int gatherFrom(ItemStack slot, int type, int held, int max) {
        if (slot == null || slot.type != type) return held;
        if (held >= max) return held;

        int take = Math.min(max - held, slot.count);
        slot.count -= take;

        return held + take;
    }

    //把一堆东西塞进 [from, to) 这段格子，返回还剩多少没塞下
    private int moveIntoRange(ItemStack stack, int from, int to) {
        for (int i = from; i < to && stack.count > 0; i++) {
            ItemStack s = getSlotItem(i);
            if (s == null || s.type != stack.type) continue;

            int room = maxStack(s.type) - s.count;
            if (room <= 0) continue;

            int put = Math.min(room, stack.count);
            s.count += put;
            stack.count -= put;
        }

        for (int i = from; i < to && stack.count > 0; i++) {
            if (getSlotItem(i) != null) continue;

            int put = Math.min(maxStack(stack.type), stack.count);
            setSlotItem(i, new ItemStack(stack.type, put));
            stack.count -= put;
        }

        return stack.count;
    }

    //背包里 shift 点一下：在存储区和快捷栏之间对调
    private void quickMoveSlot(int index) {
        ItemStack stack = getSlotItem(index);
        if (stack == null) return;

        setSlotItem(index, null);

        if (index < 27) moveIntoRange(stack, 27, 36);
        else moveIntoRange(stack, 0, 27);

        if (stack.count > 0) setSlotItem(index, stack);
    }

    //合成格里的东西 shift 点一下直接收进背包
    private void quickMoveFromCraft(int index) {
        ItemStack stack = craftGrid[index];
        if (stack == null) return;

        craftGrid[index] = null;

        //塞不回去就放回合成格
        if (moveIntoRange(stack, 0, 36) > 0) craftGrid[index] = stack;
    }

    //熔炉里的东西 shift 点一下直接收进背包
    private void quickMoveFromFurnace(int index) {
        FurnaceState s = furnaceAt(furnaceX, furnaceY);

        ItemStack stack;

        if (index == 0) {
            stack = s.input;
            s.input = null;
        } else if (index == 1) {
            stack = s.fuel;
            s.fuel = null;
        } else {
            stack = s.output;
            s.output = null;
        }

        if (stack == null) return;

        int left = moveIntoRange(stack, 0, 36);

        if (left <= 0) return;

        //塞不回去就放回原处
        if (index == 0) s.input = stack;
        else if (index == 1) s.fuel = stack;
        else s.output = stack;
    }

    //从光标那堆里拿一个，拿到就返回
    private void takeHead() {
        if (cursorStack == null) return;

        cursorStack.count--;
        if (cursorStack.count <= 0) cursorStack = null;
    }

    //往背包的第 index 格放一个
    private void dropOneToSlot(int index) {
        int code = 200 + index;
        if (cursorStack == null || code == lastDragSlot) return;

        ItemStack here = getSlotItem(index);

        if (here != null && (here.type != cursorStack.type || here.count >= 64)) return;

        int type = cursorStack.type;
        takeHead();

        if (here == null) setSlotItem(index, new ItemStack(type, 1));
        else here.count++;

        lastDragSlot = code;
    }

    //往合成格的第 index 格放一个
    private boolean dropOneToCraft(int index) {
        if (cursorStack == null) return false;

        int code = 100 + index;
        if (code == lastDragSlot) return true;

        ItemStack here = craftGrid[index];

        if (here == null) {
            int type = cursorStack.type;
            takeHead();
            craftGrid[index] = new ItemStack(type, 1);
        } else {
            if (here.type != cursorStack.type || here.count >= 64) return true;

            here.count++;
            takeHead();
        }

        lastDragSlot = code;
        return true;
    }

    //往熔炉的第 index 格放一个，成品格不放
    private void dropOneFurnace(FurnaceState s, int index) {
        if (cursorStack == null || index == 2) return;

        int code = 300 + index;
        if (code == lastDragSlot) return;

        ItemStack here = (index == 0) ? s.input : s.fuel;

        if (here != null && (here.type != cursorStack.type || here.count >= 64)) return;

        int type = cursorStack.type;
        takeHead();

        if (here == null) {
            if (index == 0) s.input = new ItemStack(type, 1);
            else s.fuel = new ItemStack(type, 1);
        } else {
            here.count++;
        }

        lastDragSlot = code;
    }

    //关界面时，手上吸附的东西塞回背包，别让它凭空消失
    private void closePanel() {
        //合成表里的东西回背包，背包满了就掉在脚下
        for (int i = 0; i < craftGrid.length; i++) {
            ItemStack s = craftGrid[i];
            if (s == null) continue;

            int left = addItemToInventory(s.type, s.count);

            if (left > 0) {
                spawnDroppedItem(s.type, left, (int) playerX, (int) playerY - 1);
            }

            craftGrid[i] = null;
        }

        if (cursorStack != null) {
            int left = addItemToInventory(cursorStack.type, cursorStack.count);

            if (left > 0) {
                spawnDroppedItem(cursorStack.type, left, (int) playerX, (int) playerY - 1);
            }

            cursorStack = null;
        }

        inventoryOpen = false;
        tableOpen = false;
        furnaceOpen = false;
    }

    //左键整组，右键半个；放下时同种才叠，异种左键交换、右键不管
    //上一次点在哪个格子、什么时候，用来认双击
    private int lastClickIndex = -1;
    private long lastClickTime = 0;

    private void clickSlot(int index, boolean right) {
        //记下刚点过这格，紧接着的拖动就别再往这儿放了
        lastDragSlot = 200 + index;

        //同一个格子 300 毫秒内连点两下，就把同类的都吸过来
        long now = System.currentTimeMillis();
        boolean doubleClick = index == lastClickIndex && now - lastClickTime < 300;

        lastClickIndex = index;
        lastClickTime = now;

        if (doubleClick && !right && cursorStack != null) {
            gatherSame();
            return;
        }

        //shift 一点：界面开着就塞进界面的格子，没开就在背包和快捷栏之间对调
        if (shiftHeld) {
            if (tableOpen) {
                quickMoveToCraft(index);
            } else if (furnaceOpen) {
                quickMoveToFurnace(index);
            } else {
                quickMoveSlot(index);
            }
            return;
        }

        ItemStack inSlot = getSlotItem(index);

        if (cursorStack == null) {
            //空着手点空着的快捷栏格，就当是选中它
            if (inSlot == null) {
                if (!right && index >= 27) selectedSlot = index - 27;
                return;
            }

            if (right) {
                //右键拿一半，向上取整
                int take = (inSlot.count + 1) / 2;
                cursorStack = copyOf(inSlot, take);
                inSlot.count -= take;
                if (inSlot.count <= 0) setSlotItem(index, null);
            } else {
                cursorStack = inSlot;
                setSlotItem(index, null);
            }
            return;
        }

        int max = maxStack(cursorStack.type);

        if (inSlot == null) {
            if (right) {
                setSlotItem(index, copyOf(cursorStack, 1));
                cursorStack.count--;
                if (cursorStack.count <= 0) cursorStack = null;
            } else {
                setSlotItem(index, cursorStack);
                cursorStack = null;
            }
            return;
        }

        //同一种才能叠，放不下的留在手上
        if (inSlot.type == cursorStack.type) {
            int room = max - inSlot.count;
            if (room <= 0) return;

            int move = right ? 1 : Math.min(room, cursorStack.count);
            inSlot.count += move;
            cursorStack.count -= move;
            if (cursorStack.count <= 0) cursorStack = null;
            return;
        }

        //不同物品：左键整组换过来，右键不理
        if (right) return;

        setSlotItem(index, cursorStack);
        cursorStack = inSlot;
    }

    //按类型复制一个，带耐久的连耐久一起带走
    private ItemStack copyOf(ItemStack src, int count) {
        ItemStack out = new ItemStack(src.type, count);
        out.durability = src.durability;
        return out;
    }

    //一格最多放几个，工具只有一个
    private int maxStack(int type) {
        return GameMap.isTool(type) ? 1 : 64;
    }

    //第 0 到 26 格是存储，27 到 35 是快捷栏
    private ItemStack getSlotItem(int index) {
        if (index < 27) return storage[index];
        return hotbar[index - 27];
    }

    private void setSlotItem(int index, ItemStack stack) {
        if (index < 27) storage[index] = stack;
        else hotbar[index - 27] = stack;
    }

    private boolean inside(int mx, int my, int x, int y) {
        return mx >= x && mx < x + SLOT && my >= y && my < y + SLOT;
    }

    //点合成格：左键整组拿起、整组放下，右键一次一个
    private void clickCraftSlot(int index, boolean right) {
        lastDragSlot = 100 + index;

        if (shiftHeld) {
            quickMoveFromCraft(index);
            return;
        }

        ItemStack inGrid = craftGrid[index];

        if (cursorStack == null) {
            if (inGrid == null) return;

            if (right) {
                int take = (inGrid.count + 1) / 2;
                cursorStack = copyOf(inGrid, take);
                inGrid.count -= take;
                if (inGrid.count <= 0) craftGrid[index] = null;
            } else {
                cursorStack = inGrid;
                craftGrid[index] = null;
            }
            return;
        }

        if (inGrid == null) {
            if (right) {
                craftGrid[index] = copyOf(cursorStack, 1);
                cursorStack.count--;
                if (cursorStack.count <= 0) cursorStack = null;
            } else {
                craftGrid[index] = cursorStack;
                cursorStack = null;
            }
            return;
        }

        //同种材料才叠
        if (inGrid.type == cursorStack.type) {
            int room = maxStack(cursorStack.type) - inGrid.count;
            if (room <= 0) return;

            int move = right ? 1 : Math.min(room, cursorStack.count);
            inGrid.count += move;
            cursorStack.count -= move;
            if (cursorStack.count <= 0) cursorStack = null;
            return;
        }

        //不同物品：左键换，右键不管
        if (right) return;

        craftGrid[index] = cursorStack;
        cursorStack = inGrid;
    }

    //取产出：材料各扣一个，产物塞回快捷栏
    private void takeCraftResult() {
        ItemStack out = Crafting.result(craftGrid, craftSize);
        if (out == null) return;

        //产出的东西拿在手上，跟熔炉的成品格一样
        if (cursorStack == null) {
            cursorStack = copyOf(out, out.count);
        } else if (cursorStack.type == out.type
                && cursorStack.count + out.count <= maxStack(out.type)) {
            cursorStack.count += out.count;
        } else {
            //手上拿着别的，占不下
            return;
        }

        for (int i = 0; i < craftSize * craftSize; i++) {
            ItemStack s = craftGrid[i];
            if (s == null) continue;

            s.count--;
            if (s.count <= 0) craftGrid[i] = null;
        }
    }

    //shift 点产物：只要材料够、背包放得下，就一直合成
    private void takeCraftResultAll() {
        if (cursorStack != null) return;

        while (true) {
            ItemStack out = Crafting.result(craftGrid, craftSize);
            if (out == null) return;

            //先看背包塞不塞得下，塞不下就不动材料
            int left = addItemToInventory(out.type, out.count);
            if (left > 0) return;

            for (int i = 0; i < craftSize * craftSize; i++) {
                ItemStack s = craftGrid[i];
                if (s == null) continue;

                s.count--;
                if (s.count <= 0) craftGrid[i] = null;
            }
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
    //原版硬度值，-1 表示挖不动
    private double hardnessOf(int blockType) {
        if (blockType == GameMap.TORCH) return 0;

        if (blockType == GameMap.SNOW) return 0.2;
        if (blockType == GameMap.LEAVES) return 0.2;

        if (blockType == GameMap.DIRT) return 0.5;
        if (blockType == GameMap.GRASS_BLOCK) return 0.5;
        if (blockType == GameMap.SAND) return 0.5;

        if (blockType == GameMap.WOOD) return 2.0;
        if (blockType == GameMap.PLANKS) return 2.0;
        if (blockType == GameMap.CRAFTING_TABLE) return 2.5;
        if (blockType == GameMap.FURNACE) return 3.5;

        if (blockType == GameMap.STONE) return 1.5;
        if (blockType == GameMap.DEEPSLATE) return 3.0;

        if (blockType == GameMap.COAL_ORE) return 3.0;
        if (blockType == GameMap.COPPER_ORE) return 3.0;
        if (blockType == GameMap.IRON_ORE) return 3.0;
        if (blockType == GameMap.GOLD_ORE) return 3.0;
        if (blockType == GameMap.DIAMOND_ORE) return 3.0;

        if (blockType == GameMap.DEEPSLATE_COAL_ORE) return 4.5;
        if (blockType == GameMap.DEEPSLATE_COPPER_ORE) return 4.5;
        if (blockType == GameMap.DEEPSLATE_IRON_ORE) return 4.5;
        if (blockType == GameMap.DEEPSLATE_GOLD_ORE) return 4.5;
        if (blockType == GameMap.DEEPSLATE_DIAMOND_ORE) return 4.5;

        //水挖不动，等以后有铁桶再说
        return -1;
    }

    //这种方块空手采不下来，非得用对路的工具
    private boolean requiresTool(int blockType) {
        return blockType == GameMap.STONE
                || blockType == GameMap.DEEPSLATE
                || blockType == GameMap.FURNACE
                || blockType == GameMap.COAL_ORE
                || blockType == GameMap.COPPER_ORE
                || blockType == GameMap.IRON_ORE
                || blockType == GameMap.GOLD_ORE
                || blockType == GameMap.DIAMOND_ORE
                || blockType == GameMap.DEEPSLATE_COAL_ORE
                || blockType == GameMap.DEEPSLATE_COPPER_ORE
                || blockType == GameMap.DEEPSLATE_IRON_ORE
                || blockType == GameMap.DEEPSLATE_GOLD_ORE
                || blockType == GameMap.DEEPSLATE_DIAMOND_ORE;
    }

    //挖这块要攒多少进度：对路的工具按原版公式，空手要慢上好几倍
    private double breakNeeded(int blockType) {
        double h = hardnessOf(blockType);
        if (h < 0) return -1;

        int speed = toolSpeed(blockType);

        double seconds;

        if (speed > 1) {
            //手里是对路的工具：硬度 ×1.5 ÷ 速度
            seconds = h * 1.5 / speed;
        } else if (requiresTool(blockType)) {
            //本来就采不动，空手硬敲还要再慢五倍
            seconds = h * 5;
        } else {
            //空手也能采的东西没有惩罚，只是没有工具加成
            seconds = h * 1.5;
        }

        //再快也总得有一点点手感
        return Math.max(1, seconds * PROGRESS_PER_SECOND);
    }
    //手上拿的工具对不对路，对路就挖得快，木头 2 倍、石头 3 倍
    private int toolSpeed(int blockType) {
        ItemStack hand = hotbar[selectedSlot];
        if (hand == null || hand.type == GameMap.AIR) return 1;

        //先看手里是什么工具、什么材质
        int speed = toolSpeedOf(hand.type);
        if (speed <= 1) return 1;

        boolean isAxe = isKind(hand.type, GameMap.wooden_axe, GameMap.stone_axe,
                GameMap.copper_axe, GameMap.iron_axe, GameMap.gold_axe, GameMap.diamond_axe);
        boolean isPickaxe = isKind(hand.type, GameMap.wooden_pickaxe, GameMap.stone_pickaxe,
                GameMap.copper_pickaxe, GameMap.iron_pickaxe, GameMap.gold_pickaxe, GameMap.diamond_pickaxe);
        boolean isShovel = isKind(hand.type, GameMap.wooden_shovel, GameMap.stone_shovel,
                GameMap.copper_shovel, GameMap.iron_shovel, GameMap.gold_shovel, GameMap.diamond_shovel);

        //斧头砍木类，镐子敲石头，铲子铲土和草
        if (isAxe && (blockType == GameMap.WOOD || blockType == GameMap.PLANKS
                || blockType == GameMap.CRAFTING_TABLE || blockType == GameMap.FURNACE)) return speed;

        if (isPickaxe && (blockType == GameMap.STONE || blockType == GameMap.COAL_ORE
                || blockType == GameMap.COPPER_ORE || blockType == GameMap.IRON_ORE
                || blockType == GameMap.GOLD_ORE || blockType == GameMap.DIAMOND_ORE
                || blockType == GameMap.DEEPSLATE || blockType == GameMap.DEEPSLATE_COAL_ORE
                || blockType == GameMap.DEEPSLATE_COPPER_ORE || blockType == GameMap.DEEPSLATE_IRON_ORE
                || blockType == GameMap.DEEPSLATE_GOLD_ORE || blockType == GameMap.DEEPSLATE_DIAMOND_ORE)) return speed;

        if (isShovel && (blockType == GameMap.DIRT || blockType == GameMap.GRASS_BLOCK
                || blockType == GameMap.SAND || blockType == GameMap.SNOW)) return speed;

        return 1;
    }

    //手里这件东西算不算这几种之一
    private boolean isKind(int type, int... kinds) {
        for (int k : kinds) {
            if (type == k) return true;
        }
        return false;
    }

    //按材质给挖掘倍数，跟原版一致：木 2、石 4、铁 6、钻 8、金 12
    private int toolSpeedOf(int type) {
        if (isKind(type, GameMap.wooden_pickaxe, GameMap.wooden_axe, GameMap.wooden_shovel,
                GameMap.wooden_sword)) return 2;

        if (isKind(type, GameMap.stone_pickaxe, GameMap.stone_axe, GameMap.stone_shovel,
                GameMap.stone_sword)) return 4;

        //铜原版没有，插在石和铁中间
        if (isKind(type, GameMap.copper_pickaxe, GameMap.copper_axe, GameMap.copper_shovel,
                GameMap.copper_sword)) return 5;

        if (isKind(type, GameMap.iron_pickaxe, GameMap.iron_axe, GameMap.iron_shovel,
                GameMap.iron_sword)) return 6;

        if (isKind(type, GameMap.diamond_pickaxe, GameMap.diamond_axe, GameMap.diamond_shovel,
                GameMap.diamond_sword)) return 8;

        if (isKind(type, GameMap.gold_pickaxe, GameMap.gold_axe, GameMap.gold_shovel,
                GameMap.gold_sword)) return 12;

        return 1;
    }
    //头顶那格是不是水
    private boolean headUnderwater() {
        int x = (int) Math.floor(playerX + 0.25);
        int y = (int) Math.floor(playerY - 1.8);

        return gameMap.getBlock(x, y, 0) == GameMap.WATER;
    }

    //氧气：水里每 0.5 秒掉一颗，出水每 0.25 秒回一颗，掉光就开始呛水
    private void updateAir(double seconds) {
        if (headUnderwater()) {
            airRegenAccum = 0;
            airAccum += seconds;

            while (airAccum >= 0.5) {
                airAccum -= 0.5;

                if (air > 0) {
                    air--;
                    airBurstIndex = air;
                    airBurstTimer = 8;
                } else {
                    //跟原版一样，气泡空了就开始掉血
                    hurt(1);
                }
            }
        } else {
            airAccum = 0;
            airRegenAccum += seconds;

            while (airRegenAccum >= 0.25) {
                airRegenAccum -= 0.25;

                if (air < MAX_AIR) {
                    air++;
                } else {
                    airRegenAccum = 0;
                    break;
                }
            }
        }
    }

    //饥饿和回血，deltaTime 一帧约 16 毫秒
    private void updateHunger(double deltaTime) {
        double seconds = deltaTime * 0.016;

        //放着不动也会慢慢饿，60 秒 1 点
        hungerAccum += seconds / 60.0;

        //真在跑（按着方向键）才额外消耗，每秒 0.5
        if (sprinting && (left || right)) hungerAccum += seconds * 0.5;

        //吃得饱还带着伤，每 0.5 秒回 1 点血，代价是 10 点饥饿值
        if (hp < maxHp && hg > 15) {
            regenTimer += seconds;

            while (regenTimer >= 0.5) {
                regenTimer -= 0.5;
                hungerAccum += 10;
                hp++;
                if (hp > maxHp) hp = maxHp;

                //回血也让心闪一下
                hurtFlash = 20;
            }
        } else {
            regenTimer = 0;
        }

        //饱食度见底就开始掉血，每 4 秒 1 点
        if (hg <= 0) {
            starveTimer += seconds;

            while (starveTimer >= 4) {
                starveTimer -= 4;
                hurt(1);
            }
        } else {
            starveTimer = 0;
        }

        //攒够 10 点先扣饱和度，饱和度空了才掉饱食度
        while (hungerAccum >= 10) {
            hungerAccum -= 10;

            //只要还剩一点就先把这点吃掉，别留下零头卡着
            if (saturation > 0) {
                saturation -= 1;
                if (saturation < 0) saturation = 0;
                continue;
            }

            if (hg > 0) {
                hg--;
                foodFlash = 20;

                //饱食度掉下来，饱和度不能比它还高
                if (saturation > hg) saturation = hg;
            }
        }
    }

    //吃苹果：饱食度和饱和度一起加，饱和度不超过饱食度
    private void eatApple() {
        ItemStack hand = hotbar[selectedSlot];
        if (hand == null || hand.type != GameMap.APPLE) return;

        //饱食度满了就吃不下了
        if (hg >= maxHg) return;

        hg = Math.min(maxHg, hg + 4);
        saturation = Math.min(hg, saturation + 2.4);

        hand.count--;
        if (hand.count <= 0) hotbar[selectedSlot] = null;
    }

    //挖下来会掉什么，-1 表示什么都不掉
    private int dropOf(int blockType) {
        if (blockType == GameMap.COAL_ORE || blockType == GameMap.DEEPSLATE_COAL_ORE) return GameMap.COAL;
        if (blockType == GameMap.COPPER_ORE || blockType == GameMap.DEEPSLATE_COPPER_ORE) return GameMap.RAW_COPPER;
        if (blockType == GameMap.IRON_ORE || blockType == GameMap.DEEPSLATE_IRON_ORE) return GameMap.RAW_IRON;
        if (blockType == GameMap.GOLD_ORE || blockType == GameMap.DEEPSLATE_GOLD_ORE) return GameMap.RAW_GOLD;
        if (blockType == GameMap.DIAMOND_ORE || blockType == GameMap.DEEPSLATE_DIAMOND_ORE) return GameMap.DIAMOND;

        //草方块挖了给泥土，跟原版一样
        if (blockType == GameMap.GRASS_BLOCK) return GameMap.DIRT;
        if (blockType == GameMap.TORCH) return GameMap.TORCH;

        //树叶挖了不给，石头和别的方块掉自己
        if (blockType == GameMap.LEAVES) return -1;

        return blockType;
    }

    //这种方块要几级镐才挖得下东西，0 表示空手也行
    private int requiredPickaxe(int blockType) {
        if (blockType == GameMap.STONE || blockType == GameMap.COAL_ORE || blockType == GameMap.FURNACE
                || blockType == GameMap.DEEPSLATE || blockType == GameMap.DEEPSLATE_COAL_ORE) return 1;

        if (blockType == GameMap.COPPER_ORE || blockType == GameMap.IRON_ORE
                || blockType == GameMap.DEEPSLATE_COPPER_ORE || blockType == GameMap.DEEPSLATE_IRON_ORE) return 2;

        if (blockType == GameMap.GOLD_ORE || blockType == GameMap.DIAMOND_ORE
                || blockType == GameMap.DEEPSLATE_GOLD_ORE || blockType == GameMap.DEEPSLATE_DIAMOND_ORE) return 3;

        return 0;
    }

    //手上的镐是几级，空手或别的工具算 0
    private int pickaxeTier() {
        ItemStack hand = hotbar[selectedSlot];
        if (hand == null) return 0;

        if (hand.type == GameMap.wooden_pickaxe) return 1;
        if (hand.type == GameMap.stone_pickaxe) return 2;
        if (hand.type == GameMap.copper_pickaxe) return 2;
        if (hand.type == GameMap.iron_pickaxe) return 3;
        if (hand.type == GameMap.gold_pickaxe) return 3;
        if (hand.type == GameMap.diamond_pickaxe) return 4;

        return 0;
    }

    //这一块能不能挖下东西
    private boolean canHarvest(int blockType) {
        return pickaxeTier() >= requiredPickaxe(blockType);
    }

    //用掉一次工具耐久，坏了就从快捷栏消失
    private void useToolOnce() {
        ItemStack hand = hotbar[selectedSlot];
        if (hand == null || !GameMap.isTool(hand.type)) return;

        hand.durability--;
        if (hand.durability <= 0) {
            hotbar[selectedSlot] = null;
        }
    }

    //按住左键，钉子钉在同一个格子才累积进度
    private void breakBlock(double deltaTime) {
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
            //一直按着就一直在挖，挥臂动画别断
            if (!swinging) {
                swinging = true;
                swingTime = 0;
            }

            //工具对路就按倍数攒进度
            breakProgress += deltaTime;

            double needed = breakNeeded(targetBlock);
            if (needed != -1 && breakProgress >= needed) {
                isBreak = true;
            }

            if (isBreak) {
                int brokenType = gameMap.getBlock(currentGridX, currentGridY, currentLayer);

                gameMap.setBlock(currentGridX, currentGridY, currentLayer, GameMap.AIR);

                //能不能挖下东西，取决于手上有没有对路的镐
                int drop = dropOf(brokenType);

                if (drop != -1 && canHarvest(brokenType)) {
                    spawnDroppedItem(drop, 1, currentGridX, currentGridY);
                }

                useToolOnce();

                //树叶有 5% 概率掉苹果
                if (brokenType == GameMap.LEAVES && Math.random() < 0.05) {
                    spawnDroppedItem(GameMap.APPLE, 1, currentGridX, currentGridY);
                }

                //拆的是熔炉就把里面的东西全吐出来
                if (brokenType == GameMap.FURNACE) {
                    dropFurnaceContents(currentGridX, currentGridY);
                }

                //拆完顺手看一眼顶上那根火把还站不站得住
                if (currentLayer == 0) {
                    checkTorchSupport(currentGridX, currentGridY - 1);
                } else {
                    checkTorchSupport(currentGridX, currentGridY);
                }

                //挖一格加 0.25 饥饿值
                hungerAccum += 0.25;

                breakProgress = 0;
                breakTargetX = -1;
            }
        } else {
            breakProgress = 0;
        }
    }

    //编号在方块区间里才能放到地上
    private boolean isBlock(ItemStack currentItem) {
        return GameMap.isBlockType(currentItem.type);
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

            if (!isBlock(currentItem)) return;

            int here = gameMap.getBlock(gridX, gridY, currentLayer);

            //火把要么底下有东西托着，要么背后（背景层）有方块可以插
            if (currentItem.type == GameMap.TORCH
                    && !hasSupportBelow(gridX, gridY)
                    && !hasBackgroundBlock(gridX, gridY)) return;

            //空气能放；水里也能放，顶掉那格水
            if (here == GameMap.AIR || here == GameMap.WATER) {

                //火把没有碰撞体积，可以插在自己脚底下
                if (currentLayer == 0 && currentItem.type != GameMap.TORCH) {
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

                //放下去也挥一下手
                swinging = true;
                swingTime = 0;
            }
        }
    }

    //熔炉被挖掉时，把原料、燃料、产物都掉出来
    private void dropFurnaceContents(int gridX, int gridY) {
        FurnaceState s = furnaces.remove(furnaceKey(gridX, gridY));
        if (s == null) return;

        dropStack(s.input, gridX, gridY);
        dropStack(s.fuel, gridX, gridY);
        dropStack(s.output, gridX, gridY);

        gameMap.setFurnaceLit(gridX, gridY, false);
    }

    //掉一份东西出来，没有就算了
    private void dropStack(ItemStack stack, int gridX, int gridY) {
        if (stack == null || stack.count <= 0) return;

        spawnDroppedItem(stack.type, stack.count, gridX, gridY);
    }

    //在某一格掉一份东西出来
    private void spawnDroppedItem(int type, int count, int gridX, int gridY) {
        drops.add(new DroppedItem(gridX + 0.25, gridY + 0.1, type, count));
    }

    //掉落物往下掉，玩家靠近就捡，捡不完的留在地上
    private void updateDroppedItems(double deltaTime) {
        for (int i = drops.size() - 1; i >= 0; i--) {
            DroppedItem d = drops.get(i);
            d.age++;

            //往下掉，落到方块顶上就停
            d.velocityY += DROP_GRAVITY * deltaTime;

            double nextY = d.y + d.velocityY * deltaTime;
            int cellX = (int) Math.floor(d.x);
            int cellY = (int) Math.floor(nextY + 0.2);

            if (isSolid(cellX, cellY)) {
                d.y = cellY - 0.2;
                d.velocityY = 0;
            } else {
                d.y = nextY;
            }

            //离玩家够近就尝试收进背包
            if (Math.abs(d.x - playerX) > 1.2 || Math.abs(d.y - playerY) > 1.4) continue;

            int left = addItemToInventory(d.type, d.count);

            if (left <= 0) {
                drops.remove(i);
            } else {
                d.count = left;
            }
        }
    }

    //把坐标打包成一个键，用来查这个位置上的熔炉
    private long furnaceKey(int x, int y) {
        return ((long) x << 32) | (y & 0xffffffffL);
    }

    //取这个位置的熔炉，没有就现造一个
    private FurnaceState furnaceAt(int x, int y) {
        long key = furnaceKey(x, y);

        FurnaceState state = furnaces.get(key);
        if (state == null) {
            state = new FurnaceState();
            furnaces.put(key, state);
        }

        return state;
    }

    //这份燃料能烧几秒：原版烧几个，这里乘 8 秒
    private double fuelSeconds(int type) {
        if (type == GameMap.COAL || type == GameMap.CHARCOAL) return 8 * 8;
        if (type == GameMap.WOOD || type == GameMap.PLANKS) return 8 * 1.5;
        if (type == GameMap.stick) return 8 * 0.5;

        if (type == GameMap.wooden_pickaxe || type == GameMap.wooden_axe
                || type == GameMap.wooden_shovel || type == GameMap.wooden_sword) return 8;

        return 0;
    }

    //烧出来是什么，-1 表示烧不了
    private int smeltResult(int type) {
        if (type == GameMap.RAW_IRON) return GameMap.IRON_INGOT;
        if (type == GameMap.RAW_COPPER) return GameMap.COPPER_INGOT;
        if (type == GameMap.RAW_GOLD) return GameMap.GOLD_INGOT;

        //原木烧成木炭
        if (type == GameMap.WOOD) return GameMap.CHARCOAL;

        return -1;
    }

    //熔炉每帧走一步，界面关着也照烧
    private void updateFurnaces(double seconds) {
        for (java.util.Map.Entry<Long, FurnaceState> entry : furnaces.entrySet()) {
            FurnaceState s = entry.getValue();

            long key = entry.getKey();
            int fx = (int) (key >> 32);
            int fy = (int) (long) key;

            int result = (s.input == null) ? -1 : smeltResult(s.input.type);

            //产物格没满、里面有东西，才算能烧
            boolean canSmelt = result != -1
                    && (s.output == null || (s.output.type == result && s.output.count < 64));

            //没火了就吃一份燃料
            if (canSmelt && s.burnLeft <= 0 && s.fuel != null) {
                double sec = fuelSeconds(s.fuel.type);

                if (sec > 0) {
                    s.fuel.count--;
                    if (s.fuel.count <= 0) s.fuel = null;

                    s.burnLeft = sec;
                    s.burnTotal = sec;
                }
            }

            if (s.burnLeft > 0) {
                s.burnLeft -= seconds;

                if (canSmelt) {
                    s.cookTime += seconds;

                    if (s.cookTime >= SMELT_SECONDS) {
                        s.cookTime = 0;

                        if (s.output == null) s.output = new ItemStack(result, 1);
                        else s.output.count++;

                        s.input.count--;
                        if (s.input.count <= 0) s.input = null;
                    }
                } else {
                    s.cookTime = 0;
                }
            } else {
                s.cookTime = 0;
            }

            //炉子亮不亮要告诉光照
            gameMap.setFurnaceLit(fx, fy, s.burnLeft > 0);

            if (s.burnLeft <= 0) s.burnTotal = 0;
        }
    }

    //熔炉界面：上面放料，下面放燃料，右边出成品
    private static final int FURNACE_PANEL_W = 12 + 9 * SLOT + 12;
    private static final int FURNACE_PANEL_H = 168 + 4 * SLOT + 12;

    private int furnacePanelX() {
        return (getWidth() - FURNACE_PANEL_W) / 2;
    }

    private int furnacePanelY() {
        return (getHeight() - FURNACE_PANEL_H) / 2;
    }

    private void drawFurnacePanel(Graphics g) {
        FurnaceState s = furnaceAt(furnaceX, furnaceY);

        int px = furnacePanelX();
        int py = furnacePanelY();

        //跟背包一个样子的底板
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(new Color(198, 198, 198));
        g.fillRoundRect(px, py, FURNACE_PANEL_W, FURNACE_PANEL_H, 10, 10);
        g.setColor(Color.DARK_GRAY);
        g.drawRoundRect(px, py, FURNACE_PANEL_W, FURNACE_PANEL_H, 10, 10);

        int slot = 40;

        //三个格子，摆在面板上半部分的中间
        int leftX = px + FURNACE_PANEL_W / 2 - 90;
        int outX = leftX + 110;

        drawSlot(g, leftX, py + 24);
        drawSlot(g, leftX, py + 100);
        drawSlot(g, outX, py + 62);

        if (s.input != null) HudRenderer.drawItemIcon(g, s.input, leftX + 4, py + 28, slot - 8);
        if (s.fuel != null) HudRenderer.drawItemIcon(g, s.fuel, leftX + 4, py + 104, slot - 8);
        if (s.output != null) HudRenderer.drawItemIcon(g, s.output, outX + 4, py + 66, slot - 8);

        //烧的火：燃料格右边的橙色条
        if (s.burnTotal > 0) {
            int w = 46;
            int fill = (int) (w * Math.max(0, s.burnLeft) / s.burnTotal);

            g.setColor(new Color(60, 60, 60));
            g.fillRect(leftX + 46, py + 116, w, 6);

            g.setColor(new Color(255, 150, 40));
            g.fillRect(leftX + 46, py + 116, fill, 6);
        }

        //烧制进度：原料格右边的白色条
        if (s.cookTime > 0) {
            int w = 46;
            int fill = (int) (w * s.cookTime / SMELT_SECONDS);

            g.setColor(new Color(60, 60, 60));
            g.fillRect(leftX + 46, py + 40, w, 6);

            g.setColor(new Color(255, 255, 255));
            g.fillRect(leftX + 46, py + 40, fill, 6);
        }

        //中间那个箭头
        g.setColor(Color.GRAY);
        g.drawLine(leftX + 46, py + 72, outX - 6, py + 72);
        g.drawLine(outX - 6, py + 72, outX - 14, py + 67);
        g.drawLine(outX - 6, py + 72, outX - 14, py + 77);

        //下面接玩家的背包，不然没地方拿东西
        int startY = py + 168;

        for (int i = 0; i < 36; i++) {
            int col = i % 9;
            int row = i / 9;
            int x = px + 12 + col * SLOT;
            int y = startY + row * SLOT;

            drawSlot(g, x, y);

            ItemStack stack = getSlotItem(i);
            if (stack != null && stack.type != GameMap.AIR) {
                HudRenderer.drawItemIcon(g, stack, x + 4, y + 4, SLOT - 8);
            }
        }

        //光标上的东西最后画，盖在最上面
        if (cursorStack != null) HudRenderer.drawItemIcon(g, cursorStack, mouseX - 16, mouseY - 16, 32);
    }

    //点熔炉界面：左边进料，右边只能往外拿
    private void clickFurnacePanel(int mx, int my, boolean right) {
        FurnaceState s = furnaceAt(furnaceX, furnaceY);

        int px = furnacePanelX();
        int py = furnacePanelY();
        int slot = 40;

        int index = -1;

        int leftX = px + FURNACE_PANEL_W / 2 - 90;
        int outX = leftX + 110;

        if (inside(mx, my, leftX, py + 24)) index = 0;
        else if (inside(mx, my, leftX, py + 100)) index = 1;
        else if (inside(mx, my, outX, py + 62)) index = 2;

        if (index < 0) {
            clickFurnaceInventory(mx, my, right);
            return;
        }

        //记下刚点过这格，拖动时别重复放
        lastDragSlot = 300 + index;

        if (shiftHeld) {
            quickMoveFromFurnace(index);
            return;
        }

        ItemStack here;

        if (index == 0) here = s.input;
        else if (index == 1) here = s.fuel;
        else here = s.output;

        //成品格只出不进
        if (index == 2 && cursorStack != null && here == null) return;

        if (cursorStack == null) {
            if (here == null) return;

            if (right) {
                int half = (here.count + 1) / 2;
                cursorStack = copyOf(here, half);
                here.count -= half;
                if (here.count <= 0) here = null;
            } else {
                cursorStack = here;
                here = null;
            }
        } else {
            if (here != null && here.type == cursorStack.type && here.count < 64) {
                int put = right ? 1 : cursorStack.count;
                put = Math.min(put, 64 - here.count);

                here.count += put;
                cursorStack.count -= put;
                if (cursorStack.count <= 0) cursorStack = null;
            } else if (here == null) {
                int put = right ? Math.min(1, cursorStack.count) : cursorStack.count;

                here = copyOf(cursorStack, put);
                cursorStack.count -= put;
                if (cursorStack.count <= 0) cursorStack = null;
            }
        }

        if (index == 0) s.input = here;
        else if (index == 1) s.fuel = here;
        else s.output = here;
    }

    //点熔炉界面下半部分的背包
    private boolean clickFurnaceInventory(int mx, int my, boolean right) {
        int px = furnacePanelX();
        int startY = furnacePanelY() + 168;

        for (int i = 0; i < 36; i++) {
            int col = i % 9;
            int row = i / 9;
            int x = px + 12 + col * SLOT;
            int y = startY + row * SLOT;

            if (!inside(mx, my, x, y)) continue;

            clickSlot(i, right);
            return true;
        }

        return false;
    }

    //拆掉方块之后看一眼那根火把还站不站得住
    private void checkTorchSupport(int gridX, int gridY) {
        if (!isValidGrid(gridX, gridY)) return;
        if (gameMap.getBlock(gridX, gridY, 0) != GameMap.TORCH) return;

        if (hasSupportBelow(gridX, gridY) || hasBackgroundBlock(gridX, gridY)) return;

        //撑不住了就掉下来还给他
        gameMap.setBlock(gridX, gridY, 0, GameMap.AIR);
        spawnDroppedItem(GameMap.TORCH, 1, gridX, gridY);
    }

    //身后的背景层有没有实心方块，有就能把火把插上去
    private boolean hasBackgroundBlock(int gridX, int gridY) {
        for (int layer = 1; layer < GameMap.LAYER_COUNT; layer++) {
            int block = gameMap.getBlock(gridX, gridY, layer);

            if (block != GameMap.AIR && block != GameMap.WATER) return true;
        }

        return false;
    }

    //火把下面得是实心方块
    private boolean hasSupportBelow(int gridX, int gridY) {
        if (gridY + 1 >= mapHeigh) return true;

        return isSolid(gridX, gridY + 1);
    }

    private void playerMove(double deltaTime) {

        int bodyGridY = (int) (playerY - 0.5);
        int headGridY = (int) (playerY - 1.5);

        //挖、打的时候朝鼠标；平时走路就朝走的方向
        if (swinging) {
            double mouseWorldX = cameraX + mouseX / (double) blockSize;
            facingLeft = mouseWorldX < playerX + 0.25;
        } else {
            if (left && !right) facingLeft = true;
            if (right && !left) facingLeft = false;
        }

        //水里泡着：移速减半、慢慢下沉
        boolean inWater = isInWater();
        inWaterState = inWater;

        //跑起来乘 1.6，潜行只有四成速度
        double moveSpeed = speed;
        if (inWater) moveSpeed *= 0.5;
        else if (sneaking) moveSpeed *= 0.4;
        else if (sprinting) moveSpeed *= 1.6;

        //脚下踩的那一格，潜行时用来判断前面还有没有地
        int groundY = (int) Math.floor(playerY);

        //左右分开判，撞墙就贴住墙面，不让自己嵌进方块里
        if (left) {
            double nextX = playerX - moveSpeed * deltaTime;
            int edgeX = (int) Math.floor(nextX);

            if (isSolid(edgeX, bodyGridY) || isSolid(edgeX, headGridY)) {
                playerX = edgeX + 1;
            } else if (sneaking && gameMap.getBlock(edgeX, groundY, 0) == GameMap.AIR) {
                //潜行时前面悬空就不挪，站在边缘不会掉下去
            } else {
                playerX = nextX;
            }
        }
        if (right) {
            double nextX = playerX + moveSpeed * deltaTime;
            int edgeX = (int) Math.floor(nextX + 0.49);

            if (isSolid(edgeX, bodyGridY) || isSolid(edgeX, headGridY)) {
                playerX = edgeX - 0.5;
            } else if (sneaking && gameMap.getBlock(edgeX, groundY, 0) == GameMap.AIR) {
                //同上
            } else {
                playerX = nextX;
            }
        }

        if (playerX < 0) playerX = 0;
        if (playerY < 0) playerY = 0;
        if (playerX > mapWidth) playerX = mapWidth - 1;


        //竖直先算目的地，头顶撞到就贴住天花板
        if (inWater) {
            //水里：重力很轻，慢慢沉；按着跳键就往上浮
            velocityY += GRAVITY * (sneaking ? 0.3 : 0.15) * deltaTime;

            //潜行时往下压得更快
            double sinkCap = sneaking ? 0.09 : 0.035;
            if (velocityY > sinkCap) velocityY = sinkCap;

            if (upHeld && velocityY > -0.055) {
                velocityY -= 0.01 * deltaTime;
            }
        } else {
            velocityY += GRAVITY * deltaTime;
        }

        double nextY = playerY + velocityY * deltaTime;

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

        boolean leftOnGround = isSolid(leftFootX, footGridY);
        boolean rightOnGround = isSolid(rightFootX, footGridY);

        if (leftOnGround || rightOnGround) {
            //水里踩着底又按着跳键：别把人钉在底部，往上顶一下让他浮起来
            if (inWater && upHeld) {
                playerY = footGridY - 0.05;
                velocityY = -0.01;
                isJumping = true;
                fallPeakY = playerY;
            } else {
                playerY = footGridY;
                velocityY = 0;

                //泡在水里的时候不计摔落高度，落水不受伤
                if (inWater) {
                    fallPeakY = playerY;
                }

                //落地结算摔伤：5 格起步 1 点，每多一格加 1 点
                int fall = inWater ? 0 : (int) Math.floor(playerY - fallPeakY);
                int damage = fall - 4;
                if (damage > 0) hurt(damage);

                fallPeakY = playerY;
                isJumping = false;
            }
        } else {
            isJumping = true;
            if (playerY < fallPeakY) fallPeakY = playerY;
        }

        //摄像机追着玩家跑，乘0.1留一点延迟，制造阻尼感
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

    //掉血，掉到 0 先停住，死亡还没做
    private void hurt(int amount) {
        int before = hp;
        hp -= amount;
        if (hp < 0) hp = 0;

        //真掉血了才闪，别拿空气刷特效
        if (hp < before) hurtFlash = 20;
    }

    private void updateGame() {

        //水每 10 帧算一次，跟原版一样慢慢流
        waterTick++;
        if (waterTick >= 10) {
            waterTick = 0;
            gameMap.tickWater((int) playerX, (int) playerY, WATER_RADIUS);
        }

        //手里拿着火把就照亮周围，跟世界里放的火把一个亮度
        ItemStack lightHand = hotbar[selectedSlot];

        if (lightHand != null && lightHand.type == GameMap.TORCH) {
            gameMap.setHeldLight((int) playerX, (int) (playerY - 1), 14);
        } else {
            gameMap.setHeldLight(-1, -1, 0);
        }

        //方块动过就把光照重算一次
        gameMap.refreshLightIfDirty();

        //随机刻：在玩家周围抽查，草的蔓延和枯萎都走这里
        grassTick++;
        if (grassTick >= 2) {
            grassTick = 0;
            gameMap.randomTick((int) playerX, (int) playerY, GRASS_RADIUS, GRASS_SAMPLES, random);
        }

        //背包开着的时候世界照跑，只是不挖不放

        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - lastUpdateTime;
        lastUpdateTime = currentTime;

        double deltaTime = elapsedTime / 16.0;

        if (deltaTime > 3.0) {
            deltaTime = 3.0;
        }

        if (!inventoryOpen && !tableOpen && !furnaceOpen) {
            breakBlock(deltaTime);
            plantBlock();
        }

        playerMove(deltaTime);
        updateHunger(deltaTime);

        //熔炉：关着界面也照烧
        updateFurnaces(deltaTime * 0.016);

        //挥臂动作：0 到 1 一个来回，挖着方块就接着挥
        if (swinging) {
            swingTime += deltaTime * 0.14;

            if (swingTime >= 1) {
                if (isLeftMouseDown && breakTargetX != -1) {
                    swingTime = 0;
                } else {
                    swingTime = 0;
                    swinging = false;
                }
            }
        }

        //走路摆动的相位：水里慢一点，地上和空中快一点
        boolean walkAnim = left || right || inWaterState;

        if (walkAnim) {
            //潜行慢悠悠地走，步子也稀一些
            double rate = inWaterState ? 0.22 : 0.32;
            if (sneaking) rate *= 0.6;

            walkPhase += rate * deltaTime;
        } else {
            walkPhase = 0;
        }

        //掉落物下落和拾取
        updateDroppedItems(deltaTime);

        //一帧多少秒，氧气按秒算
        double airSeconds = deltaTime * 0.016;
        updateAir(airSeconds);

        if (hurtFlash > 0) hurtFlash--;
        if (foodFlash > 0) foodFlash--;
        if (airBurstTimer > 0 && --airBurstTimer == 0) airBurstIndex = -1;
    }

    @Override
    //W跳、空格切层、数字键选格子
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        //E 开合背包，开着的时候只认 Esc
        if (key == KeyEvent.VK_E) {
            if (tableOpen || inventoryOpen || furnaceOpen) {
                closePanel();
            } else {
                inventoryOpen = true;
                craftSize = 2;
            }

            //开界面的瞬间松手，免得关掉后人物还在走
            left = false;
            right = false;
            isLeftMouseDown = false;
            isRightMouseDown = false;
            return;
        }
        if (inventoryOpen || tableOpen || furnaceOpen) {
            if (key == KeyEvent.VK_ESCAPE || key == KeyEvent.VK_E) {
                closePanel();
            }
            return;
        }
        //按住不放会被系统一直送 keyPressed，只有真按下那一次才算
        if (key == KeyEvent.VK_A && !left) {
            left = true;

            //300 毫秒内连按两下 A 才起跑
            long now = System.currentTimeMillis();
            if (now - lastATap <= DOUBLE_TAP_MS) {
                sprinting = true;
            }
            lastATap = now;
        }
        if (key == KeyEvent.VK_D && !right) {
            right = true;

            long now = System.currentTimeMillis();
            if (now - lastDTap <= DOUBLE_TAP_MS) {
                sprinting = true;
            }
            lastDTap = now;
        }
        if (key == KeyEvent.VK_SHIFT) {
            sneaking = true;
            sprinting = false;
        }
        if (key == KeyEvent.VK_W) {
            upHeld = true;

            //水里不给起跳，只能慢慢浮，不然触底一按就弹很高
            if (!isInWater() && !isJumping) {
                velocityY = JUMP_POWER;
                isJumping = true;
            }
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

        //两个方向都松开就不再跑
        if (!left && !right) {
            sprinting = false;
        }
        if (key == KeyEvent.VK_SHIFT) {
            sneaking = false;
        }
        if (key == KeyEvent.VK_W) {
            upHeld = false;
        }
    }


    @Override
    public void mousePressed(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();

        //中键切高亮，界面开着不管
        if (e.getButton() == MouseEvent.BUTTON2) {
            if (!inventoryOpen && !tableOpen && !furnaceOpen) hideHighlight = !hideHighlight;
            return;
        }

        //新的一次拖动，从头算
        lastDragSlot = -1;

        shiftHeld = e.isShiftDown();

        //界面开着的时候，左右键都用来搬东西
        if (inventoryOpen || tableOpen) {
            int button = e.getButton();
            if (button == MouseEvent.BUTTON1) clickPanel(e.getX(), e.getY(), false);
            else if (button == MouseEvent.BUTTON3) {
                //按住不放拖着走，下面 mouseDragged 要用这个标记
                isRightMouseDown = true;
                clickPanel(e.getX(), e.getY(), true);
            }
            return;
        }

        if (furnaceOpen) {
            int button = e.getButton();
            if (button == MouseEvent.BUTTON1) clickFurnacePanel(e.getX(), e.getY(), false);
            else if (button == MouseEvent.BUTTON3) {
                isRightMouseDown = true;
                clickFurnacePanel(e.getX(), e.getY(), true);
            }
            return;
        }

        int mouse = e.getButton();
        if (mouse == MouseEvent.BUTTON1) {

            isLeftMouseDown = true;

            //按下就挥一下，挖方块的时候会一直连下去
            if (!swinging) {
                swinging = true;
                swingTime = 0;
            }
        } else if (mouse == MouseEvent.BUTTON3) {
            //手里是苹果就吃掉，别拿去放
            ItemStack handItem = hotbar[selectedSlot];
            if (handItem != null && handItem.type == GameMap.APPLE) {
                eatApple();
                return;
            }

            //右键点工作台就开合成界面，别顺手放方块
            int gridX = getGridX(mouseX);
            int gridY = getGridY(mouseY);

            if (isValidGrid(gridX, gridY) && isWithinReach(gridX, gridY)
                    && gameMap.getBlock(gridX, gridY, currentLayer) == GameMap.CRAFTING_TABLE) {
                tableOpen = true;
                craftSize = 3;
                return;
            }

            //右键点熔炉就开炉子
            if (isValidGrid(gridX, gridY) && isWithinReach(gridX, gridY)
                    && gameMap.getBlock(gridX, gridY, currentLayer) == GameMap.FURNACE) {
                furnaceX = gridX;
                furnaceY = gridY;
                furnaceOpen = true;
                return;
            }

            isRightMouseDown = true;
        }
    }

    @Override
    //滚轮换快捷栏
    public void mouseWheelMoved(MouseWheelEvent e) {
        int rotation = e.getWheelRotation();

        if (rotation > 0) {
            selectedSlot++;
            if (selectedSlot > 8) {
                selectedSlot = 0;
            }
        } else if (rotation < 0) {
            selectedSlot--;
            if (selectedSlot < 0) {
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

        //界面里按住右键划过去，一格放一个
        if (!isRightMouseDown) return;

        if (inventoryOpen || tableOpen) dragDistributeInventory();
        else if (furnaceOpen) dragDistributeFurnace();
    }

    //上一次放下东西的格子，离开再回来才算新的一格
    private int lastDragSlot = -1;

    //按没按住 shift，按住就整堆快移
    private boolean shiftHeld = false;

    //按中键把方块高亮关掉，默认就是关的
    private boolean hideHighlight = true;

    //朝向，跟着鼠标走
    private boolean facingLeft = false;

    //挥臂动作：0 到 1 走一遍，挖方块时一直循环
    private double swingTime = 0;
    private boolean swinging = false;

    //走路的摆动相位，一直在涨，画图时取 sin
    private double walkPhase = 0;

    //上一帧是不是在水里，画图要用
    private boolean inWaterState = false;

    //背包界面里拖动分东西
    private void dragDistributeInventory() {
        if (cursorStack == null) return;

        int size = craftSize;
        int px = panelX();
        int py = panelY(size);

        //合成格
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int x = px + 12 + col * SLOT;
                int y = py + 14 + row * SLOT;

                if (!inside(mouseX, mouseY, x, y)) continue;

                dropOneToCraft(row * size + col);
                return;
            }
        }

        //存储区：先算准落在哪一格，再判断在不在格子里
        int startY = py + 14 + size * SLOT + 16;
        int gx = (mouseX - (px + 12)) / SLOT;
        int gy = (mouseY - startY) / SLOT;

        if (mouseX - (px + 12) < 0 || mouseY - startY < 0
                || gx > 8 || gy > 3) {
            //指针在格子外面，算离开了上一格
            lastDragSlot = -1;
            return;
        }

        dropOneToSlot(gy * 9 + gx);
    }

    //熔炉界面里拖动分东西
    private void dragDistributeFurnace() {
        if (cursorStack == null) return;

        FurnaceState s = furnaceAt(furnaceX, furnaceY);

        int px = furnacePanelX();
        int py = furnacePanelY();

        int leftX = px + FURNACE_PANEL_W / 2 - 90;

        if (inside(mouseX, mouseY, leftX, py + 24)) {
            dropOneFurnace(s, 0);
            return;
        }
        if (inside(mouseX, mouseY, leftX, py + 100)) {
            dropOneFurnace(s, 1);
            return;
        }

        int startY = py + 168;

        for (int i = 0; i < 36; i++) {
            int col = i % 9;
            int row = i / 9;
            int x = px + 12 + col * SLOT;
            int y = startY + row * SLOT;

            if (!inside(mouseX, mouseY, x, y)) continue;

            dropOneToSlot(i);
            return;
        }

        //什么都没碰到，算离开了
        lastDragSlot = -1;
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


    //测试用 main 方法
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
    int durability;

    public ItemStack(int type, int count) {
        this.type = type;
        this.count = count;
        this.durability = GameMap.toolDurability(type);

        //工具一格一个，不叠
        if (this.durability > 0) this.count = 1;
    }
}
