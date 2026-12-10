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

    //方块贴图，按类型查
    //每种方块四张图，按层预先压暗，透明像素保持透明
    private static final Map<Integer, BufferedImage[]> BLOCK_IMAGES = new HashMap<>();

    //工具和材料的图标，快捷栏里画这些
    private static final Map<Integer, BufferedImage> ITEM_IMAGES = new HashMap<>();

    //状态栏图标：心、鸡腿、护甲，空的当底
    private static BufferedImage heartIcon;
    private static BufferedImage heartEmptyIcon;
    //受伤闪白的时候用的那张，原版自己就有
    private static BufferedImage heartFlashIcon;
    private static BufferedImage foodIcon;
    private static BufferedImage foodEmptyIcon;
    private static BufferedImage armorIcon;
    private static BufferedImage armorEmptyIcon;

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

    //世界更新用的随机数，别每次都 new
    private final java.util.Random random = new java.util.Random();

    //水只算玩家周围这么远
    private static final int WATER_RADIUS = 56;

    //草的随机刻：范围放大到 40，抽样数按面积同比例放大，密度不变
    private static final int GRASS_RADIUS = 40;
    private static final int GRASS_SAMPLES = 48;

    //回血计时，秒
    private double regenTimer = 0;
    //掉饱食度时鸡腿也闪一下
    private int foodFlash = 0;
    private static BufferedImage foodFlashIcon;
    //鸡腿外面套一圈金边，满格用厚的，零头用薄的
    private static BufferedImage foodRingThick;
    private static BufferedImage foodRingThin;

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
        loadBlockImages();

        //出生点贴到地表上，别从半空往下掉
        setSpawnOnGround();
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);
        this.addMouseWheelListener(this);

        hotbar[0] = new ItemStack(GameMap.CRAFTING_TABLE, 64);
        hotbar[1] = new ItemStack(GameMap.WATER, 64);
        hotbar[2] = new ItemStack(GameMap.stone_shovel, 1);
        hotbar[3] = new ItemStack(GameMap.stone_pickaxe, 1);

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

    //先堆到已有的那一堆，堆满再找空格；工具不叠，直接占一个空格
    private void addItemToInventory(int type) {
        if (type == GameMap.AIR) return;

        if (!GameMap.isTool(type)) {
            for (ItemStack i : hotbar) {
                if (i != null && i.type == type && i.count < 64) {
                    i.count++;
                    return;
                }
            }
        }

        for (int i = 0; i < 9; i++) {
            if (hotbar[i] == null) {
                hotbar[i] = new ItemStack(type, 1);
                return;
            }
        }
    }

    //挡人的方块，水是能走进去的
    private boolean isSolid(int gridX, int gridY) {
        int block = gameMap.getBlock(gridX, gridY, 0);
        return block != GameMap.AIR && block != GameMap.WATER;
    }

    //脚下那格是不是水；按脚判，人才浮得满，不然半身就卡住
    private boolean isInWater() {
        int x1 = (int) Math.floor(playerX);
        int x2 = (int) Math.floor(playerX + 0.49);
        int feet = (int) Math.floor(playerY - 0.2);

        return gameMap.getBlock(x1, feet, 0) == GameMap.WATER
                || gameMap.getBlock(x2, feet, 0) == GameMap.WATER;
    }

    //左上角三条状态，底部快捷栏
    //先铺满空的底，再把有值的那几个盖上去
    private void drawIconRow(Graphics g, int startX, int startY, int maxCount, int count,
                             BufferedImage empty, BufferedImage full) {
        drawIconRow(g, startX, startY, maxCount, count, empty, full, null);
    }

    //fullFlash 不为空时，有值的那几格改用闪烁图
    private void drawIconRow(Graphics g, int startX, int startY, int maxCount, int count,
                             BufferedImage empty, BufferedImage full, BufferedImage fullFlash) {
        int size = 16;
        int gap = 4;

        for (int i = 0; i < maxCount; i++) {
            int x = startX + i * (size + gap);

            if (empty != null) {
                g.drawImage(empty, x, startY, size, size, null);
            }

            if (i < count) {
                BufferedImage icon = (fullFlash != null) ? fullFlash : full;
                if (icon != null) {
                    g.drawImage(icon, x, startY, size, size, null);
                }
            }
        }
    }

    private void drawHUD(Graphics g) {
        //血量在左上，饥饿在下面，护甲穿上才显示
        boolean flash = hurtFlash > 0 && (hurtFlash / 5) % 2 == 0;
        drawIconRow(g, 20, 20, maxHp, hp, heartEmptyIcon, heartIcon, flash ? heartFlashIcon : null);
        boolean foodBlink = foodFlash > 0 && (foodFlash / 5) % 2 == 0;
        drawIconRow(g, 20, 40, maxHg, hg, foodEmptyIcon, foodIcon, foodBlink ? foodFlashIcon : null);
        drawSaturation(g, 20, 40, maxHg, saturation);

        if (am > 0) {
            drawIconRow(g, 20, 60, maxAm, am, armorEmptyIcon, armorIcon);
        }

        int x;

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

            drawItemIcon(g, stack, drawX, drawY, drawSize);
        }

    }

    private void drawBlock(Graphics g, int x, int y, int layer, int blockType) {
        if (blockType == GameMap.AIR) return;

        //世界坐标减摄像机偏移才是屏幕坐标
        int screenX = x * blockSize - (int) (cameraX * blockSize);
        int screenY = y * blockSize - (int) (cameraY * blockSize);

        //水按等级决定画多高，只有最上面那格才按等级缩，下面的都是满格
        if (blockType == GameMap.WATER) {
            int level = gameMap.getWaterLevel(x, y, layer);
            boolean hasWaterAbove = gameMap.getBlock(x, y - 1, layer) == GameMap.WATER;

            int height = hasWaterAbove || level >= 8
                    ? blockSize
                    : blockSize - level * blockSize / 8;

            BufferedImage[] water = BLOCK_IMAGES.get(GameMap.WATER);
            if (water != null && water[layer] != null) {
                g.drawImage(water[layer], screenX, screenY + (blockSize - height), blockSize, height, null);
            } else {
                g.setColor(new Color(70, 130, 220, 190));
                g.fillRect(screenX, screenY + (blockSize - height), blockSize, height);
            }
            return;
        }

        BufferedImage[] imgs = BLOCK_IMAGES.get(blockType);
        if (imgs != null && imgs[layer] != null) {
            //叶子每格换个朝向，不然整片一模一样
            if (blockType == GameMap.LEAVES) {
                drawLeafTile(g, imgs[layer], screenX, screenY, blockSize, x, y);
            } else {
                g.drawImage(imgs[layer], screenX, screenY, blockSize, blockSize, null);
            }
        } else {
            //没有贴图就退回纯色块
            if (blockType == GameMap.CRAFTING_TABLE) {
                //木板色打两个叉，一眼认出是工作台
                g.setColor(COLOR_PLANKS_FG);
                g.fillRect(screenX, screenY, blockSize, blockSize);
                g.setColor(COLOR_PLANKS_BG);
                g.drawLine(screenX, screenY, screenX + blockSize, screenY + blockSize);
                g.drawLine(screenX + blockSize, screenY, screenX, screenY + blockSize);
            } else if (blockType == GameMap.LEAVES) {
                g.setColor(new Color(70, 130, 60, 190));
                g.fillRect(screenX, screenY, blockSize, blockSize);
            } else {
                if (!setBlockColor(g, layer, blockType, false)) return;
                g.fillRect(screenX, screenY, blockSize, blockSize);

                if (blockType == GameMap.GRASS_BLOCK) {
                    setBlockColor(g, layer, blockType, true);
                    g.fillRect(screenX, screenY, blockSize, blockSize / 3);
                }
            }
        }

        //越往下越暗，不透明才有这一层，叶子留空免得镂空发黑
        int depthShade = depthShade(x, y);
        if (depthShade > 0 && !isSeeThrough(blockType)) {
            g.setColor(new Color(0, 0, 0, depthShade));
            g.fillRect(screenX, screenY, blockSize, blockSize);
        }

        setLineColor(g, layer);
        g.drawRect(screenX, screenY, blockSize, blockSize);
    }

    //离地表每深一格多压一点，最多压到 110
    private int depthShade(int gridX, int gridY) {
        int depth = gridY - gameMap.getSurfaceHeight(gridX);
        if (depth <= 0) return 0;

        int shade = depth * 7;
        return Math.min(shade, 110);
    }

    //把 res/blocks 下的贴图读进来，叶子是灰度的要染绿
    private static void loadBlockImages() {
        if (!BLOCK_IMAGES.isEmpty()) return;

        BLOCK_IMAGES.put(GameMap.DIRT, layerImages(loadImage("res/blocks/dirt.png")));
        BLOCK_IMAGES.put(GameMap.GRASS_BLOCK, layerImages(loadImage("res/blocks/grass_block_side.png")));
        BLOCK_IMAGES.put(GameMap.STONE, layerImages(loadImage("res/blocks/stone.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.WOOD, layerImages(loadImage("res/blocks/oak_log.png")));
        BLOCK_IMAGES.put(GameMap.LEAVES, layerImages(tint(loadImage("res/blocks/oak_leaves.png"), new Color(70, 130, 60))));
        BLOCK_IMAGES.put(GameMap.PLANKS, layerImages(loadImage("res/blocks/oak_planks.png")));
        BLOCK_IMAGES.put(GameMap.SAND, layerImages(loadImage("res/blocks/sand.png")));
        //矿石和石头一样，第一层就压暗，看着像埋在石头里
        //煤炭矿的黑点太密，整张图比石头暗一截，提亮一点补回来
        BLOCK_IMAGES.put(GameMap.COAL_ORE, layerImages(brighten(loadImage("res/blocks/coal_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.COPPER_ORE, layerImages(brighten(loadImage("res/blocks/copper_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.IRON_ORE, layerImages(brighten(loadImage("res/blocks/iron_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.GOLD_ORE, layerImages(brighten(loadImage("res/blocks/gold_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DIAMOND_ORE, layerImages(brighten(loadImage("res/blocks/diamond_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.FURNACE, layerImages(loadImage("res/blocks/furnace_front.png")));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE, layerImages(loadImage("res/blocks/deepslate.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_COAL_ORE, layerImages(loadImage("res/blocks/deepslate_coal_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_COPPER_ORE, layerImages(loadImage("res/blocks/deepslate_copper_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_IRON_ORE, layerImages(loadImage("res/blocks/deepslate_iron_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_GOLD_ORE, layerImages(loadImage("res/blocks/deepslate_gold_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_DIAMOND_ORE, layerImages(loadImage("res/blocks/deepslate_diamond_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.SNOW, layerImages(loadImage("res/blocks/snow.png")));
        BLOCK_IMAGES.put(GameMap.LAVA, layerImages(loadImage("res/blocks/lava_still.png")));

        BLOCK_IMAGES.put(GameMap.WATER, layerImages(translucent(
                tint(loadImage("res/blocks/water_still.png"), new Color(70, 130, 220)), 0.72f)));

        BLOCK_IMAGES.put(GameMap.CRAFTING_TABLE, layerImages(loadImage("res/blocks/crafting_table_front.png")));

        ITEM_IMAGES.put(GameMap.stick, loadImage("res/items/stick.png"));
        ITEM_IMAGES.put(GameMap.wooden_pickaxe, loadImage("res/items/wooden_pickaxe.png"));
        ITEM_IMAGES.put(GameMap.wooden_axe, loadImage("res/items/wooden_axe.png"));
        ITEM_IMAGES.put(GameMap.wooden_shovel, loadImage("res/items/wooden_shovel.png"));
        ITEM_IMAGES.put(GameMap.wooden_sword, loadImage("res/items/wooden_sword.png"));
        ITEM_IMAGES.put(GameMap.stone_pickaxe, loadImage("res/items/stone_pickaxe.png"));
        ITEM_IMAGES.put(GameMap.stone_axe, loadImage("res/items/stone_axe.png"));
        ITEM_IMAGES.put(GameMap.stone_shovel, loadImage("res/items/stone_shovel.png"));
        ITEM_IMAGES.put(GameMap.stone_sword, loadImage("res/items/stone_sword.png"));
        ITEM_IMAGES.put(GameMap.APPLE, loadImage("res/items/apple.png"));
        ITEM_IMAGES.put(GameMap.COAL, loadImage("res/items/coal.png"));
        ITEM_IMAGES.put(GameMap.RAW_COPPER, loadImage("res/items/raw_copper.png"));
        ITEM_IMAGES.put(GameMap.RAW_IRON, loadImage("res/items/raw_iron.png"));
        ITEM_IMAGES.put(GameMap.IRON_INGOT, loadImage("res/items/iron_ingot.png"));
        ITEM_IMAGES.put(GameMap.RAW_GOLD, loadImage("res/items/raw_gold.png"));
        ITEM_IMAGES.put(GameMap.GOLD_INGOT, loadImage("res/items/gold_ingot.png"));
        ITEM_IMAGES.put(GameMap.DIAMOND, loadImage("res/items/diamond.png"));

        heartIcon = loadImage("res/hud/heart_full.png");
        heartEmptyIcon = loadImage("res/hud/heart_container.png");
        heartFlashIcon = loadImage("res/hud/heart_full_blinking.png");
        foodIcon = loadImage("res/hud/food_full.png");
        foodFlashIcon = loadImage("res/hud/food_full_flash.png");

        foodRingThick = makeOutlined(foodIcon, 16, 3, Color.YELLOW);
        foodRingThin = makeOutlined(foodIcon, 16, 2, Color.YELLOW);
        foodEmptyIcon = loadImage("res/hud/food_empty.png");
        armorIcon = loadImage("res/hud/armor_full.png");
        armorEmptyIcon = loadImage("res/hud/armor_empty.png");
    }

    private static BufferedImage loadImage(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            System.out.println("贴图读不到 " + path);
            return null;
        }
    }

    //给灰度贴图染色，透明度保持原样
    private static BufferedImage tint(BufferedImage src, Color color) {
        if (src == null) return null;

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xff;
                int r = ((argb >> 16) & 0xff) * color.getRed() / 255;
                int gg = ((argb >> 8) & 0xff) * color.getGreen() / 255;
                int b = (argb & 0xff) * color.getBlue() / 255;
                out.setRGB(x, y, (a << 24) | (r << 16) | (gg << 8) | b);
            }
        }
        return out;
    }

    //叶子画两遍，两种朝向错开叠着，镂空就少了，看着更茂密
    private static void drawLeafTile(Graphics g, BufferedImage img, int screenX, int screenY, int size, int gridX, int gridY) {
        int v1 = tileHash(gridX, gridY, 1) & 3;
        //第二层从另外三个朝向里挑一个，保证和第一层不一样
        int v2 = (v1 + 1 + tileHash(gridX, gridY, 2) % 3) & 3;

        drawLeafOnce(g, img, screenX, screenY, size, v1, 1.0f);
        drawLeafOnce(g, img, screenX, screenY, size, v2, 0.7f);
    }

    //把坐标打散成哈希，直接取模会出斜纹，看不出随机
    private static int tileHash(int gridX, int gridY, int salt) {
        int h = gridX * 374761393 + gridY * 668265263 + salt * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h = h ^ (h >>> 16);
        return Math.abs(h);
    }

    //按朝向翻一张图贴上去，alpha 小于 1 就是半透明叠加
    private static void drawLeafOnce(Graphics g, BufferedImage img, int screenX, int screenY, int size, int v, float alpha) {
        int sx1 = 0;
        int sy1 = 0;
        int sx2 = img.getWidth();
        int sy2 = img.getHeight();

        if ((v & 1) != 0) {
            sx1 = img.getWidth();
            sx2 = 0;
        }
        if ((v & 2) != 0) {
            sy1 = img.getHeight();
            sy2 = 0;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.drawImage(img, screenX, screenY, screenX + size, screenY + size, sx1, sy1, sx2, sy2, null);
        g2.dispose();
    }

    //同一种方块按四层各出一张，越靠后越暗，只算一次
    private static BufferedImage[] layerImages(BufferedImage base) {
        return layerImages(base, LAYER_SHADES);
    }

    private static BufferedImage[] layerImages(BufferedImage base, int[] shades) {
        BufferedImage[] arr = new BufferedImage[GameMap.LAYER_COUNT];
        if (base == null) return arr;

        for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
            arr[layer] = darken(base, shades[layer]);
        }
        return arr;
    }

    //按透明度乘一遍颜色，透明的地方还是透明
    private static BufferedImage darken(BufferedImage src, int shade) {
        if (shade <= 0) return src;

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        double keep = 1.0 - shade / 255.0;
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xff;
                int r = (int) (((argb >> 16) & 0xff) * keep);
                int gg = (int) (((argb >> 8) & 0xff) * keep);
                int b = (int) ((argb & 0xff) * keep);
                out.setRGB(x, y, (a << 24) | (r << 16) | (gg << 8) | b);
            }
        }
        return out;
    }

    //叶子有镂空、水是半透明的，后面那层得一起画
    private static boolean isSeeThrough(int blockType) {
        return blockType == GameMap.LEAVES || blockType == GameMap.WATER;
    }

    //近景不压，越往后越暗
    //其他方块每层压多暗，最前面那层不压
    private static final int[] LAYER_SHADES = {0, 72, 118, 154};
    //石头把最亮那档去掉，整体顺延，最深再加深
    private static final int[] STONE_SHADES = {72, 118, 154, 196};

    private static int layerShade(int layer) {
        if (layer == 0) return 0;
        else if (layer == 1) return 72;
        else if (layer == 2) return 118;
        else return 154;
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
                //先从近处往外找，碰到不透明的就停，后面的都被挡住了
                int from = -1;
                for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
                    int block = gameMap.getBlock(x, y, layer);
                    if (block == GameMap.AIR) continue;

                    from = layer;
                    if (!isSeeThrough(block)) break;
                }
                if (from < 0) continue;

                //再从远往近画，叶子的镂空才透得出后面那层
                for (int layer = from; layer >= 0; layer--) {
                    int block = gameMap.getBlock(x, y, layer);
                    if (block == GameMap.AIR) continue;

                    drawBlock(g, x, y, layer, block);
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

        //玩家暂时先画个红块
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

            //够不着的时候再打个叉，和“被挡住”区分开
            if (!reachable) {
                g.drawLine(screenX, screenY, screenX + blockSize, screenY + blockSize);
                g.drawLine(screenX + blockSize, screenY, screenX, screenY + blockSize);
            }

            drawHUD(g);
        }

        if (inventoryOpen || tableOpen) drawInventory(g);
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
                    drawItemIcon(g, stack, x + 4, y + 4, SLOT - 8);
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
            drawItemIcon(g, out.type, out.count, resultX + 4, resultY + 4, SLOT - 8);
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
                drawItemIcon(g, stack, x + 4, y + 4, SLOT - 8);
            }

            //最下面一排是快捷栏，标出选中的那格
            if (row == 3 && col == selectedSlot) {
                g.setColor(Color.WHITE);
                g.drawRect(x + 1, y + 1, SLOT - 2, SLOT - 2);
            }
        }

        //吸附在鼠标上的那一堆
        if (cursorStack != null) {
            drawItemIcon(g, cursorStack, mouseX - 14, mouseY - 14, 28);
        }

    }

    private void drawSlot(Graphics g, int x, int y) {
        g.setColor(new Color(139, 139, 139));
        g.fillRect(x + 1, y + 1, SLOT - 2, SLOT - 2);
        g.setColor(new Color(55, 55, 55));
        g.drawRect(x, y, SLOT, SLOT);
    }

    //饱和度贴着鸡腿的轮廓描边，满一整格用厚的，只剩零头用薄的
    private void drawSaturation(Graphics g, int startX, int startY, int maxCount, double saturation) {
        int size = 16;
        int gap = 4;

        for (int i = 0; i < maxCount; i++) {
            double cover = saturation - i;
            if (cover <= 0) return;

            int x = startX + i * (size + gap);

            if (cover >= 1.0 && foodRingThick != null) {
                g.drawImage(foodRingThick, x - 3, startY - 3, null);
            } else if (foodRingThin != null) {
                g.drawImage(foodRingThin, x - 2, startY - 2, null);
            }
        }
    }

    //把图标放大到指定尺寸，再往外扩一圈同色描边，形状跟着原图走
    private static BufferedImage makeOutlined(BufferedImage icon, int size, int ring, Color color) {
        if (icon == null) return null;

        BufferedImage base = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D bg = base.createGraphics();
        bg.drawImage(icon, 0, 0, size, size, null);
        bg.dispose();

        BufferedImage tinted = tintImage(base, color);
        BufferedImage out = new BufferedImage(size + ring * 2, size + ring * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();

        //八个方向各铺一遍，就是一圈跟着轮廓走的边
        for (int dx = -ring; dx <= ring; dx++) {
            for (int dy = -ring; dy <= ring; dy++) {
                if (dx * dx + dy * dy > ring * ring) continue;
                g2.drawImage(tinted, ring + dx, ring + dy, null);
            }
        }

        //中间挖空，只留外面那一圈，画的时候就不会盖住鸡腿本身
        g2.setComposite(AlphaComposite.DstOut);
        g2.drawImage(base, ring, ring, null);
        g2.setComposite(AlphaComposite.SrcOver);

        g2.dispose();
        return out;
    }

    //整张图提亮一点，不透明的像素才动，透明的地方保持原样
    private static BufferedImage brighten(BufferedImage src, double factor) {
        if (src == null) return null;

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xff;
                if (a == 0) continue;

                int r = Math.min(255, (int) (((argb >> 16) & 0xff) * factor));
                int g = Math.min(255, (int) (((argb >> 8) & 0xff) * factor));
                int b = Math.min(255, (int) ((argb & 0xff) * factor));

                out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return out;
    }

    //整张图的透明度压一档，水才透得出背后的东西
    private static BufferedImage translucent(BufferedImage src, float alpha) {
        if (src == null) return null;

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int a = (int) (255 * alpha);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                out.setRGB(x, y, (a << 24) | (argb & 0x00ffffff));
            }
        }
        return out;
    }

    //只换颜色，形状和透明度都留着
    private static BufferedImage tintImage(BufferedImage src, Color color) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xff;
                if (a == 0) continue;

                out.setRGB(x, y, (a << 24) | (color.getRGB() & 0x00ffffff));
            }
        }
        return out;
    }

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

    //带耐久的格子走这个，画完图标再补一条耐久
    private void drawItemIcon(Graphics g, ItemStack stack, int x, int y, int size) {
        drawItemIcon(g, stack.type, stack.count, x, y, size);

        int max = GameMap.toolDurability(stack.type);
        if (max <= 0 || stack.durability >= max) return;

        float percent = stack.durability / (float) max;
        int barY = y + size - 3;

        g.setColor(Color.BLACK);
        g.fillRect(x, barY, size, 3);

        //绿到红，越用越红
        g.setColor(new Color(255 - (int) (percent * 200), (int) (percent * 200), 0));
        g.fillRect(x, barY, Math.max(1, (int) (size * percent)), 2);
    }

    //方块和物品的图标统一从这里画，快捷栏和背包共用
    private void drawItemIcon(Graphics g, int type, int count, int x, int y, int size) {
        BufferedImage[] icons = BLOCK_IMAGES.get(type);
        BufferedImage icon = ITEM_IMAGES.get(type);
        if (icon == null && icons != null) icon = icons[0];

        if (icon != null) {
            g.drawImage(icon, x, y, size, size, null);
        } else if (setBlockColor(g, 0, type, false)) {
            g.fillRect(x, y, size, size);
        }

        //一个的东西不显示数字，原版也是这样
        if (count > 1) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString(String.valueOf(count), x + size - 16, y + size - 2);
        }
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
            takeCraftResult();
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

    //关界面时，手上吸附的东西塞回背包，别让它凭空消失
    private void closePanel() {
        if (cursorStack != null) {
            for (int i = 0; i < cursorStack.count; i++) {
                addItemToInventory(cursorStack.type);
            }
            cursorStack = null;
        }

        inventoryOpen = false;
        tableOpen = false;
    }

    //左键整组，右键半个；放下时同种才叠，异种左键交换、右键不管
    private void clickSlot(int index, boolean right) {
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
        if (cursorStack != null) return;

        ItemStack out = Crafting.result(craftGrid, craftSize);
        if (out == null) return;

        for (int i = 0; i < craftSize * craftSize; i++) {
            ItemStack s = craftGrid[i];
            if (s == null) continue;

            s.count--;
            if (s.count <= 0) craftGrid[i] = null;
        }

        for (int i = 0; i < out.count; i++) {
            addItemToInventory(out.type);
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
        else if (mouseCurrentBlockType == GameMap.CRAFTING_TABLE) return MED_MAX_BREAK_PROGRESS;

        //矿石和石头一个硬度，熔炉按木头算
        else if (mouseCurrentBlockType == GameMap.COAL_ORE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.COPPER_ORE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.IRON_ORE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.GOLD_ORE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.DIAMOND_ORE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.FURNACE) return MED_MAX_BREAK_PROGRESS;

        //深层板岩和它的矿，跟石头一个硬度
        else if (mouseCurrentBlockType == GameMap.DEEPSLATE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.DEEPSLATE_COAL_ORE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.DEEPSLATE_COPPER_ORE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.DEEPSLATE_IRON_ORE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.DEEPSLATE_GOLD_ORE) return HIG_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.DEEPSLATE_DIAMOND_ORE) return HIG_MAX_BREAK_PROGRESS;

        //沙子跟泥土一样好挖，雪更脆
        else if (mouseCurrentBlockType == GameMap.SAND) return LOW_MAX_BREAK_PROGRESS;
        else if (mouseCurrentBlockType == GameMap.SNOW) return MIN_MAX_BREAK_PROGRESS;

        //水挖不动，等以后有铁桶再说

        return -1;
    }

    //手上拿的工具对不对路，对路就挖得快，木头 2 倍、石头 3 倍
    private int toolSpeed(int blockType) {
        ItemStack hand = hotbar[selectedSlot];
        if (hand == null || hand.type == GameMap.AIR) return 1;

        boolean wooden = hand.type == GameMap.wooden_axe
                || hand.type == GameMap.wooden_pickaxe
                || hand.type == GameMap.wooden_shovel;
        boolean stone = hand.type == GameMap.stone_axe
                || hand.type == GameMap.stone_pickaxe
                || hand.type == GameMap.stone_shovel;

        if (!wooden && !stone) return 1;

        int speed = wooden ? 2 : 3;

        boolean isAxe = hand.type == GameMap.wooden_axe || hand.type == GameMap.stone_axe;
        boolean isPickaxe = hand.type == GameMap.wooden_pickaxe || hand.type == GameMap.stone_pickaxe;
        boolean isShovel = hand.type == GameMap.wooden_shovel || hand.type == GameMap.stone_shovel;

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
            //工具对路就按倍数攒进度
            breakProgress += deltaTime * toolSpeed(targetBlock);

            int hardness = blockHardness(targetBlock);
            if (hardness != -1 && breakProgress >= hardness) {
                isBreak = true;
            }

            if (isBreak) {
                int brokenType = gameMap.getBlock(currentGridX, currentGridY, currentLayer);

                gameMap.setBlock(currentGridX, currentGridY, currentLayer, GameMap.AIR);

                //能不能挖下东西，取决于手上有没有对路的镐
                int drop = dropOf(brokenType);

                if (drop != -1 && canHarvest(brokenType)) {
                    addItemToInventory(drop);
                }

                useToolOnce();

                //树叶有 5% 概率掉苹果
                if (brokenType == GameMap.LEAVES && Math.random() < 0.05) {
                    addItemToInventory(GameMap.APPLE);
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

            //空气能放；水里也能放，顶掉那格水
            if (here == GameMap.AIR || here == GameMap.WATER) {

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

    private void playerMove(double deltaTime) {

        int bodyGridY = (int) (playerY - 0.5);
        int headGridY = (int) (playerY - 1.5);

        //水里泡着：移速减半、慢慢下沉
        boolean inWater = isInWater();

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
            velocityY += GRAVITY * 0.15 * deltaTime;
            if (velocityY > 0.035) velocityY = 0.035;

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

        if (!inventoryOpen && !tableOpen) {
            breakBlock(deltaTime);
            plantBlock();
        }

        playerMove(deltaTime);
        updateHunger(deltaTime);

        if (hurtFlash > 0) hurtFlash--;
        if (foodFlash > 0) foodFlash--;
    }

    @Override
    //W跳、空格切层、数字键选格子
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        //E 开合背包，开着的时候只认 Esc
        if (key == KeyEvent.VK_E) {
            if (tableOpen) {
                closePanel();
            } else if (inventoryOpen) {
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
        if (inventoryOpen || tableOpen) {
            if (key == KeyEvent.VK_ESCAPE) {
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

        //界面开着的时候，左右键都用来搬东西
        if (inventoryOpen || tableOpen) {
            int button = e.getButton();
            if (button == MouseEvent.BUTTON1) clickPanel(e.getX(), e.getY(), false);
            else if (button == MouseEvent.BUTTON3) clickPanel(e.getX(), e.getY(), true);
            return;
        }

        int mouse = e.getButton();
        if (mouse == MouseEvent.BUTTON1) {

            isLeftMouseDown = true;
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