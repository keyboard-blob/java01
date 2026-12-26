package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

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
    private int mapWidth = 2000;
    private int mapHeigh = 319;
    private int blockSize = 30;
    private static final int[] ZOOM_BLOCK_SIZES = {30, 20, 15};
    private int zoomIndex = 0;
    //末地有龙时把视口拉远 1.5 倍，并让玩家在屏幕底部往上 12 格
    private static final double DRAGON_VIEW_ZOOM = 1.5;
    private static final double DRAGON_CAMERA_BOTTOM = 12.0;
    private static final double DRAGON_PERCH_LIFT = 4.5;
    //栖息阶段整体缩短 25%
    private static final double DRAGON_PERCH_TIME_SCALE = 0.75;
    //冲刺：起步慢、逐渐加速；先把玩家位置追踪一小段，再锁定目标
    private static final double DRAGON_CHARGE_ACCEL_TIME = 0.9;
    private static final double DRAGON_CHARGE_TRACK_TIME = 0.85;
    private static final double DRAGON_CHARGE_START_SPEED = 6.0;
    private static final double DRAGON_CHARGE_MAX_SPEED = 42.0;
    private static final double DRAGON_CHARGE_GLIDE_TIME = 1.5;
    private static final double DRAGON_DEATH_HEIGHT_ABOVE_ALTAR = 12.0;
    private static final double DRAGON_DEATH_RAY_SIZE = 2.0;
    private boolean dragonViewActive = false;
    private int playerWidth = (int) (0.5 * blockSize);
    private int playerHeight = (int) (1.9 * blockSize);
    private int breakTargetX = -1;
    private boolean breakTargetTop = false;
    private int breakTargetY = -1;
    private int selectedSlot = 0;

    //快捷栏切换时冒出来的物品名字，停 1.5 秒后渐隐
    private int lastSelectedSlot = -1;
    private String hotbarName = null;
    private double hotbarNameHold = 0;
    private double hotbarNameFade = 0;
    private static final double HOTBAR_NAME_HOLD_SECONDS = 1.5;
    private static final double HOTBAR_NAME_FADE_SECONDS = 0.4;
    private static final Font ITEM_NAME_FONT = new Font("微软雅黑", Font.PLAIN, 13);
    private static final int ITEM_NAME_PAD_X = 7;
    private static final int ITEM_NAME_PAD_Y = 4;

    private long lastUpdateTime = System.currentTimeMillis();

    //=====存档和暂停=====
    //存档名和创建时间，null 表示没关联存档（比如测试时直接 new 出来的）
    private String saveName = null;
    private long saveCreated = 0;

    //后台写盘线程：只在退出、切换世界或崩溃前排队写，平时不跑
    private static final java.util.concurrent.ExecutorService SAVE_EXECUTOR =
            java.util.concurrent.Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "java01-save");
                thread.setDaemon(true);
                return thread;
            });
    //游戏循环的计时器，退出世界时要停掉
    private javax.swing.Timer gameTimer = null;
    //ESC 打开的暂停菜单
    private boolean paused = false;
    //鼠标现在停在暂停菜单的第几个按钮上，-1 表示没有
    private int pauseHover = -1;

    //死亡界面
    private boolean dead = false;
    private int deathHover = -1;
    private boolean droppedItemsOnDeath = false;

    //死亡倒下动画：比原来快 20%，方向随机
    private static final double PLAYER_DEATH_FALL_TIME = 0.5 / 1.2;
    private static final double MOB_DEATH_FALL_TIME = 0.5 / 1.2;

    //原版怪物装备的基础掉落率：每件 8.5%
    private static final double EQUIPMENT_DROP_CHANCE = 0.085;
    private double playerDeathTime = 0;
    private boolean playerDeathGone = false;
    private boolean playerDeathFallsLeft = false;

    private double cameraX = 0;
    private double cameraY = 0;

    //第一帧或者重生时，镜头直接跳到位，不做缓动
    private boolean cameraSnapped = false;
    //出生点放在世界正中间
    private double playerX = 0;
    //被击退时残留的水平速度，每帧衰减
    private double playerKnockX = 0;
    private double playerY = 3;
    private double speed = 0.075;
    private double velocityY = 0;
    //饱和度：比饱食度先被消耗，画成鸡腿外圈的金边
    private double saturation = 5;

    //吃东西：按住右键练了多少秒、冒出碎渣的计时、吃的什么
    private static final double EAT_SECONDS = 1.6;      // 原版吃一个要 1.6 秒
    private boolean eating = false;
    private double eatTime = 0;
    private double eatParticleTick = 0;
    private int eatFoodType = GameMap.AIR;
    private boolean drinkingPotion = false;

    //饥饿消耗值攒到 4 就掉一格饱和度/饱食度
    private double hungerAccum = 0;
    //饥饿状态效果：剩余秒数，等级 0 就是饥饿 I
    private double hungerEffectTime = 0;
    private int hungerEffectAmplifier = 0;

    //抗火效果：原版抗火药水是 3 分钟
    private double fireResistanceTime = 0;

    //灵魂沙的减速会黏到跳到空中，直到落到别的方块上才解除
    private boolean soulSandSlow = false;

    //站在相邻层的下界传送门前方时的累计时间
    private static final double NETHER_PORTAL_WAIT_SECONDS = 4.0;
    private double netherPortalTime = 0;
    private double netherPortalParticleTimer = 0;
    private double netherPortalLastX = Double.NaN;
    private double netherPortalLastY = Double.NaN;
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

    //所有箱子的状态，键是 x、y、层打包
    private final java.util.Map<Long, ChestState> chests = new java.util.HashMap<>();

    //正开着哪个箱子；大箱子时左半和右半各存一个坐标
    private boolean chestOpen = false;
    private int chestLeftX = -1;
    private int chestLeftY = -1;
    private int chestRightX = -1;
    private int chestRightY = -1;
    private int chestLayer = 0;
    private boolean chestDouble = false;

    //烧一个东西要几秒
    private static final double SMELT_SECONDS = 8;

    //场上的动物
    private final java.util.List<Mob> mobs = new java.util.ArrayList<>();

    //打一下要冷却，免得一按就连着砍
    private long lastHitTime = 0;

    //各种小粒子，撒骨粉、挖方块都用它
    private final java.util.List<Particle> particles = new java.util.ArrayList<>();

    //末影龙死亡时射出的光
    private final java.util.List<DragonDeathRay> dragonDeathRays = new java.util.ArrayList<>();

    //场上飞着的火球
    private final java.util.List<Fireball> fireballs = new java.util.ArrayList<>();

    //末影龙吐出来的龙息云
    private final java.util.List<DragonBreathCloud> dragonBreathClouds = new java.util.ArrayList<>();
    //末地水晶方块缓存；破坏水晶时清空重数
    private int endCrystalCount = -1;
    private final java.util.List<int[]> endCrystalPositions = new java.util.ArrayList<>();

    //场上飞着的箭
    private final java.util.List<Arrow> arrows = new java.util.ArrayList<>();

    //场上飞着的末影珍珠
    private final java.util.List<EnderPearl> enderPearls = new java.util.ArrayList<>();

    //===== 玩家拉弓 =====
    private boolean bowAiming = false;
    private double bowTimer = 0;
    //手臂角度、箭的方向（屏幕坐标角度，度）、拉弓进度 0~1
    private double bowArm = 0;
    private double bowArrow = 0;
    private double bowPull = 0;

    //===== 玩家弩 =====
    private boolean crossbowLoading = false;
    private double crossbowTimer = 0;
    private double crossbowArm = 0;
    private double crossbowArrow = 0;
    private double crossbowPull = 0;
    //发射后的姿势保持（秒）
    private double crossbowKick = 0;
    //上弦要按多久
    private static final double CROSSBOW_LOAD_TIME = 1.25;

    //粒子受的重力，比方块轻
    private static final double PARTICLE_GRAVITY = 0.006;

    //正在下坠的沙子
    private final java.util.List<FallingSand> fallingSands = new java.util.ArrayList<>();

    //已经点燃的 TNT 实体
    private final java.util.List<PrimedTnt> primedTnts = new java.util.ArrayList<>();

    //屏幕上的操作提示（离床太远、周围有怪物等）
    private String actionMessage = "";
    private double actionMessageTime = 0;

    //沙子下落的重力，还有最快能多快
    private static final double SAND_GRAVITY = 0.008;
    private static final double SAND_MAX_SPEED = 0.18;

    //掉落物下落的重力
    private static final double DROP_GRAVITY = 0.02;

    //世界更新用的随机数，别每次都 new
    private final java.util.Random random = new java.util.Random();

    //水只算玩家周围这么远
    private static final int WATER_RADIUS = 56;

    //草的随机刻：范围放大到 40，抽样数按面积同比例放大，密度不变
    private static final int GRASS_RADIUS = 40;
    private static final int GRASS_SAMPLES = 13;

    //===== 自然刷怪 =====
    //怪物只在亮度低于这个值时刷出来
    private static final int MOB_LIGHT_LIMIT = 7;
    //怪能发现玩家的最远距离（原来是 15）
    private static final double MOB_AGGRO_RANGE = 12;
    //离玩家的距离范围
    private static final int MOB_SPAWN_MIN = 12;
    private static final int MOB_SPAWN_MAX = 40;
    //每隔多少帧试一次
    private static final int MOB_SPAWN_INTERVAL = 60;
    //场上最多多少只怪（牛羊猪鸡这种友好生物不算）
    private static final int MOB_CAP = 20;
    private int mobSpawnTick = 0;

    //猪灵交易表，整体按 26.3 原版；喷溅、附魔书、干燥恶魂暂时封印
    private static final class BarterLoot {
        final int item;
        final int minCount;
        final int maxCount;
        final int weight;

        BarterLoot(int item, int minCount, int maxCount, int weight) {
            this.item = item;
            this.minCount = minCount;
            this.maxCount = maxCount;
            this.weight = weight;
        }
    }

    //下界堡垒箱子第一池。原版权重 78；我们没有的鞍、马铠、下界疣的部分按比例摊到现有七件上
    private static final class FortressLoot {
        final int item;
        final int minCount;
        final int maxCount;
        final double weight;

        FortressLoot(int item, int minCount, int maxCount, double weight) {
            this.item = item;
            this.minCount = minCount;
            this.maxCount = maxCount;
            this.weight = weight;
        }
    }

    private static final double FORTRESS_LOOT_SCALE = 78.0 / 42.0;

    private static final FortressLoot[] FORTRESS_CHEST_LOOT = {
            new FortressLoot(GameMap.DIAMOND, 1, 3, 5 * FORTRESS_LOOT_SCALE),
            new FortressLoot(GameMap.OBSIDIAN, 2, 4, 2 * FORTRESS_LOOT_SCALE),
            new FortressLoot(GameMap.GOLD_INGOT, 1, 3, 15 * FORTRESS_LOOT_SCALE),
            new FortressLoot(GameMap.gold_chestplate, 1, 1, 5 * FORTRESS_LOOT_SCALE),
            new FortressLoot(GameMap.gold_sword, 1, 1, 5 * FORTRESS_LOOT_SCALE),
            new FortressLoot(GameMap.IRON_INGOT, 1, 5, 5 * FORTRESS_LOOT_SCALE),
            new FortressLoot(GameMap.FLINT_AND_STEEL, 1, 1, 5 * FORTRESS_LOOT_SCALE)
    };

    private static final BarterLoot[] PIGLIN_BARTER_LOOT = {
            new BarterLoot(GameMap.iron_boots, 1, 1, 8),
            //喷溅型暂时封印，它的 8 点权重并入直接饮用的抗火药水
            new BarterLoot(GameMap.POTION_FIRE_RESISTANCE, 1, 1, 16),
            new BarterLoot(GameMap.WATER_BOTTLE, 1, 1, 10),
            new BarterLoot(GameMap.IRON_NUGGET, 10, 36, 10),
            new BarterLoot(GameMap.ENDER_PEARL, 2, 4, 10),
            new BarterLoot(GameMap.STRING, 3, 9, 20),
            new BarterLoot(GameMap.QUARTZ, 5, 12, 20),
            new BarterLoot(GameMap.OBSIDIAN, 1, 1, 40),
            new BarterLoot(GameMap.FIRE_CHARGE, 1, 1, 40),
            new BarterLoot(GameMap.CRYING_OBSIDIAN, 1, 3, 40),
            new BarterLoot(GameMap.LEATHER, 2, 4, 40),
            new BarterLoot(GameMap.SOUL_SAND, 2, 8, 40),
            new BarterLoot(GameMap.NETHER_BRICK, 2, 8, 40),
            new BarterLoot(GameMap.SPECTRAL_ARROW, 6, 12, 40),
            new BarterLoot(GameMap.GRAVEL, 8, 16, 40),
            new BarterLoot(GameMap.BLACKSTONE, 8, 16, 40)
    };

    //每个刷怪笼的倒计时，单位是游戏刻；只存在内存里，重进世界会重新开始
    private final java.util.Map<Long, Integer> spawnerDelays = new java.util.HashMap<>();

    //离玩家太远的生物直接刷没，别一直占着名额
    private static final double MOB_DESPAWN_DISTANCE = 64;
    //友好生物也自然刷新，但频率低一点
    private static final int ANIMAL_CAP = 24;
    private static final int ANIMAL_SPAWN_INTERVAL = 600;
    private int animalSpawnTick = 0;

    //友好生物跟着手拿食物的玩家：多远开始跟、走到多近就停
    private static final double FOLLOW_RANGE = 10;
    private static final double FOLLOW_STOP = 2.0;

    //繁殖相关，时间按原版来
    private static final double LOVE_SECONDS = 30;         // 喂完等 30 秒
    private static final double BREED_COOLDOWN = 300;      // 生完休息 5 分钟
    private static final double BABY_GROW_SECONDS = 1200;  // 幼年体 20 分钟长大
    private static final double BREED_RANGE = 8;           // 配对找同类的范围
    private static final double BREED_WAIT = 2.0;          // 贴到一起后等 2 秒生

    //岩浆掉血的累计，还有着火的剩余秒数
    private int lavaTick = 0;
    private double lavaAccum = 0;
    private double magmaAccum = 0;
    private double fireBlockAccum = 0;
    private double burnAccum = 0;
    private double burnSeconds = 0;
    private double fireFrame = 0;
    private double ambientBlockParticleAccum = 0;

    //光照窗口上次算的中心，走远了要挪
    private int lightAnchorX = Integer.MIN_VALUE;
    private int lightAnchorY = Integer.MIN_VALUE;

    //氧气：头顶在水里才掉，出水慢慢回
    private int air = 20;
    private static final int MAX_AIR = 20;
    private static final double AIR_DRAIN_SECONDS = 1.0;
    private static final double AIR_REGEN_SECONDS = 0.5;
    private static final double AIR_DAMAGE_SECONDS = 0.5;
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
    //玩家身上的受击染色，只有真掉血才触发，回血不碰它
    private int playerHurtTint = 0;

    //原版的受击无敌时间：0.5 秒内只吃第一下，后面更大的伤害只补差值
    private static final double HURT_INVULNERABILITY_SECONDS = 0.5;
    private double hurtCooldown = 0;
    private int lastHurtRaw = 0;

    //插在方块上的箭约一分钟消失，玩家和骷髅的都一样
    private static final int STUCK_ARROW_LIFETIME_FRAMES = 3750;

    //空中到过的最高点，落地时算摔落高度
    private double fallPeakY = 0;
    private double breakProgress = 0;
    private final double GRAVITY = 0.015;
    private final double JUMP_POWER = -0.22;
    //生物跳台阶的力度，比玩家低一些，够翻一格就行
    private final double MOB_JUMP_POWER = -0.18;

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

    //装备栏：头盔、胸甲、护腿、靴子；副手一格
    private ItemStack[] armor = new ItemStack[4];
    private ItemStack offhand = null;

    //鼠标上吸附着的那一堆
    private ItemStack cursorStack = null;

    //合成格，大小 2 或 3
    private ItemStack[] craftGrid = new ItemStack[9];
    private int craftSize = 2;

    //工作台配方提示：九宫格里缺哪格就显示哪格的虚影
    private final int[] recipeGhost = new int[9];
    //右键展开的多配方小菜单
    private int recipePopupOutput = -1;
    private Crafting.RecipeInfo[] recipePopupRecipes = null;
    private int recipePopupX = 0;
    private int recipePopupY = 0;
    private int recipePopupW = 196;
    private int recipePopupH = 0;
    private static final int RECIPE_POPUP_HEADER = 8;
    private static final int RECIPE_POPUP_ROW_H = 54;

    //工作台配方册：一次显示三行，滚轮或拖动滚动条按行滚动
    private int recipeScrollRow = 0;
    private boolean recipeScrollDragging = false;
    private static final int RECIPE_CARD_COLS = 3;
    private static final int RECIPE_CARD_W = 64;
    private static final int RECIPE_CARD_H = 46;
    private static final int RECIPE_CARD_GAP = 4;
    private static final int RECIPE_GRID_X = 4;
    private static final int RECIPE_GRID_Y = 8;
    private static final int RECIPE_VISIBLE_ROWS = 3;

    private static final int SLOT = 40;
    //背包/工作台上半区高度
    private static final int PANEL_TOP_H = 180;
    private boolean isRightMouseDown = false;

    //右键当前选中的是哪只手：0 主手、1 副手、-1 没有右键功能
    private int useHand = 0;
    //举盾状态；shieldRightHeld 是右键点名要举盾
    private boolean shielding = false;
    private boolean shieldRightHeld = false;

    //F 键按住时只触发一次
    private boolean fHeld = false;
    private boolean mHeld = false;

    //天空
    private static final Color SKY_BLUE = new Color(135, 206, 235);
    //夜晚的天空色
    private static final Color SKY_NIGHT = new Color(12, 16, 34);
    //末地雾色，和原版 dimension_type/the_end.json 的 fog_color 一致
    private static final Color END_FOG = new Color(24, 19, 24);
    //一整天多少秒（现实时间），原版是 24 分钟
    private static final double DAY_LENGTH = 1440;
    //当前时间进度 0~1，0 是清晨
    private double worldTime = 0;
    private int gameDay = 1;

    //调试信息：中键切换显示，默认隐藏
    private boolean debugInfoVisible = false;
    private int fps = 0;
    private int fpsFrames = 0;
    private long fpsWindowStart = 0;

    //天气：0 晴、1 雨、2 雷雨
    private static final int WEATHER_CLEAR = 0;
    private static final int WEATHER_RAIN = 1;
    private static final int WEATHER_THUNDER = 2;
    private static final int RAIN_DROPS_PER_LAYER = 24;
    private static final int THUNDER_DROPS_PER_LAYER = 38;
    //天气过渡速度：0 晴、1 雨、2 雷雨，每秒推进这么多档
    private static final double WEATHER_TRANSITION_SPEED = 0.25;
    private int weather = WEATHER_CLEAR;
    //天气用原版那样两个独立开关：雨旗和雷旗，雷旗只在雨旗开着时看得出来
    private boolean rainActive = false;
    private boolean thunderActive = false;
    //weatherTimer 是雨旗距离下一次翻转的时间，thunderTimer 是雷旗的
    private double weatherTimer = 0;
    private double thunderTimer = 0;
    private double weatherIntensity = 0;
    private double lightningTimer = 0;
    private double lightningFlash = 0;
    private int lightningLayer = 0;
    private double lightningX = 0;
    private double lightningY = 0;
    private final java.util.List<RainDrop> rainDrops = new java.util.ArrayList<>();
    private final java.util.List<RainSplash> rainSplashes = new java.util.ArrayList<>();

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
        this((GameSave) null);
    }

    //从存档读进来；save 是 null 就是新开一个世界
    public GamePanel(GameSave save) {
        if (save == null) {
            gameMap = new GameMap(mapWidth, mapHeigh);
        }

        initPanel(save == null, save);
    }

    //地图已经在后台生成好了，直接拿来建面板
    public GamePanel(GameMap preparedMap) {
        gameMap = preparedMap;
        initPanel(true, null);
    }

    private void initPanel(boolean newWorld, GameSave save) {
        if (gameMap != null) {
            mapWidth = gameMap.getMapWidth();
            mapHeigh = gameMap.getMapHeight();
        }

        Textures.loadImages();
        Textures.scaleBlockImages(blockSize);

        PlayerRenderer.load("res/player/steve.png");

        if (newWorld) {
            //出生点贴到地表上，别从半空往下掉
            setSpawnOnGround();

            //下界和末地预览先不放原版生物，地形确认完再接刷怪
            if (!gameMap.isNether() && !gameMap.isEnd()) spawnMobs();
            giveStarterItems();
        } else {
            applySave(save);
        }

        if (gameMap != null) gameMap.registerExistingTrapdoors();

        initWeatherState();

        //刚进游戏不算切换快捷栏，先不弹名字
        lastSelectedSlot = selectedSlot;

        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);
        this.addMouseWheelListener(this);

        gameTimer = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!paused) updateGame();
                repaint();
            }
        });
        gameTimer.start();
    }

    //新世界生成完先停一下，等存档写完再开始跑
    public void stopGameTimer() {
        if (gameTimer != null) gameTimer.stop();
    }

    public void startGameTimer() {
        if (gameTimer != null) gameTimer.start();
    }

    //新开局的初始物品
    private void giveStarterItems() {
        hotbar[0]=new ItemStack(GameMap.RED_BED,64);
        hotbar[1]=new ItemStack(GameMap.FLINT_AND_STEEL,64);
        hotbar[2]=new ItemStack(GameMap.TNT,64);
        hotbar[3]=new ItemStack(GameMap.COOKED_BEEF,64);
        hotbar[4]=new ItemStack(GameMap.ENDER_PEARL,64);
        hotbar[5]=new ItemStack(GameMap.SPAWN_ENDER_DRAGON,1);
        hotbar[6]=new ItemStack(GameMap.GLASS_BOTTLE,64);
        hotbar[7]=new ItemStack(GameMap.diamond_sword,1);
        hotbar[8]=new ItemStack(GameMap.BOW,1);

//        //背包第一排放刷怪蛋，快捷栏已经满了
        storage[3]=new ItemStack(GameMap.diamond_helmet,1);
        storage[4]=new ItemStack(GameMap.diamond_boots,1);
        storage[5]=new ItemStack(GameMap.diamond_chestplate,1);
        storage[6]=new ItemStack(GameMap.diamond_leggings,1);
        storage[7]=new ItemStack(GameMap.ARROW,64);
        storage[8]=new ItemStack(GameMap.ARROW,64);
        storage[9]=new ItemStack(GameMap.OAK_FENCE,64);
        storage[10]=new ItemStack(GameMap.DRAGON_DEATH_PREVIEW,1);
        storage[11]=new ItemStack(GameMap.BIRCH_FENCE,64);
        storage[12]=new ItemStack(GameMap.COBBLESTONE_WALL,64);
        storage[13]=new ItemStack(GameMap.GLASS,64);
        storage[14]=new ItemStack(GameMap.WHITE_CARPET,64);
        storage[15]=new ItemStack(GameMap.LADDER,64);
        storage[16]=new ItemStack(GameMap.OAK_DOOR,64);
        storage[17]=new ItemStack(GameMap.IRON_DOOR,64);
        storage[18]=new ItemStack(GameMap.OAK_BUTTON,64);
        storage[19]=new ItemStack(GameMap.STONE_BUTTON,64);
        storage[20]=new ItemStack(GameMap.LEVER,64);
        storage[21]=new ItemStack(GameMap.OAK_PRESSURE_PLATE,64);
        storage[22]=new ItemStack(GameMap.STONE_PRESSURE_PLATE,64);
        storage[23]=new ItemStack(GameMap.IRON_PRESSURE_PLATE,64);
        storage[24]=new ItemStack(GameMap.GOLD_PRESSURE_PLATE,64);
        storage[25]=new ItemStack(GameMap.IRON_TRAPDOOR,64);
//        storage[9]=new ItemStack(GameMap.SPAWN_ENDERMAN,16);
//        storage[10]=new ItemStack(GameMap.SPAWN_WITHER_SKELETON,16);
//        storage[11]=new ItemStack(GameMap.SPAWN_SHULKER,16);
//        storage[12]=new ItemStack(GameMap.SPAWN_BLAZE,16);
//        storage[13]=new ItemStack(GameMap.SPAWN_GHAST,16);
//        storage[14]=new ItemStack(GameMap.SPAWN_WITHER,16);
//        storage[15]=new ItemStack(GameMap.SPAWN_ENDER_DRAGON,16);
//        storage[16]=new ItemStack(GameMap.ARROW,64);
//        storage[17]=new ItemStack(GameMap.POTATO,1);
    }

    //读档：把存档里的状态塞回来
    private void applySave(GameSave save) {
        gameMap = save.map;
        //旧存档只有四层，补上最外边那层空的
        if (gameMap != null) {
            gameMap.ensureLayerCount();
            //旧末地存档里柱顶的基岩/水晶/铁栏杆也挪到第 0 层
            if (gameMap.isEnd()) gameMap.moveEndTopBlocksToLayer0();
            //地图宽高跟着存档走，旧世界还是旧尺寸
            mapWidth = gameMap.getMapWidth();
            mapHeigh = gameMap.getMapHeight();
        }

        playerX = save.playerX;
        playerY = save.playerY;
        velocityY = save.velocityY;
        playerKnockX = save.playerKnockX;
        hp = save.hp;
        hg = save.hg;
        //存档里血是 0 就是死着退出的，读进来接着躺
        if (hp <= 0) {
            hp = 0;
            dead = true;
            deathHover = -1;
            playerDeathTime = 0;
            playerDeathGone = true;
        }
        am = save.am;
        air = save.air;
        saturation = save.saturation;
        hungerAccum = save.hungerAccum;
        hungerEffectTime = save.hungerEffectTime;
        hungerEffectAmplifier = save.hungerEffectAmplifier;
        fireResistanceTime = save.fireResistanceTime;
        soulSandSlow = save.soulSandSlow;
        starveTimer = save.starveTimer;
        worldTime = save.worldTime;
        gameDay = save.gameDay > 0 ? save.gameDay : 1;
        weather = (save.weather >= WEATHER_CLEAR && save.weather <= WEATHER_THUNDER)
                ? save.weather : WEATHER_CLEAR;
        weatherTimer = save.weatherTimer;
        weatherIntensity = save.weatherIntensity;
        rainActive = save.rainActive;
        thunderActive = save.thunderActive;
        thunderTimer = save.thunderTimer;
        currentLayer = save.currentLayer;
        selectedSlot = save.selectedSlot;

        //摔落高度：旧存档没存这个字段就是 0，不能拿 0 当最高点算摔伤
        fallPeakY = save.fallPeakY;
        if (fallPeakY <= 0 || fallPeakY > playerY) fallPeakY = playerY;

        burnSeconds = save.burnSeconds;
        burnAccum = save.burnAccum;
        lavaAccum = save.lavaAccum;
        magmaAccum = save.magmaAccum;
        fireBlockAccum = save.fireBlockAccum;
        airAccum = save.airAccum;
        regenTimer = save.regenTimer;

        for (int i = 0; i < hotbar.length; i++) {
            hotbar[i] = (save.hotbar != null && i < save.hotbar.length)
                    ? save.hotbar[i] : null;
        }

        for (int i = 0; i < storage.length; i++) {
            storage[i] = (save.storage != null && i < save.storage.length)
                    ? save.storage[i] : null;
        }

        //装备和副手：旧存档没有这两项，读进来就是空
        for (int i = 0; i < armor.length; i++) {
            armor[i] = (save.armor != null && i < save.armor.length)
                    ? save.armor[i] : null;
        }
        offhand = save.offhand;

        //旧存档里的护甲是在“护甲还没有耐久”时做出来的，耐久是 0，读进来补成满耐久
        fixLegacyArmorDurability();
        refreshArmorStats();

        mobs.clear();
        if (save.mobs != null) mobs.addAll(save.mobs);

        drops.clear();
        if (save.drops != null) drops.addAll(save.drops);

        arrows.clear();
        if (save.arrows != null) arrows.addAll(save.arrows);

        enderPearls.clear();
        if (save.enderPearls != null) enderPearls.addAll(save.enderPearls);

        fallingSands.clear();
        if (save.fallingSands != null) fallingSands.addAll(save.fallingSands);

        primedTnts.clear();
        if (save.primedTnts != null) primedTnts.addAll(save.primedTnts);

        fireballs.clear();
        if (save.fireballs != null) fireballs.addAll(save.fireballs);

        dragonBreathClouds.clear();
        if (save.dragonBreathClouds != null) dragonBreathClouds.addAll(save.dragonBreathClouds);
        endCrystalCount = -1;

        furnaces.clear();
        if (save.furnaces != null) furnaces.putAll(save.furnaces);

        chests.clear();
        if (save.chests != null) chests.putAll(save.chests);

        spawnerDelays.clear();
        if (save.spawnerDelays != null) spawnerDelays.putAll(save.spawnerDelays);

        cameraSnapped = false;
        lightAnchorX = Integer.MIN_VALUE;

        saveName = save.name;
        saveCreated = save.created;
    }

    //把当前进度打包成一份存档
    GameSave toSave() {
        GameSave s = new GameSave();

        s.name = saveName;
        s.created = saveCreated;
        s.lastPlayed = System.currentTimeMillis();

        s.map = gameMap;

        s.playerX = playerX;
        s.playerY = playerY;
        s.velocityY = velocityY;
        s.playerKnockX = playerKnockX;
        s.hp = hp;
        s.hg = hg;
        s.am = am;
        s.air = air;
        s.saturation = saturation;
        s.hungerAccum = hungerAccum;
        s.hungerEffectTime = hungerEffectTime;
        s.hungerEffectAmplifier = hungerEffectAmplifier;
        s.fireResistanceTime = fireResistanceTime;
        s.soulSandSlow = soulSandSlow;
        s.starveTimer = starveTimer;
        s.worldTime = worldTime;
        s.gameDay = gameDay;
        s.weather = weather;
        s.weatherTimer = weatherTimer;
        s.weatherIntensity = weatherIntensity;
        s.rainActive = rainActive;
        s.thunderActive = thunderActive;
        s.thunderTimer = thunderTimer;
        s.currentLayer = currentLayer;
        s.selectedSlot = selectedSlot;

        s.fallPeakY = fallPeakY;
        s.burnSeconds = burnSeconds;
        s.burnAccum = burnAccum;
        s.lavaAccum = lavaAccum;
        s.magmaAccum = magmaAccum;
        s.fireBlockAccum = fireBlockAccum;
        s.airAccum = airAccum;
        s.regenTimer = regenTimer;

        s.hotbar = hotbar.clone();
        s.storage = storage.clone();
        s.armor = armor.clone();
        s.offhand = offhand;

        s.mobs = new java.util.ArrayList<>(mobs);
        s.drops = new java.util.ArrayList<>(drops);
        s.arrows = new java.util.ArrayList<>(arrows);
        s.enderPearls = new java.util.ArrayList<>(enderPearls);
        s.fallingSands = new java.util.ArrayList<>(fallingSands);
        s.primedTnts = new java.util.ArrayList<>(primedTnts);
        s.fireballs = new java.util.ArrayList<>(fireballs);
        s.dragonBreathClouds = new java.util.ArrayList<>(dragonBreathClouds);
        s.furnaces = new java.util.HashMap<>(furnaces);
        s.chests = new java.util.HashMap<>(chests);
        s.spawnerDelays = new java.util.HashMap<>(spawnerDelays);

        return s;
    }

    //主界面那边调用：告诉这个面板该往哪个存档里写
    public void setSaveInfo(String name, long created) {
        saveName = name;
        saveCreated = created;
    }

    //做一份完全独立的存档快照：地图、实体、物品和容器都不再引用正在运行的游戏对象
    private GameSave createSaveSnapshot() {
        if (saveName == null || gameMap == null) return null;

        GameSave live = toSave();
        GameMap mapCopy = gameMap.copyForSave();

        //地图先单独复制；其余较小的对象用内存序列化做深拷贝
        live.map = null;
        GameSave copy = deepCopySave(live);
        if (copy == null) return null;

        copy.map = mapCopy;
        return copy;
    }

    private static GameSave deepCopySave(GameSave source) {
        try {
            java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();

            try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(bytes)) {
                out.writeObject(source);
            }

            try (java.io.ObjectInputStream in = new java.io.ObjectInputStream(
                    new java.io.ByteArrayInputStream(bytes.toByteArray()))) {
                return (GameSave) in.readObject();
            }
        } catch (Exception e) {
            return null;
        }
    }

    //马上保存一次：快照仍在界面线程做，但写盘排进后台队列；退出世界时等它写完
    public void saveNow() {
        if (saveName == null) return;

        GameSave snapshot = createSaveSnapshot();
        if (snapshot == null) return;

        final String worldName = snapshot.name;

        try {
            SAVE_EXECUTOR.submit(() -> {
                if (SaveManager.write(snapshot)) {
                    GameApp.touchCachedWorld(worldName);
                }
            }).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (java.util.concurrent.ExecutionException e) {
            //写失败就保持现状，不把退出流程弄崩
        }
    }

    //关窗口、退回菜单前用，存不上也不吭声
    public void saveQuietly() {
        try {
            saveNow();
        } catch (Exception e) {
            // 存不上就算了，别把游戏弄崩
        }
    }

    //鼠标指着动物、或者上一次攻击还在冷却里，光标旁画一把半透明的剑，冷却期间由暗变亮
    private void drawAttackIndicator(java.awt.Graphics g) {
        double worldX = cameraX + mouseX / (double) blockSize;
        double worldY = cameraY + mouseY / (double) blockSize;

        long now = System.currentTimeMillis();
        long cooldown = attackCooldownMs();

        //上一次攻击还在冷却中：剑标一直留着，直到冷却完
        boolean cooling = lastHitTime > 0 && now - lastHitTime < cooldown;

        //鼠标正指着一个够得着、看得见的目标
        Mob aimTarget = mobAt(worldX, worldY);
        boolean canHit = aimTarget != null
                && isMobWithinReach(aimTarget) && hasLineOfSightTo(worldX, worldY);

        if (!cooling && !canHit) return;

        //0 是刚砍完，1 是冷却好了
        float progress = Math.min(1f, (now - lastHitTime) / (float) cooldown);

        int size = (int) (blockSize * 0.75);
        int cx = mouseX + size;
        int cy = mouseY + size;

        //越接近冷却好越亮
        int shade = (int) (70 + 165 * progress);
        int alpha = (int) (110 + 90 * progress);

        java.awt.Color blade = new java.awt.Color(shade, shade, shade + 10, alpha);
        java.awt.Color edge = new java.awt.Color(20, 20, 20, Math.min(255, alpha + 30));

        Graphics2D g2 = (Graphics2D) g.create();

        //斜着拿，好看一点
        g2.rotate(Math.toRadians(45), cx, cy);

        int w = size / 5;
        int tipY = cy - size / 2;
        int bladeBottom = tipY + (int) (size * 0.62);

        //剑刃：上面一个尖，下面一段直条
        java.awt.Polygon bladeShape = new java.awt.Polygon();
        bladeShape.addPoint(cx, tipY);
        bladeShape.addPoint(cx + w / 2, tipY + (int) (size * 0.12));
        bladeShape.addPoint(cx + w / 2, bladeBottom);
        bladeShape.addPoint(cx - w / 2, bladeBottom);
        bladeShape.addPoint(cx - w / 2, tipY + (int) (size * 0.12));

        g2.setColor(blade);
        g2.fillPolygon(bladeShape);

        g2.setColor(edge);
        g2.drawPolygon(bladeShape);

        //护手
        int guardY = bladeBottom;
        int guardW = (int) (w * 2.6);
        int guardH = Math.max(2, size / 12);

        g2.setColor(blade);
        g2.fillRect(cx - guardW / 2, guardY, guardW, guardH);
        g2.setColor(edge);
        g2.drawRect(cx - guardW / 2, guardY, guardW, guardH);

        //握柄
        int gripH = (int) (size * 0.22);
        int gripW = Math.max(2, w / 2);

        g2.setColor(blade);
        g2.fillRect(cx - gripW / 2, guardY + guardH, gripW, gripH);
        g2.setColor(edge);
        g2.drawRect(cx - gripW / 2, guardY + guardH, gripW, gripH);

        g2.dispose();
    }

    //给当前光标下的方块或生物画精确轮廓；平时也显示，不再依赖中键调试模式
    private void drawTargetOutline(Graphics g) {
        double worldX = cameraX + mouseX / (double) blockSize;
        double worldY = cameraY + mouseY / (double) blockSize;

        //左键优先把大火球拍回去，这时候不画方块或生物的目标
        Fireball ball = fireballAt(worldX, worldY);
        if (ball != null && ball.big) return;

        Mob target = mobAt(worldX, worldY);
        if (target != null) {
            //调试模式下够不着的生物不再描轮廓，普通模式保持原样
            if (debugInfoVisible && !isMobWithinReach(target)) return;
            drawMobOutline(g, target);
            return;
        }

        int gridX = (int) Math.floor(worldX);
        int gridY = (int) Math.floor(worldY);
        int block = gameMap.getBlock(gridX, gridY, currentLayer);

        if (block == GameMap.AIR || !isValidGrid(gridX, gridY)) return;

        //调试模式下超出放置距离的方块不再描轮廓
        if (debugInfoVisible && !isWithinReach(gridX, gridY)) return;

        drawBlockOutline(g, gridX, gridY, currentLayer, block);
    }

    private void drawPlacementPreview(Graphics g) {
        //放置虚影只在调试模式开启时显示
        if (!debugInfoVisible) return;
        if (dead || paused || inventoryOpen || tableOpen || furnaceOpen || chestOpen) return;

        int gridX = getGridX(mouseX);
        int gridY = getGridY(mouseY);
        PlacementPreview preview = buildPlacementPreview(gridX, gridY, currentLayer, handItem(0));
        if (preview == null || preview.cells.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        BlockRenderer renderer = new BlockRenderer(gameMap, blockSize, cameraX, cameraY,
                currentLayer, true);
        renderer.setChestStates(chests);
        for (PlacementPreview.Cell cell : preview.cells) {
            renderer.drawPreviewCell(g2, cell);
        }
        g2.dispose();
    }

    private PlacementPreview buildPlacementPreview(int gridX, int gridY, int layer, ItemStack item) {
        if (item == null || item.count <= 0) return null;
        if (!isValidGrid(gridX, gridY) || !isWithinReach(gridX, gridY)) return null;
        if (hasBlockBelow(gridX, gridY, layer)) return null;

        int type = item.type;
        int here = gameMap.getBlock(gridX, gridY, layer);

        if (type == GameMap.RED_BED) {
            return buildBedPreview(gridX, gridY, layer);
        }
        if (!isBlock(item)) return null;

        PlacementPreview preview = new PlacementPreview();

        if (type == GameMap.LADDER) {
            if (here != GameMap.AIR || !hasBackgroundFullBlock(gridX, gridY, layer)) return null;
            preview.add(gridX, gridY, layer, type);
            return preview;
        }

        if (GameMap.isDoorBlock(type)) {
            if (gridY <= 0 || here != GameMap.AIR
                    || gameMap.getBlock(gridX, gridY - 1, layer) != GameMap.AIR
                    || !isSolidAt(gridX, gridY + 1, layer)) return null;
            boolean left = cursorLeftHalf(gridX, gridY);
            PlacementPreview.Cell lower = preview.add(gridX, gridY, layer, type);
            lower.doorBaseY = gridY;
            lower.doorFacingLeft = left;
            lower.doorOpen = false;
            PlacementPreview.Cell upper = preview.add(gridX, gridY - 1, layer, type);
            upper.doorBaseY = gridY;
            upper.doorFacingLeft = left;
            upper.doorOpen = false;
            return preview;
        }

        if (GameMap.isButtonBlock(type) || type == GameMap.LEVER) {
            if (here != GameMap.AIR) return null;
            int orientation = redstoneInstallationOrientation(gridX, gridY, layer);
            if (orientation < 0) return null;
            PlacementPreview.Cell cell = preview.add(gridX, gridY, layer, type);
            cell.orientation = orientation;
            return preview;
        }

        if (GameMap.isPressurePlateBlock(type)) {
            if (here != GameMap.AIR
                    || !isFullBlockForDragonEgg(gridX, gridY + 1, layer)) return null;
            preview.add(gridX, gridY, layer, type);
            return preview;
        }

        //草、蕨、树苗、火把这些也照着真实放置条件来，不能放的就不画虚影
        if (BlockRenderer.isPlant(type)) {
            int below = gameMap.getBlock(gridX, gridY + 1, layer);
            if (below != GameMap.DIRT && below != GameMap.GRASS_BLOCK) return null;
        }
        if (type == GameMap.SAPLING || type == GameMap.BIRCH_SAPLING) {
            int below = gameMap.getBlock(gridX, gridY + 1, layer);
            if (below != GameMap.DIRT && below != GameMap.GRASS_BLOCK) return null;
        }
        if (type == GameMap.TORCH) {
            if (!hasSupportBelow(gridX, gridY) && !hasBackgroundBlock(gridX, gridY)) return null;
        }

        if (GameMap.isSlabBlock(type)) {
            int state = slabPlacementState(gridX, gridY, layer, type, cursorTopHalf(gridX, gridY));
            if (state < 0) return null;
            if (layer == 0 && playerOccupiesCell(gridX, gridY)) return null;
            PlacementPreview.Cell cell = preview.add(gridX, gridY, layer, type);
            cell.slabState = state;
            return preview;
        }

        if (here != GameMap.AIR && here != GameMap.WATER && here != GameMap.LAVA) return null;
        if (layer == 0 && type != GameMap.TORCH && playerOccupiesCell(gridX, gridY)) return null;

        int placeType = type;
        if (type == GameMap.SAPLING) placeType = GameMap.SAPLING_BLOCK;
        if (type == GameMap.BIRCH_SAPLING) placeType = GameMap.BIRCH_SAPLING_BLOCK;

        PlacementPreview.Cell cell = preview.add(gridX, gridY, layer, placeType);
        if (GameMap.isTrapdoorBlock(placeType)) {
            cell.trapdoorTop = cursorTopHalf(gridX, gridY);
        }
        if (GameMap.isStairsBlock(placeType)) {
            cell.stairsFlipped = cursorLeftHalf(gridX, gridY);
            cell.stairsInverted = cursorTopHalf(gridX, gridY);
        }
        return preview;
    }

    private PlacementPreview buildBedPreview(int footX, int footY, int layer) {
        int headX = footX + (placementFacingLeft() ? -1 : 1);
        if (!isValidGrid(footX, footY) || !isValidGrid(headX, footY)) return null;
        if (gameMap.getBlock(footX, footY, layer) != GameMap.AIR
                || gameMap.getBlock(headX, footY, layer) != GameMap.AIR) return null;
        if (hasBlockBelow(footX, footY, layer) || hasBlockBelow(headX, footY, layer)) return null;
        if (!hasSupportBelowAt(footX, footY, layer) || !hasSupportBelowAt(headX, footY, layer)) return null;
        if (layer == 0 && (playerOccupiesCell(footX, footY) || playerOccupiesCell(headX, footY))) {
            return null;
        }

        PlacementPreview preview = new PlacementPreview();
        PlacementPreview.Cell foot = preview.add(footX, footY, layer, GameMap.RED_BED);
        foot.bedPartnerDx = headX - footX;
        PlacementPreview.Cell head = preview.add(headX, footY, layer, GameMap.RED_BED_HEAD);
        head.bedPartnerDx = footX - headX;
        return preview;
    }

    //和光标方块高亮同一套颜色
    private Color targetHighlightColor(int layer) {
        if (layer == 0) return Color.WHITE;
        if (layer == 1) return new Color(255, 255, 0, 180);
        if (layer == GameMap.OUTER_LAYER) return new Color(255, 140, 255, 220);
        return new Color(0, 170, 255, 200);
    }

    //把方块单独画到透明底图上，再沿着 alpha 轮廓描边
    private void drawBlockOutline(Graphics g, int gridX, int gridY, int layer, int block) {
        int margin = blockSize;
        int size = blockSize + margin * 2;
        BufferedImage mask = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D mg = mask.createGraphics();

        BlockRenderer renderer = new BlockRenderer(gameMap, blockSize,
                gridX - 1.0, gridY - 1.0, currentLayer, true);
        renderer.setChestStates(chests);
        renderer.draw(mg, gridX, gridY, layer, block, false);
        mg.dispose();

        //跟 BlockRenderer 一样的取整方式；不能先减摄像机再乘，否则小数摄像机会差一像素
        int screenX = gridX * blockSize - (int) (cameraX * blockSize);
        int screenY = gridY * blockSize - (int) (cameraY * blockSize);
        drawSilhouette(g, mask, screenX - margin, screenY - margin,
                targetHighlightColor(layer));
    }

    private void drawMobOutline(Graphics g, Mob m) {
        drawMobOutline(g, m, targetHighlightColor(0));
    }

    private void drawMobOutline(Graphics g, Mob m, Color color) {
        int mobX = (int) ((m.x - cameraX) * blockSize);
        int mobY = (int) ((m.y - cameraY) * blockSize);

        int margin = blockSize * 2;
        int regionW;
        int regionH;
        int left;
        int top;

        if (m.type == Mob.ENDER_DRAGON) {
            //龙的贴图比碰撞箱宽很长，得按实际绘制尺寸开画布，否则头和尾会被裁掉
            double[] bounds = MobRenderer.dragonVisualBounds(m, mobX, mobY, blockSize);
            left = (int) Math.floor(bounds[0] - margin);
            top = (int) Math.floor(bounds[1] - margin);
            regionW = (int) Math.ceil(bounds[2] + margin * 2);
            regionH = (int) Math.ceil(bounds[3] + margin * 2);
        } else {
            int bodyW = Math.max(1, (int) Math.round(m.width() * blockSize));
            int bodyH = Math.max(1, (int) Math.round(m.height() * blockSize));
            regionW = bodyW + margin * 2;
            regionH = bodyH + margin * 2;
            left = mobX - regionW / 2;
            top = mobY - bodyH - margin;
        }

        BufferedImage mask = new BufferedImage(regionW, regionH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D mg = mask.createGraphics();

        MobRenderer.setLightLevel(gameMap.getLight(
                (int) Math.floor(m.x), (int) Math.floor(m.y - m.height() / 2)));
        MobRenderer.draw(mg, m, mobX - left, mobY - top, blockSize);
        mg.dispose();

        //生物都在物理第 0 层，轮廓用它对应的高亮颜色
        drawSilhouette(g, mask, left, top, color);
    }

    //末影龙和龙蛋平时也常驻高亮轮廓，不用中键调试
    private void drawPermanentHighlights(Graphics g, int startX, int endX,
                                         int startY, int endY) {
        for (Mob m : mobs) {
            if (m.type == Mob.ENDER_DRAGON && m.health > 0) {
                drawMobOutline(g, m, targetHighlightColor(0));
            }
        }

        for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
            for (int x = startX; x < endX; x++) {
                for (int y = startY; y < endY; y++) {
                    if (gameMap.getBlock(x, y, layer) != GameMap.DRAGON_EGG) continue;
                    drawBlockOutline(g, x, y, layer, GameMap.DRAGON_EGG);
                }
            }
        }
    }

    //透明像素只要上下左右有一个挨着实心，就画成描边；这样孔洞也会被描出来
    private void drawSilhouette(Graphics g, BufferedImage mask, int offsetX, int offsetY,
                                Color color) {
        int w = mask.getWidth();
        int h = mask.getHeight();
        g.setColor(color);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((mask.getRGB(x, y) >>> 24) != 0) continue;

                boolean edge = (x > 0 && (mask.getRGB(x - 1, y) >>> 24) != 0)
                        || (x + 1 < w && (mask.getRGB(x + 1, y) >>> 24) != 0)
                        || (y > 0 && (mask.getRGB(x, y - 1) >>> 24) != 0)
                        || (y + 1 < h && (mask.getRGB(x, y + 1) >>> 24) != 0);

                if (edge) g.fillRect(offsetX + x, offsetY + y, 1, 1);
            }
        }
    }

    //刷怪蛋对应哪种动物，不是蛋返回 -1
    private int mobTypeOfEgg(int type) {
        if (type == GameMap.SPAWN_COW) return Mob.COW;
        if (type == GameMap.SPAWN_SHEEP) return Mob.SHEEP;
        if (type == GameMap.SPAWN_PIG) return Mob.PIG;
        if (type == GameMap.SPAWN_CHICKEN) return Mob.CHICKEN;
        if (type == GameMap.SPAWN_ZOMBIE) return Mob.ZOMBIE;
        if (type == GameMap.SPAWN_SKELETON) return Mob.SKELETON;
        if (type == GameMap.SPAWN_CREEPER) return Mob.CREEPER;
        if (type == GameMap.SPAWN_SPIDER) return Mob.SPIDER;
        if (type == GameMap.SPAWN_PIGLIN) return Mob.PIGLIN;
        if (type == GameMap.SPAWN_ENDERMAN) return Mob.ENDERMAN;
        if (type == GameMap.SPAWN_WITHER_SKELETON) return Mob.WITHER_SKELETON;
        if (type == GameMap.SPAWN_SHULKER) return Mob.SHULKER;
        if (type == GameMap.SPAWN_BLAZE) return Mob.BLAZE;
        if (type == GameMap.SPAWN_GHAST) return Mob.GHAST;
        if (type == GameMap.SPAWN_WITHER) return Mob.WITHER;
        if (type == GameMap.SPAWN_ENDER_DRAGON) return Mob.ENDER_DRAGON;
        if (type == GameMap.SPAWN_ZOMBIFIED_PIGLIN) return Mob.ZOMBIFIED_PIGLIN;

        return -1;
    }

    //开局撒动物：草地上随机几处，每处一群
    //这种怪需要几格高的空间，等于它的碰撞箱高度向上取整
    private int mobBlocks(int type) {
        switch (type) {
            case Mob.SPIDER: return 1;
            case Mob.ZOMBIE: case Mob.SKELETON: case Mob.CREEPER:
            case Mob.PIGLIN: return 2;
            case Mob.ENDERMAN: case Mob.WITHER_SKELETON: return 3;
            default: return 2;
        }
    }

    private void startPiglinBarter(Mob m, double lookX) {
        if (m.type != Mob.PIGLIN || m.barterTime > 0) return;

        m.barterTime = 6.0;
        m.walkDir = 0;
        m.chasing = false;
        m.aiming = false;
        m.facingLeft = lookX < m.x;
    }

    private void dropPiglinBarter(Mob m) {
        int[] loot = rollPiglinBarter();

        //从猪灵手边往斜上方丢，和原版一样不是直接塞进玩家背包
        DroppedItem item = new DroppedItem(m.x, m.y - 1.15, loot[0], loot[1]);
        item.velocityX = (random.nextDouble() - 0.5) * 0.06;
        item.velocityY = -0.18;
        item.pickupDelay = 5;
        drops.add(item);
    }

    private int[] rollPiglinBarter() {
        int total = 0;
        for (BarterLoot loot : PIGLIN_BARTER_LOOT) total += loot.weight;
        int roll = random.nextInt(total);

        for (BarterLoot loot : PIGLIN_BARTER_LOOT) {
            if (roll < loot.weight) {
                int count = loot.minCount;
                if (loot.maxCount > loot.minCount) {
                    count += random.nextInt(loot.maxCount - loot.minCount + 1);
                }
                return new int[]{loot.item, count};
            }
            roll -= loot.weight;
        }

        return new int[]{GameMap.GRAVEL, 8};
    }

    private int[] rollFortressChestLoot() {
        double total = 0;
        for (FortressLoot loot : FORTRESS_CHEST_LOOT) total += loot.weight;

        double roll = random.nextDouble() * total;
        for (FortressLoot loot : FORTRESS_CHEST_LOOT) {
            if (roll < loot.weight) {
                int count = loot.minCount;
                if (loot.maxCount > loot.minCount) {
                    count += random.nextInt(loot.maxCount - loot.minCount + 1);
                }
                return new int[]{loot.item, count};
            }
            roll -= loot.weight;
        }

        return new int[]{GameMap.FLINT_AND_STEEL, 1};
    }

    private void fillFortressChestLoot(ChestState chest) {
        //原版是 2~4 摞；第二池只有肋骨纹饰和“空”，没有对应物品后这一池就不再额外放东西
        int rolls = 2 + random.nextInt(3);

        for (int i = 0; i < rolls; i++) {
            int[] loot = rollFortressChestLoot();
            int slot = random.nextInt(27);

            for (int tries = 0; tries < 27 && chest.slots[slot] != null; tries++) {
                slot = (slot + 1) % 27;
            }
            if (chest.slots[slot] != null) continue;

            chest.slots[slot] = new ItemStack(loot[0], loot[1]);
        }
    }

    private DroppedItem nearestPiglinGold(Mob m) {
        DroppedItem best = null;
        double bestDist = 64;

        for (DroppedItem d : drops) {
            if (d.type != GameMap.GOLD_INGOT || d.count <= 0) continue;
            double dx = d.x - m.x;
            double dy = d.y - m.y;
            if (Math.abs(dx) > 8 || Math.abs(dy) > 2.0) continue;

            double dist = dx * dx + dy * dy;
            if (dist < bestDist) {
                bestDist = dist;
                best = d;
            }
        }
        return best;
    }

    //亮度低于阈值才刷怪，地表和地下都找
    private void trySpawnHostile() {
        if (gameMap.isEnd()) return;
        if (hostileCount() >= MOB_CAP) return;
        boolean nether = gameMap.isNether();

        for (int attempt = 0; attempt < 4; attempt++) {
            boolean right = random.nextBoolean();
            int dist = MOB_SPAWN_MIN + random.nextInt(MOB_SPAWN_MAX - MOB_SPAWN_MIN + 1);
            int x = (int) Math.round(playerX + (right ? dist : -dist));

            if (x < 2 || x >= mapWidth - 2) continue;

            //先定种类，才知道要预留几格高
            int type;
            double roll = random.nextDouble();
            boolean fortressZone = nether && gameMap.isNetherFortressX(x);

            if (nether) {
                if (fortressZone) {
                    //堡垒里会出烈焰人、凋灵骷髅、骷髅和僵尸猪灵，岩浆怪和猪灵不刷
                    if (roll < 0.35) type = Mob.BLAZE;
                    else if (roll < 0.65) type = Mob.WITHER_SKELETON;
                    else if (roll < 0.85) type = Mob.SKELETON;
                    else type = Mob.ZOMBIFIED_PIGLIN;
                } else {
                    //下界荒地外面主要刷僵尸猪灵、恶魂和末影人；普通猪灵只有很低概率
                    if (roll < 0.03) type = Mob.PIGLIN;
                    else if (roll < 0.48) type = Mob.ZOMBIFIED_PIGLIN;
                    else if (roll < 0.76) type = Mob.GHAST;
                    else type = Mob.ENDERMAN;
                }
            } else {
                if (roll < 0.32) type = Mob.ZOMBIE;
                else if (roll < 0.54) type = Mob.SKELETON;
                else if (roll < 0.72) type = Mob.CREEPER;
                else if (roll < 0.90) type = Mob.SPIDER;
                else type = Mob.ENDERMAN;
            }

            int need = mobBlocks(type);

            int y;
            //一半在地表，一半去矿洞的洞底找；堡垒里有时直接刷在桥面上
            if (fortressZone && gameMap.getNetherFortressDeckY() > 0
                    && random.nextBoolean()) {
                y = gameMap.getNetherFortressDeckY();
            } else if (random.nextBoolean()) {
                y = gameMap.getSurfaceHeight(x);
            } else {
                y = findCaveFloor(x, need);
                if (y < 0) continue;
            }

            if (y < 3 || y >= mapHeigh) continue;

            //脚下实心，上面 need 格都得空
            if (!isSolid(x, y)) continue;

            boolean roomy = true;
            for (int k = 1; k <= need; k++) {
                if (isSolid(x, y - k)) {
                    roomy = false;
                    break;
                }
            }

            if (!roomy) continue;

            //别刷在水里或岩浆里
            boolean inFluid = false;
            for (int k = 1; k <= need; k++) {
                if (isWaterAt(x, y - k) || gameMap.getBlock(x, y - k, 0) == GameMap.LAVA) {
                    inFluid = true;
                    break;
                }
            }
            if (inFluid) continue;

            //亮度太高就不刷；下界最低亮度固定是 8
            int lightLimit = nether ? 8 : MOB_LIGHT_LIMIT;
            if (gameMap.getLight(x, y - 1) > lightLimit) continue;

            //加之前再数一次，一次刷四只也别冲过上限
            if (hostileCount() >= MOB_CAP) return;

            mobs.add(new Mob(type, x + 0.5, y));
        }
    }

    //刷怪笼：玩家在 16 格内时，每轮在周围 8 格外一点刷 1~2 只，附近最多 6 只
    private long spawnerKey(int x, int y, int layer) {
        return ((long) x << 32) | ((long) y << 8) | layer;
    }

    //原版刷怪笼：16格内激活，倒计时200~799刻，一次尝试4只，附近最多6只，范围9×9×9
    private void tickSpawners() {
        int centerX = (int) Math.floor(playerX);
        int centerY = (int) Math.floor(playerY);
        int radius = 17;

        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = centerY - radius; y <= centerY + radius; y++) {
                if (!isValidGrid(x, y)) continue;

                for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
                    if (gameMap.getBlock(x, y, layer) != GameMap.SPAWNER) continue;

                    double spawnerX = x + 0.5;
                    double spawnerY = y + 0.5;
                    double dx = playerX - spawnerX;
                    double dy = playerY - spawnerY;
                    if (dx * dx + dy * dy > 256.0) continue;

                    long key = spawnerKey(x, y, layer);
                    int delay = spawnerDelays.getOrDefault(key, 20);
                    if (delay > 0) {
                        spawnerDelays.put(key, delay - 1);
                        continue;
                    }

                    //已经到上限就冒个烟，等下一轮
                    if (spawnerBlazesNear(spawnerX, spawnerY) >= 6) {
                        spawnerDelays.put(key, 200 + random.nextInt(600));
                        continue;
                    }

                    int spawned = 0;
                    for (int attempt = 0; attempt < 4; attempt++) {
                        if (spawnerBlazesNear(spawnerX, spawnerY) >= 6) break;

                        //原版水平方向是中心多、边上少的三角分布
                        double spread = (random.nextDouble() - random.nextDouble()) * 4.0;
                        int xx = (int) Math.floor(spawnerX + spread);
                        int yy = y + random.nextInt(3) - 1;

                        if (!canSpawnerBlaze(xx, yy)) continue;

                        mobs.add(new Mob(Mob.BLAZE, xx + 0.5, yy));
                        spawned++;
                    }

                    if (spawned > 0) {
                        spawnerDelays.put(key, 200 + random.nextInt(600));
                    } else {
                        //没找到位置就下一游戏刻继续试，找到后才开始长冷却
                        spawnerDelays.put(key, 0);
                    }
                }
            }
        }
    }

    private int spawnerBlazesNear(double spawnerX, double spawnerY) {
        int count = 0;
        for (Mob m : mobs) {
            if (m.type == Mob.BLAZE && m.health > 0
                    && Math.abs(m.x - spawnerX) <= 4.5
                    && Math.abs(m.y - spawnerY) <= 4.5) {
                count++;
            }
        }
        return count;
    }

    private boolean canSpawnerBlaze(int x, int y) {
        if (x < 1 || x >= mapWidth - 1 || y < 2 || y >= mapHeigh - 1) return false;

        //烈焰人两格高，刷怪笼不要求脚下有方块
        if (gameMap.getBlock(x, y, 0) != GameMap.AIR) return false;
        if (gameMap.getBlock(x, y - 1, 0) != GameMap.AIR) return false;

        //亮到 12 级烈焰人就不刷了
        if (gameMap.getLight(x, y - 1) > 11) return false;
        return true;
    }

    //场上现在有多少只怪（牛羊猪鸡不算）
    private int hostileCount() {
        int n = 0;
        for (Mob m : mobs) {
            if (m.health > 0 && !m.friendly()) n++;
        }
        return n;
    }

    //在某一列的矿洞里找一块能站怪的洞底（脚底实心、头顶够空、光够暗），找不到返回 -1
    private int findCaveFloor(int x, int need) {
        int surface = gameMap.getSurfaceHeight(x);
        java.util.List<Integer> cands = new java.util.ArrayList<>();

        for (int y = surface + 2; y < mapHeigh - 1; y++) {
            //脚底那格是实心
            if (!isSolid(x, y)) continue;

            //头顶 need 格都得空，还不能是水或岩浆
            boolean roomy = true;
            for (int k = 1; k <= need; k++) {
                if (isSolid(x, y - k) || isWaterAt(x, y - k)
                        || gameMap.getBlock(x, y - k, 0) == GameMap.LAVA) {
                    roomy = false;
                    break;
                }
            }

            if (!roomy) continue;

            //光够暗才刷；下界最低亮度固定是 8
            int lightLimit = gameMap.isNether() ? 8 : MOB_LIGHT_LIMIT;
            if (gameMap.getLight(x, y - 1) > lightLimit) continue;

            cands.add(y);
        }

        if (cands.isEmpty()) return -1;

        return cands.get(random.nextInt(cands.size()));
    }

    private void spawnMobs() {
        if (gameMap.isEnd()) return;
        java.util.Random rand = new java.util.Random();

        for (int x = 8; x < mapWidth - 8; x++) {
            if (rand.nextDouble() >= 0.02) continue;

            int y = gameMap.getSurfaceHeight(x);

            if (gameMap.getBlock(x, y, 0) != GameMap.GRASS_BLOCK) continue;
            if (gameMap.getBlock(x, y - 1, 0) != GameMap.AIR) continue;
            if (gameMap.getBlock(x, y - 2, 0) != GameMap.AIR) continue;

            int type;
            double roll = rand.nextDouble();

            if (roll < 0.3) type = Mob.COW;
            else if (roll < 0.6) type = Mob.SHEEP;
            else if (roll < 0.85) type = Mob.PIG;
            else type = Mob.CHICKEN;

            int count = 2 + rand.nextInt(3);

            for (int i = 0; i < count; i++) {
                double mx = x + rand.nextDouble() * 3 - 1.5;

                if (mx < 1 || mx > mapWidth - 2) continue;

                Mob animal = new Mob(type, mx, y);
                //偶尔刷出一只幼年体
                animal.baby = rand.nextDouble() < 0.05;
                if (animal.baby) animal.growTime = BABY_GROW_SECONDS;
                mobs.add(animal);
            }
        }
    }

    //场上现在有多少只友好生物
    private int animalCount() {
        int n = 0;
        for (Mob m : mobs) {
            if (m.health > 0 && m.friendly()) n++;
        }
        return n;
    }

    //友好生物低频自然刷新：白天找玩家附近的草地，每次只出 1~2 只
    private void trySpawnAnimals() {
        if (gameMap.isNether() || gameMap.isEnd()) return;
        if (animalCount() >= ANIMAL_CAP) return;

        for (int attempt = 0; attempt < 3; attempt++) {
            boolean right = random.nextBoolean();
            int dist = MOB_SPAWN_MIN + random.nextInt(MOB_SPAWN_MAX - MOB_SPAWN_MIN + 1);
            int x = (int) Math.round(playerX + (right ? dist : -dist));

            if (x < 2 || x >= mapWidth - 2) continue;

            int y = gameMap.getSurfaceHeight(x);
            if (y < 3 || y >= mapHeigh) continue;
            if (gameMap.getBlock(x, y, 0) != GameMap.GRASS_BLOCK) continue;
            if (gameMap.getBlock(x, y - 1, 0) != GameMap.AIR) continue;
            if (gameMap.getBlock(x, y - 2, 0) != GameMap.AIR) continue;
            if (gameMap.getLight(x, y - 1) < 9) continue;

            int type;
            double roll = random.nextDouble();
            if (roll < 0.3) type = Mob.COW;
            else if (roll < 0.6) type = Mob.SHEEP;
            else if (roll < 0.85) type = Mob.PIG;
            else type = Mob.CHICKEN;

            int count = 1 + random.nextInt(2);

            for (int i = 0; i < count; i++) {
                double mx = x + random.nextDouble() * 2 - 1;
                if (mx < 1 || mx > mapWidth - 2) continue;

                Mob animal = new Mob(type, mx, y);
                animal.baby = random.nextDouble() < 0.05;
                if (animal.baby) animal.growTime = BABY_GROW_SECONDS;
                mobs.add(animal);
            }
            return;
        }
    }

    //这种动物爱吃什么：鸡→小麦种子，猪→胡萝卜，牛和羊→小麦
    private int foodFor(int mobType) {
        if (mobType == Mob.CHICKEN) return GameMap.WHEAT_SEEDS;
        if (mobType == Mob.PIG) return GameMap.CARROT;
        if (mobType == Mob.COW || mobType == Mob.SHEEP) return GameMap.WHEAT_ITEM;
        return -1;
    }

    //拿对应的作物喂动物：成年进等待繁殖状态，幼年缩短生长时间
    private boolean feedAnimal(Mob m) {
        ItemStack hand = handItem(useHand);
        if (hand == null) return false;

        int food = foodFor(m.type);
        if (food == -1 || hand.type != food) return false;

        if (m.baby) {
            //幼年：每喂一个固定缩短总生长时间的十分之一（2400 tick = 120 秒）
            m.growTime = Math.max(0, m.growTime - BABY_GROW_SECONDS * 0.1);

            if (m.growTime <= 0) {
                m.growTime = 0;
                m.baby = false;
            }

            //和骨粉催熟一样的绿色小星
            spawnGrowParticles(m.x, m.y - m.height() / 2);

            hand.count--;
            if (hand.count <= 0) setHandItem(useHand, null);
            return true;
        }

        //成年：繁殖冷却中、或者已经在等了，都不吃
        if (m.breedCooldown > 0 || m.loveTime > 0) return false;

        m.loveTime = LOVE_SECONDS;
        m.breedTimer = -1;

        //头顶冒几个爱心
        spawnHeartParticles(m.x, m.y - m.height() - 0.15);

        //就趁这时候找一次同类，之后不再每帧找
        Mob mate = findBreedPartner(m);

        if (mate != null) {
            m.partner = mate;
            mate.partner = m;
            mate.breedTimer = -1;
        }

        hand.count--;
        if (hand.count <= 0) setHandItem(useHand, null);
        return true;
    }

    //在 8 格内找一只同样在等着繁殖的同类，挑最近的
    private Mob findBreedPartner(Mob m) {
        Mob best = null;
        double bestDist = Double.MAX_VALUE;

        for (Mob other : mobs) {
            if (other == m || other.type != m.type) continue;
            if (!other.friendly() || other.baby) continue;
            if (other.breedCooldown > 0 || other.loveTime <= 0 || other.partner != null) continue;

            double dx = other.x - m.x;
            double dy = other.y - m.y;
            double d = Math.sqrt(dx * dx + dy * dy);

            if (d <= BREED_RANGE && d < bestDist) {
                best = other;
                bestDist = d;
            }
        }

        return best;
    }

    //生一只幼年体，两只都进入繁殖冷却
    private void spawnBreedBaby(Mob a, Mob b) {
        Mob child = new Mob(a.type, (a.x + b.x) / 2, a.y);
        child.baby = true;
        child.growTime = BABY_GROW_SECONDS;
        child.facingLeft = b.x < a.x;
        mobs.add(child);

        a.loveTime = 0;
        a.partner = null;
        a.breedTimer = -1;
        a.breedCooldown = BREED_COOLDOWN;

        b.loveTime = 0;
        b.partner = null;
        b.breedTimer = -1;
        b.breedCooldown = BREED_COOLDOWN;
    }

    //=====末影龙：26.3 阶段机 =====
    private void initEnderDragon(Mob m) {
        m.dragonInitialized = true;

        //原版以固定战斗原点为中心；2D 里镜头范围有限，以龙生成的位置作为战斗原点
        m.dragonHomeX = m.x;
        m.dragonHomeY = gameMap.getSurfaceHeight((int) Math.floor(m.dragonHomeX));
        m.dragonFlightY = Math.max(6, m.dragonHomeY - 18);

        m.x = m.dragonHomeX;
        m.y = m.dragonFlightY;
        m.hoverY = m.dragonFlightY;
        m.dragonOrbitRadius = 18;
        m.dragonOrbitAngle = random.nextDouble() * Math.PI * 2;
        m.dragonPhase = Mob.DRAGON_HOLDING;
        m.dragonPhaseTime = 0;
        m.dragonHoldingTime = 6 + random.nextDouble() * 6;
        m.dragonCrystalTick = 0;
        m.dragonSittingDamage = 0;
        m.dragonFlameCount = 0;
        m.dragonFireCharge = 0;
        m.dragonFlameSpawned = false;
        m.dragonChargeVx = 0;
        m.dragonChargeVy = 0;
        m.dragonChargeGliding = false;
        m.dragonChargeGlideTime = 0;
        m.dragonDeathTime = 0;
        m.dragonDeathFlightTime = 0;
        m.dragonDeathExploding = false;
        m.dragonDeathStartY = 0;
        m.dragonDeathRayTimer = 0;
        m.dragonDeathHoleTimer = 0;
        m.dragonDeathBurstTimer = 0;
        m.dragonDeathEggPlaced = false;
        m.dragonHealingCrystal = false;
        if (m.dragonDeathHoles == null) m.dragonDeathHoles = new java.util.ArrayList<>();
        m.dragonDeathHoles.clear();
    }

    //进入死亡流程：先飞向祭坛上方，到了才开始爆炸
    private void beginDragonDeath(Mob m) {
        if (!m.dragonInitialized) initEnderDragon(m);

        int altarTop = gameMap.getEndAltarTopY();
        if (altarTop >= 0) {
            m.dragonDeathTargetX = mapWidth / 2.0;
            m.dragonDeathTargetY = altarTop - DRAGON_DEATH_HEIGHT_ABOVE_ALTAR;
        } else {
            m.dragonDeathTargetX = m.x;
            m.dragonDeathTargetY = Math.max(2, m.y - 12);
        }

        m.dragonPhase = Mob.DRAGON_DYING;
        m.dragonPhaseTime = 0;
        m.dragonDeathTime = 0;
        m.dragonDeathFlightTime = 0;
        m.dragonDeathExploding = false;
        m.dragonDeathStartY = 0;
        m.dragonDeathRayTimer = 0;
        m.dragonDeathHoleTimer = 0;
        m.dragonDeathBurstTimer = 0;
        m.dragonDeathEggPlaced = false;
        m.dragonHealingCrystal = false;
        if (m.dragonDeathHoles == null) m.dragonDeathHoles = new java.util.ArrayList<>();
        m.dragonDeathHoles.clear();
        m.health = 1;
        m.walkDir = 0;
        m.flyDir = 0;
        m.vy = 0;
        m.onGround = false;
        dragonDeathRays.clear();
    }

    //预览道具：有龙就让它进入死亡流程，没有龙就在祭坛边生成一条
    private void startDragonDeathPreview() {
        if (!gameMap.isEnd()) {
            showActionMessage("这个道具只能在末地使用", 1.8);
            return;
        }

        Mob target = null;
        for (Mob m : mobs) {
            if (m.type == Mob.ENDER_DRAGON && m.health > 0) {
                target = m;
                break;
            }
        }

        if (target == null) {
            int centerX = mapWidth / 2;
            double groundY = gameMap.getSurfaceHeight(centerX);
            target = new Mob(Mob.ENDER_DRAGON, centerX, groundY);
            mobs.add(target);
            initEnderDragon(target);
            target.x = centerX;
            target.y = Math.max(6, groundY - DRAGON_PERCH_LIFT);
            target.dragonPhase = Mob.DRAGON_HOLDING;
        }

        beginDragonDeath(target);
        showActionMessage("末影龙死亡动画预览", 1.8);
    }

    private void placeDragonEggOnAltar() {
        int top = gameMap.getEndAltarTopY();
        if (top < 0) return;

        int x = mapWidth / 2;
        int eggLayer = gameMap.getEndAltarTopLayer();
        int y = top - 1;
        while (y > 0 && gameMap.getBlock(x, y, eggLayer) != GameMap.AIR) {
            y--;
        }
        gameMap.setBlock(x, y, eggLayer, GameMap.DRAGON_EGG);

        //祭坛顶部方块的前面一层，同 x/y 插一根火把（原版祭坛四周火把的 2D 版）
        int frontLayer = Math.max(0, eggLayer - 1);
        if (frontLayer != eggLayer && gameMap.getBlock(x, top, frontLayer) == GameMap.AIR) {
            gameMap.setBlock(x, top, frontLayer, GameMap.TORCH);
        }
    }

    //在龙身上随机挑一个部位和部位里的一点
    private double[] randomDragonPartPoint(Mob m) {
        double[][] boxes = MobRenderer.dragonHitBoxes(m);
        int part = random.nextInt(boxes.length);
        double[] box = boxes[part];
        double x = box[0] + random.nextDouble() * (box[2] - box[0]);
        double y = box[1] + random.nextDouble() * (box[3] - box[1]);
        return new double[]{x, y, part};
    }

    //死亡爆炸：随机部位、紫白色、和普通黄橙爆炸区分开
    private void spawnDragonDeathBurst(Mob m) {
        double[] p = randomDragonPartPoint(m);
        Color[] palette = {
                Color.WHITE,
                new Color(255, 190, 255),
                new Color(205, 130, 255),
                new Color(255, 230, 200),
                new Color(180, 160, 255)
        };

        for (int i = 0; i < 22; i++) {
            double ang = random.nextDouble() * Math.PI * 2;
            double spd = 0.03 + random.nextDouble() * 0.1;
            Particle particle = new Particle(p[0], p[1],
                    Math.cos(ang) * spd, Math.sin(ang) * spd - 0.015,
                    15 + random.nextInt(15),
                    palette[random.nextInt(palette.length)],
                    3 + random.nextInt(4));
            particle.gravity = false;
            particle.star = random.nextBoolean();
            particles.add(particle);
        }
    }

    //出现一个空洞，立刻从空洞中心往外射出几道光
    private void spawnDragonDeathHole(Mob m) {
        double[] uv = MobRenderer.randomDragonDeathHolePoint(random);
        double maxRadius = 40.0 + random.nextDouble() * 45.0;
        double growRate = 90.0 + random.nextDouble() * 80.0;
        m.dragonDeathHoles.add(new DragonDeathHole(uv[0], uv[1],
                m.dragonDeathTime, maxRadius, growRate));

        double[] world = MobRenderer.dragonSpritePointToWorld(m, uv[0], uv[1]);
        double angle = random.nextDouble() * Math.PI * 2;
        double length = (6.0 + random.nextDouble() * 4.0) * DRAGON_DEATH_RAY_SIZE;
        double duration = 2.0 + random.nextDouble() * 2.0;
        dragonDeathRays.add(new DragonDeathRay(world[0], world[1], angle, length,
                duration, random.nextInt(3)));
    }

    private void updateDragonDeathRays(double seconds) {
        for (int i = dragonDeathRays.size() - 1; i >= 0; i--) {
            DragonDeathRay ray = dragonDeathRays.get(i);
            ray.age += seconds;
            if (ray.age >= ray.duration) dragonDeathRays.remove(i);
        }
    }

    private void setDragonPhase(Mob m, int phase) {
        m.dragonPhase = phase;
        m.dragonPhaseTime = 0;

        if (phase == Mob.DRAGON_HOLDING) {
            m.dragonHoldingTime = 6 + random.nextDouble() * 6;
        } else if (phase == Mob.DRAGON_STRAFE) {
            m.dragonFireCharge = 0;
        } else if (phase == Mob.DRAGON_CHARGING) {
            m.dragonChargeVx = 0;
            m.dragonChargeVy = 0;
            m.dragonChargeGliding = false;
            m.dragonChargeGlideTime = 0;
        }
    }

    private void moveDragonToward(Mob m, double tx, double ty, double blocksPerSecond, double seconds) {
        double dx = tx - m.x;
        double dy = ty - m.y;
        double dist = Math.sqrt(dx * dx + dy * dy);
        double step = blocksPerSecond * seconds;

        if (dist > 0.001) {
            double ratio = Math.min(1.0, step / dist);
            m.x += dx * ratio;
            m.y += dy * ratio;
            if (Math.abs(dx) > 0.08) m.facingLeft = dx < 0;
        }

        if (m.y < 2) m.y = 2;
        if (m.y > mapHeigh - 2) m.y = mapHeigh - 2;
    }

    //按当前冲刺速度推进；方向不再每帧硬掰
    private void moveDragonByChargeVelocity(Mob m, double seconds) {
        m.x += m.dragonChargeVx * seconds;
        m.y += m.dragonChargeVy * seconds;
        if (Math.abs(m.dragonChargeVx) > 0.08) m.facingLeft = m.dragonChargeVx < 0;
        if (m.y < 2) m.y = 2;
        if (m.y > mapHeigh - 2) m.y = mapHeigh - 2;
    }

    //冲到目标点：保留向前的速度，再逐渐抬头，开始卸力
    private void startDragonChargeGlide(Mob m) {
        m.dragonChargeGliding = true;
        m.dragonChargeGlideTime = 0;
        double speed = Math.sqrt(m.dragonChargeVx * m.dragonChargeVx
                + m.dragonChargeVy * m.dragonChargeVy);
        if (speed < 1.0) {
            double startSpeed = Math.min(DRAGON_CHARGE_MAX_SPEED, 12.0);
            m.dragonChargeVx = (m.facingLeft ? -1 : 1) * startSpeed;
            m.dragonChargeVy = -6.0;
        }
    }

    private void updateEnderDragon(Mob m, double seconds, double targetX, double targetY) {
        if (!m.dragonInitialized) initEnderDragon(m);

        if (m.dragonPhase == Mob.DRAGON_DYING) {
            m.walkDir = 0;
            m.flyDir = 0;
            m.vy = 0;
            m.onGround = false;
            m.dragonPhaseTime += seconds;
            m.health = 1;
            m.dragonHealingCrystal = false;
            if (m.dragonDeathHoles == null) m.dragonDeathHoles = new java.util.ArrayList<>();

            //先飞到祭坛上方，飞到了才开始爆炸
            if (!m.dragonDeathExploding) {
                m.dragonDeathFlightTime += seconds;
                moveDragonToward(m, m.dragonDeathTargetX, m.dragonDeathTargetY, 20.0, seconds);

                double dist = Math.sqrt(
                        (m.dragonDeathTargetX - m.x) * (m.dragonDeathTargetX - m.x)
                        + (m.dragonDeathTargetY - m.y) * (m.dragonDeathTargetY - m.y));
                if (dist < 1.2 || m.dragonDeathFlightTime >= 20.0) {
                    m.x = m.dragonDeathTargetX;
                    m.y = m.dragonDeathTargetY;
                    m.dragonDeathExploding = true;
                    m.dragonDeathTime = 0;
                    m.dragonDeathStartY = m.y;
                    m.dragonDeathRayTimer = 0;
                    m.dragonDeathHoleTimer = 0;
                    m.dragonDeathBurstTimer = 0;
                }
                return;
            }

            //爆炸阶段：10 秒，整体缓慢上移 3 格
            m.dragonDeathTime += seconds;
            double progress = Math.min(1.0, m.dragonDeathTime / 10.0);
            m.x = m.dragonDeathTargetX;
            m.y = m.dragonDeathStartY - 3.0 * progress;

            //各部位随机炸，不是只炸肚子
            m.dragonDeathBurstTimer -= seconds;
            while (m.dragonDeathBurstTimer <= 0) {
                m.dragonDeathBurstTimer += 0.24;
                spawnDragonDeathBurst(m);
            }

            //不断出现空洞，每个空洞从自己中心往外射光
            m.dragonDeathHoleTimer -= seconds;
            while (m.dragonDeathHoleTimer <= 0) {
                m.dragonDeathHoleTimer += 0.24;
                spawnDragonDeathHole(m);
            }

            if (m.dragonDeathTime >= 10.0) {
                if (!m.dragonDeathEggPlaced) {
                    placeDragonEggOnAltar();
                    m.dragonDeathEggPlaced = true;
                }
                m.health = 0;
            }
            return;
        }

        m.dragonPhaseTime += seconds;
        m.walkDir = 0;
        m.flyDir = 0;
        m.chasing = false;
        m.vy = 0;
        m.onGround = false;
        m.hoverY = m.y;

        //栖息时立刻断开水晶连线
        if (isDragonPerched(m)) m.dragonHealingCrystal = false;

        //栖息时不连水晶；空中巡航时只要还有一颗活水晶，就只连最近的那一颗，满血也连
        m.dragonCrystalTick -= seconds;
        if (m.dragonCrystalTick <= 0) {
            m.dragonCrystalTick = 0.5;

            if (isDragonPerched(m)) {
                m.dragonHealingCrystal = false;
            } else {
                int[] crystal = findNearestEndCrystal(m, 32.0);

                if (crystal != null) {
                    m.dragonHealingCrystal = true;
                    m.dragonHealCrystalX = crystal[0];
                    m.dragonHealCrystalY = crystal[1];
                    m.dragonHealCrystalLayer = crystal[2];

                    if (m.health < m.maxHealth) {
                        m.health = Math.min(m.maxHealth, m.health + 1);
                    }
                } else {
                    m.dragonHealingCrystal = false;
                }
            }
        }

        switch (m.dragonPhase) {
            case Mob.DRAGON_HOLDING: {
                //原版盘旋：绕圈飞到下一个节点，过一阵子决定扫射还是降落
                m.dragonOrbitAngle += seconds * 0.28;
                double orbitX = m.dragonHomeX + Math.sin(m.dragonOrbitAngle) * m.dragonOrbitRadius;
                double orbitY = m.dragonFlightY + Math.cos(m.dragonOrbitAngle * 2) * 3;
                moveDragonToward(m, orbitX, orbitY, 10.0, seconds);

                if (m.dragonPhaseTime >= m.dragonHoldingTime) {
                    m.dragonPhaseTime = 0;
                    m.dragonHoldingTime = 6 + random.nextDouble() * 8;

                    int crystals = aliveEndCrystals();
                    double roll = random.nextDouble();
                    double playerDist = Math.abs(targetX - m.x);

                    if (roll < (crystals == 0 ? 0.6 : 0.3)) {
                        setDragonPhase(m, Mob.DRAGON_LANDING_APPROACH);
                    } else if (playerDist <= 64 && random.nextDouble() < 0.7) {
                        setDragonPhase(m, Mob.DRAGON_STRAFE);
                    }
                }
                break;
            }

            case Mob.DRAGON_STRAFE: {
                //冲到玩家上方，对准后喷一颗龙息火球；喷完回盘旋
                double hoverAbove = 6 + Math.min(9, Math.abs(targetX - m.x) * 0.12);
                double flyY = targetY - Math.max(5, hoverAbove);
                moveDragonToward(m, targetX, flyY, 11.0, seconds);

                boolean sees = hasLineOfSight(m);
                double dist = Math.abs(targetX - m.x);

                if (sees && dist < 12) {
                    m.dragonFireCharge += seconds;
                    if (m.dragonFireCharge >= 0.25) {
                        shootDragonFireball(m, targetX, targetY - 0.9);
                        setDragonPhase(m, Mob.DRAGON_HOLDING);
                        break;
                    }
                } else {
                    m.dragonFireCharge = Math.max(0, m.dragonFireCharge - seconds * 2);
                }

                if (m.dragonPhaseTime >= 15) {
                    setDragonPhase(m, Mob.DRAGON_HOLDING);
                }
                break;
            }

            case Mob.DRAGON_LANDING_APPROACH: {
                moveDragonToward(m, m.dragonHomeX, m.dragonFlightY, 9.0, seconds);
                if ((Math.abs(m.x - m.dragonHomeX) < 4 && Math.abs(m.y - m.dragonFlightY) < 4)
                        || m.dragonPhaseTime >= 20) {
                    setDragonPhase(m, Mob.DRAGON_LANDING);
                }
                break;
            }

            case Mob.DRAGON_LANDING: {
                double perchY = m.dragonHomeY - DRAGON_PERCH_LIFT;
                moveDragonToward(m, m.dragonHomeX, perchY, 8.0, seconds);
                if ((Math.abs(m.x - m.dragonHomeX) < 1.5 && Math.abs(m.y - perchY) < 1.5)
                        || m.dragonPhaseTime >= 12) {
                    m.x = m.dragonHomeX;
                    m.y = perchY;
                    m.dragonFlameCount = 0;
                    m.dragonSittingDamage = 0;
                    m.dragonFlameSpawned = false;
                    setDragonPhase(m, Mob.DRAGON_SITTING_SCANNING);
                }
                break;
            }

            case Mob.DRAGON_SITTING_SCANNING: {
                //坐在祭坛上盯着玩家；离得近就准备咬/喷火，离得远太久就起飞或冲锋
                m.x = m.dragonHomeX;
                m.y = m.dragonHomeY - DRAGON_PERCH_LIFT;

                boolean playerNear = Math.abs(targetX - m.x) <= 20
                        && Math.abs(targetY - m.y) <= 10;

                if (playerNear) {
                    m.facingLeft = targetX < m.x;
                    if (m.dragonPhaseTime >= 1.25 * DRAGON_PERCH_TIME_SCALE) {
                        setDragonPhase(m, Mob.DRAGON_SITTING_ATTACKING);
                    }
                } else if (m.dragonPhaseTime >= 5 * DRAGON_PERCH_TIME_SCALE) {
                    if (!dead && Math.abs(targetX - m.x) <= 150) {
                        m.dragonChargeX = targetX;
                        m.dragonChargeY = targetY;
                        setDragonPhase(m, Mob.DRAGON_CHARGING);
                    } else {
                        setDragonPhase(m, Mob.DRAGON_TAKEOFF);
                    }
                }
                break;
            }

            case Mob.DRAGON_SITTING_ATTACKING: {
                m.x = m.dragonHomeX;
                m.y = m.dragonHomeY - DRAGON_PERCH_LIFT;
                m.facingLeft = targetX < m.x;

                if (m.dragonPhaseTime >= 2.0 * DRAGON_PERCH_TIME_SCALE) {
                    m.dragonFlameCount++;
                    m.dragonFlameSpawned = false;
                    setDragonPhase(m, Mob.DRAGON_SITTING_FLAMING);
                }
                break;
            }

            case Mob.DRAGON_SITTING_FLAMING: {
                m.x = m.dragonHomeX;
                m.y = m.dragonHomeY - DRAGON_PERCH_LIFT;

                if (!m.dragonFlameSpawned && m.dragonPhaseTime >= 0.5 * DRAGON_PERCH_TIME_SCALE) {
                    m.dragonFlameSpawned = true;
                    double side = m.facingLeft ? -1 : 1;
                    int breathX = (int) Math.floor(m.x + side * 2.5);
                    int breathY = (int) Math.floor(m.dragonHomeY) - 2;
                    spawnDragonBreathCloud(breathX, breathY, 10, 1, 2, 1);
                }

                if (m.dragonPhaseTime >= 10 * DRAGON_PERCH_TIME_SCALE) {
                    if (m.dragonFlameCount >= 4) {
                        setDragonPhase(m, Mob.DRAGON_TAKEOFF);
                    } else {
                        setDragonPhase(m, Mob.DRAGON_SITTING_SCANNING);
                    }
                }
                break;
            }

            case Mob.DRAGON_TAKEOFF: {
                moveDragonToward(m, m.dragonHomeX, m.dragonFlightY, 12.0, seconds);
                if (Math.abs(m.y - m.dragonFlightY) < 2 || m.dragonPhaseTime >= 10) {
                    setDragonPhase(m, Mob.DRAGON_HOLDING);
                }
                break;
            }

            case Mob.DRAGON_CHARGING: {
                if (!m.dragonChargeGliding) {
                    //起步时短暂追着玩家改落点，之后锁死；速度从慢到快
                    if (m.dragonPhaseTime <= DRAGON_CHARGE_TRACK_TIME) {
                        m.dragonChargeX = targetX;
                        m.dragonChargeY = targetY;
                    }

                    double chargeDx = m.dragonChargeX - m.x;
                    double chargeDy = m.dragonChargeY - m.y;
                    double chargeDist = Math.sqrt(chargeDx * chargeDx + chargeDy * chargeDy);

                    if (chargeDist < 2.0 || m.dragonPhaseTime >= 5.0) {
                        startDragonChargeGlide(m);
                        break;
                    }

                    double ramp = Math.min(1.0, m.dragonPhaseTime / DRAGON_CHARGE_ACCEL_TIME);
                    double speed = DRAGON_CHARGE_START_SPEED
                            + (DRAGON_CHARGE_MAX_SPEED - DRAGON_CHARGE_START_SPEED) * ramp;
                    double desiredVx = chargeDx / chargeDist * speed;
                    double desiredVy = chargeDy / chargeDist * speed;
                    double steer = 1.0 - Math.exp(-seconds * 8.0);

                    m.dragonChargeVx += (desiredVx - m.dragonChargeVx) * steer;
                    m.dragonChargeVy += (desiredVy - m.dragonChargeVy) * steer;
                    moveDragonByChargeVelocity(m, seconds);
                } else {
                    //到达目标后：继续往前、抬头，逐渐减速
                    m.dragonChargeGlideTime += seconds;
                    double speed = Math.sqrt(m.dragonChargeVx * m.dragonChargeVx
                            + m.dragonChargeVy * m.dragonChargeVy);
                    double newSpeed = Math.max(0, speed - 34.0 * seconds);
                    double forwardSign = Math.abs(m.dragonChargeVx) > 0.08
                            ? (m.dragonChargeVx >= 0 ? 1 : -1)
                            : (m.facingLeft ? -1 : 1);
                    double desiredVx = forwardSign * newSpeed * 0.85;
                    double desiredVy = -newSpeed * 0.52;
                    double steer = 1.0 - Math.exp(-seconds * 5.0);

                    m.dragonChargeVx += (desiredVx - m.dragonChargeVx) * steer;
                    m.dragonChargeVy += (desiredVy - m.dragonChargeVy) * steer;
                    moveDragonByChargeVelocity(m, seconds);

                    if (m.dragonChargeGlideTime >= DRAGON_CHARGE_GLIDE_TIME) {
                        setDragonPhase(m, Mob.DRAGON_CHARGE_RECOVER);
                    }
                }
                break;
            }

            case Mob.DRAGON_CHARGE_RECOVER: {
                //冲刺卸力后，用缓动速度慢慢接回盘旋，不直角折返
                m.dragonOrbitAngle += seconds * 0.28;
                double orbitX = m.dragonHomeX + Math.sin(m.dragonOrbitAngle) * m.dragonOrbitRadius;
                double orbitY = m.dragonFlightY + Math.cos(m.dragonOrbitAngle * 2) * 3;
                double recoverDx = orbitX - m.x;
                double recoverDy = orbitY - m.y;
                double recoverDist = Math.sqrt(recoverDx * recoverDx + recoverDy * recoverDy);
                double recoverSpeed = Math.min(14.0, recoverDist * 1.8);

                double desiredVx = recoverDist > 0.001 ? recoverDx / recoverDist * recoverSpeed : 0;
                double desiredVy = recoverDist > 0.001 ? recoverDy / recoverDist * recoverSpeed : 0;
                double steer = 1.0 - Math.exp(-seconds * 3.0);

                m.dragonChargeVx += (desiredVx - m.dragonChargeVx) * steer;
                m.dragonChargeVy += (desiredVy - m.dragonChargeVy) * steer;
                moveDragonByChargeVelocity(m, seconds);

                if (m.dragonPhaseTime >= 1.6 || recoverDist < 2.0) {
                    setDragonPhase(m, Mob.DRAGON_HOLDING);
                }
                break;
            }

            default:
                setDragonPhase(m, Mob.DRAGON_HOLDING);
                break;
        }

        dragonContactDamage(m);
    }

    private boolean isDragonPerched(Mob m) {
        return m.type == Mob.ENDER_DRAGON && (m.dragonPhase == Mob.DRAGON_SITTING_FLAMING
                || m.dragonPhase == Mob.DRAGON_SITTING_SCANNING
                || m.dragonPhase == Mob.DRAGON_SITTING_ATTACKING);
    }

    private boolean arrowHitsMob(Arrow a, Mob m) {
        if (m.type == Mob.ENDER_DRAGON) {
            for (double[] box : MobRenderer.dragonHitBoxes(m)) {
                if (a.x >= box[0] && a.x <= box[2] && a.y >= box[1] && a.y <= box[3]) {
                    return true;
                }
            }
            return false;
        }

        return Math.abs(a.x - m.x) < m.width() / 2 + 0.25
                && a.y > m.y - m.height() && a.y < m.y;
    }

    //栖息时把箭弹开：不掉血，把箭拨回去
    private void deflectArrowFromDragon(Arrow a) {
        a.vx = -a.vx * 0.65;
        a.vy = -Math.abs(a.vy) * 0.35 - 0.02;
        a.x += a.vx * 2;
        a.y += a.vy * 2;
    }

    private void dragonContactDamage(Mob m) {
        //栖息时没有撞击伤害，也不会把贴上来近战的玩家撞飞
        if (dead || playerDeathGone || isDragonPerched(m)) return;

        double px = playerX;
        double py = playerY - 0.9;
        double[][] boxes = MobRenderer.dragonHitBoxes(m);

        for (int i = 0; i < boxes.length; i++) {
            double[] box = boxes[i];
            if (px >= box[0] && px <= box[2] && py >= box[1] && py <= box[3]) {
                //头/脖 10 点；身体和尾巴撞到轻一些
                int damage = i <= 1 ? 10 : 5;
                hurtFrom(damage, m.x, 0.22);
                return;
            }
        }
    }

    private int aliveEndCrystals() {
        if (!gameMap.isEnd()) return 0;
        if (endCrystalCount >= 0) return endCrystalCount;

        int count = 0;
        int center = mapWidth / 2;
        int fromX = Math.max(0, center - 130);
        int toX = Math.min(mapWidth - 1, center + 130);
        endCrystalPositions.clear();

        for (int x = fromX; x <= toX; x++) {
            for (int y = 0; y < mapHeigh; y++) {
                for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
                    if (gameMap.getBlock(x, y, layer) == GameMap.END_CRYSTAL) {
                        count++;
                        endCrystalPositions.add(new int[]{x, y, layer});
                    }
                }
            }
        }

        endCrystalCount = count;
        return count;
    }

    //全末地范围内挑离龙最近的一颗活水晶
    private int[] findNearestEndCrystal(Mob m, double radius) {
        if (aliveEndCrystals() == 0) return null;

        int[] best = null;
        double bestDist = radius * radius;
        for (int[] pos : endCrystalPositions) {
            double dx = pos[0] + 0.5 - m.x;
            double dy = pos[1] + 0.5 - (m.y + 1.5);
            double dist = dx * dx + dy * dy;
            if (dist < bestDist) {
                best = pos;
                bestDist = dist;
            }
        }
        return best;
    }

    private void shootDragonFireball(Mob m, double tx, double ty) {
        double sx = m.x + (m.facingLeft ? -5.0 : 5.0);
        double sy = m.y - 2.2;

        double dx = tx - sx;
        double dy = ty - sy;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len < 0.001) return;

        //龙息火球比恶魂慢一点，给玩家躲进掩体的时间
        double speed = 0.12;
        Fireball ball = new Fireball(sx, sy, dx / len * speed, dy / len * speed, false, 0);
        ball.life = 600;
        ball.owner = m;
        ball.dragon = true;
        fireballs.add(ball);
    }

    private void spawnDragonBreathCloud(int centerX, int cellY, double duration,
                                        double waitTime, double damage,
                                        double damageInterval) {
        dragonBreathClouds.add(new DragonBreathCloud(centerX, cellY,
                duration, waitTime, damage, damageInterval));
    }

    private void updateDragonBreathClouds(double deltaTime) {
        double seconds = deltaTime * 0.016;

        for (int i = dragonBreathClouds.size() - 1; i >= 0; i--) {
            DragonBreathCloud c = dragonBreathClouds.get(i);

            //旧版本存档里可能留下圆形云团，直接丢掉
            if (c.activeCells == null || !c.anyActive()) {
                dragonBreathClouds.remove(i);
                continue;
            }

            c.age += seconds;

            if (c.age > c.duration) {
                dragonBreathClouds.remove(i);
                continue;
            }

            if (c.age < c.waitTime) continue;

            if (c.damageTimer > 0) {
                c.damageTimer -= seconds;
            }

            if (c.damageTimer <= 0) {
                boolean inside = false;
                double playerTop = playerY - 1.8;
                double playerBottom = playerY;
                for (int cell = 0; cell < DragonBreathCloud.WIDTH; cell++) {
                    if (!c.activeCells[cell]) continue;
                    double left = c.startX + cell;
                    double right = left + 1;
                    boolean xOverlap = playerX + 0.3 > left && playerX - 0.3 < right;
                    boolean yOverlap = playerBottom > c.cellY && playerTop < c.cellY + 1;
                    if (xOverlap && yOverlap) {
                        inside = true;
                        break;
                    }
                }

                if (inside && !dead) {
                    //龙息只给普通受击的击退，不照爆炸距离把人甩出去
                    hurtFrom((int) Math.round(c.damage), c.startX + DragonBreathCloud.WIDTH / 2.0, 0.05);
                    c.damageTimer = c.damageInterval;
                }
            }
        }
    }

    //龙息火球命中后，在命中的那一格横向铺开 5 格（左右各两格）
    private void spawnDragonFireballCloud(int cellX, int cellY) {
        //龙息整体抬高 1 格
        spawnDragonBreathCloud(cellX, cellY - 1, 30, 1, 6, 1);
    }

    private boolean hasDragonBreathAtCell(int cellX, int cellY) {
        for (DragonBreathCloud c : dragonBreathClouds) {
            if (c.activeCells == null || c.cellY != cellY) continue;
            if (c.isActiveAt(cellX)) return true;
        }
        return false;
    }

    //玻璃瓶右键收集一格龙息
    private boolean collectDragonBreathAtCell(int cellX, int cellY) {
        for (int i = dragonBreathClouds.size() - 1; i >= 0; i--) {
            DragonBreathCloud c = dragonBreathClouds.get(i);
            if (c.activeCells == null || c.cellY != cellY) continue;
            int index = cellX - c.startX;
            if (index < 0 || index >= DragonBreathCloud.WIDTH || !c.activeCells[index]) continue;

            c.activeCells[index] = false;
            if (!c.anyActive()) dragonBreathClouds.remove(i);
            return true;
        }
        return false;
    }

    //玩家打碎末地水晶：水晶爆炸、龙掉 10 点血，并进入扫射
    private void onEndCrystalDestroyed(int x, int y, int layer) {
        endCrystalCount = -1;
        spawnExplosionAt(x + 0.5, y + 0.5);
        explodeBlocksAround(x + 0.5, y + 0.5, layer, 4.0, 5.0);
        damagePlayerByExplosion(x + 0.5, y + 0.5, 4.0);
        //水晶爆炸的普通范围伤害不能算到龙头上；龙只吃“正在连的那颗”的爆炸
        damageMobsAround(x + 0.5, y + 0.5, 4.0, 10, false);

        for (Mob m : mobs) {
            if (m.type != Mob.ENDER_DRAGON || m.health <= 0) continue;

            if (m.dragonHealingCrystal
                    && m.dragonHealCrystalX == x
                    && m.dragonHealCrystalY == y
                    && m.dragonHealCrystalLayer == layer) {
                m.health -= 10;
                m.hurtTime = 5;
                m.dragonHealingCrystal = false;
            }

            if (m.dragonPhase == Mob.DRAGON_HOLDING) {
                setDragonPhase(m, Mob.DRAGON_STRAFE);
            }
        }
    }

    //飞行物（箭、末影珍珠、火球）撞到水晶：和玩家打碎一样直接引爆
    private boolean breakEndCrystalAt(int x, int y) {
        if (!isValidGrid(x, y)) return false;

        for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
            if (gameMap.getBlock(x, y, layer) != GameMap.END_CRYSTAL) continue;

            gameMap.setBlock(x, y, layer, GameMap.AIR);
            onEndCrystalDestroyed(x, y, layer);
            return true;
        }
        return false;
    }

    //龙死亡时向四面八方射出的长条光：越往外越宽、越透明
    private void drawDragonDeathRays(Graphics g) {
        if (dragonDeathRays.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        int segments = 16;

        for (DragonDeathRay ray : dragonDeathRays) {
            double fadeIn = Math.min(1.0, ray.age / 0.15);
            double fadeOut = Math.min(1.0, (ray.duration - ray.age) / 0.7);
            double fade = Math.max(0, Math.min(1.0, fadeIn * fadeOut));
            if (fade <= 0.01) continue;

            Color base = ray.variant == 0 ? new Color(255, 240, 255)
                    : ray.variant == 1 ? new Color(255, 175, 255)
                    : new Color(200, 170, 255);
            double dirX = Math.cos(ray.angle);
            double dirY = Math.sin(ray.angle);
            double perpX = -dirY;
            double perpY = dirX;
            double ox = (ray.x - cameraX) * blockSize;
            double oy = (ray.y - cameraY) * blockSize;

            for (int s = 0; s < segments; s++) {
                double t0 = s / (double) segments;
                double t1 = (s + 1) / (double) segments;
                double d0 = t0 * ray.length * blockSize;
                double d1 = t1 * ray.length * blockSize;
                double w0 = (0.10 + 0.55 * t0) * blockSize * DRAGON_DEATH_RAY_SIZE;
                double w1 = (0.10 + 0.55 * t1) * blockSize * DRAGON_DEATH_RAY_SIZE;
                int alpha0 = (int) Math.round(180 * fade * Math.pow(1.0 - t0, 1.25));
                int alpha1 = (int) Math.round(180 * fade * Math.pow(1.0 - t1, 1.25));
                if (alpha0 <= 1 && alpha1 <= 1) continue;

                Polygon poly = new Polygon();
                poly.addPoint((int) Math.round(ox + dirX * d0 - perpX * w0),
                        (int) Math.round(oy + dirY * d0 - perpY * w0));
                poly.addPoint((int) Math.round(ox + dirX * d1 - perpX * w1),
                        (int) Math.round(oy + dirY * d1 - perpY * w1));
                poly.addPoint((int) Math.round(ox + dirX * d1 + perpX * w1),
                        (int) Math.round(oy + dirY * d1 + perpY * w1));
                poly.addPoint((int) Math.round(ox + dirX * d0 + perpX * w0),
                        (int) Math.round(oy + dirY * d0 + perpY * w0));

                g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(),
                        Math.max(alpha0, alpha1)));
                g2.fillPolygon(poly);
            }
        }

        g2.dispose();
    }

    //正在给龙回血的水晶到龙身上的光束；同一时间只有一条
    private void drawDragonCrystalBeams(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        long now = System.currentTimeMillis();
        int pulse = (int) (45 + 30 * Math.sin(now / 180.0));

        for (Mob m : mobs) {
            if (m.type != Mob.ENDER_DRAGON || !m.dragonHealingCrystal) continue;

            int cx = m.dragonHealCrystalX;
            int cy = m.dragonHealCrystalY;
            if (gameMap.getBlock(cx, cy, m.dragonHealCrystalLayer) != GameMap.END_CRYSTAL) {
                m.dragonHealingCrystal = false;
                continue;
            }

            double sx = (cx + 0.5 - cameraX) * blockSize;
            double sy = (cy + 0.5 - cameraY) * blockSize;

            //光束接到头部
            double[] head = MobRenderer.dragonHitBoxes(m)[0];
            double headX = (head[0] + head[2]) / 2.0;
            double headY = (head[1] + head[3]) / 2.0;
            double ex = (headX - cameraX) * blockSize;
            double ey = (headY - cameraY) * blockSize;

            g2.setColor(new Color(235, 90, 255, 45 + pulse));
            g2.setStroke(new BasicStroke(Math.max(5f, blockSize / 5f),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int) sx, (int) sy, (int) ex, (int) ey);

            g2.setColor(new Color(255, 220, 255, 190));
            g2.setStroke(new BasicStroke(Math.max(1.5f, blockSize / 16f),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int) sx, (int) sy, (int) ex, (int) ey);
        }

        g2.dispose();
    }

    //原版式末影龙 Boss 血条
    private void drawDragonBossBar(Graphics g) {
        Mob boss = null;
        for (Mob m : mobs) {
            if (m.type == Mob.ENDER_DRAGON && m.health > 0 && m.dragonPhase != Mob.DRAGON_DYING) {
                boss = m;
                break;
            }
        }
        if (boss == null) return;

        int barW = Math.min(360, Math.max(180, getWidth() / 3));
        int barH = 8;
        int x = (getWidth() - barW) / 2;
        int y = 20;
        double health = Math.max(0, Math.min(1, boss.health / boss.maxHealth));

        String name = "末影龙";
        java.awt.Font oldFont = g.getFont();
        //固定用中文字体，不能继承到 Arial 之类没有中文字形的字体（死亡重生后会变成方块）
        g.setFont(new java.awt.Font("微软雅黑", java.awt.Font.BOLD, 14));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(name)) / 2;

        g.setColor(new java.awt.Color(0, 0, 0, 160));
        g.drawString(name, textX + 1, y - 6 + 1);
        g.setColor(new java.awt.Color(245, 225, 250));
        g.drawString(name, textX, y - 6);

        g.setColor(new java.awt.Color(20, 10, 24, 220));
        g.fillRect(x, y, barW, barH);
        g.setColor(new java.awt.Color(190, 75, 220));
        g.fillRect(x, y, (int) Math.round(barW * health), barH);
        g.setColor(new java.awt.Color(235, 200, 245));
        g.drawRect(x, y, barW, barH);

        g.setFont(oldFont);
    }

    //龙息：沿 x 排成 5 格的紫色小旋涡，不是圆形云
    private void drawDragonBreathClouds(Graphics g) {
        long now = System.currentTimeMillis();
        Graphics2D swirl = (Graphics2D) g.create();

        for (DragonBreathCloud c : dragonBreathClouds) {
            if (c.activeCells == null) continue;

            double remain = 1.0 - c.age / c.duration;
            int alpha = (int) Math.round(170 * Math.max(0.15, Math.min(1, remain)));

            for (int cell = 0; cell < DragonBreathCloud.WIDTH; cell++) {
                if (!c.activeCells[cell]) continue;

                //每格散出 5 个小旋涡，横向和纵向都铺开，再慢慢往上飘
                for (int j = 0; j < 5; j++) {
                    long seed = (long) c.startX * 73856093L
                            ^ (long) c.cellY * 19349663L
                            ^ (long) (cell + 1) * 83492791L
                            ^ (long) (j + 1) * 0x9E3779B9L;
                    double fx = ((seed >>> 8) & 0xffff) / 65535.0;
                    double fy = ((seed >>> 24) & 0xffff) / 65535.0;
                    double rise = (now / 1500.0 + j * 0.19 + fx) % 1.0;

                    double ox = (fx - 0.5) * 0.86
                            + Math.sin(rise * Math.PI * 2 + j * 1.3) * 0.06;
                    double oy = (fy - 0.5) * 0.78 - rise * 0.42;

                    double wx = c.startX + cell + 0.5 + ox;
                    double wy = c.cellY + 0.5 + oy;
                    int px = (int) Math.round((wx - cameraX) * blockSize);
                    int py = (int) Math.round((wy - cameraY) * blockSize);
                    int size = Math.max(3, (int) Math.round(blockSize * 0.26));
                    int partAlpha = (int) Math.round(alpha * (0.35 + 0.65 * Math.sin(Math.PI * rise)));

                    swirl.setColor(new Color(155, 75, 220, Math.max(12, partAlpha)));
                    swirl.drawArc(px - size / 2, py - size / 2, size, size, 20, 270);

                    swirl.setColor(new Color(240, 205, 255, Math.max(8, partAlpha - 35)));
                    swirl.drawArc(px - size / 4, py - size / 4, size / 2, size / 2, 185, 230);
                }
            }
        }

        swirl.dispose();
    }

    //动物走动、跳跃、掉血
    private void updateMobs(double deltaTime) {
        for (int i = mobs.size() - 1; i >= 0; i--) {
            Mob m = mobs.get(i);

            double seconds = deltaTime * 0.016;

            //默认是空闲游荡，只有 AI 主动锁定玩家时才标成追杀
            m.chasing = false;

            //已经死了：末影龙先走死亡阶段，凋零直接消失，其它生物先倒下再化成粒子
            if (m.health <= 0) {
                if (m.type == Mob.ENDER_DRAGON) {
                    if (m.dragonPhase != Mob.DRAGON_DYING) {
                        beginDragonDeath(m);
                        continue;
                    }

                    dropMobLoot(m);
                    mobs.remove(i);
                    continue;
                }

                if (m.type == Mob.WITHER) {
                    dropMobLoot(m);
                    mobs.remove(i);
                    continue;
                }

                if (!m.dying) {
                    m.dying = true;
                    m.deathTime = 0;
                    m.deathFallsLeft = Math.random() < 0.5;
                    m.hurtTime = 0;
                    m.walkDir = 0;
                    m.vx = 0;
                    m.vy = 0;
                    m.aiming = false;
                    m.shootStage = 0;
                    dropMobLoot(m);
                }

                m.deathTime += seconds;

                if (m.deathTime >= MOB_DEATH_FALL_TIME) {
                    spawnDeathParticles(m.x, m.y - m.height() / 2,
                            m.width(), m.height(), 24);
                    mobs.remove(i);
                }
                continue;
            }

            //离玩家太远的怪物和动物直接刷没，不然会一直占着刷怪名额
            //被激怒的末影人和 Boss 是例外：它们不会因为离得远被刷掉
            double despawnDx = m.x - playerX;
            double despawnDy = m.y - playerY;
            boolean keepAngryEnder = m.type == Mob.ENDERMAN && m.angry;
            boolean keepBoss = m.type == Mob.ENDER_DRAGON || m.type == Mob.WITHER;

            if (!keepAngryEnder && !keepBoss && despawnDx * despawnDx + despawnDy * despawnDy
                    > MOB_DESPAWN_DISTANCE * MOB_DESPAWN_DISTANCE) {
                mobs.remove(i);
                continue;
            }

            if (m.hurtTime > 0) m.hurtTime--;
            if (m.fleeTime > 0) m.fleeTime -= seconds;
            if (m.glowingTime > 0) m.glowingTime -= seconds;

            //被打后转火：盯着那个生物，时间到了或者目标没了就回去找玩家
            if (m.revengeTime > 0) m.revengeTime -= seconds;
            Mob revengeMob = revengeTargetOf(m);
            double targetX = revengeMob != null ? revengeMob.x : playerX;
            double targetY = revengeMob != null ? revengeMob.y : playerY;

            //===== 繁殖计时 =====
            if (m.loveTime > 0) {
                m.loveTime -= seconds;

                if (m.loveTime <= 0) {
                    //等太久没配上，就退出等待繁殖
                    m.loveTime = 0;
                    m.breedTimer = -1;

                    if (m.partner != null) {
                        Mob p = m.partner;
                        m.partner = null;

                        if (p.partner == m) {
                            p.partner = null;
                            p.breedTimer = -1;
                        }
                    }
                }
            }

            if (m.breedCooldown > 0) {
                m.breedCooldown -= seconds;
                if (m.breedCooldown < 0) m.breedCooldown = 0;
            }

            if (m.baby && m.growTime > 0) {
                m.growTime -= seconds;

                if (m.growTime <= 0) {
                    m.growTime = 0;
                    m.baby = false;     // 长大了
                }
            }

            //猪灵交易：端着金锭看 6 秒，期间站着不动
            if (m.barterTime > 0) {
                m.barterTime -= seconds;
                m.walkDir = 0;
                m.chasing = false;

                if (m.barterTime <= 0) {
                    m.barterTime = 0;
                    dropPiglinBarter(m);
                }
            }
            boolean piglinBartering = m.type == Mob.PIGLIN && m.barterTime > 0;

            //到点了就换个主意
            m.aiTimer -= seconds;

            if (m.aiTimer <= 0) {
                m.aiTimer = 1 + Math.random() * 3;

                double roll = Math.random();

                if (roll < 0.45) m.wanderDir = 0;
                else m.wanderDir = Math.random() < 0.5 ? -1 : 1;

                //先按空闲方向走，AI 锁定玩家后会用 chase 覆盖 walkDir
                m.walkDir = m.wanderDir;

                //会飞的顺便决定这阵子往上飘、往下飘还是不动
                if (m.flying()) {
                    if (Math.random() < 0.5) m.flyDir = 0;
                    else m.flyDir = Math.random() < 0.5 ? -1 : 1;
                }

                //着火的友好生物：不管原来想去哪，先奔最近的水
                if (m.burning() && m.friendly()) {
                    int toWater = waterDir(m);
                    if (toWater != 0) m.walkDir = toWater;
                }
            }

            //身上烧着就一直找水，别等下次换主意
            if (m.burning() && m.friendly()) {
                int toWater = waterDir(m);
                if (toWater != 0) m.walkDir = toWater;
            }

            //泡在水里：每 6 帧看一次左右哪边能上岸，然后朝那边游
            boolean inWaterNow = !m.flying() && waterRow(m) != -999;

            if (inWaterNow) {
                m.escapeTimer -= deltaTime;

                if (m.escapeTimer <= 0) {
                    m.escapeTimer = 6;
                    m.escapeDir = findShore(m);
                }

                //找到岸就把方向改成往岸上走
                if (m.escapeDir != 0) m.walkDir = m.escapeDir;
            } else {
                m.escapeDir = 0;
                m.escapeTimer = 0;
            }

            //===== 中立生物的激怒判定 =====
            //末影人：光标停在它头上就会被激怒
            if (m.type == Mob.ENDERMAN && !m.angry) {
                double viewX = cameraX + mouseX / (double) blockSize;
                double viewY = cameraY + mouseY / (double) blockSize;

                double headTop = m.y - m.height();
                double headBottom = headTop + 0.5;

                if (Math.abs(viewX - m.x) <= m.width() / 2
                        && viewY >= headTop && viewY <= headBottom) {
                    m.angry = true;
                }
            }

            //===== 末影龙：原版阶段机 =====
            if (m.type == Mob.ENDER_DRAGON) {
                updateEnderDragon(m, seconds, targetX, targetY);
            }

            //===== 地面敌对生物的 AI =====
            if (m.groundHostile() && !m.immobile() && !piglinBartering) {
                double dist = Math.abs(targetX - m.x);
                int toward = targetX < m.x ? -1 : 1;

                //必须看得见目标，中间被方块挡住就算丢了目标
                boolean sees = revengeMob != null
                        ? hasLineOfSightToMob(m, revengeMob) : hasLineOfSight(m);

                //看不见人，正在拉弓的骷髅就放弃这一箭
                if (!sees && m.aiming) {
                    m.aiming = false;
                    m.aimTimer = 0;
                    m.aimPull = 0;
                }

                //中立生物：没被惹就不主动追
                boolean hostileNow = true;

                if (m.type == Mob.PIGLIN) {
                    //猪灵：玩家穿着任意金护具就不主动攻击，除非已经被惹毛
                    hostileNow = m.angry || !playerHasGoldArmor();
                } else if (m.type == Mob.ENDERMAN) {
                    //末影人：只有被盯着头看、或者挨了打，才会追
                    hostileNow = m.angry;
                } else if (m.type == Mob.ZOMBIFIED_PIGLIN) {
                    //僵尸猪灵和末影人一样，只有挨了打才追
                    hostileNow = m.angry;
                } else if (m.type == Mob.SPIDER) {
                    //蜘蛛：白天中立，晚上不管惹没惹都主动扑上来
                    hostileNow = m.angry || isNight();
                }

                //有转火目标时，金盔甲、白天这些条件都先不管
                if (revengeMob != null) hostileNow = true;

                if (!hostileNow) {
                    //中立生物没被惹时不追人，但会自己游荡
                    m.walkDir = m.wanderDir;
                } else if (m.type == Mob.CREEPER) {
                    //苦力怕上下也要在同一层附近才算靠近；给起跳留出一格余量
                    boolean sameLevel = Math.abs(targetY - m.y) <= 2.0;

                    if (m.fuseTime > 0) {
                        //已经在蓄力：站着不动
                        m.walkDir = 0;

                        if (m.primed) {
                            //打火石直接点着的：玩家跑远也不回退，原地攒到炸
                            m.fuseTime += seconds;
                        } else {
                            //自己贴上来点着的：目标离开 3 格、被挡住或者高度差太大就回退
                            boolean blocked = !sees;

                            if (dist > 3.0 || blocked || !sameLevel) m.fuseTime -= seconds * 6;
                            else m.fuseTime += seconds;
                        }
                    } else {
                        //没在蓄力：走进 1 格内点火
                        if (dist <= 1.0 && sameLevel) {
                            m.walkDir = 0;
                            m.fuseTime = 0.001;
                        } else if (dist <= MOB_AGGRO_RANGE && sees) {
                            m.walkDir = toward;
                            m.chasing = true;
                        } else {
                            //没锁定目标就继续游荡
                            m.walkDir = m.wanderDir;
                        }
                    }

                    if (m.fuseTime < 0) m.fuseTime = 0;
                } else if (m.type == Mob.SKELETON) {
                    //骷髅：停下来拉弓射箭
                    m.aimCooldown = Math.max(0, m.aimCooldown - seconds);

                    if (m.aiming) {
                        m.walkDir = 0;
                        m.aimTimer += seconds;

                        updateSkeletonAim(m, targetX, revengeMob != null
                                ? targetY - revengeMob.height() * 0.75 : playerY - 1.7);
                        m.aimPull = Math.min(1, m.aimTimer / 1.0);

                        //拉满了就放箭
                        if (m.aimTimer >= 1.0) {
                            shootMobArrow(m);
                            m.aiming = false;
                            m.aimTimer = 0;
                            m.aimPull = 0;
                            m.aimCooldown = 1.2;
                        }
                    } else if (dist <= MOB_AGGRO_RANGE && m.aimCooldown <= 0 && sees) {
                        //进射程、看得见，拉弓
                        m.aiming = true;
                        m.aimTimer = 0;
                        m.aimPull = 0;
                        m.walkDir = 0;
                    } else if (sees && dist <= MOB_AGGRO_RANGE) {
                        //保持 4~6 格。太近就退，太远就追
                        if (dist < 4) m.walkDir = -toward;        // 后退
                        else if (dist > 6) m.walkDir = toward;    // 追击
                        else m.walkDir = 0;
                    } else {
                        //看不见或者太远，丢了目标就自己游荡
                        m.walkDir = m.wanderDir;
                    }
                } else {
                    //近战：索敌范围内、看得见就追过来；蜘蛛要贴到能咬到的距离
                    //愤怒的末影人不吃 12 格索敌限制，也隔着墙继续追
                    double stopDist = m.type == Mob.SPIDER ? 0.4 : 1.0;
                    boolean enderPursuit = m.type == Mob.ENDERMAN && m.angry;
                    double chaseRange = enderPursuit ? MOB_DESPAWN_DISTANCE : MOB_AGGRO_RANGE;
                    boolean canTrack = sees || enderPursuit;

                    if (dist <= chaseRange && canTrack && dist > stopDist) {
                        m.walkDir = toward;
                        m.chasing = true;
                    } else {
                        //没追人时随便走走，别站着发呆
                        m.walkDir = m.wanderDir;
                    }
                }
            }

            //猪灵看到地上的金锭会自己走过去捡
            if (m.type == Mob.PIGLIN && m.barterTime <= 0) {
                DroppedItem gold = nearestPiglinGold(m);

                if (gold != null) {
                    double dx = gold.x - m.x;

                    if (Math.abs(dx) <= 0.75 && Math.abs(gold.y - m.y) <= 1.2) {
                        gold.count--;
                        if (gold.count <= 0) drops.remove(gold);
                        startPiglinBarter(m, gold.x);
                    } else {
                        m.walkDir = dx > 0 ? 1 : -1;
                        m.chasing = false;
                    }
                }
            }

            //===== 远程飞行生物：烈焰人、恶魂 =====
            if (m.type == Mob.BLAZE || m.type == Mob.GHAST) {
                double dist = Math.abs(targetX - m.x);
                int toward = targetX < m.x ? -1 : 1;

                //被方块挡住就看不见目标
                boolean sees = revengeMob != null
                        ? hasLineOfSightToMob(m, revengeMob) : hasLineOfSight(m);

                //看不见就丢掉目标，蓄力中的也断掉
                if (!sees && m.shootStage > 0) {
                    m.shootStage = 0;
                    m.shootTimer = 0;
                }

                //烈焰人 32 格，恶魂原版能打 64 格
                double attackRange = (m.type == Mob.GHAST) ? 64 : 32;

                m.shootCooldown = Math.max(0, m.shootCooldown - seconds);

                if (m.shootStage == 0) {
                    //待机：够近、看得见、冷却好了就开始蓄力
                    if (dist <= attackRange && m.shootCooldown <= 0 && sees) {
                        m.shootStage = 1;
                        m.shootTimer = 0;
                    }
                } else if (m.shootStage == 1) {
                    //蓄力：烈焰人周身起火两秒，恶魂张嘴一秒
                    m.shootTimer += seconds;

                    double charge = (m.type == Mob.BLAZE) ? 2.0 : 1.0;

                    if (m.shootTimer >= charge) {
                        m.shootStage = 2;
                        m.shootTimer = 0;
                        m.shotsLeft = (m.type == Mob.BLAZE) ? 3 : 1;
                    }
                } else if (m.shootStage == 2) {
                    //连发：烈焰人三连，恶魂一发
                    m.shootTimer += seconds;

                    if (m.shootTimer >= 0.3) {
                        m.shootTimer = 0;
                        shootFireball(m, targetX, revengeMob != null
                                ? targetY - revengeMob.height() / 2 : playerY - 0.9);
                        m.shotsLeft--;

                        if (m.shotsLeft <= 0) {
                            m.shootStage = 0;
                            //烈焰人一轮三发之后歇 3 秒，恶魂歇 4 秒
                            m.shootCooldown = (m.type == Mob.BLAZE) ? 3.0 : 4.0;
                        }
                    }
                }

                //保持在合适距离：太远靠过去，太近退开；看不见玩家就自己游荡
                if (!sees) m.walkDir = m.wanderDir;
                else if (dist > 10) m.walkDir = toward;
                else if (dist < 3) m.walkDir = -toward;
                else m.walkDir = 0;
            }

            //===== 友好生物：玩家手里拿着它爱吃的，就跟过来 =====
            if (m.friendly() && m.fleeTime <= 0 && !m.burning() && !inWaterNow) {
                ItemStack handNow = hotbar[selectedSlot];
                int handNowType = handNow == null ? GameMap.AIR : handNow.type;

                if (handNowType != GameMap.AIR && handNowType == foodFor(m.type)) {
                    double dist = Math.abs(playerX - m.x);
                    int toward = playerX < m.x ? -1 : 1;

                    if (dist > FOLLOW_STOP && dist <= FOLLOW_RANGE) m.walkDir = toward;
                    else if (dist <= FOLLOW_STOP) m.walkDir = 0;
                }
            }

            //===== 繁殖：配上的两只靠近，头顶贴到一起后数 2 秒 =====
            if (m.friendly() && !m.baby && m.loveTime > 0 && m.partner != null
                    && m.fleeTime <= 0 && !m.burning() && !inWaterNow) {
                Mob mate = m.partner;

                //对方没了或者不等着了，就散伙
                if (!mobs.contains(mate) || mate.partner != m || mate.loveTime <= 0) {
                    m.partner = null;
                    m.breedTimer = -1;
                } else {
                    double gap = Math.abs(mate.x - m.x);

                    //头顶贴到一起了：两只都站住
                    if (gap <= (m.width() + mate.width()) / 2 + 0.05) {
                        m.walkDir = 0;
                        m.breedTimer += seconds;

                        //只让站在左边的那只来生，免得生两遍
                        if (m.breedTimer >= BREED_WAIT && m.x <= mate.x) {
                            spawnBreedBaby(m, mate);
                        }
                    } else {
                        m.walkDir = mate.x < m.x ? -1 : 1;
                        m.breedTimer = 0;
                    }
                }
            }

            //===== 近战挥击 =====
            //中立生物没被激怒就只站着，不会出手
            boolean mayAttack = !m.neutral() || m.angry
                    || (m.type == Mob.SPIDER && isNight())
                    || revengeMob != null;

            if (m.melee() && mayAttack) {
                m.attackCooldown = Math.max(0, m.attackCooldown - seconds);

                double reach = Math.abs(targetX - m.x);

                //必须在同一水平面上，不能隔着一层楼打人
                double levelGap = Math.abs(targetY - m.y);
                boolean onSameLevel = levelGap <= 1.0;

                //蜘蛛用嘴咬，起手距离比其他近战短半格
                double attackReach = (m.type == Mob.SPIDER) ? 0.5 : 1.0;

                //没在挥、冷却好了、人就在跟前，就起手
                if (m.attackTimer <= 0 && m.attackCooldown <= 0
                        && reach <= attackReach && onSameLevel) {
                    m.attackTimer = 0.001;
                    m.attackDone = false;
                }

                if (m.attackTimer > 0) {
                    m.walkDir = 0;              // 挥的时候站住
                    m.moving = false;
                    m.attackTimer += seconds;

                    double p = m.attackTimer / Mob.ATTACK_TIME;

                    //手砸下来那一刻才出伤，不是起手就扣血
                    if (!m.attackDone && p >= Mob.ATTACK_HIT) {
                        m.attackDone = true;

                        //落手时再确认一次水平面，跳起来躲开也算躲掉
                        //蜘蛛也按自己缩短后的咬合距离算，不能隔远了还咬到
                        double hitReach = (m.type == Mob.SPIDER) ? 0.5 : 1.6;
                        if (Math.abs(targetX - m.x) <= hitReach
                                && Math.abs(targetY - m.y) <= 1.5) {
                            //僵尸猪灵拿金剑，普通难度伤害 8；其他近战怪先保持原来的 3
                            int hitDamage = m.type == Mob.ZOMBIFIED_PIGLIN ? 8 : 3;

                            if (revengeMob != null) {
                                //打的是别的生物：扣对方血，也会把对方的仇恨拉回来
                                if (revengeMob.health > 0 && !revengeMob.dying) {
                                    revengeMob.health -= damageAfterMobArmor(revengeMob, hitDamage);
                                    revengeMob.hurtTime = 5;
                                    revengeMob.vx = (revengeMob.x < m.x ? -1 : 1) * 0.06;
                                    if (revengeMob.vy > -0.1) revengeMob.vy = -0.1;
                                    mobGotAngry(revengeMob, m);
                                }
                            } else {
                                hurtFrom(hitDamage, m.x, 0.05);
                            }
                        }
                    }

                    if (m.attackTimer >= Mob.ATTACK_TIME) {
                        m.attackTimer = 0;
                        m.attackCooldown = 0.8;
                    }
                }
            }

            //末影人平时走路有概率朝前闪，追杀玩家时也有概率直接闪到玩家附近
            if (m.type == Mob.ENDERMAN) {
                m.tpMoveTimer -= seconds;

                if (m.tpMoveTimer <= 0) {
                    m.tpMoveTimer = 1.0 + random.nextDouble();

                    if (m.tpTimer <= 0) {
                        if (m.angry) {
                            double dist = Math.abs(targetX - m.x);

                            //被拉远或者被墙挡住，就直接往目标身边闪；平时偶尔也闪一下
                            if (dist > 8 || !(revengeMob != null
                                    ? hasLineOfSightToMob(m, revengeMob) : hasLineOfSight(m))) {
                                teleportEndermanNear(m, targetX, targetY, 6, 3);
                            } else if (random.nextDouble() < 0.10) {
                                teleportEndermanNear(m, targetX, targetY, 6, 3);
                            }
                        } else if (m.walkDir != 0 && random.nextDouble() < 0.10) {
                            teleportEndermanForward(m, m.walkDir);
                        }
                    }
                }
            }

            //挨打之后会跑：只有友好生物这样，敌对生物照样追
            boolean fleeing = m.friendly() && m.fleeTime > 0;
            int dir = fleeing ? (m.x < targetX ? -1 : 1) : m.walkDir;

            m.moving = dir != 0;

            //潜影贝钉在地上，不会自己走
            if (m.immobile()) {
                m.moving = false;
                m.walkDir = 0;

                //时不时开一下盖，开多久、隔多久都随机，别看得出规律
                m.lidTimer -= seconds;

                if (m.lidTimer <= 0) {
                    m.lidOpen = !m.lidOpen;

                    m.lidTimer = m.lidOpen
                            ? 1.5 + random.nextDouble() * 2.5
                            : 3.0 + random.nextDouble() * 6.0;
                }

                //盖子抬起是渐变的，不瞬间弹开
                double target = m.lidOpen ? 1 : 0;
                m.lidLift += (target - m.lidLift) * Math.min(1, seconds * 3.5);
            } else if (dir != 0) {
                m.facingLeft = dir < 0;

                //被惹毛的中立生物跑得更快
                double rage = (m.angry && m.neutral()) ? 1.6 : 1;

                //陆行生物泡在水里会变慢。会飞的本来就不受影响
                boolean swimming = !m.flying() && waterRow(m) != -999;
                double waterSlow = swimming ? 0.55 : 1;

                double speed = m.speed() * (fleeing ? 1.8 : 1) * rage * waterSlow;
                double nextX = m.x + dir * speed * deltaTime;

                //撞墙判定
                int edgeX = (int) Math.floor(nextX + dir * m.width() / 2);
                double edgePoint = nextX + dir * m.width() / 2;
                int bodyY = (int) Math.floor(m.y - 0.5);
                int footY = (int) Math.floor(m.y);

                //自己现在是不是泡在水里（往下找两格，浮到水面也不会漏判）
                int waterRowY = waterRow(m);
                boolean bodyWet = waterRowY != -999;
                int wetY = bodyWet ? waterRowY : (int) Math.floor(m.y - 0.3);

                //友好生物不下水，除非身上着火（着火反而要找水）
                boolean waterAhead = gameMap.getBlock(edgeX, wetY, 0) == GameMap.WATER;

                //岩浆也一样躲开，除了会飞的
                boolean lavaAhead = gameMap.getBlock(edgeX, wetY, 0) == GameMap.LAVA;

                if (m.friendly() && !m.burning() && !bodyWet && waterAhead) {
                    m.walkDir = -dir;       // 掉头，别下水
                    m.moving = false;
                } else if (!m.flying() && lavaAhead && !bodyWet) {
                    m.walkDir = -dir;       // 掉头，别往岩浆里走
                    m.moving = false;
                } else if (bodyWet && !m.flying()) {
                    //在水里：只挡实心方块，不判地面，可以朝岸边游
                    if (!collidesAtColumn(edgeX, edgePoint, m.y, m.height(), 0)) {
                        m.x = nextX;
                    } else {
                        m.walkDir = 0;
                        m.moving = false;
                    }
                } else if (m.flying()) {
                    //会飞的：只要不撞墙就随便飘
                    if (!collidesAtColumn(edgeX, edgePoint, m.y, m.height(), 0)) {
                        m.x = nextX;
                    } else {
                        m.walkDir = 0;
                        m.moving = false;
                    }
                } else {
                    boolean wall = collidesAtColumn(edgeX, edgePoint, m.y, m.height(), 0);

                    //脚下两格内还有地，就不算悬崖；一格台阶可以走下去
                    boolean hasGround = isSolid(edgeX, footY)
                            || isSolid(edgeX, footY + 1)
                            || isSolid(edgeX, footY + 2);

                    //正在追玩家的敌对生物不怕落差，只有岩浆还是躲
                    //远程的（骷髅、以后的弩猪灵）不凑这个热闹，站得远照样能打
                    boolean chasing = m.chasing;

                    if (wall) {
                        double stepTop = stepTopAtColumn(edgeX, edgePoint, m.y);
                        boolean canStep = m.onGround && m.vy >= 0
                                && !Double.isNaN(stepTop)
                                && !collidesAtColumn(edgeX, edgePoint, stepTop,
                                m.height(), 0);

                        if (canStep) {
                            //半格台阶不用跳，直接迈上去
                            m.y = stepTop;
                            m.x = nextX;
                        } else if (!Double.isNaN(stepTop)) {
                            //跳在半空时也要被半格方块挡住，不能直接钻过去
                            m.walkDir = 0;
                            m.moving = false;
                        } else {
                            //前面是整格墙：跳上去以后要站的位置不能顶着方块
                            boolean openAbove = !collidesAtColumn(edgeX, edgePoint,
                                    bodyY, m.height(), 0);

                            if (openAbove && (m.onGround || m.vy < 0)) {
                                //站地上就起跳；先别急着往墙里塞，等脚高过墙顶再走过去
                                if (m.onGround) m.vy = m.jumpPower(MOB_JUMP_POWER);
                            } else {
                                m.walkDir = 0;
                                m.moving = false;
                            }
                        }
                    } else if (hasGround) {
                        //前面没墙、脚下有地：放心走，一格台阶会自然掉下去
                        m.x = nextX;
                    } else if (chasing) {
                        //追得起劲，前面是坑也照跳
                        m.x = nextX;
                    } else {
                        //真是悬崖，别往下跳
                        m.walkDir = 0;
                        m.moving = false;
                    }
                }
            }

            //水里会被水流推着走，跟史蒂夫用同一套判定
            int wetX = (int) Math.floor(m.x);
            int wetY = (int) Math.floor(m.y - 0.3);

            if (!m.flying() && gameMap.getBlock(wetX, wetY, 0) == GameMap.WATER) {
                int flowX = (int) Math.floor(m.x + 0.25);
                int flowY = (int) Math.floor(m.y - 0.4);

                int hereLv = gameMap.getFluidLevel(flowX, flowY, 0);
                int leftLv = gameMap.getFluidLevel(flowX - 1, flowY, 0);
                int rightLv = gameMap.getFluidLevel(flowX + 1, flowY, 0);

                if (leftLv > hereLv || rightLv > hereLv) {
                    boolean toRight = rightLv > leftLv;
                    double push = 0.022 * deltaTime;
                    double nx = m.x + (toRight ? push : -push);

                    int edgeX = toRight
                            ? (int) Math.floor(nx + m.width() / 2)
                            : (int) Math.floor(nx - m.width() / 2);
                    double edgePoint = toRight ? nx + m.width() / 2 : nx - m.width() / 2;

                    if (!collidesAtColumn(edgeX, edgePoint, m.y, m.height(), 0)) {
                        m.x = nx;
                    }
                }
            }

            //击退残留：被推之后会滑一段，撞墙就停
            if (Math.abs(m.vx) > 0.002) {
                double nextX = m.x + m.vx * deltaTime;

                int edgeX = m.vx > 0
                        ? (int) Math.floor(nextX + m.width() / 2)
                        : (int) Math.floor(nextX - m.width() / 2);
                double edgePoint = m.vx > 0
                        ? nextX + m.width() / 2 : nextX - m.width() / 2;

                if (collidesAtColumn(edgeX, edgePoint, m.y, m.height(), 0)) {
                    m.vx = 0;
                } else {
                    m.x = nextX;
                    m.vx *= 0.86;
                }
            } else {
                m.vx = 0;
            }

            int cellX = (int) Math.floor(m.x);

            if (m.flying()) {
                //会飞的：不施重力
                m.vy = 0;
                m.onGround = false;

                //跟横着走一样走走停停：flyDir 是 0 就定住不动
                if (m.flyDir != 0) {
                    double nextY = m.y + m.flyDir * m.speed() * 0.6 * deltaTime;

                    //飞出地图上下边界就别去了
                    boolean outOfMap = nextY < 1 || nextY > mapHeigh - 1;

                    //身子（包括头顶）撞到方块就掉头
                    int checkX = (int) Math.floor(m.x);
                    boolean intoBlock = collidesAtColumn(checkX, m.x, nextY, m.height(), 0);

                    //离出生高度太远，或者上面任一条成立，就掉头
                    if (outOfMap || intoBlock || Math.abs(nextY - m.hoverY) > 1.5) {
                        m.flyDir = -m.flyDir;
                    } else {
                        m.y = nextY;
                    }
                }
            } else {
                //脚底下是不是泡在水里
                boolean wet = gameMap.getBlock(cellX,
                        (int) Math.floor(m.y - 0.3), 0) == GameMap.WATER;

                if (wet) {
                    //水里：重力很轻，下潜封顶，自己慢慢往上浮（生物没有跳键）
                    //上浮力比玩家弱，重力会把它拉回来一点，形成起伏
                    m.vy += GRAVITY * 0.15 * deltaTime;

                    if (m.vy > 0.035) m.vy = 0.035;      // 沉得最快就这么快

                    if (m.vy > -0.028) m.vy -= 0.004 * deltaTime;   // 轻轻托一把
                } else {
                    //重力（鸡的倍率更低，落地更飘）
                    m.vy += GRAVITY * 0.8 * m.gravityScale() * deltaTime;
                }

                double nextY = m.y + m.vy * deltaTime;

                //下落途中记一下到过的最高点
                if (m.y < m.fallPeakY) m.fallPeakY = m.y;

                if (m.vy < 0) {
                    //往上跳时头顶被挡住就停在下面，别穿过去
                    int headY = (int) Math.floor(nextY - m.height());
                    //用身体中线判天花板；短腿生物贴着墙跳时，墙本身不能算成头顶方块
                    double ceiling = blockBottomAtPoint((int) Math.floor(m.x),
                            headY, 0, m.x);

                    if (!Double.isNaN(ceiling)) {
                        m.y = ceiling + m.height();
                        m.vy = 0;
                    } else {
                        m.y = nextY;
                    }
                    m.onGround = false;
                } else {
                    double support = supportTopForSpan(m.x - m.width() / 2,
                            m.x + m.width() / 2, nextY, 0);

                    if (m.vy > 0 && !Double.isNaN(support)) {
                        //落地结算摔伤：5 格起步 1 点，每多一格多 1 点
                        //泡水里不算摔，落水不受这个伤
                        int fall = (int) Math.floor(nextY - m.fallPeakY);

                        if (!wet && fall > 4) {
                            m.health -= fall - 4;
                            m.hurtTime = 5;
                        }

                        m.y = support;
                        m.vy = 0;
                        m.onGround = true;
                    } else {
                        m.y = nextY;
                        m.onGround = false;
                    }
                }

                //贴地或者泡水就把记录点对齐，别把以前的落差攒着
                if (m.onGround || wet) m.fallPeakY = m.y;

                //在水里泡着就灭火
                if (wet && m.burnTime > 0) m.burnTime = 0;
            }

            //掉进岩浆：先着火，然后持续掉血；僵尸猪灵不怕火和岩浆
            boolean fireImmune = m.fireImmune();
            boolean mobInLava = gameMap.getBlock(cellX, (int) Math.floor(m.y - 0.3), 0) == GameMap.LAVA;
            if (mobInLava && !fireImmune) {
                m.burnTime = Math.max(m.burnTime, 4);
                m.lavaTick -= seconds;
                if (m.lavaTick <= 0) {
                    m.lavaTick = 0.5;
                    m.health -= 2;
                }
            } else if (fireImmune) {
                m.burnTime = 0;
                m.lavaTick = 0;
            }

            //踩进火里：既会烧起来，火方块本身也会持续烫血
            int mobFireBlock = gameMap.getBlock(cellX, (int) Math.floor(m.y - 0.3), 0);
        boolean mobInFire = mobFireBlock == GameMap.FIRE || mobFireBlock == GameMap.SOUL_FIRE;
            if (!fireImmune && mobInFire) {
                m.burnTime = Math.max(m.burnTime, 4);
                m.fireTick += seconds;
                while (m.fireTick >= 0.5) {
                    m.fireTick -= 0.5;
                    m.health -= 1;
                    m.hurtTime = 5;
                }
            } else {
                m.fireTick = 0;
            }

            //岩浆块只烫站在上面的生物
            boolean mobOnMagma = gameMap.getBlock(cellX, (int) Math.floor(m.y), 0) == GameMap.MAGMA_BLOCK;
            if (!fireImmune && mobOnMagma) {
                m.magmaTick += seconds;
                while (m.magmaTick >= 0.5) {
                    m.magmaTick -= 0.5;
                    m.health -= 1;
                    m.hurtTime = 5;
                }
            } else {
                m.magmaTick = 0;
            }

            //末影人：挨打后过一会儿才传送，给玩家一点反应时间
            if (m.tpTimer > 0) {
                m.tpTimer -= seconds;

                if (m.tpTimer <= 0) {
                    m.tpTimer = 0;
                    teleportEndermanAfterDamage(m);
                }
            }

            //亡灵生物：白天且露天，太阳会把它烧着；下雨时不烧；下界没有太阳
            if (!fireImmune && !gameMap.isNether() && m.undead()
                    && nightFactor() < 0.4 && !isRaining()) {
                int sx = (int) Math.floor(m.x);
                int sy = (int) Math.floor(m.y - 0.3);

                //在表面以下就是被挡住了，晒不到
                boolean exposed = sy <= gameMap.getSurfaceHeight(sx);
                boolean wetNow = gameMap.getBlock(sx, sy, 0) == GameMap.WATER;

                if (exposed && !wetNow) {
                    if (m.armorHead != 0) {
                        //戴着头盔就晒不着，改成磨头盔耐久
                        sunDamageHelmet(m, seconds);
                    } else {
                        //没头盔晒着就着火，掉血交给上面统一的着火结算
                        m.burnTime = Math.max(m.burnTime, 0.5);
                    }
                }
            }

            //雨天把普通着火立刻浇灭；泡在岩浆里的仍然会烧
            if (isRaining() && !mobInLava && m.burnTime > 0) {
                m.burnTime = 0;
            }

            //末影人碰水或者雨天露天都会受伤：每半秒掉 1 点
            boolean inWater = gameMap.getBlock(cellX, (int) Math.floor(m.y - 0.3), 0) == GameMap.WATER;
            boolean rainedOn = endermanExposedToRain(m);

            if (m.type == Mob.ENDERMAN && (inWater || rainedOn)) {
                m.waterTick -= seconds;
                if (m.waterTick <= 0) {
                    m.waterTick = 0.5;
                    m.health -= 1;
                    m.hurtTime = 5;

                    //挨了雨淋或水伤就尝试闪到不淋雨、不在水里的落脚点
                    if (m.health > 0) teleportEndermanAwayFromWaterOrRain(m);
                }
            }

            //身上着火就每秒掉 1 点血，跟玩家一样；免疫火的怪不着火也不掉这个血
            if (!fireImmune && m.burnTime > 0) {
                m.burnTick += seconds;

                while (m.burnTick >= 1.0) {
                    m.burnTick -= 1.0;
                    m.health -= 1;
                    m.hurtTime = 5;
                }
            } else {
                m.burnTick = 0;
            }

            //火会慢慢熄灭
            if (m.burnTime > 0) m.burnTime -= seconds;

            //苦力怕：引信到 2 秒就炸
            if (m.type == Mob.CREEPER && m.fuseTime >= Mob.CREEPER_FUSE) {
                //爆炸中心到玩家身体中心的实际距离，横竖都算
                double dx = playerX - m.x;
                double dy = (playerY - 0.9) - (m.y - 0.5);
                double d = Math.sqrt(dx * dx + dy * dy);

                //离得越近伤害越高，3 格外没事
                if (d < 3.0) {
                    int dmg = d < 1.0 ? 24 : (d < 2.0 ? 14 : 7);
                    hurtFrom(dmg, m.x);
                }

                m.exploded = true;
                spawnExplosion(m);

                //苦力怕威力大，当前层范围 3，前后相邻层各一半
                explodeCreeperBlocks(m);

                //范围内的其他生物也挨炸
                damageMobsAround(m.x, m.y - 0.5, 3.0, 24);

                //交给正常死亡流程，但爆炸不掉东西
                m.health = 0;
                continue;
            }

            //会飞的一直在动
            if (m.flying()) {
                m.walkPhase += 0.22 * deltaTime;
            } else if (m.moving) {
                m.walkPhase += (fleeing ? 0.5 : 0.3) * deltaTime;
            } else {
                m.walkPhase = 0;
            }
        }
    }

    //原版攻击速度（次/秒）：基础 4，再按武器和材质修正
    private double attackSpeedOf() {
        ItemStack hand = hotbar[selectedSlot];
        if (hand == null) return 4.0;

        int type = hand.type;

        //剑：-2.4 → 1.6
        if (type == GameMap.wooden_sword || type == GameMap.stone_sword
                || type == GameMap.copper_sword || type == GameMap.iron_sword
                || type == GameMap.gold_sword || type == GameMap.diamond_sword) return 1.6;

        //斧：木/石/铜 -3.2 → 0.8；金/钻 -3.0 → 1.0；铁 -3.1 → 0.9
        if (type == GameMap.wooden_axe || type == GameMap.stone_axe
                || type == GameMap.copper_axe) return 0.8;
        if (type == GameMap.iron_axe) return 0.9;
        if (type == GameMap.gold_axe || type == GameMap.diamond_axe) return 1.0;

        //镐：-2.8 → 1.2
        if (type == GameMap.wooden_pickaxe || type == GameMap.stone_pickaxe
                || type == GameMap.copper_pickaxe || type == GameMap.iron_pickaxe
                || type == GameMap.gold_pickaxe || type == GameMap.diamond_pickaxe) return 1.2;

        //铲：-3.0 → 1.0
        if (type == GameMap.wooden_shovel || type == GameMap.stone_shovel
                || type == GameMap.copper_shovel || type == GameMap.iron_shovel
                || type == GameMap.gold_shovel || type == GameMap.diamond_shovel) return 1.0;

        //锄：木/金 -3.0 → 1.0；石/铜 -2.0 → 2.0；铁 -1.0 → 3.0；钻 0 → 4.0
        if (type == GameMap.wooden_hoe || type == GameMap.gold_hoe) return 1.0;
        if (type == GameMap.stone_hoe || type == GameMap.copper_hoe) return 2.0;
        if (type == GameMap.iron_hoe) return 3.0;
        if (type == GameMap.diamond_hoe) return 4.0;

        return 4.0;
    }

    //两次近战之间要等的毫秒数
    private long attackCooldownMs() {
        return (long) (1000.0 / attackSpeedOf());
    }

    //本下能打多少血：空手 1，剑斧镐铲锄各材质按原版
    private double meleeDamage() {
        ItemStack hand = hotbar[selectedSlot];
        if (hand == null) return 1;

        int type = hand.type;

        //剑：木 4、石 5、铁 6、钻 7、金 4
        if (type == GameMap.wooden_sword || type == GameMap.gold_sword) return 4;
        if (type == GameMap.stone_sword || type == GameMap.copper_sword) return 5;
        if (type == GameMap.iron_sword) return 6;
        if (type == GameMap.diamond_sword) return 7;

        //斧：木 7、石 9、铁 9、钻 9、金 7
        if (type == GameMap.wooden_axe || type == GameMap.gold_axe) return 7;
        if (type == GameMap.stone_axe || type == GameMap.copper_axe
                || type == GameMap.iron_axe || type == GameMap.diamond_axe) return 9;

        //镐：木 2、石 3、铁 4、钻 5、金 2
        if (type == GameMap.wooden_pickaxe || type == GameMap.gold_pickaxe) return 2;
        if (type == GameMap.stone_pickaxe || type == GameMap.copper_pickaxe) return 3;
        if (type == GameMap.iron_pickaxe) return 4;
        if (type == GameMap.diamond_pickaxe) return 5;

        //铲：木 2.5、石 3.5、铁 4.5、钻 5.5、金 2.5
        if (type == GameMap.wooden_shovel || type == GameMap.gold_shovel) return 2.5;
        if (type == GameMap.stone_shovel || type == GameMap.copper_shovel) return 3.5;
        if (type == GameMap.iron_shovel) return 4.5;
        if (type == GameMap.diamond_shovel) return 5.5;

        //锄：26.3 里各材质都只有 1（和空手一样）
        if (type == GameMap.wooden_hoe || type == GameMap.stone_hoe
                || type == GameMap.copper_hoe || type == GameMap.iron_hoe
                || type == GameMap.gold_hoe || type == GameMap.diamond_hoe) return 1;

        return 1;
    }

    //亡灵白天戴着头盔不会着火，头盔被太阳慢慢磨坏
    //26.3 的日光判定平均每秒磨 0.4 点耐久，这里按同样的平均速度累计
    private void sunDamageHelmet(Mob m, double seconds) {
        if (m.armorHead == 0) return;

        //旧存档里没有这个字段，第一次晒太阳时补成满耐久
        if (m.armorHeadDurability <= 0) {
            m.armorHeadDurability = GameMap.itemDurability(m.armorHead);
        }

        m.armorHeadSunWear += seconds * 0.4;

        while (m.armorHeadSunWear >= 1 && m.armorHead != 0) {
            m.armorHeadSunWear -= 1;
            m.armorHeadDurability--;

            if (m.armorHeadDurability <= 0) {
                m.armorHead = 0;
                m.armorHeadDurability = 0;
                m.armorHeadSunWear = 0;
            }
        }
    }

    //穿上护甲后按原版公式减伤，身上没有甲就直接返回原伤害
    private double damageAfterMobArmor(Mob m, double damage) {
        double armor = 0;
        double toughness = 0;
        int[] pieces = {m.armorHead, m.armorChest, m.armorLegs, m.armorFeet};

        for (int piece : pieces) {
            if (piece == 0) continue;
            armor += GameMap.armorDefense(piece);
            toughness += GameMap.armorToughness(piece);
        }

        if (armor <= 0) return damage;

        double divisor = 2 + toughness / 4;
        double effective = Math.max(armor / 5, armor - damage / divisor);
        effective = Math.min(20, effective);
        return damage * (1 - effective / 25);
    }

    //砍一只动物
    private void hitMob(Mob m) {
        hitMob(m, m.x, m.y - 1.0);
    }

    private void hitMob(Mob m, double hitX, double hitY) {
        long now = System.currentTimeMillis();

        //冷却按手里武器的原版攻击速度来
        if (now - lastHitTime < attackCooldownMs()) return;
        lastHitTime = now;

        if (m.type == Mob.ENDER_DRAGON && m.dragonPhase == Mob.DRAGON_DYING) return;

        double rawDamage = meleeDamage();

        //原版龙只有头和脖子吃满伤害，身体/尾巴要打四折，还至少保留 1 点
        if (m.type == Mob.ENDER_DRAGON) {
            boolean headOrNeck = false;
            double[][] boxes = MobRenderer.dragonHitBoxes(m);
            for (int i = 0; i < 2; i++) {
                double[] box = boxes[i];
                if (hitX >= box[0] && hitX <= box[2] && hitY >= box[1] && hitY <= box[3]) {
                    headOrNeck = true;
                    break;
                }
            }
            if (!headOrNeck) {
                rawDamage = rawDamage / 4.0 + Math.min(rawDamage, 1.0);
            }
        }

        double dragonDamage = damageAfterMobArmor(m, rawDamage);
        m.health -= dragonDamage;
        m.hurtTime = 5;
        m.fleeTime = 4;

        //原版：坐在祭坛上累计被打掉 25% 最大生命就强制起飞
        if (m.type == Mob.ENDER_DRAGON && (m.dragonPhase == Mob.DRAGON_SITTING_FLAMING
                || m.dragonPhase == Mob.DRAGON_SITTING_SCANNING
                || m.dragonPhase == Mob.DRAGON_SITTING_ATTACKING)) {
            m.dragonSittingDamage += dragonDamage;
            if (m.dragonSittingDamage > m.maxHealth * 0.25) {
                setDragonPhase(m, Mob.DRAGON_TAKEOFF);
            }
        }

        //近战命中扣耐久：剑/锄 1，斧/镐/铲 2，剪刀和空手不扣
        ItemStack meleeWeapon = hotbar[selectedSlot];
        if (meleeWeapon != null) {
            useToolOnce(0, meleeDurabilityCost(meleeWeapon.type));
        }

        //每命中一次攻击：原版 0.1 消耗值
        addExhaustion(0.1);

        //被打退一段：往背离玩家那边推
        //普通攻击的击退比爆炸轻得多，但比刚才稍微大一点
        m.vx = (m.x < playerX ? -1 : 1) * 0.06;
        if (m.vy > -0.1) m.vy = -0.1;

        //挨打之后往反方向跑
        m.walkDir = m.x < playerX ? -1 : 1;
        m.aiTimer = 0.5;

        //中立生物被打：末影人立刻敌视、过 0.5 秒再传送；蜘蛛直接敌视；猪灵附近同类一起
        mobGotAngry(m);

        swinging = true;
        swingTime = 0;

    }

    //被别的生物打中后，暂时盯住那个生物；目标没了就清掉
    private Mob revengeTargetOf(Mob m) {
        if (m.revengeTarget == null) return null;

        if (m.revengeTime <= 0 || m.revengeTarget == m
                || m.revengeTarget.health <= 0 || m.revengeTarget.dying
                || !mobs.contains(m.revengeTarget)) {
            m.revengeTarget = null;
            m.revengeTime = 0;
            return null;
        }

        return m.revengeTarget;
    }

    //中立生物挨打（近战或者箭）都会记仇
    private void mobGotAngry(Mob m) {
        mobGotAngry(m, null);
    }

    private void mobGotAngry(Mob m, Mob attacker) {
        if (attacker != null && attacker != m && attacker.health > 0) {
            m.revengeTarget = attacker;
            m.revengeTime = 30;
        }

        if (m.type == Mob.ENDERMAN) {
            m.angry = true;
            m.tpTimer = 0.5;
        } else if (m.type == Mob.SPIDER) {
            m.angry = true;
        } else if (m.type == Mob.PIGLIN) {
            for (Mob other : mobs) {
                if (other.type == Mob.PIGLIN && Math.abs(other.x - m.x) <= 16) {
                    other.angry = true;
                    if (attacker != null && attacker.health > 0) {
                        other.revengeTarget = attacker;
                        other.revengeTime = 30;
                    }
                }
            }
        } else if (m.type == Mob.ZOMBIFIED_PIGLIN) {
            //原版要挨打后还活着，才会惊动附近的僵尸猪灵；一击打死就传不出去
            if (m.health > 0) {
                for (Mob other : mobs) {
                    if (other.type == Mob.ZOMBIFIED_PIGLIN && Math.abs(other.x - m.x) <= 16) {
                        other.angry = true;
                        if (attacker != null && attacker.health > 0) {
                            other.revengeTarget = attacker;
                            other.revengeTime = 30;
                        }
                    }
                }
            }
        }
    }

    //动物死了掉什么
    private void dropMobLoot(Mob m) {
        //炸死的苦力怕什么都不掉
        if (m.exploded) return;

        //幼年体不掉东西
        if (m.baby) return;

        int x = (int) Math.floor(m.x);
        int y = (int) Math.floor(m.y - 0.3);

        //死的时候身上还在烧，掉的生肉就变熟肉
        boolean cooked = m.burnTime > 0;

        switch (m.type) {
            case Mob.COW:
                dropIf(cooked ? GameMap.COOKED_BEEF : GameMap.BEEF,
                        1 + random.nextInt(3), x, y);                   // 1~3
                dropIf(GameMap.LEATHER, random.nextInt(3), x, y);       // 0~2
                break;

            case Mob.SHEEP:
                dropIf(cooked ? GameMap.COOKED_MUTTON : GameMap.MUTTON,
                        1 + random.nextInt(2), x, y);                   // 1~2
                dropIf(GameMap.WOOL, 1, x, y);
                break;

            case Mob.PIG:
                dropIf(cooked ? GameMap.COOKED_PORKCHOP : GameMap.PORKCHOP,
                        1 + random.nextInt(3), x, y);                   // 1~3
                break;

            case Mob.CHICKEN:
                dropIf(cooked ? GameMap.COOKED_CHICKEN : GameMap.CHICKEN_MEAT,
                        1, x, y);
                dropIf(GameMap.FEATHER, random.nextInt(3), x, y);       // 0~2
                break;

            case Mob.ZOMBIE:
                dropIf(GameMap.ROTTEN_FLESH, random.nextInt(3), x, y);  // 0~2
                //原版是：2.5% 的总概率，命中后再三选一，各约 0.83%
                if (random.nextDouble() < 0.025) {
                    int pick = random.nextInt(3);
                    if (pick == 0) dropIf(GameMap.IRON_INGOT, 1, x, y);
                    else if (pick == 1) dropIf(GameMap.CARROT, 1, x, y);
                    else dropIf(GameMap.POTATO, 1, x, y);
                }
                break;

            case Mob.SKELETON:
                dropIf(GameMap.BONE, random.nextInt(3), x, y);          // 0~2
                dropIf(GameMap.ARROW, random.nextInt(3), x, y);         // 0~2
                break;

            case Mob.CREEPER:
                dropIf(GameMap.GUNPOWDER, random.nextInt(3), x, y);     // 0~2
                break;

            case Mob.SPIDER:
                dropIf(GameMap.STRING, random.nextInt(3), x, y);        // 0~2
                if (random.nextDouble() < 0.33) dropIf(GameMap.SPIDER_EYE, 1, x, y);
                break;

            case Mob.PIGLIN:
                //原版猪灵死亡不掉落任何物品
                break;

            case Mob.ZOMBIFIED_PIGLIN:
                dropIf(GameMap.ROTTEN_FLESH, random.nextInt(2), x, y);       // 0~1，各 50%
                dropIf(GameMap.GOLD_NUGGET, random.nextInt(2), x, y);        // 0~1，各 50%
                if (random.nextDouble() < 0.025) {
                    dropIf(GameMap.GOLD_INGOT, 1, x, y);                     // 2.5%
                }
                break;

            case Mob.ENDERMAN:
                dropIf(GameMap.ENDER_PEARL, random.nextInt(2), x, y);   // 0~1
                break;

            case Mob.WITHER_SKELETON:
                //原版掉落表是 -1~1，等于三分之一出 1 个
                if (random.nextDouble() < 1.0 / 3) dropIf(GameMap.COAL, 1, x, y);
                dropIf(GameMap.BONE, random.nextInt(3), x, y);          // 0~2
                if (random.nextDouble() < 0.025) dropIf(GameMap.WITHER_SKULL, 1, x, y);
                break;

            case Mob.BLAZE:
                dropIf(GameMap.BLAZE_ROD, random.nextInt(2), x, y);     // 0~1
                break;

            case Mob.GHAST:
                dropIf(GameMap.GHAST_TEAR, random.nextInt(2), x, y);    // 0~1
                dropIf(GameMap.GUNPOWDER, random.nextInt(3), x, y);     // 0~2
                break;

            case Mob.SHULKER:
                if (random.nextDouble() < 0.5) dropIf(GameMap.SHULKER_SHELL, 1, x, y);
                break;

            case Mob.WITHER:
                dropIf(GameMap.NETHER_STAR, 1, x, y);
                break;

            case Mob.ENDER_DRAGON:
                //龙蛋在死亡动画结束时放到祭坛顶上，不再额外掉一个
                break;

            default:
                break;
        }

        //手里的武器/工具按原版概率掉落，带随机耐久
        dropMobEquipment(m);
    }

    //怪物死亡时掉装备：手上一件、身上四件，每件独立 8.5%，耐久按原版公式随机
    private void dropMobEquipment(Mob m) {
        dropEquipmentPiece(m, m.heldType);
        dropEquipmentPiece(m, m.armorHead);
        dropEquipmentPiece(m, m.armorChest);
        dropEquipmentPiece(m, m.armorLegs);
        dropEquipmentPiece(m, m.armorFeet);
    }

    private void dropEquipmentPiece(Mob m, int type) {
        if (type == GameMap.AIR) return;
        if (random.nextDouble() >= EQUIPMENT_DROP_CHANCE) return;

        int max = GameMap.itemDurability(type);
        int durability = max;

        if (max > 0) {
            //原版：remaining = random.nextInt(1 + random.nextInt(max(1, maxDamage - 3)))
            durability = random.nextInt(1 + random.nextInt(Math.max(1, max - 3)));
        }

        int x = (int) Math.floor(m.x);
        int y = (int) Math.floor(m.y - 0.3);
        spawnDroppedItem(type, 1, x, y, durability, max > 0);
    }

    //数量为 0 就别生成掉落物了
    private void dropIf(int item, int count, int x, int y) {
        if (count <= 0) return;
        spawnDroppedItem(item, count, x, y);
    }

    //就近找水：左右各扫 8 格，哪边先碰到水就往哪边走；没水返回 0
    private int waterDir(Mob m) {
        int cx = (int) Math.floor(m.x);
        int cy = (int) Math.floor(m.y - 0.3);

        for (int d = 1; d <= 8; d++) {
            if (gameMap.getBlock(cx - d, cy, 0) == GameMap.WATER) return -1;
            if (gameMap.getBlock(cx + d, cy, 0) == GameMap.WATER) return 1;
        }

        return 0;
    }

    //生物泡水时所在的那一格水的 y；不在水里返回 -999
    //从脚下往下找两格，浮到水面时脚下变空气也不会漏判
    private int waterRow(Mob m) {
        int cx = (int) Math.floor(m.x);
        int y0 = (int) Math.floor(m.y - 0.3);

        for (int d = 0; d <= 2; d++) {
            if (gameMap.getBlock(cx, y0 + d, 0) == GameMap.WATER) return y0 + d;
        }

        return -999;
    }

    //在水里找出路：沿水位那一行左右各扫 6 格
    //不是水（空气或方块）就算能上岸，哪边近往哪边；都没有返回 0
    private int findShore(Mob m) {
        int cx = (int) Math.floor(m.x);
        int cy = waterRow(m);

        if (cy == -999) return 0;

        for (int d = 1; d <= 6; d++) {
            if (gameMap.getBlock(cx - d, cy, 0) != GameMap.WATER) return -1;
            if (gameMap.getBlock(cx + d, cy, 0) != GameMap.WATER) return 1;
        }

        return 0;
    }

    //在水里找出路：同一条 y 上左右各扫 6 格

    //末影人挨打后传送：优先闪到玩家身后，不行再落到玩家附近，最后才随机跳
    private boolean teleportEndermanAfterDamage(Mob m) {
        double behindX = playerX + (facingLeft ? 2.5 : -2.5);

        if (teleportEndermanNear(m, behindX, playerY, 3, 2)) return true;
        if (teleportEndermanNear(m, playerX, playerY, 6, 3)) return true;

        return teleportEnderman(m);
    }

    //末影人随机传送：以自己为中心，16 格范围内找个能站的地方
    private boolean teleportEnderman(Mob m) {
        int cx = (int) Math.floor(m.x);
        int cy = (int) Math.floor(m.y);

        for (int i = 0; i < 64; i++) {
            int tx = cx + random.nextInt(33) - 16;
            int ty = cy + random.nextInt(17) - 8;

            if (!isEndermanTeleportSpot(tx, ty)) continue;

            teleportEndermanTo(m, tx, ty);
            return true;
        }

        return false;
    }

    //雨天时头上没有东西挡着，就算淋到雨
    private boolean endermanExposedToRain(Mob m) {
        if (!isRaining()) return false;

        int x = (int) Math.floor(m.x);
        if (x < 0 || x >= mapWidth) return false;

        return endermanSpotExposedToRain(m, x, m.y);
    }

    private boolean endermanSpotExposedToRain(Mob m, int x, double y) {
        int topY = (int) Math.floor(y - m.height());
        return topY <= gameMap.getSurfaceHeight(x);
    }

    //被雨淋或泡水后，试着传送到不淋雨、不在水里的地方
    private boolean teleportEndermanAwayFromWaterOrRain(Mob m) {
        int cx = (int) Math.floor(m.x);
        int cy = (int) Math.floor(m.y);

        for (int i = 0; i < 64; i++) {
            int tx = cx + random.nextInt(65) - 32;
            int ty = cy + random.nextInt(33) - 16;

            if (!isEndermanTeleportSpot(tx, ty)) continue;
            if (isRaining() && endermanSpotExposedToRain(m, tx, ty)) continue;

            //别正好落到玩家身上
            if (Math.abs(tx + 0.5 - playerX) < 1.2
                    && Math.abs(ty - playerY) < 1.5) continue;

            teleportEndermanTo(m, tx, ty);
            return true;
        }

        return false;
    }

    //末影人能不能传送到这一格：脚下有地，身上两格能站，脚下和身上不能有水
    private boolean isEndermanTeleportSpot(int tx, int ty) {
        if (tx < 1 || tx >= mapWidth || ty < 2 || ty >= mapHeigh) return false;

        if (!isSolid(tx, ty)) return false;
        if (isSolid(tx, ty - 1) || isSolid(tx, ty - 2)) return false;

        //别传到水里去，末影人碰水会受伤
        if (isWaterAt(tx, ty) || isWaterAt(tx, ty - 1) || isWaterAt(tx, ty - 2)) return false;

        return true;
    }

    private void teleportEndermanTo(Mob m, int tx, int ty) {
        spawnTeleportParticles(m.x, m.y);
        m.x = tx + 0.5;
        m.y = ty;
        spawnTeleportParticles(m.x, m.y);
        m.vy = 0;
    }

    //传送到指定位置附近，用来追玩家或者朝走路方向闪现
    private boolean teleportEndermanNear(Mob m, double targetX, double targetY,
                                         int radiusX, int radiusY) {
        int cx = (int) Math.floor(targetX);
        int cy = (int) Math.floor(targetY);

        for (int i = 0; i < 64; i++) {
            int tx = cx + random.nextInt(radiusX * 2 + 1) - radiusX;
            int ty = cy + random.nextInt(radiusY * 2 + 1) - radiusY;

            if (!isEndermanTeleportSpot(tx, ty)) continue;

            //别正好落到玩家身上
            if (Math.abs(tx + 0.5 - playerX) < 1.2
                    && Math.abs(ty - playerY) < 1.5) continue;

            teleportEndermanTo(m, tx, ty);
            return true;
        }

        return false;
    }

    //平时走路时有概率朝当前方向闪一段
    private boolean teleportEndermanForward(Mob m, int dir) {
        double targetX = m.x + dir * (4 + random.nextDouble() * 6);
        double targetY = m.y - 2 + random.nextDouble() * 4;
        return teleportEndermanNear(m, targetX, targetY, 3, 2);
    }

    //追杀玩家时有概率直接闪到玩家附近
    private boolean teleportEndermanTowardPlayer(Mob m) {
        return teleportEndermanNear(m, playerX, playerY, 6, 3);
    }

    //末影人传送时的紫色粒子，跟原版 portal 粒子一个样子
    private void spawnTeleportParticles(double x, double y) {
        java.awt.Color[] palette = {
                new java.awt.Color(120, 60, 190),
                new java.awt.Color(160, 80, 220),
                new java.awt.Color(80, 40, 150),
                new java.awt.Color(200, 120, 255)
        };

        for (int i = 0; i < 24; i++) {
            double vx = (Math.random() - 0.5) * 0.03;
            double vy = -0.01 - Math.random() * 0.03;

            Particle p = new Particle(
                    x + (Math.random() - 0.5) * 0.8,
                    y - Math.random() * 2.0,
                    vx, vy,
                    14 + (int) (Math.random() * 10),
                    palette[(int) (Math.random() * palette.length)],
                    4 + (int) (Math.random() * 3));

            p.gravity = false;
            particles.add(p);
        }
    }

    //玩家身上有没有穿着金护具；只有穿在装备栏里的才算，背包和快捷栏拿着不算
    private boolean playerHasGoldArmor() {
        for (ItemStack s : armor) {
            if (s != null && isGoldArmor(s.type)) return true;
        }
        return false;
    }

    private boolean isGoldArmor(int type) {
        return type == GameMap.gold_helmet || type == GameMap.gold_chestplate
                || type == GameMap.gold_leggings || type == GameMap.gold_boots;
    }

    //鼠标底下有没有火球
    private Fireball fireballAt(double worldX, double worldY) {
        for (Fireball f : fireballs) {
            if (Math.abs(f.x - worldX) < 0.6 && Math.abs(f.y - worldY) < 0.6) {
                return f;
            }
        }

        return null;
    }

    //把火球打回去：方向取「玩家头部 → 被打中的位置」这条线
    private void deflectFireball(Fireball f) {
        double headY = playerY - 1.8;      // 头部大概在这个高度

        double dx = f.x - playerX;
        double dy = f.y - headY;
        double len = Math.sqrt(dx * dx + dy * dy);

        if (len < 0.001) return;

        double speed = 0.30;

        f.vx = dx / len * speed;
        f.vy = dy / len * speed;

        //反弹之后飞得更久，免得半路消失
        f.life = Math.max(f.life, 300);

        f.deflected = true;
    }

    //鼠标底下有没有动物
    private Mob mobAt(double worldX, double worldY) {
        for (Mob m : mobs) {
            if (m.health <= 0) continue;

            //末影龙是长条形的，头、脖、身、尾各有一个独立判定箱
            if (m.type == Mob.ENDER_DRAGON) {
                for (double[] b : MobRenderer.dragonHitBoxes(m)) {
                    if (worldX >= b[0] && worldX <= b[2]
                            && worldY >= b[1] && worldY <= b[3]) {
                        return m;
                    }
                }
                continue;
            }

            if (worldX < m.x - m.width() / 2 || worldX > m.x + m.width() / 2) continue;
            if (worldY < m.y - m.height() || worldY > m.y) continue;

            return m;
        }

        return null;
    }

    //火焰盖在人物身上：后层压暗上挑、前层亮，底边对齐脚
    private void drawFireOverlay(java.awt.Graphics g, int pixelX, int pixelY,
                                 int playerWidth, int playerHeight) {
        java.awt.image.BufferedImage[] frames = Textures.FIRE_FRAMES_A;

        if (frames == null || frames.length == 0) return;

        int frame = ((int) fireFrame) % frames.length;
        java.awt.image.BufferedImage fire = frames[frame];

        if (fire == null) return;

        int w = playerWidth + blockSize / 3;
        int h = playerHeight;
        int x = pixelX + (playerWidth - w) / 2;
        int y = pixelY + playerHeight - h;

        Graphics2D g2 = (Graphics2D) g.create();

        //后层：暗一点、往上挑一截
        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.55f));
        g2.drawImage(fire, x, y - h / 6, w, h + h / 6, null);

        //前层：贴着脚，亮一些
        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.9f));
        g2.drawImage(fire, x, y, w, h, null);

        g2.dispose();
    }

    //把手上这格东西朝鼠标方向扔出去
    private void throwSelected(boolean wholeStack) {
        ItemStack held = hotbar[selectedSlot];

        if (held == null || held.count <= 0) return;

        int throwCount = wholeStack ? held.count : 1;

        spawnThrownItem(held.type, throwCount, held.durability,
                GameMap.itemDurability(held.type) > 0);

        held.count -= throwCount;
        if (held.count <= 0) hotbar[selectedSlot] = null;

        swinging = true;
        swingTime = 0;
    }

    //把手里拖着的那一堆扔出去，背包界面用
    private void throwCursorStack() {
        if (cursorStack == null) return;

        spawnThrownItem(cursorStack.type, cursorStack.count, cursorStack.durability,
                GameMap.itemDurability(cursorStack.type) > 0);
        cursorStack = null;
    }

    //按玩家指向算出方向，生成一个带初速度的掉落物
    private void spawnThrownItem(int type, int count, int durability, boolean durabilitySet) {
        double worldMouseX = cameraX + mouseX / (double) blockSize;
        double worldMouseY = cameraY + mouseY / (double) blockSize;

        double dx = worldMouseX - (playerX + 0.25);
        double dy = worldMouseY - (playerY - 1.0);

        double len = Math.sqrt(dx * dx + dy * dy);

        if (len < 0.01) {
            dx = facingLeft ? -1 : 1;
            dy = 0;
            len = 1;
        }

        double speed = 0.18;

        DroppedItem item = new DroppedItem(playerX + 0.25, playerY - 1.2, type, count);
        item.pickupDelay = 30;
        item.durability = durability;
        item.durabilitySet = durabilitySet;
        item.velocityX = dx / len * speed;
        item.velocityY = dy / len * speed - 0.05;

        drops.add(item);
    }

    //把玩家放到出生点那一列的地表上
    private void setSpawnOnGround() {
        int spawnX = mapWidth / 2;
        if (gameMap.isNether() && gameMap.getNetherSpawnX() >= 0) {
            spawnX = gameMap.getNetherSpawnX();
            playerX = spawnX + 0.5;
        } else if (gameMap.isEnd() && gameMap.getEndSpawnX() >= 0) {
            spawnX = gameMap.getEndSpawnX();
            playerX = spawnX + 0.5;
        } else {
            playerX = spawnX;
        }
        playerY = gameMap.getSurfaceHeight(spawnX);
        velocityY = 0;
        fallPeakY = playerY;

        //镜头下一帧直接对上去，别从左上角飞过来
        cameraSnapped = false;
    }

    //往背包里塞，塞不下的把剩下的返回，一个都塞不下就返回原数
    private int addItemToInventory(int type, int count) {
        return addItemToInventory(type, count, 0, false);
    }

    private int addItemToInventory(int type, int count, int durability, boolean durabilitySet) {
        if (type == GameMap.AIR || count <= 0) return 0;

        //先堆到已有的那一堆，工具和弓弩不叠
        if (isStackable(type)) {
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
        if (isStackable(type)) {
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

            int put = Math.min(maxStack(type), count);
            ItemStack stack = new ItemStack(type, put);
            if (durabilitySet && put == 1) stack.durability = durability;
            hotbar[i] = stack;
            count -= put;
        }

        for (int i = 0; i < 27 && count > 0; i++) {
            if (storage[i] != null) continue;

            int put = Math.min(maxStack(type), count);
            ItemStack stack = new ItemStack(type, put);
            if (durabilitySet && put == 1) stack.durability = durability;
            storage[i] = stack;
            count -= put;
        }

        return count;
    }

    private void addItemToInventory(int type) {
        addItemToInventory(type, 1);
    }

    //拾取物品时：副手已经拿着同类物品就优先往里堆；副手空着不往里塞
    private int addPickedUpItem(int type, int count, int durability, boolean durabilitySet) {
        if (offhand != null && offhand.type == type && isStackable(type)) {
            int room = maxStack(type) - offhand.count;
            if (room > 0) {
                int put = Math.min(room, count);
                offhand.count += put;
                count -= put;
            }
        }

        if (count <= 0) return 0;
        return addItemToInventory(type, count, durability, durabilitySet);
    }

    //挡人的方块，水是能走进去的
    private boolean isSolid(int gridX, int gridY) {
        return isSolidAt(gridX, gridY, 0);
    }

    //末影人式瞬移：把龙蛋挪到附近某个完整方块上面
    private boolean teleportDragonEgg(int x, int y, int layer) {
        //瞬移落点统一挑第 0 层的完整方块，玩家不用切层就能继续处理
        int destinationLayer = 0;

        for (int attempt = 0; attempt < 96; attempt++) {
            int tx = x + random.nextInt(33) - 16;
            int ty = y + random.nextInt(17) - 8;

            if (tx == x && ty == y) continue;
            if (!isValidGrid(tx, ty) || ty + 1 >= mapHeigh) continue;
            if (gameMap.getBlock(tx, ty, destinationLayer) != GameMap.AIR) continue;
            if (!isFullBlockForDragonEgg(tx, ty + 1, destinationLayer)) continue;
            if (playerOccupiesCell(tx, ty)) continue;

            spawnTeleportParticles(x + 0.5, y + 0.5);
            gameMap.setBlock(x, y, layer, GameMap.AIR);
            gameMap.setBlock(tx, ty, destinationLayer, GameMap.DRAGON_EGG);
            spawnTeleportParticles(tx + 0.5, ty + 0.5);
            return true;
        }
        return false;
    }

    //龙蛋只把完整方块当落脚点；半砖、楼梯、活板门、栅栏、床、火把都不算
    private boolean isFullBlockForDragonEgg(int gridX, int gridY, int layer) {
        if (!isValidGrid(gridX, gridY)) return false;
        int block = gameMap.getBlock(gridX, gridY, layer);
        if (!isSolidAt(gridX, gridY, layer)) return false;

        if (GameMap.isStairsBlock(block) || GameMap.isTrapdoorBlock(block)) return false;
        if (GameMap.isSlabBlock(block)
                && gameMap.getSlabState(gridX, gridY, layer) != GameMap.SLAB_DOUBLE) return false;
        if (block == GameMap.IRON_BARS || GameMap.isFenceOrWallBlock(block)
                || GameMap.isDoorBlock(block)
                || block == GameMap.WHITE_CARPET
                || block == GameMap.RED_BED || block == GameMap.RED_BED_HEAD
                || block == GameMap.DRAGON_EGG) return false;
        return true;
    }

    //某一层的这格算不算挡住（水、岩浆、火、植物都能穿过去）
    private boolean isSolidAt(int gridX, int gridY, int layer) {
        int block = gameMap.getBlock(gridX, gridY, layer);

        //打开的活板门和门没有碰撞；按钮、拉杆、压力板、梯子也不挡路
        if (GameMap.isTrapdoorBlock(block) && gameMap.isTrapdoorOpen(gridX, gridY, layer)) return false;
        if (GameMap.isDoorBlock(block)) return !gameMap.isDoorOpen(gridX, gridY, layer);
        if (block == GameMap.LADDER || GameMap.isButtonBlock(block)
                || GameMap.isPressurePlateBlock(block) || block == GameMap.LEVER) return false;

        return block != GameMap.AIR && block != GameMap.WATER && block != GameMap.LAVA
                && block != GameMap.TORCH
                && block != GameMap.WHITE_CARPET
                && block != GameMap.FIRE
                && block != GameMap.SOUL_FIRE
                && block != GameMap.NETHER_PORTAL
                && block != GameMap.END_CRYSTAL
                && block != GameMap.SAPLING_BLOCK && block != GameMap.BIRCH_SAPLING_BLOCK
                && !BlockRenderer.isCrop(block)
                && !BlockRenderer.isPlant(block);
    }

    //某一格是不是水
    private boolean isWaterAt(int gridX, int gridY) {
        return gameMap.getBlock(gridX, gridY, 0) == GameMap.WATER;
    }

    //脚下那格是不是水；按脚判，人才浮得满，不然半身就卡住
    private boolean isInWater() {
        int x1 = (int) Math.floor(playerX);
        int x2 = (int) Math.floor(playerX + 0.49);
        int feet = (int) Math.floor(playerY);
        int slightlyLower = (int) Math.floor(playerY - 0.2);

        //脚所在格和脚下半格都算；1 格深的水里站着也能继续往上浮
        return gameMap.getBlock(x1, feet, 0) == GameMap.WATER
                || gameMap.getBlock(x2, feet, 0) == GameMap.WATER
                || gameMap.getBlock(x1, slightlyLower, 0) == GameMap.WATER
                || gameMap.getBlock(x2, slightlyLower, 0) == GameMap.WATER;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        //生物/玩家的贴图光照也跟着维度走；末地用原版的 0.25 环境光
        MobRenderer.setEndAmbient(gameMap.isEnd());

        int gridX = getGridX(mouseX);
        int gridY = getGridY(mouseY);

        int startX = (int) Math.max(0, cameraX);
        int endX = Math.min(mapWidth, (int) (cameraX + getWidth() / (double) blockSize + 1));
        int startY = (int) Math.max(0, cameraY);
        int endY = Math.min(mapHeigh, (int) (cameraY + getHeight() / (double) blockSize + 1));

        //天空颜色按当前昼夜混合
        double night = nightFactor();
        int skyR = (int) Math.round(SKY_BLUE.getRed() + (SKY_NIGHT.getRed() - SKY_BLUE.getRed()) * night);
        int skyG = (int) Math.round(SKY_BLUE.getGreen() + (SKY_NIGHT.getGreen() - SKY_BLUE.getGreen()) * night);
        int skyB = (int) Math.round(SKY_BLUE.getBlue() + (SKY_NIGHT.getBlue() - SKY_BLUE.getBlue()) * night);

        //雨天/雷雨天天空随过渡慢慢压暗、变灰；到了晚上不叠加，只保留夜晚本身的暗度
        double daylight = 1.0 - night;
        if (weatherIntensity > 0 && daylight > 0) {
            double i = Math.min(2.0, weatherIntensity);
            double factor = i <= 1.0
                    ? 1.0 - 0.18 * i
                    : 0.82 - 0.27 * (i - 1.0);
            double f = 1.0 - (1.0 - factor) * daylight;
            skyR = (int) Math.round(skyR * f);
            skyG = (int) Math.round(skyG * f);
            skyB = (int) Math.round(skyB * f);

            int gray = (skyR + skyG + skyB) / 3;
            double grayMix = 0.18 * daylight * Math.min(1.0, i);
            skyR = (int) Math.round(skyR * (1.0 - grayMix) + gray * grayMix);
            skyG = (int) Math.round(skyG * (1.0 - grayMix) + gray * grayMix);
            skyB = (int) Math.round(skyB * (1.0 - grayMix) + gray * grayMix);
        }

        //下界没有天空，空出来的地方是暗红远景
        if (gameMap.isNether()) {
            skyR = 33;
            skyG = 8;
            skyB = 8;
        }
        //末地固定时间、没有天光；空背景用原版雾色
        if (gameMap.isEnd()) {
            skyR = END_FOG.getRed();
            skyG = END_FOG.getGreen();
            skyB = END_FOG.getBlue();
        }

        g.setColor(new Color(skyR, skyG, skyB));
        g.fillRect(0, 0, getWidth(), getHeight());

        BlockRenderer renderer = new BlockRenderer(gameMap, blockSize, cameraX, cameraY,
                currentLayer, hideHighlight);
        renderer.setChestStates(chests);

        int[] layerOrder = GameMap.INNER_LAYER_ORDER_NEAR_TO_FAR;

        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                //先从近处往外找，碰到不透明的就停，后面的都被挡住了
                int from = -1;
                for (int i = 0; i < layerOrder.length; i++) {
                    int layer = layerOrder[i];
                    int block = gameMap.getBlock(x, y, layer);
                    if (block == GameMap.AIR) continue;

                    from = i;
                    if (!BlockRenderer.isSeeThrough(block)) break;
                }
                if (from < 0) continue;

                //再从远往近画，叶子的镂空才透得出后面那层
                for (int i = from; i >= 0; i--) {
                    int layer = layerOrder[i];
                    int block = gameMap.getBlock(x, y, layer);
                    if (block == GameMap.AIR) continue;

                    //玩家同层的火和花草作物留到玩家后面再画
                    if (layer == 0 && isPlayerLayerForeground(block)) continue;

                    renderer.draw(g, x, y, layer, block, i == from);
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

        //点燃的 TNT：和沙子一样在下落，引信期间间歇闪白
        for (PrimedTnt t : primedTnts) {
            int tntX = (int) ((t.x - cameraX) * blockSize);
            int tntY = (int) ((t.y - cameraY) * blockSize);

            java.awt.image.BufferedImage[] tnt = Textures.BLOCK_IMAGES.get(GameMap.TNT);
            if (tnt != null && t.layer >= 0 && t.layer < tnt.length && tnt[t.layer] != null) {
                g.drawImage(tnt[t.layer], tntX, tntY, blockSize, blockSize, null);
            }

            if (t.age % 0.85 < 0.15) {
                g.setColor(new Color(255, 255, 255, 165));
                g.fillRect(tntX, tntY, blockSize, blockSize);
            }
        }

        //下坠中的沙子砂砾，画在方块上面
        for (FallingSand s : fallingSands) {
            int sandX = (int) ((s.x - cameraX) * blockSize);
            int sandY = (int) ((s.y - cameraY) * blockSize);

            java.awt.image.BufferedImage[] sand = Textures.BLOCK_IMAGES.get(s.type);
            if (sand != null && s.layer >= 0 && s.layer < sand.length && sand[s.layer] != null) {
                g.drawImage(sand[s.layer], sandX, sandY, blockSize, blockSize, null);
            }
        }

        //火球：橘色核心 + 外圈光晕
        for (Fireball f : fireballs) {
            int fx = (int) ((f.x - cameraX) * blockSize);
            int fy = (int) ((f.y - cameraY) * blockSize);
            int r = f.big ? blockSize / 3 : blockSize / 5;

            if (f.dragon) {
                g.setColor(new java.awt.Color(170, 80, 235, 190));
                g.fillOval(fx - r, fy - r, r * 2, r * 2);

                g.setColor(new java.awt.Color(245, 190, 255));
                g.fillOval(fx - r / 2, fy - r / 2, r, r);
            } else {
                g.setColor(new java.awt.Color(255, 140, 40, 170));
                g.fillOval(fx - r, fy - r, r * 2, r * 2);

                g.setColor(new java.awt.Color(255, 220, 120));
                g.fillOval(fx - r / 2, fy - r / 2, r, r);
            }
        }

        drawDragonBreathClouds(g);

        //箭：按飞行方向转着画
        for (Arrow a : arrows) {
            int ax = (int) ((a.x - cameraX) * blockSize);
            int ay = (int) ((a.y - cameraY) * blockSize);

            java.awt.image.BufferedImage img = Textures.ITEM_IMAGES.get(
                    a.spectral ? GameMap.SPECTRAL_ARROW : GameMap.ARROW);
            if (img == null) continue;

            //箭的贴图本身是斜的，补 45 度才和飞行方向一致
            double ang = Math.toDegrees(Math.atan2(a.vy, a.vx)) + 45;
            int size = blockSize * 2 / 3;

            java.awt.Graphics2D ag = (java.awt.Graphics2D) g.create();
            ag.rotate(Math.toRadians(ang), ax, ay);
            ag.drawImage(img, ax - size / 2, ay - size / 2, size, size, null);
            ag.dispose();
        }

        //飞行中的末影珍珠
        for (EnderPearl p : enderPearls) {
            int px = (int) ((p.x - cameraX) * blockSize);
            int py = (int) ((p.y - cameraY) * blockSize);

            java.awt.image.BufferedImage img = Textures.ITEM_IMAGES.get(GameMap.ENDER_PEARL);
            if (img == null) continue;

            int size = blockSize * 2 / 3;
            g.drawImage(img, px - size / 2, py - size / 2, size, size, null);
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

        //死亡光束画在玩家和龙后面，龙身上的空洞能透出光
        drawDragonDeathRays(g);

        //玩家：站着看正面，走起来看侧面
        int pixelX = (int) ((playerX - cameraX) * blockSize);
        int pixelY = (int) ((playerY - cameraY - 1.9) * blockSize);

        //只有真按键在游才算动，自己慢慢下沉不算
        boolean moving = left || right || (inWaterState && upHeld);
        //手上拿着的东西，画在图里
        ItemStack heldItem = hotbar[selectedSlot];
        int heldType = (heldItem == null) ? GameMap.AIR : heldItem.type;
        int offhandType = (offhand == null) ? GameMap.AIR : offhand.type;
        int armorHead = armorType(0);
        int armorChest = armorType(1);
        int armorLegs = armorType(2);
        int armorFeet = armorType(3);

        //挥动角度：正弦起落，左右镜像
        double armPose = 0;

        if (swinging) {
            double dir = facingLeft ? 1 : -1;
            armPose = Math.sin(swingTime * Math.PI) * 55 * dir;
        }

        //拉弓、弩上弦或者刚发射时，侧身并举手瞄准
        boolean aimPose = bowAiming || crossbowLoading || crossbowKick > 0;
        boolean sideView = moving || swinging || aimPose || shielding;

        //当前该画谁的瞄准状态：弓和弩各自的角度、进度
        double aimArm = bowAiming ? bowArm : crossbowArm;
        double aimArrow = bowAiming ? bowArrow : crossbowArrow;
        double aimPull = bowAiming ? bowPull : (crossbowLoading ? crossbowPull : 0);

        //玩家受击或倒下时同样把贴图染红，亮度按自己身上那格的光照来
        MobRenderer.setHurtTint(playerHurtTint > 0 || (dead && !playerDeathGone));
        MobRenderer.setLightLevel(gameMap.getLight(
                (int) Math.floor(playerX), (int) Math.floor(playerY - 0.9)));

        //手里的弩有没有上过膛，决定画哪张贴图
        PlayerRenderer.setCrossbowLoaded(
                (heldItem != null && heldItem.type == GameMap.CROSSBOW && heldItem.loaded)
                        || (offhand != null && offhand.type == GameMap.CROSSBOW && offhand.loaded));

        if (!dead || !playerDeathGone) {
            Graphics gPlayer = g;
            Graphics2D playerGraphics = null;

            if (dead) {
                double t = Math.min(1.0, playerDeathTime / PLAYER_DEATH_FALL_TIME);
                double angle = t * 90.0 * (playerDeathFallsLeft ? -1 : 1);

                playerGraphics = (Graphics2D) g.create();
                playerGraphics.rotate(Math.toRadians(angle),
                        pixelX + playerWidth / 2.0, pixelY + playerHeight);
                gPlayer = playerGraphics;
            }

            PlayerRenderer.draw(gPlayer, pixelX, pixelY, playerWidth, playerHeight,
                    sideView, facingLeft, moving, walkPhase, sprinting && !inWaterState,
                    heldType, armPose, sneaking,
                    aimPose, aimArm, aimArrow, aimPull,
                    offhandType, armorHead, armorChest, armorLegs, armorFeet, shielding);

            if (playerGraphics != null) playerGraphics.dispose();
        }

        PlayerRenderer.setCrossbowLoaded(false);

        MobRenderer.setHurtTint(false);

        //动物画在方块和掉落物上面、玩家下面
        for (Mob m : mobs) {
            int mobX = (int) ((m.x - cameraX) * blockSize);
            int mobY = (int) ((m.y - cameraY) * blockSize);

            //亮度按生物身子中间那格的光照来
            MobRenderer.setLightLevel(gameMap.getLight(
                    (int) Math.floor(m.x), (int) Math.floor(m.y - m.height() / 2)));

            Graphics gMob = g;
            Graphics2D mobGraphics = null;

            if (m.dying) {
                double t = Math.min(1.0, m.deathTime / MOB_DEATH_FALL_TIME);
                double angle = t * 90.0 * (m.deathFallsLeft ? -1 : 1);

                mobGraphics = (Graphics2D) g.create();
                mobGraphics.rotate(Math.toRadians(angle), mobX, mobY);
                gMob = mobGraphics;
            }

            MobRenderer.draw(gMob, m, mobX, mobY, blockSize);

            if (mobGraphics != null) mobGraphics.dispose();

            //死亡动画中的生物不再画身上的火
            if (!m.dying) {
                //烈焰人蓄力时周身着火，跟玩家身上着火一个效果
                boolean blazeBurning = m.type == Mob.BLAZE && m.shootStage > 0;

                //别的生物着火也显示火焰：白天晒着的僵尸、掉进岩浆的怪都算
                boolean mobBurning = m.burnTime > 0;

                if (blazeBurning || mobBurning) {
                    int bw = (int) (m.width() * blockSize);
                    int bh = (int) (m.height() * blockSize);
                    drawFireOverlay(g, mobX - bw / 2, mobY - bh, bw, bh);
                }
            }
        }

        drawDragonCrystalBeams(g);

        //光灵箭的发光描边：亮黄、实色，和层级用的半透明纯黄区分开
        Color spectralGlow = new Color(255, 250, 70, 255);
        for (Mob m : mobs) {
            if (m.glowingTime > 0) {
                drawMobOutline(g, m, spectralGlow);
            }
        }

        //身上着火了：前后各糊一层火苗
        if (!dead && burnSeconds > 0) {
            drawFireOverlay(g, pixelX, pixelY, playerWidth, playerHeight);
        }

        //和玩家同一层的火、花草、作物最后补画，盖在玩家和生物身上
        for (int fx = startX; fx < endX; fx++) {
            for (int fy = startY; fy < endY; fy++) {
                int block = gameMap.getBlock(fx, fy, 0);
                if (block == GameMap.AIR || !isPlayerLayerForeground(block)) continue;

                renderer.draw(g, fx, fy, 0, block, true);
            }
        }

        //水补画在人后面，泡进去才像是被水包住
        BlockRenderer waterRenderer = new BlockRenderer(gameMap, blockSize, cameraX, cameraY,
                currentLayer, hideHighlight, true);
        waterRenderer.setChestStates(chests);

        for (int wx = startX; wx < endX; wx++) {
            for (int wy = startY; wy < endY; wy++) {
                for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
                    int fluid = gameMap.getBlock(wx, wy, layer);

                    //水和岩浆都补画在玩家之后
                    if (fluid == GameMap.WATER || fluid == GameMap.LAVA) {
                        waterRenderer.draw(g, wx, wy, layer, fluid, true);
                    }
                }
            }
        }

        //粒子画在最上面一层，盖住玩家和生物
        for (Particle p : particles) {
            int px = (int) ((p.x - cameraX) * blockSize);
            int py = (int) ((p.y - cameraY) * blockSize);

            //快没了的粒子淡出
            int alpha = 255 * p.life / Math.max(1, p.maxLife);
            if (alpha > 255) alpha = 255;

            g.setColor(new java.awt.Color(p.color.getRed(), p.color.getGreen(),
                    p.color.getBlue(), alpha));

            if (p.image != null) {
                g.drawImage(p.image, px, py, p.size, p.size, null);
            } else if (p.snowflake) {
                drawSnowflakeParticle(g, px, py, p.size);
            } else if (p.star) {
                //四棱星：一横一竖拼个十字
                int arm = Math.max(1, p.size / 3);

                g.fillRect(px - p.size / 2, py - arm / 2, p.size, Math.max(1, arm));
                g.fillRect(px - arm / 2, py - p.size / 2, Math.max(1, arm), p.size);
            } else {
                g.fillRect(px, py, p.size, p.size);
            }
        }

        //雨滴和闪电画在里面的四层上；最外那层不落雨，也会盖住它们
        drawRain(g);
        drawLightning(g);

        //最外边那层最后画，盖在玩家和生物上面
        boolean coveredByOuter = isOuterLayerCoveringPlayer();

        if (coveredByOuter) {
            //玩家走进被遮住的区域，整层变半透明。
            //先把这一层按正常明暗完整画到离屏图层，再统一乘 0.45；
            //不能直接带 0.45 逐笔画，否则压暗的黑色会先和背景混合，明暗被冲淡。
            BufferedImage outerLayer = new BufferedImage(getWidth(), getHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D lg = outerLayer.createGraphics();
            for (int x = startX; x < endX; x++) {
                for (int y = startY; y < endY; y++) {
                    int block = gameMap.getBlock(x, y, GameMap.OUTER_LAYER);
                    if (block == GameMap.AIR) continue;
                    renderer.draw(lg, x, y, GameMap.OUTER_LAYER, block, true);
                }
            }
            lg.dispose();

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            g2.drawImage(outerLayer, 0, 0, null);
            g2.dispose();
        } else {
            for (int x = startX; x < endX; x++) {
                for (int y = startY; y < endY; y++) {
                    int block = gameMap.getBlock(x, y, GameMap.OUTER_LAYER);
                    if (block == GameMap.AIR) continue;
                    renderer.draw(g, x, y, GameMap.OUTER_LAYER, block, true);
                }
            }
        }

        drawPermanentHighlights(g, startX, endX, startY, endY);

        if (!dead && isValidGrid(gridX, gridY)) {
            boolean reachable = isWithinReach(gridX, gridY);

            if (!reachable) {
                g.setColor(Color.RED);              //够不着
            } else if (hasBlockBelow(gridX, gridY, currentLayer)) {
                g.setColor(Color.red);              //被下层挡住
            } else {
                g.setColor(targetHighlightColor(currentLayer));
            }

            //和方块渲染共用同一套屏幕坐标取整，避免小数摄像机下偏一像素
            int screenX = gridX * blockSize - (int) (cameraX * blockSize);
            int screenY = gridY * blockSize - (int) (cameraY * blockSize);
            g.drawRect(screenX, screenY, blockSize, blockSize);

            //够不着的时候再打个叉，和“被挡住”区分开
            if (!reachable) {
                g.drawLine(screenX, screenY, screenX + blockSize, screenY + blockSize);
                g.drawLine(screenX + blockSize, screenY, screenX, screenY + blockSize);
            }

            //手里拿着方块时，先在光标格画一个半透明的放置虚影
            drawPlacementPreview(g);

            //光标真正指着的方块或生物轮廓，平时就描出来
            drawTargetOutline(g);

            //鼠标指着动物时画个剑标，表示攻击冷却
            drawAttackIndicator(g);

            //夜里整体压暗一层（HUD 之前，别把界面也压了）
            double darkNight = nightFactor();
            if (darkNight > 0) {
                g.setColor(new java.awt.Color(0, 0, 0, (int) Math.round(110 * darkNight)));
                g.fillRect(0, 0, getWidth(), getHeight());
            }

            //下界传送门的紫色读条遮罩（在 HUD 下面，不挡状态栏）
            drawNetherPortalOverlay(g);

            drawDragonBossBar(g);

            HudRenderer.draw(g, getWidth(), getHeight(),
                hp, maxHp, hg, maxHg, am, maxAm,
                saturation, hurtFlash, foodFlash, hasHungerEffect(),
                hotbar, selectedSlot, offhand,
                headUnderwater() || air < MAX_AIR, air, airBurstIndex);
        }

        if (!inventoryOpen && !tableOpen && !furnaceOpen && !chestOpen && !paused && !dead) {
            drawStatusEffectHud(g);
        }

        drawHotbarName(g);
        drawActionMessage(g);

        if (inventoryOpen || tableOpen) drawInventory(g);
        if (furnaceOpen) drawFurnacePanel(g);
        if (chestOpen) drawChestPanel(g);
        if (inventoryOpen || tableOpen || furnaceOpen || chestOpen) drawHoveredItemName(g);
        if (paused) drawPauseMenu(g);
        if (dead && playerDeathGone) drawDeathScreen(g);

        //中键打开的调试信息，默认不显示
        if (debugInfoVisible) drawDebugInfo(g);
    }

    private void drawDebugInfo(Graphics g) {
        int totalMinutes = (int) Math.floor(worldTime * 24.0 * 60.0 + 6.0 * 60.0);
        totalMinutes = ((totalMinutes % (24 * 60)) + 24 * 60) % (24 * 60);
        int hour = totalMinutes / 60;
        int minute = totalMinutes % 60;

        int light = gameMap.getLight((int) Math.floor(playerX),
                (int) Math.floor(playerY - 0.5));

        String weatherText;
        if (weather == WEATHER_THUNDER) weatherText = "雷雨";
        else if (weather == WEATHER_RAIN) weatherText = "雨";
        else weatherText = "晴";

        double cursorX = cameraX + mouseX / (double) blockSize;
        double cursorY = cameraY + mouseY / (double) blockSize;

        String[] lines = {
                String.format(java.util.Locale.ROOT, "时间 %02d:%02d  游戏日 %d",
                        hour, minute, gameDay),
                String.format(java.util.Locale.ROOT, "玩家 %.1f, %.1f", playerX, playerY),
                String.format(java.util.Locale.ROOT, "光标 %.1f, %.1f", cursorX, cursorY),
                "光照 " + light + "  天气 " + weatherText,
                "帧率 " + fps + " FPS"
        };

        g.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        g.setColor(new Color(255, 255, 255, 191));

        int y = 18;
        for (String line : lines) {
            g.drawString(line, 10, y);
            y += 16;
        }
    }

    //快捷栏名字：切换后停 1.5 秒，再渐隐
    private void updateHotbarName(double deltaTime) {
        double seconds = deltaTime * 0.016;

        if (hotbarNameHold > 0) {
            hotbarNameHold = Math.max(0, hotbarNameHold - seconds);
        } else if (hotbarNameFade > 0) {
            hotbarNameFade = Math.max(0, hotbarNameFade - seconds);
        }

        if (selectedSlot == lastSelectedSlot) return;

        lastSelectedSlot = selectedSlot;

        if (dead || inventoryOpen || tableOpen || furnaceOpen || chestOpen || paused) {
            hotbarName = null;
            hotbarNameHold = 0;
            hotbarNameFade = 0;
            return;
        }

        ItemStack stack = hotbar[selectedSlot];

        if (stack == null || stack.type == GameMap.AIR) {
            hotbarName = null;
            hotbarNameHold = 0;
            hotbarNameFade = 0;
        } else {
            hotbarName = ItemNames.of(stack.type);
            hotbarNameHold = HOTBAR_NAME_HOLD_SECONDS;
            hotbarNameFade = HOTBAR_NAME_FADE_SECONDS;
        }
    }

    //打开中的箱子（含大箱子两半）慢慢掀盖，关掉界面再慢慢合上
    private void updateChestAnimations(double deltaTime) {
        double seconds = deltaTime * 0.016;
        float step = (float) Math.min(1.0, seconds * 11.0);

        long leftKey = chestOpen ? chestKey(chestLeftX, chestLeftY, chestLayer) : Long.MIN_VALUE;
        long rightKey = chestOpen && chestDouble
                ? chestKey(chestRightX, chestRightY, chestLayer) : Long.MIN_VALUE;

        for (java.util.Map.Entry<Long, ChestState> entry : chests.entrySet()) {
            boolean open = entry.getKey() == leftKey || entry.getKey() == rightKey;
            float target = open ? 1f : 0f;
            ChestState state = entry.getValue();

            state.lidOpen += (target - state.lidOpen) * step;

            //别在 0 附近无限逼近，差不多就收住
            if (Math.abs(target - state.lidOpen) < 0.002f) {
                state.lidOpen = target;
            }
        }
    }

    private void drawHotbarName(Graphics g) {
        if (hotbarName == null || dead || paused
                || inventoryOpen || tableOpen || furnaceOpen || chestOpen) return;

        double alpha;
        if (hotbarNameHold > 0) alpha = 1;
        else if (hotbarNameFade > 0) alpha = hotbarNameFade / HOTBAR_NAME_FADE_SECONDS;
        else return;

        Dimension size = namePanelSize(g, hotbarName);
        int x = (getWidth() - size.width) / 2;
        int y = getHeight() - 124;
        drawNamePanel(g, hotbarName, x, y, (float) alpha);
    }

    private void showActionMessage(String message, double seconds) {
        actionMessage = message;
        actionMessageTime = Math.max(0, seconds);
    }

    private void updateActionMessage(double deltaTime) {
        if (actionMessageTime > 0) {
            actionMessageTime -= deltaTime * 0.016;
            if (actionMessageTime <= 0) actionMessageTime = 0;
        }
    }

    private void drawActionMessage(Graphics g) {
        if (actionMessageTime <= 0 || actionMessage == null || actionMessage.isEmpty()) return;

        int centerX = getWidth() / 2;
        int y = getHeight() - 152;

        g.setFont(new Font("微软雅黑", Font.BOLD, 18));
        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(actionMessage);

        g.setColor(new Color(0, 0, 0, 160));
        g.fillRoundRect(centerX - textW / 2 - 14, y - 22, textW + 28, 34, 8, 8);
        g.setColor(new Color(255, 255, 255, 235));
        g.drawString(actionMessage, centerX - textW / 2, y);
    }

    //右上角的饥饿效果小图标，打开背包时会换成背包右边的效果列表
    private void drawStatusEffectHud(Graphics g) {
        int size = 22;
        int x = getWidth() - size - 14;
        int y = 14;

        if (hasHungerEffect() && Textures.HUNGER_EFFECT_ICON != null) {
            drawStatusIcon(g, Textures.HUNGER_EFFECT_ICON, x, y, size);
            y += size + 6;
        }

        if (hasFireResistance() && Textures.FIRE_RESISTANCE_ICON != null) {
            drawStatusIcon(g, Textures.FIRE_RESISTANCE_ICON, x, y, size);
        }
    }

    private void drawStatusIcon(Graphics g, BufferedImage icon, int x, int y, int size) {
        g.setColor(new Color(0, 0, 0, 130));
        g.fillRoundRect(x - 3, y - 3, size + 6, size + 6, 5, 5);
        g.setColor(new Color(95, 95, 105, 180));
        g.drawRoundRect(x - 3, y - 3, size + 6, size + 6, 5, 5);
        g.drawImage(icon, x, y, size, size, null);
    }

    //背包/工作台右边显示当前效果：名称和剩余时间
    private void drawInventoryEffects(Graphics g, int px, int py, int panelW) {
        if (!hasHungerEffect() && !hasFireResistance()) return;

        int x = px + panelW + 14;
        int y = py + 14;

        if (hasHungerEffect()) {
            drawInventoryEffectCard(g, x, y, Textures.HUNGER_EFFECT_ICON,
                    hungerEffectName(), hungerEffectTime);
            y += 60;
        }

        if (hasFireResistance()) {
            drawInventoryEffectCard(g, x, y, Textures.FIRE_RESISTANCE_ICON,
                    "抗火", fireResistanceTime);
        }
    }

    private void drawInventoryEffectCard(Graphics g, int x, int y, BufferedImage icon,
                                         String name, double time) {
        int w = 190;
        int h = 52;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillRoundRect(x, y, w, h, 8, 8);
        g2.setColor(new Color(72, 72, 80, 230));
        g2.fillRoundRect(x, y, w, h, 8, 8);
        g2.setColor(new Color(120, 120, 132));
        g2.drawRoundRect(x, y, w, h, 8, 8);

        if (icon != null) {
            g2.drawImage(icon, x + 10, y + 14, 24, 24, null);
        }

        g2.setFont(new Font("微软雅黑", Font.BOLD, 15));
        g2.setColor(Color.WHITE);
        g2.drawString(name, x + 44, y + 22);

        g2.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        g2.setColor(new Color(205, 205, 210));
        g2.drawString(formatEffectTime(time), x + 44, y + 41);

        g2.dispose();
    }

    private String hungerEffectName() {
        return hungerEffectAmplifier == 0 ? "饥饿" : "饥饿 " + romanLevel(hungerEffectAmplifier + 1);
    }

    private String romanLevel(int level) {
        switch (level) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            case 4: return "IV";
            case 5: return "V";
            default: return String.valueOf(level);
        }
    }

    private String formatEffectTime(double seconds) {
        int total = (int) Math.ceil(Math.max(0, seconds));
        return (total / 60) + ":" + String.format("%02d", total % 60);
    }

    //物品名小面板的尺寸，按文字长度自适应
    private Dimension namePanelSize(Graphics g, String text) {
        FontMetrics fm = g.getFontMetrics(ITEM_NAME_FONT);
        return new Dimension(fm.stringWidth(text) + ITEM_NAME_PAD_X * 2,
                fm.getHeight() + ITEM_NAME_PAD_Y * 2);
    }

    private void drawNamePanel(Graphics g, String text, int x, int y, float alpha) {
        if (text == null || text.isEmpty() || alpha <= 0) return;

        Dimension size = namePanelSize(g, text);
        x = Math.max(4, Math.min(x, getWidth() - size.width - 4));
        y = Math.max(4, Math.min(y, getHeight() - size.height - 4));

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(ITEM_NAME_FONT);

        g2.setColor(new Color(0, 0, 0, (int) Math.round(225 * alpha)));
        g2.fillRoundRect(x, y, size.width, size.height, 5, 5);
        g2.setColor(new Color(85, 85, 85, (int) Math.round(230 * alpha)));
        g2.drawRoundRect(x, y, size.width, size.height, 5, 5);

        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(255, 255, 255, (int) Math.round(255 * alpha)));
        g2.drawString(text, x + ITEM_NAME_PAD_X, y + ITEM_NAME_PAD_Y + fm.getAscent());
        g2.dispose();
    }

    //鼠标放在界面物品上时的自适应黑底名字
    private void drawHoveredItemName(Graphics g) {
        ItemStack stack = hoveredUiStack();
        if (stack == null || stack.type == GameMap.AIR) return;

        String text = ItemNames.of(stack.type);
        Dimension size = namePanelSize(g, text);

        int x = mouseX + 14;
        int y = mouseY + 14;
        if (x + size.width > getWidth() - 4) x = mouseX - size.width - 10;
        if (y + size.height > getHeight() - 4) y = mouseY - size.height - 10;

        drawNamePanel(g, text, x, y, 1f);
    }

    //当前鼠标下面的物品：背包、工作台、熔炉、配方卡和右键配方菜单都认
    private ItemStack hoveredUiStack() {
        int mx = mouseX;
        int my = mouseY;

        if (recipePopupOutput >= 0 && recipePopupRecipes != null) {
            for (int i = 0; i < recipePopupRecipes.length; i++) {
                int rowX = recipePopupX + 6;
                int rowY = recipePopupY + RECIPE_POPUP_HEADER + i * RECIPE_POPUP_ROW_H;
                int rowW = recipePopupW - 12;
                int rowH = RECIPE_POPUP_ROW_H - 4;

                if (insideRect(mx, my, rowX, rowY, rowW, rowH)) {
                    Crafting.RecipeInfo info = recipePopupRecipes[i];
                    return new ItemStack(info.output, info.count);
                }
            }
            return null;
        }

        if (inventoryOpen || tableOpen) {
            int size = craftSize;
            int px = panelX();
            int py = panelY(size);
            int topY = py + 14;

            if (size == 2) {
                for (int i = 0; i < 4; i++) {
                    if (inside(mx, my, px + 12, topY + i * (SLOT + 4))) {
                        return armor[i];
                    }
                }
                if (inside(mx, my, px + 184, topY + 140)) return offhand;
            } else {
                int gridX = px + 12 + RECIPE_GRID_X;
                int gridY = topY + RECIPE_GRID_Y;
                int[] outputs = Crafting.allRecipeOutputs();

                for (int row = 0; row < RECIPE_VISIBLE_ROWS; row++) {
                    for (int col = 0; col < RECIPE_CARD_COLS; col++) {
                        int cardIndex = (recipeScrollRow + row) * RECIPE_CARD_COLS + col;
                        if (cardIndex >= outputs.length) continue;

                        int x = gridX + col * (RECIPE_CARD_W + RECIPE_CARD_GAP);
                        int y = gridY + row * (RECIPE_CARD_H + RECIPE_CARD_GAP);

                        if (insideRect(mx, my, x, y, RECIPE_CARD_W, RECIPE_CARD_H)) {
                            return new ItemStack(outputs[cardIndex], 1);
                        }
                    }
                }
            }

            int craftX = px + 236;
            int craftY = topY + 14;

            for (int row = 0; row < size; row++) {
                for (int col = 0; col < size; col++) {
                    if (inside(mx, my, craftX + col * SLOT, craftY + row * SLOT)) {
                        return craftGrid[row * size + col];
                    }
                }
            }

            int arrowX = craftX + size * SLOT + 14;
            int arrowY = craftY + (size - 1) * SLOT / 2 + 12;
            if (inside(mx, my, arrowX + 30, arrowY - 2)) {
                return Crafting.result(craftGrid, size);
            }

            int startY = topY + PANEL_TOP_H + 16;
            int bottomX = px + (panelWidth() - 9 * SLOT) / 2;
            int col = (mx - bottomX) / SLOT;
            int row = (my - startY) / SLOT;

            if (mx - bottomX >= 0 && my - startY >= 0
                    && col >= 0 && col <= 8 && row >= 0 && row <= 3) {
                return getSlotItem(row * 9 + col);
            }

            return null;
        }

        if (chestOpen) {
            int px = chestPanelX();
            int py = chestPanelY();
            int chestStartY = py + 14;
            int chestSlots = chestSlotCount();

            for (int i = 0; i < chestSlots; i++) {
                int col = i % 9;
                int row = i / 9;
                if (inside(mx, my, px + 12 + col * SLOT, chestStartY + row * SLOT)) {
                    return getChestSlot(i);
                }
            }

            int startY = chestStartY + chestRows() * SLOT + 16;
            int col = (mx - (px + 12)) / SLOT;
            int row = (my - startY) / SLOT;

            if (mx - (px + 12) >= 0 && my - startY >= 0
                    && col >= 0 && col <= 8 && row >= 0 && row <= 3) {
                return getSlotItem(row * 9 + col);
            }

            return null;
        }

        if (furnaceOpen) {
            FurnaceState s = furnaceAt(furnaceX, furnaceY);
            int px = furnacePanelX();
            int py = furnacePanelY();
            int leftX = px + FURNACE_PANEL_W / 2 - 90;
            int outX = leftX + 110;

            if (inside(mx, my, leftX, py + 24)) return s.input;
            if (inside(mx, my, leftX, py + 100)) return s.fuel;
            if (inside(mx, my, outX, py + 62)) return s.output;

            int startY = py + 168;
            int col = (mx - (px + 12)) / SLOT;
            int row = (my - startY) / SLOT;

            if (mx - (px + 12) >= 0 && my - startY >= 0
                    && col >= 0 && col <= 8 && row >= 0 && row <= 3) {
                return getSlotItem(row * 9 + col);
            }
        }

        return null;
    }

    //死亡界面的按钮位置
    private java.awt.Rectangle deathButton(int index) {
        int w = 240;
        int h = 44;
        int x = (getWidth() - w) / 2;
        int y = getHeight() / 2 - 30 + index * (h + 12);
        return new java.awt.Rectangle(x, y, w, h);
    }

    //死亡界面：红黑蒙层 + 重生 / 返回主菜单
    private void drawDeathScreen(Graphics g) {
        g.setColor(new java.awt.Color(120, 0, 0, 160));
        g.fillRect(0, 0, getWidth(), getHeight());

        String title = "你死了！";
        g.setFont(new java.awt.Font("微软雅黑", java.awt.Font.BOLD, 42));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int tx = (getWidth() - fm.stringWidth(title)) / 2;
        int ty = getHeight() / 2 - 130;

        g.setColor(new java.awt.Color(0, 0, 0, 190));
        g.drawString(title, tx + 3, ty + 3);
        g.setColor(new java.awt.Color(255, 60, 60));
        g.drawString(title, tx, ty);

        if (droppedItemsOnDeath) {
            String sub = "物品掉在了死亡地点";
            g.setFont(new java.awt.Font("微软雅黑", java.awt.Font.PLAIN, 16));
            fm = g.getFontMetrics();
            int sx = (getWidth() - fm.stringWidth(sub)) / 2;

            g.setColor(new java.awt.Color(0, 0, 0, 190));
            g.drawString(sub, sx + 2, ty + 38);
            g.setColor(new java.awt.Color(235, 235, 235));
            g.drawString(sub, sx, ty + 36);
        }

        String[] labels = {"重生", "返回主菜单"};

        for (int i = 0; i < labels.length; i++) {
            java.awt.Rectangle r = deathButton(i);

            g.setColor(new java.awt.Color(130, 130, 130));
            g.fillRect(r.x, r.y, r.width, r.height);

            if (i == deathHover) {
                g.setColor(new java.awt.Color(255, 255, 255, 36));
                g.fillRect(r.x, r.y, r.width, r.height);
            }

            g.setColor(Color.BLACK);
            g.drawRect(r.x, r.y, r.width, r.height);
            g.setColor(new java.awt.Color(190, 190, 190));
            g.drawLine(r.x + 1, r.y + 1, r.x + r.width - 2, r.y + 1);
            g.drawLine(r.x + 1, r.y + 1, r.x + 1, r.y + r.height - 2);
            g.setColor(new java.awt.Color(70, 70, 70));
            g.drawLine(r.x + 1, r.y + r.height - 2, r.x + r.width - 2, r.y + r.height - 2);
            g.drawLine(r.x + r.width - 2, r.y + 1, r.x + r.width - 2, r.y + r.height - 2);

            g.setFont(new java.awt.Font("微软雅黑", java.awt.Font.PLAIN, 16));
            fm = g.getFontMetrics();
            int bx = r.x + (r.width - fm.stringWidth(labels[i])) / 2;
            int by = r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2;

            g.setColor(new java.awt.Color(0, 0, 0, 190));
            g.drawString(labels[i], bx + 2, by + 2);
            g.setColor(Color.WHITE);
            g.drawString(labels[i], bx, by);
        }
    }

    //死亡界面里点了哪个按钮
    private void clickDeathScreen(int x, int y) {
        if (deathButton(0).contains(x, y)) {
            respawn();
            return;
        }

        if (deathButton(1).contains(x, y)) {
            GameApp.saveCurrentGameForExit();
            if (gameTimer != null) gameTimer.stop();
            GameApp.showMainMenu();
        }
    }

    //鼠标停在死亡界面哪个按钮上
    private void updateDeathHover() {
        deathHover = -1;

        for (int i = 0; i < 2; i++) {
            if (deathButton(i).contains(mouseX, mouseY)) {
                deathHover = i;
                break;
            }
        }
    }

    //暂停菜单的按钮位置
    private java.awt.Rectangle pauseButton(int index) {
        int w = 240;
        int h = 44;
        int x = (getWidth() - w) / 2;
        int y = getHeight() / 2 - 20 + index * (h + 12);
        return new java.awt.Rectangle(x, y, w, h);
    }

    //ESC 打开的暂停菜单
    private void drawPauseMenu(Graphics g) {
        g.setColor(new java.awt.Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setFont(new java.awt.Font("微软雅黑", java.awt.Font.BOLD, 26));
        g.setColor(Color.WHITE);
        java.awt.FontMetrics fm = g.getFontMetrics();
        g.drawString("游戏菜单", (getWidth() - fm.stringWidth("游戏菜单")) / 2, getHeight() / 2 - 70);

        String[] labels = {"回到游戏", "保存并退回主菜单"};

        for (int i = 0; i < labels.length; i++) {
            java.awt.Rectangle r = pauseButton(i);

            //和老版菜单一样的方正灰色按钮
            g.setColor(new java.awt.Color(130, 130, 130));
            g.fillRect(r.x, r.y, r.width, r.height);

            //鼠标停在这上面就亮一点，和主界面的按钮一样
            if (i == pauseHover) {
                g.setColor(new java.awt.Color(255, 255, 255, 36));
                g.fillRect(r.x, r.y, r.width, r.height);
            }

            g.setColor(Color.BLACK);
            g.drawRect(r.x, r.y, r.width, r.height);
            g.setColor(new java.awt.Color(190, 190, 190));
            g.drawLine(r.x + 1, r.y + 1, r.x + r.width - 2, r.y + 1);
            g.drawLine(r.x + 1, r.y + 1, r.x + 1, r.y + r.height - 2);
            g.setColor(new java.awt.Color(70, 70, 70));
            g.drawLine(r.x + 1, r.y + r.height - 2, r.x + r.width - 2, r.y + r.height - 2);
            g.drawLine(r.x + r.width - 2, r.y + 1, r.x + r.width - 2, r.y + r.height - 2);

            g.setFont(new java.awt.Font("微软雅黑", java.awt.Font.PLAIN, 16));
            fm = g.getFontMetrics();
            int tx = r.x + (r.width - fm.stringWidth(labels[i])) / 2;
            int ty = r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2;

            g.setColor(new java.awt.Color(0, 0, 0, 190));
            g.drawString(labels[i], tx + 2, ty + 2);
            g.setColor(Color.WHITE);
            g.drawString(labels[i], tx, ty);
        }
    }

    //暂停菜单里点了哪个按钮
    private void clickPauseMenu(int x, int y) {
        if (pauseButton(0).contains(x, y)) {
            //回到游戏
            paused = false;
            pauseHover = -1;
            return;
        }

        if (pauseButton(1).contains(x, y)) {
            //保存并退回主菜单
            GameApp.saveCurrentGameForExit();
            if (gameTimer != null) gameTimer.stop();
            GameApp.showMainMenu();
        }
    }

    //背包和工作台共用一个界面，合成格 2×2 或 3×3
    private void drawInventory(Graphics g) {
        int size = craftSize;
        int px = panelX();
        int py = panelY(size);
        int panelW = panelWidth();
        int panelH = panelHeight(size);
        int topY = py + 14;

        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(new Color(198, 198, 198));
        g.fillRoundRect(px, py, panelW, panelH, 10, 10);
        g.setColor(Color.DARK_GRAY);
        g.drawRoundRect(px, py, panelW, panelH, 10, 10);

        if (size == 2) {
            //背包左边四格装备：头盔、胸甲、护腿、靴子
            int armorX = px + 12;
            for (int i = 0; i < 4; i++) {
                int y = topY + i * (SLOT + 4);
                drawSlot(g, armorX, y);

                if (armor[i] != null) {
                    HudRenderer.drawItemIcon(g, armor[i], armorX + 4, y + 4, SLOT - 8);
                } else {
                    drawGhostItem(g, GameMap.copper_helmet + i, armorX + 4, y + 4, SLOT - 8);
                }
            }

            //中间的角色预览，黑底，跟原版一样能看到护甲和手上的东西
            int previewX = px + 60;
            int previewW = 120;
            g.setColor(new Color(28, 28, 28));
            g.fillRect(previewX, topY, previewW, PANEL_TOP_H);
            g.setColor(Color.BLACK);
            g.drawRect(previewX, topY, previewW, PANEL_TOP_H);

            MobRenderer.setHurtTint(false);
            MobRenderer.setLightLevel(15);
            PlayerRenderer.setCrossbowLoaded(false);
            //预览里只展示护甲，不把手里的东西画进去，免得挡住人物
            PlayerRenderer.draw(g, previewX + (previewW - 80) / 2, topY + 15, 80, 150,
                    false, false, false, 0, false,
                    GameMap.AIR, 0, false, false, 0, 0, 0,
                    GameMap.AIR, armorType(0), armorType(1), armorType(2), armorType(3), false);

            //副手格，在角色预览右下
            int offX = px + 184;
            int offY = topY + 140;
            drawSlot(g, offX, offY);
            if (offhand != null) {
                HudRenderer.drawItemIcon(g, offhand, offX + 4, offY + 4, SLOT - 8);
            } else {
                drawGhostItem(g, GameMap.SHIELD, offX + 4, offY + 4, SLOT - 8);
            }
        } else {
            //工作台不展示装备，左边换成配方相册
            drawRecipeBrowser(g, px + 12, topY);
        }

        //合成格、箭头和产出格
        int craftX = px + 236;
        int craftY = topY + 14;

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int x = craftX + col * SLOT;
                int y = craftY + row * SLOT;
                drawSlot(g, x, y);

                ItemStack stack = craftGrid[row * size + col];
                if (stack != null && stack.type != GameMap.AIR) {
                    HudRenderer.drawItemIcon(g, stack, x + 4, y + 4, SLOT - 8);
                } else if (size == 3 && recipeGhost[row * 3 + col] != GameMap.AIR) {
                    drawGhostItem(g, recipeGhost[row * 3 + col], x + 4, y + 4, SLOT - 8);
                }
            }
        }

        int arrowX = craftX + size * SLOT + 14;
        int arrowY = craftY + (size - 1) * SLOT / 2 + 12;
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
        int startY = topY + PANEL_TOP_H + 16;
        int bottomX = px + (panelW - 9 * SLOT) / 2;
        for (int i = 0; i < 36; i++) {
            int col = i % 9;
            int row = i / 9;
            int x = bottomX + col * SLOT;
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

        //背包/工作台右边的状态效果列表
        drawInventoryEffects(g, px, py, panelW);

        //吸附在鼠标上的那一堆
        if (cursorStack != null) {
            HudRenderer.drawItemIcon(g, cursorStack, mouseX - 14, mouseY - 14, 28);
        }

        //右键弹出的多配方小菜单画在最上面
        drawRecipePopup(g);
    }

    //工作台左边的配方册：滚轮滚动，每张卡片两秒轮换一种材料提示
    private void drawRecipeBrowser(Graphics g, int areaX, int areaY) {
        int areaW = 212;
        int areaH = PANEL_TOP_H;

        g.setColor(new Color(38, 38, 42));
        g.fillRect(areaX, areaY, areaW, areaH);
        g.setColor(new Color(24, 24, 28));
        g.drawRect(areaX, areaY, areaW, areaH);

        int[] outputs = Crafting.allRecipeOutputs();
        int gridX = areaX + RECIPE_GRID_X;
        int gridY = areaY + RECIPE_GRID_Y;
        long cycleTick = System.currentTimeMillis() / 1000L;

        for (int row = 0; row < RECIPE_VISIBLE_ROWS; row++) {
            for (int col = 0; col < RECIPE_CARD_COLS; col++) {
                int cardIndex = (recipeScrollRow + row) * RECIPE_CARD_COLS + col;
                if (cardIndex >= outputs.length) continue;

                Crafting.RecipeInfo[] variants = Crafting.recipesForOutput(outputs[cardIndex]);
                if (variants.length == 0) continue;

                Crafting.RecipeInfo info = variants[(int) (cycleTick % variants.length)];
                int x = gridX + col * (RECIPE_CARD_W + RECIPE_CARD_GAP);
                int y = gridY + row * (RECIPE_CARD_H + RECIPE_CARD_GAP);

                g.setColor(new Color(68, 68, 72));
                g.fillRoundRect(x, y, RECIPE_CARD_W, RECIPE_CARD_H, 5, 5);
                g.setColor(new Color(104, 104, 112));
                g.drawRoundRect(x, y, RECIPE_CARD_W, RECIPE_CARD_H, 5, 5);

                //上面是产物，下面是当前提示的那一种材料
                int outSize = 24;
                int outX = x + (RECIPE_CARD_W - outSize) / 2;
                int outY = y + 2;
                g.setColor(new Color(46, 46, 50));
                g.fillRoundRect(outX - 2, outY - 2, outSize + 4, outSize + 4, 4, 4);
                HudRenderer.drawItemIcon(g, info.output, info.count, outX, outY, outSize);

                int[] ingredients = recipeIngredientTypes(info);
                int ingCount = 0;
                for (int type : ingredients) {
                    if (type >= 0) ingCount++;
                }
                if (ingCount == 0) continue;

                int ingSize = 11;
                int ingGap = 2;
                int totalW = ingCount * ingSize + (ingCount - 1) * ingGap;
                int ingX = x + (RECIPE_CARD_W - totalW) / 2;
                int ingY = y + RECIPE_CARD_H - ingSize - 2;

                for (int type : ingredients) {
                    if (type < 0) continue;

                    g.setColor(new Color(48, 48, 52));
                    g.fillRect(ingX - 1, ingY - 1, ingSize + 2, ingSize + 2);
                    HudRenderer.drawItemIcon(g, type, 1, ingX, ingY, ingSize);
                    ingX += ingSize + ingGap;
                }
            }
        }

        //右边滚动条
        int totalRows = (outputs.length + RECIPE_CARD_COLS - 1) / RECIPE_CARD_COLS;
        if (totalRows > RECIPE_VISIBLE_ROWS) {
            int trackX = areaX + areaW - 7;
            int trackY = gridY;
            int trackW = 4;
            int trackH = RECIPE_VISIBLE_ROWS * RECIPE_CARD_H
                    + (RECIPE_VISIBLE_ROWS - 1) * RECIPE_CARD_GAP;

            g.setColor(new Color(28, 28, 32));
            g.fillRect(trackX, trackY, trackW, trackH);

            int maxScroll = totalRows - RECIPE_VISIBLE_ROWS;
            int thumbH = Math.max(18, (int) Math.round(
                    trackH * RECIPE_VISIBLE_ROWS / (double) totalRows));
            int thumbY = trackY + (int) Math.round(
                    (trackH - thumbH) * (maxScroll <= 0 ? 0 : recipeScrollRow / (double) maxScroll));

            g.setColor(new Color(125, 125, 135));
            g.fillRoundRect(trackX, thumbY, trackW, thumbH, 3, 3);
        }
    }

    private int recipeMaxScrollRow() {
        int totalRows = (Crafting.allRecipeOutputs().length + RECIPE_CARD_COLS - 1)
                / RECIPE_CARD_COLS;
        return Math.max(0, totalRows - RECIPE_VISIBLE_ROWS);
    }

    private int recipeScrollTrackX() {
        return panelX() + 12 + 212 - 7;
    }

    private int recipeScrollTrackY() {
        return panelY(craftSize) + 14 + RECIPE_GRID_Y;
    }

    private int recipeScrollTrackH() {
        return RECIPE_VISIBLE_ROWS * RECIPE_CARD_H
                + (RECIPE_VISIBLE_ROWS - 1) * RECIPE_CARD_GAP;
    }

    private boolean isRecipeScrollbarAt(int mx, int my) {
        int x = recipeScrollTrackX();
        int y = recipeScrollTrackY();
        return mx >= x - 1 && mx < x + 7 && my >= y && my < y + recipeScrollTrackH();
    }

    //拖动时按鼠标所在高度算第几行，不做平滑滚动
    private void updateRecipeScrollFromMouse(int my) {
        int max = recipeMaxScrollRow();
        if (max <= 0) {
            recipeScrollRow = 0;
            return;
        }

        int trackY = recipeScrollTrackY();
        int trackH = recipeScrollTrackH();
        int row = (int) Math.round((my - trackY) * max / (double) trackH);
        recipeScrollRow = Math.max(0, Math.min(max, row));
    }

    //一张卡片只放前三种材料，重复的只留一个
    private int[] recipeIngredientTypes(Crafting.RecipeInfo recipe) {
        int[] out = {-1, -1, -1};
        int used = 0;

        for (int index = 0; index < 9 && used < 3; index++) {
            int type = recipe.cellTypes[index];
            if (type < 0) continue;

            boolean seen = false;
            for (int i = 0; i < used; i++) {
                if (out[i] == type) seen = true;
            }

            if (!seen) out[used++] = type;
        }

        return out;
    }

    //配方图案里某一格该显示什么物品，空格返回 -1
    private int recipeCellType(Crafting.RecipeInfo recipe, int row, int col) {
        if (row < 0 || col < 0 || row >= 3 || col >= 3) return -1;
        return recipe.cellTypes[row * 3 + col];
    }

    //画右键展开的多配方小菜单
    private void drawRecipePopup(Graphics g) {
        if (recipePopupOutput < 0 || recipePopupRecipes == null) return;

        int x = recipePopupX;
        int y = recipePopupY;
        int w = recipePopupW;
        int h = recipePopupH;

        g.setColor(new Color(0, 0, 0, 90));
        g.fillRoundRect(x + 3, y + 3, w, h, 8, 8);

        g.setColor(new Color(48, 48, 52, 248));
        g.fillRoundRect(x, y, w, h, 8, 8);
        g.setColor(new Color(125, 125, 135));
        g.drawRoundRect(x, y, w, h, 8, 8);

        int rowW = w - 12;
        for (int i = 0; i < recipePopupRecipes.length; i++) {
            int rowX = x + 6;
            int rowY = y + RECIPE_POPUP_HEADER + i * RECIPE_POPUP_ROW_H;
            int rowH = RECIPE_POPUP_ROW_H - 4;
            boolean hover = insideRect(mouseX, mouseY, rowX, rowY, rowW, rowH);

            g.setColor(hover ? new Color(82, 82, 88) : new Color(66, 66, 70));
            g.fillRoundRect(rowX, rowY, rowW, rowH, 5, 5);
            g.setColor(hover ? new Color(155, 155, 165) : new Color(100, 100, 108));
            g.drawRoundRect(rowX, rowY, rowW, rowH, 5, 5);

            Crafting.RecipeInfo info = recipePopupRecipes[i];

            //左边三乘三小配方，右边是产物
            int cell = 15;
            int cellGap = 1;
            int groupW = 47 + 10 + 12 + 8 + 28;
            int startX = rowX + (rowW - groupW) / 2;
            int gridX = startX;
            int gridY = rowY + 2;

            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    int cx = gridX + c * (cell + cellGap);
                    int cy = gridY + r * (cell + cellGap);
                    int type = recipeCellType(info, r, c);

                    g.setColor(new Color(52, 52, 56));
                    g.fillRect(cx, cy, cell, cell);
                    g.setColor(new Color(84, 84, 90));
                    g.drawRect(cx, cy, cell, cell);

                    if (type >= 0) {
                        HudRenderer.drawItemIcon(g, type, 1, cx + 1, cy + 1, cell - 2);
                    }
                }
            }

            int arrowX = gridX + 47 + 10;
            g.setFont(new Font("微软雅黑", Font.BOLD, 13));
            g.setColor(new Color(205, 205, 215));
            g.drawString("→", arrowX, rowY + 30);

            int outX = arrowX + 12 + 8;
            int outY = rowY + 11;
            g.setColor(new Color(46, 46, 50));
            g.fillRoundRect(outX - 2, outY - 2, 32, 32, 4, 4);
            HudRenderer.drawItemIcon(g, info.output, info.count, outX, outY, 28);
        }
    }

    private void closeRecipePopup() {
        recipePopupOutput = -1;
        recipePopupRecipes = null;
    }

    private void openRecipePopup(int output, int mx, int my) {
        Crafting.RecipeInfo[] variants = Crafting.recipesForOutput(output);
        if (variants.length <= 1) return;

        recipePopupOutput = output;
        recipePopupRecipes = variants;
        recipePopupH = RECIPE_POPUP_HEADER + variants.length * RECIPE_POPUP_ROW_H + 6;

        int px = panelX();
        int py = panelY(craftSize);
        int pw = panelWidth();
        int ph = panelHeight(craftSize);

        int x = mx + 14;
        if (x + recipePopupW > px + pw - 6) x = mx - recipePopupW - 14;
        if (x < px + 6) x = px + 6;
        if (x + recipePopupW > px + pw - 6) x = px + pw - recipePopupW - 6;

        int y = my - 12;
        if (y + recipePopupH > py + ph - 6) y = py + ph - recipePopupH - 6;
        if (y < py + 6) y = py + 6;

        recipePopupX = x;
        recipePopupY = y;
    }

    //点配方卡片：左键摆当前轮到的配方，右键有多个配方时展开小菜单
    private void clickRecipeCard(int mx, int my, boolean right) {
        int areaX = panelX() + 12;
        int gridX = areaX + RECIPE_GRID_X;
        int gridY = panelY(craftSize) + 14 + RECIPE_GRID_Y;
        int[] outputs = Crafting.allRecipeOutputs();
        long cycleTick = System.currentTimeMillis() / 1000L;

        for (int row = 0; row < RECIPE_VISIBLE_ROWS; row++) {
            for (int col = 0; col < RECIPE_CARD_COLS; col++) {
                int cardIndex = (recipeScrollRow + row) * RECIPE_CARD_COLS + col;
                if (cardIndex >= outputs.length) continue;

                int x = gridX + col * (RECIPE_CARD_W + RECIPE_CARD_GAP);
                int y = gridY + row * (RECIPE_CARD_H + RECIPE_CARD_GAP);

                if (!insideRect(mx, my, x, y, RECIPE_CARD_W, RECIPE_CARD_H)) continue;

                Crafting.RecipeInfo[] variants = Crafting.recipesForOutput(outputs[cardIndex]);
                if (variants.length == 0) return;

                if (right) {
                    if (variants.length > 1) openRecipePopup(outputs[cardIndex], mx, my);
                } else {
                    int cycle = (int) (cycleTick % variants.length);
                    applyRecipe(variants[cycle], shiftHeld);
                }
                return;
            }
        }
    }

    //把合成格里的东西先收回背包，再按配方铺材料和虚影
    private void applyRecipe(Crafting.RecipeInfo recipe, boolean all) {
        clearCraftGrid();
        java.util.Arrays.fill(recipeGhost, GameMap.AIR);

        for (int index = 0; index < 9; index++) {
            int type = recipe.cellTypes[index];
            if (type < 0) continue;

            char c = recipe.cellSymbols[index];
            recipeGhost[index] = type;
            takeOneIngredient(c, type, index);
        }

        if (!all) return;

        //按住 shift：每种材料先保证每格有一个，剩下的同类材料全塞进这几格
        java.util.Set<Character> done = new java.util.HashSet<>();
        for (int index = 0; index < 9; index++) {
            if (recipe.cellTypes[index] < 0) continue;

            char c = recipe.cellSymbols[index];
            if (!done.add(c)) continue;
            moveAllIngredients(c, recipe);
        }
    }

    private void clearCraftGrid() {
        for (int i = 0; i < craftGrid.length; i++) {
            ItemStack s = craftGrid[i];
            if (s == null) continue;

            int left = addItemToInventory(s.type, s.count, s.durability,
                    GameMap.itemDurability(s.type) > 0);

            if (left > 0) {
                spawnDroppedItem(s.type, left, (int) playerX, (int) playerY - 1,
                        s.durability, GameMap.itemDurability(s.type) > 0);
            }

            craftGrid[i] = null;
        }
    }

    //先优先用配方提示的那一种材料，没有再找同字母的替代品，放一个进格
    private boolean takeOneIngredient(char symbol, int preferredType, int gridIndex) {
        int type = takeOneMaterial(preferredType, symbol, true);
        if (type < 0) type = takeOneMaterial(preferredType, symbol, false);
        if (type < 0) return false;

        craftGrid[gridIndex] = new ItemStack(type, 1);
        return true;
    }

    private int takeOneMaterial(int preferredType, char symbol, boolean exact) {
        if (cursorStack != null && cursorStack.count > 0
                && matchesIngredient(cursorStack.type, preferredType, symbol, exact)) {
            int type = cursorStack.type;
            cursorStack.count--;
            if (cursorStack.count <= 0) cursorStack = null;
            return type;
        }

        for (int i = 0; i < 36; i++) {
            ItemStack s = getSlotItem(i);
            if (s == null || s.count <= 0) continue;
            if (!matchesIngredient(s.type, preferredType, symbol, exact)) continue;

            int type = s.type;
            s.count--;
            if (s.count <= 0) setSlotItem(i, null);
            return type;
        }

        return -1;
    }

    private boolean matchesIngredient(int type, int preferredType, char symbol, boolean exact) {
        if (exact) return type == preferredType;
        return Crafting.symbolOfItem(type) == symbol;
    }

    //把手上和背包里同一配方的材料全部挪进对应的格子里
    private void moveAllIngredients(char symbol, Crafting.RecipeInfo recipe) {
        while (cursorStack != null && cursorStack.count > 0
                && Crafting.symbolOfItem(cursorStack.type) == symbol) {
            int dest = findIngredientDestination(recipe, symbol, cursorStack.type);
            if (dest < 0) break;

            int room = maxStack(cursorStack.type)
                    - (craftGrid[dest] == null ? 0 : craftGrid[dest].count);
            if (room <= 0) break;

            int take = Math.min(room, cursorStack.count);
            if (craftGrid[dest] == null) {
                craftGrid[dest] = copyOf(cursorStack, take);
            } else {
                craftGrid[dest].count += take;
            }

            cursorStack.count -= take;
            if (cursorStack.count <= 0) cursorStack = null;
        }

        for (int i = 0; i < 36; i++) {
            ItemStack s = getSlotItem(i);
            if (s == null || s.count <= 0) continue;
            if (Crafting.symbolOfItem(s.type) != symbol) continue;

            while (s.count > 0) {
                int dest = findIngredientDestination(recipe, symbol, s.type);
                if (dest < 0) break;

                int room = maxStack(s.type)
                        - (craftGrid[dest] == null ? 0 : craftGrid[dest].count);
                if (room <= 0) break;

                int take = Math.min(room, s.count);
                if (craftGrid[dest] == null) {
                    craftGrid[dest] = copyOf(s, take);
                } else {
                    craftGrid[dest].count += take;
                }

                s.count -= take;
            }

            if (s.count <= 0) setSlotItem(i, null);
        }
    }

    private int findIngredientDestination(Crafting.RecipeInfo recipe, char symbol, int type) {
        for (int index = 0; index < 9; index++) {
            if (recipe.cellSymbols[index] != symbol) continue;

            ItemStack dest = craftGrid[index];
            if (dest == null) return index;
            if (dest.type == type && dest.count < maxStack(type)) return index;
        }

        return -1;
    }

    //空装备格里的淡图标；方块类材料没有物品贴图时要走方块贴图
    private void drawGhostItem(Graphics g, int type, int x, int y, int size) {
        java.awt.image.BufferedImage[] blockImages = Textures.BLOCK_IMAGES.get(type);
        if (Textures.ITEM_IMAGES.get(type) == null
                && (blockImages == null || blockImages.length == 0)) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
        HudRenderer.drawItemIcon(g2, type, 1, x, y, size);
        g2.dispose();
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
        return 460;
    }

    private int panelHeight(int size) {
        return 14 + PANEL_TOP_H + 16 + 4 * SLOT + 14;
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
        int topY = py + 14;

        //多配方小菜单开着时，先处理菜单里的点击；点别处只关菜单
        if (recipePopupOutput >= 0 && recipePopupRecipes != null) {
            for (int i = 0; i < recipePopupRecipes.length; i++) {
                int rowX = recipePopupX + 6;
                int rowY = recipePopupY + RECIPE_POPUP_HEADER + i * RECIPE_POPUP_ROW_H;
                int rowW = recipePopupW - 12;
                int rowH = RECIPE_POPUP_ROW_H - 4;

                if (insideRect(mx, my, rowX, rowY, rowW, rowH)) {
                    applyRecipe(recipePopupRecipes[i], !right && shiftHeld);
                    closeRecipePopup();
                    return;
                }
            }

            closeRecipePopup();
            return;
        }

        if (size == 2) {
            //装备栏
            for (int i = 0; i < 4; i++) {
                int x = px + 12;
                int y = topY + i * (SLOT + 4);
                if (inside(mx, my, x, y)) {
                    clickSlot(36 + i, right);
                    return;
                }
            }

            //副手格
            if (inside(mx, my, px + 184, topY + 140)) {
                clickSlot(40, right);
                return;
            }
        } else if (mx >= px + 12 && mx < px + 12 + 212
                && my >= topY && my < topY + PANEL_TOP_H) {
            //配方册：左键摆配方，右键展开多配方
            clickRecipeCard(mx, my, right);
            return;
        }

        int craftX = px + 236;
        int craftY = topY + 14;

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int x = craftX + col * SLOT;
                int y = craftY + row * SLOT;

                if (inside(mx, my, x, y)) {
                    clickCraftSlot(row * size + col, right);
                    return;
                }
            }
        }

        //产出格
        int arrowX = craftX + size * SLOT + 14;
        int arrowY = craftY + (size - 1) * SLOT / 2 + 12;
        if (inside(mx, my, arrowX + 30, arrowY - 2)) {
            if (shiftHeld) takeCraftResultAll();
            else takeCraftResult();
            return;
        }

        //存储区：36 个格子，0 到 26 是存储，27 到 35 是快捷栏
        int startY = topY + PANEL_TOP_H + 16;
        int bottomX = px + (panelWidth() - 9 * SLOT) / 2;
        int x = mx - bottomX;
        int y = my - startY;

        int col = x / SLOT;
        int row = y / SLOT;

        boolean onSlots = x >= 0 && y >= 0 && col >= 0 && col <= 8 && row >= 0 && row <= 3;

        //点到界面外，就把手上拖着的那堆扔出去
        if (!onSlots) {
            throwCursorStack();
            return;
        }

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
            ItemStack moved = new ItemStack(stack.type, put);
            moved.durability = stack.durability;
            moved.loaded = stack.loaded;
            setSlotItem(i, moved);
            stack.count -= put;
        }

        return stack.count;
    }

    //背包里 shift 点一下：在存储区和快捷栏之间对调
    private void quickMoveSlot(int index) {
        ItemStack stack = getSlotItem(index);
        if (stack == null) return;

        setSlotItem(index, null);

        //shift 点护甲直接穿，点盾牌直接放副手，空位才穿
        if (index < 36 && GameMap.isArmor(stack.type)) {
            int slot = GameMap.armorSlotOf(stack.type);
            if (armor[slot] == null) {
                armor[slot] = stack;
                refreshArmorStats();
                return;
            }
        }

        if (index < 36 && stack.type == GameMap.SHIELD && offhand == null) {
            offhand = stack;
            return;
        }

        if (index < 27) moveIntoRange(stack, 27, 36);
        else if (index < 36) moveIntoRange(stack, 0, 27);
        else moveIntoRange(stack, 0, 36);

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
        if (!slotAccepts(index, cursorStack)) return;

        ItemStack here = getSlotItem(index);

        if (here != null && (here.type != cursorStack.type || here.count >= 64)) return;

        ItemStack one = copyOf(cursorStack, 1);
        takeHead();

        if (here == null) setSlotItem(index, one);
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
        java.util.Arrays.fill(recipeGhost, GameMap.AIR);
        closeRecipePopup();
        recipeScrollRow = 0;
        recipeScrollDragging = false;

        //合成表里的东西回背包，背包满了就掉在脚下
        for (int i = 0; i < craftGrid.length; i++) {
            ItemStack s = craftGrid[i];
            if (s == null) continue;

            int left = addItemToInventory(s.type, s.count, s.durability,
                    GameMap.itemDurability(s.type) > 0);

            if (left > 0) {
                spawnDroppedItem(s.type, left, (int) playerX, (int) playerY - 1,
                        s.durability, GameMap.itemDurability(s.type) > 0);
            }

            craftGrid[i] = null;
        }

        if (cursorStack != null) {
            int left = addItemToInventory(cursorStack.type, cursorStack.count,
                    cursorStack.durability, GameMap.itemDurability(cursorStack.type) > 0);

            if (left > 0) {
                spawnDroppedItem(cursorStack.type, left, (int) playerX, (int) playerY - 1,
                        cursorStack.durability, GameMap.itemDurability(cursorStack.type) > 0);
            }

            cursorStack = null;
        }

        inventoryOpen = false;
        tableOpen = false;
        furnaceOpen = false;
        chestOpen = false;
        chestDouble = false;
        chestLeftX = -1;
        chestLeftY = -1;
        chestRightX = -1;
        chestRightY = -1;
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
            } else if (chestOpen) {
                quickMoveToChest(index);
            } else {
                quickMoveSlot(index);
            }
            return;
        }

        ItemStack inSlot = getSlotItem(index);

        if (cursorStack == null) {
            //空着手点空着的快捷栏格，就当是选中它
            if (inSlot == null) {
                if (!right && index >= 27 && index <= 35) selectedSlot = index - 27;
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
            if (!slotAccepts(index, cursorStack)) return;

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
        if (!slotAccepts(index, cursorStack)) return;

        setSlotItem(index, cursorStack);
        cursorStack = inSlot;
    }

    //按类型复制一个，带耐久的连耐久一起带走
    private ItemStack copyOf(ItemStack src, int count) {
        ItemStack out = new ItemStack(src.type, count);
        out.durability = src.durability;
        out.loaded = src.loaded;
        return out;
    }

    //一格最多放几个，工具只有一个
    private int maxStack(int type) {
        //工具、武器（弓和弩）都不叠放
        return isStackable(type) ? 64 : 1;
    }

    //能不能叠放：工具和弓弩都不叠
    private boolean isStackable(int type) {
        if (GameMap.isTool(type)) return false;
        if (GameMap.isArmor(type)) return false;
        if (type == GameMap.BOW || type == GameMap.CROSSBOW) return false;
        if (type == GameMap.FLINT_AND_STEEL) return false;
        if (type == GameMap.SHIELD) return false;
        if (type == GameMap.BUCKET || type == GameMap.WATER_BUCKET
                || type == GameMap.LAVA_BUCKET) return false;
        //药水按原版不叠放，喝完才好直接换玻璃瓶
        if (type == GameMap.POTION_FIRE_RESISTANCE
                || type == GameMap.SPLASH_POTION_FIRE_RESISTANCE) return false;
        if (type == GameMap.RED_BED) return false;
        return true;
    }

    //第 0 到 26 格是存储，27 到 35 是快捷栏，36~39 是护甲，40 是副手
    private ItemStack getSlotItem(int index) {
        if (index < 27) return storage[index];
        if (index < 36) return hotbar[index - 27];
        if (index < 40) return armor[index - 36];
        if (index == 40) return offhand;
        return null;
    }

    private void setSlotItem(int index, ItemStack stack) {
        if (index < 27) storage[index] = stack;
        else if (index < 36) hotbar[index - 27] = stack;
        else if (index < 40) armor[index - 36] = stack;
        else if (index == 40) offhand = stack;
    }

    private boolean inside(int mx, int my, int x, int y) {
        return mx >= x && mx < x + SLOT && my >= y && my < y + SLOT;
    }

    private boolean insideRect(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    //装备槽只收对应部位的护甲，其他格子随意
    private boolean slotAccepts(int index, ItemStack stack) {
        if (stack == null) return true;
        if (index >= 36 && index < 40) return GameMap.armorSlotOf(stack.type) == index - 36;
        return true;
    }

    private void fixLegacyArmorDurability() {
        fixArmorStack(cursorStack);
        fixArmorStack(offhand);

        for (ItemStack s : hotbar) fixArmorStack(s);
        for (ItemStack s : storage) fixArmorStack(s);
        for (ItemStack s : armor) fixArmorStack(s);
    }

    private void fixArmorStack(ItemStack s) {
        if (s == null || !GameMap.isArmor(s.type)) return;
        if (s.durability <= 0) s.durability = GameMap.itemDurability(s.type);
    }

    //当前手：0 主手、1 副手
    private ItemStack handItem(int hand) {
        if (hand == 0) return hotbar[selectedSlot];
        if (hand == 1) return offhand;
        return null;
    }

    private void setHandItem(int hand, ItemStack stack) {
        if (hand == 0) hotbar[selectedSlot] = stack;
        else if (hand == 1) offhand = stack;
    }

    private int armorType(int index) {
        return armor[index] == null ? GameMap.AIR : armor[index].type;
    }

    private boolean isShield(ItemStack stack) {
        return stack != null && stack.type == GameMap.SHIELD;
    }

    private int findShieldHand() {
        if (isShield(hotbar[selectedSlot])) return 0;
        if (isShield(offhand)) return 1;
        return -1;
    }

    //主手/副手这件东西有没有右键功能
    private boolean hasRightClickUse(ItemStack stack) {
        if (stack == null) return false;

        int type = stack.type;

        if (type == GameMap.SHIELD) return true;
        if (type == GameMap.DRAGON_DEATH_PREVIEW) return true;
        if (type == GameMap.GLASS_BOTTLE) {
            return hasDragonBreathAtCell(getGridX(mouseX), getGridY(mouseY));
        }
        //金锭用来右键猪灵交易，不给它一个右键资格的话主手会直接跳过
        if (type == GameMap.GOLD_INGOT) return true;
        if (type == GameMap.POTION_FIRE_RESISTANCE) return true;
        if (type == GameMap.ENDER_PEARL) return true;
        if (type == GameMap.BOW) return hasBowArrow();
        if (type == GameMap.CROSSBOW) return stack.loaded || countArrows() > 0;
        if (isFood(type)) return hg < maxHg
                || type == GameMap.CARROT || type == GameMap.POTATO;

        if (type == GameMap.BUCKET || type == GameMap.WATER_BUCKET
                || type == GameMap.LAVA_BUCKET) return true;
        if (type == GameMap.FLINT_AND_STEEL || type == GameMap.BONE_MEAL) return true;

        if (GameMap.isArmor(type)) return true;
        if (type == GameMap.WHEAT_SEEDS || type == GameMap.WHEAT_ITEM
                || type == GameMap.CARROT || type == GameMap.POTATO) return true;

        //锄头、铲子只有在右键对着泥土/草方块时才有用，否则轮到副手
        if (isHoe(type) || isShovel(type)) {
            int gridX = getGridX(mouseX);
            int gridY = getGridY(mouseY);

            if (!isValidGrid(gridX, gridY) || !isWithinReach(gridX, gridY)) return false;

            int ground = gameMap.getBlock(gridX, gridY, currentLayer);
            return ground == GameMap.DIRT || ground == GameMap.GRASS_BLOCK;
        }

        if (mobTypeOfEgg(type) >= 0) return true;

        return isBlock(stack);
    }

    //右键先点主手，主手没功能才轮到副手
    private int chooseRightClickHand() {
        if (hasRightClickUse(hotbar[selectedSlot])) return 0;
        if (hasRightClickUse(offhand)) return 1;
        return -1;
    }

    //把手里这件护甲穿到对应格子，原来穿着的换回手里
    private void tryEquipArmor(int hand) {
        ItemStack item = handItem(hand);
        if (item == null || !GameMap.isArmor(item.type)) return;

        fixArmorStack(item);

        int slot = GameMap.armorSlotOf(item.type);
        if (slot < 0) return;

        ItemStack old = armor[slot];
        armor[slot] = item;
        setHandItem(hand, old);
        refreshArmorStats();

        swinging = true;
        swingTime = 0;
    }

    //把当前穿着的护甲算成护甲值，HUD 的护甲条跟着变
    private void refreshArmorStats() {
        int points = 0;
        for (ItemStack s : armor) {
            if (s != null) points += GameMap.armorDefense(s.type);
        }
        am = Math.min(maxAm, points);
    }

    private double armorToughness() {
        double toughness = 0;
        for (ItemStack s : armor) {
            if (s != null) toughness += GameMap.armorToughness(s.type);
        }
        return toughness;
    }

    //原版护甲减伤公式
    private int damageAfterArmor(int amount) {
        int points = am;

        double f = 2.0 + armorToughness() / 4.0;
        double g = Math.max(points / 5.0, points - amount / f);
        g = Math.min(20.0, g);

        return (int) Math.round(amount * (1.0 - g / 25.0));
    }

    //经过护甲的伤害：先过无敌时间，再磨护甲耐久，最后按护甲减伤
    private boolean hurtWithArmor(int amount) {
        if (dead) return false;

        int effective = hurtAfterInvulnerability(amount);
        if (effective <= 0) return false;

        //受到一次有效伤害：原版 0.1 消耗值
        addExhaustion(0.1);

        damageArmor(effective);
        hurtHp(damageAfterArmor(effective));
        return true;
    }

    private void updateHurtCooldown(double deltaTime) {
        if (hurtCooldown <= 0) return;

        hurtCooldown = Math.max(0, hurtCooldown - deltaTime * 0.016);
        if (hurtCooldown <= 0) lastHurtRaw = 0;
    }

    //无敌时间内：伤害不大于上次就完全忽略，更大就只补差值，且不重置计时
    private int hurtAfterInvulnerability(int amount) {
        if (dead || amount <= 0) return 0;

        if (hurtCooldown > 0) {
            if (amount <= lastHurtRaw) return 0;

            int extra = amount - lastHurtRaw;
            lastHurtRaw = amount;
            return extra;
        }

        hurtCooldown = HURT_INVULNERABILITY_SECONDS;
        lastHurtRaw = amount;
        return amount;
    }

    //每次掉血每件护甲掉 max(1, 伤害/4) 点耐久
    private void damageArmor(int amount) {
        int wear = Math.max(1, amount / 4);

        for (int i = 0; i < armor.length; i++) {
            ItemStack s = armor[i];
            if (s == null) continue;

            s.durability -= wear;
            if (s.durability <= 0) armor[i] = null;
        }

        refreshArmorStats();
    }

    //每帧决定有没有举盾：右键点名举盾，或者潜行；主手正在用别的右键功能时不举
    private void updateShieldState() {
        if (inventoryOpen || tableOpen || furnaceOpen || chestOpen) {
            shielding = false;
            shieldRightHeld = false;
            return;
        }

        if (findShieldHand() < 0) {
            shielding = false;
            shieldRightHeld = false;
            return;
        }

        if (!isRightMouseDown) shieldRightHeld = false;

        boolean mainUseNow = isRightMouseDown && useHand == 0
                && hasRightClickUse(hotbar[selectedSlot]);

        shielding = shieldRightHeld || (sneaking && !mainUseNow);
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

    //玩家是不是走进了最外层方块遮住的区域
    //玩家所在层要最后补画的方块：火和花草作物
    private boolean isPlayerLayerForeground(int blockType) {
        return blockType == GameMap.FIRE || blockType == GameMap.SOUL_FIRE
                || BlockRenderer.isPlant(blockType)
                || BlockRenderer.isCrop(blockType);
    }

    private void cycleLayerAtCursor() {
        int gridX = getGridX(mouseX);
        int gridY = getGridY(mouseY);
        if (!isValidGrid(gridX, gridY)) return;

        //只保留光标这一列里真正露在外面的可操作层；被覆盖层挡住的不算
        int[] layers = GameMap.PLAYABLE_LAYERS;
        java.util.List<Integer> available = new java.util.ArrayList<>();
        for (int layer : layers) {
            if (!hasBlockBelow(gridX, gridY, layer)) available.add(layer);
        }
        if (available.isEmpty()) return;

        int currentPos = -1;
        for (int i = 0; i < layers.length; i++) {
            if (layers[i] == currentLayer) {
                currentPos = i;
                break;
            }
        }
        if (currentPos < 0) {
            currentLayer = available.get(0);
            return;
        }

        for (int step = 1; step <= layers.length; step++) {
            int layer = layers[(currentPos + step) % layers.length];
            if (available.contains(layer)) {
                currentLayer = layer;
                return;
            }
        }
    }

    private boolean isOuterLayerCoveringPlayer() {
        int left = (int) Math.floor(playerX);
        int right = (int) Math.floor(playerX + 0.5 - 0.0001);
        int top = (int) Math.floor(playerY - 1.9);
        int bottom = (int) Math.floor(playerY - 0.0001);

        for (int gridX = left; gridX <= right; gridX++) {
            for (int gridY = top; gridY <= bottom; gridY++) {
                int block = gameMap.getBlock(gridX, gridY, GameMap.OUTER_LAYER);

                if (block != GameMap.AIR && !BlockRenderer.isSeeThrough(block)) return true;
            }
        }
        return false;
    }

    //比当前层更靠镜头的任意一层有方块，就说明这一格被挡住了
    private boolean hasBlockBelow(int gridX, int gridY, int layer) {
        int rank = GameMap.layerRank(layer);
        //玩家自己都已经进到最外层遮住的区域里了，就不再拿最外层挡他
        boolean ignoreOuter = isOuterLayerCoveringPlayer();

        for (int i = 0; i < GameMap.LAYER_ORDER_NEAR_TO_FAR.length; i++) {
            if (i >= rank) break;

            int other = GameMap.LAYER_ORDER_NEAR_TO_FAR[i];
            if (other == GameMap.OUTER_LAYER && ignoreOuter) continue;

            int block = gameMap.getBlock(gridX, gridY, other);

            //流体挡不住别的层放方块
            if (block == GameMap.AIR || block == GameMap.WATER || block == GameMap.LAVA) continue;

            return true;
        }
        return false;
    }

    private boolean isValidGrid(int x, int y) {
        return x >= 0 && x < mapWidth && y >= 0 && y < mapHeigh;
    }

    //越硬挖得越久，返回-1就是挖不动
    //原版硬度值，-1 表示挖不动
    private double hardnessOf(int blockType) {
        if (blockType == GameMap.NETHER_PORTAL) return -1;
        if (blockType == GameMap.BEDROCK) return -1;
        if (blockType == GameMap.TORCH) return 0;
        if (blockType == GameMap.FIRE || blockType == GameMap.SOUL_FIRE) return 0;
        if (blockType == GameMap.SAPLING_BLOCK) return 0;
        if (BlockRenderer.isPlant(blockType) || BlockRenderer.isCrop(blockType)) return 0;
        if (blockType == GameMap.BIRCH_SAPLING_BLOCK) return 0;

        if (blockType == GameMap.SNOW) return 0.2;
        if (blockType == GameMap.GLASS) return 0.3;
        if (blockType == GameMap.WHITE_CARPET) return 0.1;
        if (blockType == GameMap.LADDER) return 0.4;
        if (blockType == GameMap.OAK_DOOR) return 3.0;
        if (blockType == GameMap.IRON_DOOR) return 5.0;
        if (GameMap.isButtonBlock(blockType) || blockType == GameMap.LEVER
                || GameMap.isPressurePlateBlock(blockType)) return 0.5;
        if (blockType == GameMap.LEAVES) return 0.2;
        if (blockType == GameMap.BIRCH_LEAVES) return 0.2;

        if (blockType == GameMap.FARMLAND) return 0.6;
        if (blockType == GameMap.FARMLAND_WET) return 0.6;
        if (blockType == GameMap.DIRT_PATH) return 0.65;

        if (blockType == GameMap.DIRT) return 0.5;
        if (blockType == GameMap.GRASS_BLOCK) return 0.5;
        if (blockType == GameMap.SAND) return 0.5;
        if (blockType == GameMap.GRAVEL) return 0.6;

        if (blockType == GameMap.WOOD) return 2.0;
        if (blockType == GameMap.BIRCH_WOOD) return 2.0;
        if (blockType == GameMap.PLANKS) return 2.0;
        if (blockType == GameMap.BIRCH_PLANKS) return 2.0;
        if (blockType == GameMap.CRAFTING_TABLE) return 2.5;
        if (blockType == GameMap.CHEST) return 2.5;
        if (blockType == GameMap.OAK_TRAPDOOR || blockType == GameMap.BIRCH_TRAPDOOR) return 3.0;
        if (blockType == GameMap.IRON_TRAPDOOR) return 5.0;
        if (blockType == GameMap.FURNACE) return 3.5;

        //下界方块
        if (blockType == GameMap.SPAWNER) return 5.0;
        if (blockType == GameMap.NETHERRACK) return 0.4;
        if (blockType == GameMap.BLACKSTONE || blockType == GameMap.GILDED_BLACKSTONE) return 1.5;
        if (blockType == GameMap.SOUL_SAND || blockType == GameMap.SOUL_SOIL) return 0.5;
        if (blockType == GameMap.NETHER_BRICKS
                || blockType == GameMap.NETHER_BRICK_STAIRS
                || blockType == GameMap.NETHER_BRICK_FENCE
                || blockType == GameMap.OAK_FENCE
                || blockType == GameMap.BIRCH_FENCE
                || blockType == GameMap.COBBLESTONE_WALL) return 2.0;
        if (blockType == GameMap.OAK_STAIRS || blockType == GameMap.BIRCH_STAIRS
                || blockType == GameMap.OAK_SLAB || blockType == GameMap.BIRCH_SLAB
                || blockType == GameMap.NETHER_BRICK_SLAB) return 2.0;
        if (blockType == GameMap.COBBLESTONE_STAIRS
                || blockType == GameMap.COBBLESTONE_SLAB) return 2.0;
        if (blockType == GameMap.DEEPSLATE_STAIRS
                || blockType == GameMap.DEEPSLATE_SLAB) return 3.0;
        if (blockType == GameMap.NETHER_QUARTZ_ORE) return 3.0;
        if (blockType == GameMap.QUARTZ_BLOCK) return 0.8;
        if (blockType == GameMap.GLOWSTONE) return 0.3;
        if (blockType == GameMap.NETHER_GOLD_ORE) return 3.0;
        if (blockType == GameMap.MAGMA_BLOCK) return 0.5;

        if (blockType == GameMap.STONE) return 1.5;
        if (blockType == GameMap.COBBLESTONE) return 2.0;
        if (blockType == GameMap.OBSIDIAN) return 50;
        if (blockType == GameMap.CRYING_OBSIDIAN) return 50;
        if (blockType == GameMap.DRIED_GHAST) return 0.5;
        if (blockType == GameMap.RED_BED || blockType == GameMap.RED_BED_HEAD) return 0.2;
        if (blockType == GameMap.TNT) return 0;
        if (blockType == GameMap.DEEPSLATE) return 3.0;
        if (blockType == GameMap.END_STONE) return 3.0;
        if (blockType == GameMap.IRON_BARS) return 5.0;
        //末地水晶和原版一样，随手打一下就会炸
        if (blockType == GameMap.END_CRYSTAL) return 0.0;
        if (blockType == GameMap.DRAGON_EGG) return 3.0;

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

    //这六把是锄头
    private boolean isHoe(int type) {
        return isKind(type, GameMap.wooden_hoe, GameMap.stone_hoe, GameMap.copper_hoe,
                GameMap.iron_hoe, GameMap.gold_hoe, GameMap.diamond_hoe);
    }

    //这六把是铲子
    private boolean isShovel(int type) {
        return isKind(type, GameMap.wooden_shovel, GameMap.stone_shovel, GameMap.copper_shovel,
                GameMap.iron_shovel, GameMap.gold_shovel, GameMap.diamond_shovel);
    }

    //武器和工具的分类，耐久消耗规则不同
    private boolean isSword(int type) {
        return isKind(type, GameMap.wooden_sword, GameMap.stone_sword, GameMap.copper_sword,
                GameMap.iron_sword, GameMap.gold_sword, GameMap.diamond_sword);
    }

    private boolean isAxe(int type) {
        return isKind(type, GameMap.wooden_axe, GameMap.stone_axe, GameMap.copper_axe,
                GameMap.iron_axe, GameMap.gold_axe, GameMap.diamond_axe);
    }

    private boolean isPickaxe(int type) {
        return isKind(type, GameMap.wooden_pickaxe, GameMap.stone_pickaxe, GameMap.copper_pickaxe,
                GameMap.iron_pickaxe, GameMap.gold_pickaxe, GameMap.diamond_pickaxe);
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
                || blockType == GameMap.DEEPSLATE_DIAMOND_ORE
                || blockType == GameMap.SPAWNER
                || blockType == GameMap.NETHERRACK
                || blockType == GameMap.BLACKSTONE
                || blockType == GameMap.GILDED_BLACKSTONE
                || blockType == GameMap.NETHER_BRICKS
                || blockType == GameMap.NETHER_BRICK_STAIRS
                || blockType == GameMap.NETHER_BRICK_FENCE
                || blockType == GameMap.COBBLESTONE_WALL
                || blockType == GameMap.DEEPSLATE_STAIRS
                || blockType == GameMap.DEEPSLATE_SLAB
                || blockType == GameMap.NETHER_BRICK_SLAB
                || blockType == GameMap.END_STONE
                || blockType == GameMap.IRON_BARS
                || blockType == GameMap.NETHER_QUARTZ_ORE
                || blockType == GameMap.QUARTZ_BLOCK
                || blockType == GameMap.NETHER_GOLD_ORE
                || blockType == GameMap.MAGMA_BLOCK;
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

        //剪刀剪树叶，原版是瞬发
        if (hand.type == GameMap.SHEARS
                && (blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES)) return 15;

        //斧头砍木类，镐子敲石头和熔炉，铲子铲土和草
        if (isAxe && (blockType == GameMap.WOOD || blockType == GameMap.PLANKS
                || blockType == GameMap.BIRCH_WOOD || blockType == GameMap.BIRCH_PLANKS
                || blockType == GameMap.CRAFTING_TABLE || blockType == GameMap.CHEST
                || blockType == GameMap.OAK_TRAPDOOR || blockType == GameMap.BIRCH_TRAPDOOR
                || blockType == GameMap.OAK_FENCE || blockType == GameMap.BIRCH_FENCE
                || GameMap.isWoodStairsOrSlab(blockType))) return speed;

        if (isPickaxe && (blockType == GameMap.STONE || blockType == GameMap.COBBLESTONE
                || blockType == GameMap.OBSIDIAN || blockType == GameMap.FURNACE
                || blockType == GameMap.COAL_ORE
                || blockType == GameMap.COPPER_ORE || blockType == GameMap.IRON_ORE
                || blockType == GameMap.GOLD_ORE || blockType == GameMap.DIAMOND_ORE
                || blockType == GameMap.DEEPSLATE || blockType == GameMap.DEEPSLATE_COAL_ORE
                || blockType == GameMap.DEEPSLATE_COPPER_ORE || blockType == GameMap.DEEPSLATE_IRON_ORE
                || blockType == GameMap.DEEPSLATE_GOLD_ORE || blockType == GameMap.DEEPSLATE_DIAMOND_ORE
                || blockType == GameMap.SPAWNER || blockType == GameMap.NETHERRACK
                || blockType == GameMap.BLACKSTONE || blockType == GameMap.GILDED_BLACKSTONE
                || blockType == GameMap.NETHER_BRICKS || blockType == GameMap.NETHER_BRICK_STAIRS
                || blockType == GameMap.NETHER_BRICK_FENCE
                || blockType == GameMap.COBBLESTONE_WALL
                || blockType == GameMap.NETHER_QUARTZ_ORE || blockType == GameMap.QUARTZ_BLOCK
                || blockType == GameMap.NETHER_GOLD_ORE || blockType == GameMap.MAGMA_BLOCK
                || blockType == GameMap.COBBLESTONE_STAIRS
                || blockType == GameMap.COBBLESTONE_SLAB
                || blockType == GameMap.DEEPSLATE_STAIRS
                || blockType == GameMap.DEEPSLATE_SLAB
                || blockType == GameMap.NETHER_BRICK_SLAB
                || blockType == GameMap.END_STONE
                || blockType == GameMap.IRON_BARS
                || blockType == GameMap.IRON_TRAPDOOR)) return speed;

        if (isShovel && (blockType == GameMap.DIRT || blockType == GameMap.GRASS_BLOCK
                || blockType == GameMap.SAND || blockType == GameMap.GRAVEL
                || blockType == GameMap.SNOW
                || blockType == GameMap.FARMLAND || blockType == GameMap.FARMLAND_WET
                || blockType == GameMap.DIRT_PATH
                || blockType == GameMap.SOUL_SAND || blockType == GameMap.SOUL_SOIL)) return speed;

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
        //剪刀专门剪树叶，给个高倍率
        if (type == GameMap.SHEARS) return 15;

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

    //氧气：水里每 1 秒掉一颗气泡（2 点），出水每 0.5 秒回一颗
    private void updateAir(double seconds) {
        if (headUnderwater()) {
            airRegenAccum = 0;
            airAccum += seconds;

            while (true) {
                double interval = air > 0 ? AIR_DRAIN_SECONDS : AIR_DAMAGE_SECONDS;
                if (airAccum < interval) break;
                airAccum -= interval;

                if (air > 0) {
                    air = Math.max(0, air - 2);
                    //气泡从左边开始破，碎裂图落在刚空出来的那一格
                    int bubbles = (air + 1) / 2;
                    airBurstIndex = Math.max(0, Math.min(MAX_AIR / 2 - 1,
                            MAX_AIR / 2 - 1 - bubbles));
                    airBurstTimer = 8;
                } else {
                    //跟原版一样，气泡空了就开始掉血
                    hurt(1);
                }
            }
        } else {
            airAccum = 0;
            airRegenAccum += seconds;

            while (airRegenAccum >= AIR_REGEN_SECONDS) {
                airRegenAccum -= AIR_REGEN_SECONDS;

                if (air < MAX_AIR) {
                    air = Math.min(MAX_AIR, air + 2);
                } else {
                    airRegenAccum = 0;
                    break;
                }
            }
        }
    }

    //=====状态效果=====
    private boolean hasHungerEffect() {
        return hungerEffectTime > 0;
    }

    private boolean hasFireResistance() {
        return fireResistanceTime > 0;
    }

    private void applyFireResistance(double seconds) {
        if (seconds <= 0) return;
        fireResistanceTime = Math.max(fireResistanceTime, seconds);
    }

    //获得或续上饥饿效果。同等级不叠加时间，只把时间补到更长的那个
    private void applyHungerEffect(double seconds, int amplifier) {
        if (seconds <= 0 || amplifier < 0) return;

        if (hungerEffectTime <= 0 || amplifier > hungerEffectAmplifier) {
            hungerEffectAmplifier = amplifier;
            hungerEffectTime = seconds;
        } else if (amplifier == hungerEffectAmplifier) {
            hungerEffectTime = Math.max(hungerEffectTime, seconds);
        }
    }

    private void updateStatusEffects(double deltaTime) {
        double seconds = deltaTime * 0.016;

        if (hungerEffectTime > 0) {
            hungerEffectTime -= seconds;
            if (hungerEffectTime <= 0) {
                hungerEffectTime = 0;
                hungerEffectAmplifier = 0;
            }
        }

        if (fireResistanceTime > 0) {
            fireResistanceTime -= seconds;
            if (fireResistanceTime < 0) fireResistanceTime = 0;
        }
    }

    //玩家身体有没有压在相邻层的下界传送门方块上（玩家本体在 0 层）
    private boolean playerInAdjacentNetherPortal() {
        int playerRank = GameMap.layerRank(0);

        int left = (int) Math.floor(playerX);
        int right = (int) Math.floor(playerX + 0.5 - 0.0001);
        int top = (int) Math.floor(playerY - 1.9);
        int bottom = (int) Math.floor(playerY - 0.0001);

        for (int layer : GameMap.PLAYABLE_LAYERS) {
            if (Math.abs(GameMap.layerRank(layer) - playerRank) != 1) continue;

            for (int x = left; x <= right; x++) {
                for (int y = top; y <= bottom; y++) {
                    if (gameMap.getBlock(x, y, layer) == GameMap.NETHER_PORTAL) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    //站进相邻层的传送门就慢慢读条，走开马上中断
    private void updateNetherPortal(double deltaTime) {
        double seconds = deltaTime * 0.016;

        boolean moved = false;
        if (!Double.isNaN(netherPortalLastX)) {
            moved = Math.abs(playerX - netherPortalLastX) > 0.0001
                    || Math.abs(playerY - netherPortalLastY) > 0.0001;
        }
        netherPortalLastX = playerX;
        netherPortalLastY = playerY;

        //走动、跳、掉落、被击退都算移动，经过传送门不会读条
        if (moved || !playerInAdjacentNetherPortal()) {
            netherPortalTime = 0;
            netherPortalParticleTimer = 0;
            return;
        }

        netherPortalTime = Math.min(NETHER_PORTAL_WAIT_SECONDS, netherPortalTime + seconds);

        netherPortalParticleTimer -= seconds;
        if (netherPortalParticleTimer <= 0) {
            netherPortalParticleTimer = 0.22;
            spawnTeleportParticles(playerX, playerY);
        }
    }

    //传送读条：用传送门方块的动画贴图铺满屏幕，透明度逐渐变成完全不透明
    private void drawNetherPortalOverlay(Graphics g) {
        if (netherPortalTime <= 0 || dead) return;

        float amount = (float) Math.min(1.0, netherPortalTime / NETHER_PORTAL_WAIT_SECONDS);
        if (amount <= 0) return;

        BufferedImage[] frames = Textures.NETHER_PORTAL_OPAQUE_FRAMES;

        if (frames == null || frames.length == 0) {
            g.setColor(new Color(75, 20, 140, Math.round(255 * amount)));
            g.fillRect(0, 0, getWidth(), getHeight());
            return;
        }

        int frame = (int) ((System.currentTimeMillis() / 50) % frames.length);
        BufferedImage tile = frames[frame];
        if (tile == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, amount));
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        //一整块传送门贴图直接拉满屏幕，不再重复铺
        g2.drawImage(tile, 0, 0, getWidth(), getHeight(), null);

        g2.dispose();
    }

    //饥饿和回血，deltaTime 一帧约 16 毫秒
    private void updateHunger(double deltaTime) {
        double seconds = deltaTime * 0.016;

        //原版没有站着不动自动掉饱食度，消耗都来自动作、回血和饥饿

        //饥饿效果每 tick 额外增加消耗值
        if (hasHungerEffect()) {
            double amp = hungerEffectAmplifier;
            double perTick = 0.005 * (5 * amp * amp + 1);
            hungerAccum += seconds * 20.0 * perTick;
        }

        //原版每 4 点消耗值扣 1 点：先扣饱和度，饱和度空了才掉饱食度
        while (hungerAccum >= 4.0) {
            hungerAccum -= 4.0;

            if (saturation > 0) {
                saturation = Math.max(0, saturation - 1);
                continue;
            }

            if (hg > 0) {
                hg--;
                foodFlash = 20;

                //饱食度掉下来，饱和度不能比它还高
                if (saturation > hg) saturation = hg;
            }
        }

        //自然回血：
        //满饥饿且还有饱和度时，每 0.5 秒回 1 点血，消耗 1.5 点饱和度；
        //没有这种快速回血条件时，饥饿值 >=18 每 4 秒回 1 点血，消耗 6 点饥饿消耗值
        if (hp < maxHp) {
            if (hg >= maxHg && saturation > 0) {
                regenTimer += seconds;

                while (regenTimer >= 0.5 && hp < maxHp && saturation > 0) {
                    regenTimer -= 0.5;
                    hp++;
                    if (hp > maxHp) hp = maxHp;

                    saturation = Math.max(0, saturation - 1.5);
                    hurtFlash = 20;
                }
            } else if (hg >= 18) {
                regenTimer += seconds;

                while (regenTimer >= 4.0 && hp < maxHp) {
                    regenTimer -= 4.0;
                    hp++;
                    if (hp > maxHp) hp = maxHp;

                    //普通回血不是白给的，原版会加 6 点消耗值
                    addExhaustion(6.0);
                    hurtFlash = 20;
                }
            } else {
                regenTimer = 0;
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

        //原版饥饿值低于等于 6 不能冲刺
        if (hg <= 6) sprinting = false;
    }

    //增加饥饿消耗值。原版每 4 点算一次消耗
    private void addExhaustion(double amount) {
        if (amount > 0) hungerAccum += amount;
    }

    //能不能吃：苹果、面包、生肉和熟肉
    private boolean isFood(int type) {
        return type == GameMap.APPLE || type == GameMap.BREAD
                || type == GameMap.BEEF || type == GameMap.PORKCHOP
                || type == GameMap.MUTTON || type == GameMap.CHICKEN_MEAT
                || type == GameMap.COOKED_BEEF || type == GameMap.COOKED_PORKCHOP
                || type == GameMap.COOKED_MUTTON || type == GameMap.COOKED_CHICKEN
                || type == GameMap.CARROT || type == GameMap.POTATO
                || type == GameMap.ROTTEN_FLESH;
    }

    //吃苹果：饱食度和饱和度一起加，饱和度不超过饱食度
    //生肉和熟肉的数值按原版
    private void eatFood() {
        ItemStack hand = handItem(useHand);
        if (hand == null) return;

        //抗火药水不是食物：喝完变玻璃瓶，给 3 分钟抗火
        if (hand.type == GameMap.POTION_FIRE_RESISTANCE) {
            applyFireResistance(180.0);

            if (hand.count <= 1) {
                setHandItem(useHand, new ItemStack(GameMap.GLASS_BOTTLE, 1));
            } else {
                hand.count--;
                int left = addItemToInventory(GameMap.GLASS_BOTTLE, 1);
                if (left > 0) {
                    spawnDroppedItem(GameMap.GLASS_BOTTLE, left,
                            (int) Math.floor(playerX), (int) Math.floor(playerY));
                }
            }
            return;
        }

        int restore;
        double sat;

        if (hand.type == GameMap.APPLE) {
            restore = 4;
            sat = 2.4;
        } else if (hand.type == GameMap.BREAD) {
            restore = 5;
            sat = 6.0;
        } else if (hand.type == GameMap.BEEF) {
            restore = 3;
            sat = 1.8;
        } else if (hand.type == GameMap.PORKCHOP) {
            restore = 3;
            sat = 1.8;
        } else if (hand.type == GameMap.MUTTON) {
            restore = 2;
            sat = 1.2;
        } else if (hand.type == GameMap.CHICKEN_MEAT) {
            restore = 2;
            sat = 1.2;
        } else if (hand.type == GameMap.COOKED_BEEF) {
            restore = 8;
            sat = 12.8;
        } else if (hand.type == GameMap.COOKED_PORKCHOP) {
            restore = 8;
            sat = 12.8;
        } else if (hand.type == GameMap.COOKED_MUTTON) {
            restore = 6;
            sat = 9.6;
        } else if (hand.type == GameMap.COOKED_CHICKEN) {
            restore = 6;
            sat = 7.2;
        } else if (hand.type == GameMap.CARROT) {
            restore = 3;
            sat = 3.6;
        } else if (hand.type == GameMap.POTATO) {
            restore = 1;
            sat = 0.6;
        } else if (hand.type == GameMap.ROTTEN_FLESH) {
            restore = 4;
            sat = 0.8;
        } else {
            return;
        }

        //饱食度满了就吃不下了
        if (hg >= maxHg) return;

        int eatenType = hand.type;

        hg = Math.min(maxHg, hg + restore);
        saturation = Math.min(hg, saturation + sat);
        foodFlash = 20;

        hand.count--;
        if (hand.count <= 0) setHandItem(useHand, null);

        //生鸡肉 30%、腐肉 80% 概率给 30 秒饥饿效果
        if (eatenType == GameMap.CHICKEN_MEAT && random.nextDouble() < 0.30) {
            applyHungerEffect(30, 0);
        } else if (eatenType == GameMap.ROTTEN_FLESH && random.nextDouble() < 0.80) {
            applyHungerEffect(30, 0);
        }
    }

    //按住右键吃：练满 EAT_SECONDS 才真的吃掉；中途松手、换东西都作废
    private void updateEating(double deltaTime) {
        double seconds = deltaTime * 0.016;

        if (!eating) return;

        ItemStack hand = handItem(useHand);

        //松手了、手里不是刚才那个、吃饱了，都算中断；喝药水不看饱食度
        if (!isRightMouseDown || hand == null || hand.type != eatFoodType
                || (!drinkingPotion && hg >= maxHg)) {
            eating = false;
            drinkingPotion = false;
            eatTime = 0;
            return;
        }

        eatTime += seconds;

        //只有吃东西冒碎屑，喝药水不冒粒子
        if (!drinkingPotion) {
            eatParticleTick -= seconds;

            if (eatParticleTick <= 0) {
                eatParticleTick = 0.12;
                spawnFoodParticles(eatFoodType);
            }
        }

        //嚼完/喝完才真的生效
        if (eatTime >= EAT_SECONDS) {
            eating = false;
            drinkingPotion = false;
            eatTime = 0;
            eatFood();
        }
    }

    //从嘴边撒几粒食物的碎渣
    private void spawnFoodParticles(int foodType) {
        java.awt.image.BufferedImage tex = Textures.ITEM_IMAGES.get(foodType);
        if (tex == null) return;

        //嘴巴的位置：头的下沿，侧身时跟着朝向挪到脸前面
        double mouthX = playerX + 0.25;
        double mouthY = playerY - 1.48;

        boolean movingNow = left || right || (inWaterState && upHeld);
        boolean side = movingNow || swinging || bowAiming || crossbowLoading || crossbowKick > 0;
        if (side) mouthX += facingLeft ? -0.18 : 0.18;

        int cut = Math.max(2, tex.getWidth() / 4);

        for (int i = 0; i < 4; i++) {
            int sx = (int) (Math.random() * Math.max(1, tex.getWidth() - cut));
            int sy = (int) (Math.random() * Math.max(1, tex.getHeight() - cut));

            Particle p = new Particle(
                    mouthX + (Math.random() - 0.5) * 0.12,
                    mouthY + (Math.random() - 0.5) * 0.1,
                    (Math.random() - 0.5) * 0.04,
                    -0.015 - Math.random() * 0.02,
                    10 + (int) (Math.random() * 8),
                    java.awt.Color.WHITE, Math.max(3, blockSize / 9));

            p.image = tex.getSubimage(sx, sy, cut, cut);
            particles.add(p);
        }
    }

    //挖下来会掉什么，-1 表示什么都不掉
    private int dropOf(int blockType) {
        if (blockType == GameMap.COAL_ORE || blockType == GameMap.DEEPSLATE_COAL_ORE) return GameMap.COAL;
        if (blockType == GameMap.COPPER_ORE || blockType == GameMap.DEEPSLATE_COPPER_ORE) return GameMap.RAW_COPPER;
        if (blockType == GameMap.IRON_ORE || blockType == GameMap.DEEPSLATE_IRON_ORE) return GameMap.RAW_IRON;
        if (blockType == GameMap.GOLD_ORE || blockType == GameMap.DEEPSLATE_GOLD_ORE) return GameMap.RAW_GOLD;
        if (blockType == GameMap.DIAMOND_ORE || blockType == GameMap.DEEPSLATE_DIAMOND_ORE) return GameMap.DIAMOND;

        //下界矿石：金矿掉金粒、萤石掉粉，单独按数量处理
        if (blockType == GameMap.NETHER_QUARTZ_ORE) return GameMap.QUARTZ;
        if (blockType == GameMap.NETHER_GOLD_ORE || blockType == GameMap.GLOWSTONE) return -1;

        //石头挖了给圆石，圆石自己掉自己
        if (blockType == GameMap.STONE) return GameMap.COBBLESTONE;

        //耕地和土径挖了都是泥土
        if (blockType == GameMap.FARMLAND || blockType == GameMap.FARMLAND_WET
                || blockType == GameMap.DIRT_PATH) return GameMap.DIRT;

        //草方块挖了给泥土，跟原版一样
        if (blockType == GameMap.GRASS_BLOCK) return GameMap.DIRT;
        if (blockType == GameMap.TORCH) return GameMap.TORCH;

        //火、传送门和基岩不掉东西
        if (blockType == GameMap.FIRE || blockType == GameMap.SOUL_FIRE
                || blockType == GameMap.NETHER_PORTAL
                || blockType == GameMap.BEDROCK) return -1;

        //植物和小麦不算方块，掉落单独处理
        if (BlockRenderer.isPlant(blockType) || BlockRenderer.isCrop(blockType)) return -1;

        //树苗种下去是方块，挖回来统一成物品，才叠得起来
        if (blockType == GameMap.SAPLING_BLOCK) return GameMap.SAPLING;
        if (blockType == GameMap.BIRCH_SAPLING_BLOCK) return GameMap.BIRCH_SAPLING;

        //树叶挖了不给，石头和别的方块掉自己
        if (blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES) return -1;
        if (blockType == GameMap.RED_BED || blockType == GameMap.RED_BED_HEAD) return GameMap.RED_BED;
        if (blockType == GameMap.END_CRYSTAL) return -1;
        if (blockType == GameMap.GLASS) return -1;

        return blockType;
    }

    //这种方块要几级镐才挖得下东西，0 表示空手也行
    private int requiredPickaxe(int blockType) {
        if (blockType == GameMap.STONE || blockType == GameMap.COAL_ORE || blockType == GameMap.FURNACE
                || blockType == GameMap.DEEPSLATE || blockType == GameMap.DEEPSLATE_COAL_ORE
                || blockType == GameMap.SPAWNER || blockType == GameMap.NETHERRACK
                || blockType == GameMap.BLACKSTONE || blockType == GameMap.GILDED_BLACKSTONE
                || blockType == GameMap.NETHER_BRICKS || blockType == GameMap.NETHER_BRICK_STAIRS
                || blockType == GameMap.NETHER_BRICK_FENCE
                || blockType == GameMap.COBBLESTONE_WALL
                || blockType == GameMap.DEEPSLATE_STAIRS
                || blockType == GameMap.DEEPSLATE_SLAB
                || blockType == GameMap.NETHER_BRICK_SLAB
                || blockType == GameMap.END_STONE
                || blockType == GameMap.IRON_BARS
                || blockType == GameMap.NETHER_QUARTZ_ORE || blockType == GameMap.QUARTZ_BLOCK
                || blockType == GameMap.NETHER_GOLD_ORE || blockType == GameMap.MAGMA_BLOCK) return 1;

        if (blockType == GameMap.OBSIDIAN) return 4;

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

    //用掉工具耐久，坏了就从那只手里消失
    private void useToolOnce(int hand) {
        useToolOnce(hand, 1);
    }

    private void useToolOnce(int hand, int uses) {
        if (uses <= 0) return;

        ItemStack item = handItem(hand);
        if (item == null || !GameMap.isTool(item.type)) return;

        item.durability -= uses;
        if (item.durability <= 0) {
            setHandItem(hand, null);
        }
    }

    //按正在挖的方块算耐久：瞬间挖掉的算 0，剑挖普通方块算 2，其他工具算 1
    private int breakDurabilityCost(int itemType, int blockType) {
        if (itemType == GameMap.SHEARS) {
            return blockType == GameMap.FIRE || blockType == GameMap.SOUL_FIRE ? 0 : 1;
        }
        if (!GameMap.isTool(itemType)) return 0;
        if (hardnessOf(blockType) <= 0) return 0;
        if (isSword(itemType)) return 2;
        return 1;
    }

    //按近战武器算耐久：剑和锄 1，斧镐铲 2，剪刀打人不掉
    private int meleeDurabilityCost(int itemType) {
        if (isSword(itemType) || isHoe(itemType)) return 1;
        if (isAxe(itemType) || isPickaxe(itemType) || isShovel(itemType)) return 2;
        return 0;
    }

    //打火石点苦力怕：锁住引信，让它原地攒到爆炸
    private void primeCreeper(Mob creeper, ItemStack flintAndSteel) {
        if (creeper.primed) return;

        creeper.primed = true;
        if (creeper.fuseTime < 0.001) creeper.fuseTime = 0.001;

        useWeaponOnce(flintAndSteel);
        swinging = true;
        swingTime = 0;
    }

    //武器（弓、弩）用一次掉一点耐久，坏了就没了
    private void useWeaponOnce(ItemStack weapon) {
        if (weapon == null) return;

        int max = GameMap.itemDurability(weapon.type);
        if (max <= 0) return;

        weapon.durability--;
        if (weapon.durability > 0) return;

        //坏了：从快捷栏和背包里找出来清掉
        for (int i = 0; i < hotbar.length; i++) {
            if (hotbar[i] == weapon) hotbar[i] = null;
        }
        for (int i = 0; i < storage.length; i++) {
            if (storage[i] == weapon) storage[i] = null;
        }
        if (offhand == weapon) offhand = null;
    }

    //按住左键，钉子钉在同一个格子才累积进度
    private void breakBlock(double deltaTime) {
        if (isLeftMouseDown) {
            boolean isBreak = false;
            int currentGridX = getGridX(mouseX);
            int currentGridY = getGridY(mouseY);

            int targetBlock = gameMap.getBlock(currentGridX, currentGridY, currentLayer);
            boolean targetTop = cursorTopHalf(currentGridX, currentGridY);

            if (!isValidGrid(currentGridX, currentGridY) || targetBlock == GameMap.AIR
                    || !isWithinReach(currentGridX, currentGridY)) {
                breakProgress = 0;
                breakTargetX = -1;
                return;
            }

            //龙蛋挖不掉：刚开始挖就瞬移到附近的完整方块上
            if (targetBlock == GameMap.DRAGON_EGG) {
                teleportDragonEgg(currentGridX, currentGridY, currentLayer);
                breakProgress = 0;
                breakTargetX = -1;
                return;
            }

            //半砖只挖光标选中的那一半；单砖点空的那半不算挖到
            if (GameMap.isSlabBlock(targetBlock)) {
                int state = gameMap.getSlabState(currentGridX, currentGridY, currentLayer);
                boolean selectedExists = state == GameMap.SLAB_DOUBLE
                        || (state == GameMap.SLAB_BOTTOM && !targetTop)
                        || (state == GameMap.SLAB_TOP && targetTop);
                if (!selectedExists) {
                    breakProgress = 0;
                    breakTargetX = -1;
                    return;
                }
            }

            if (hasBlockBelow(currentGridX, currentGridY, currentLayer)) {
                breakProgress = 0;
                breakTargetX = -1;
                return;
            }

            if (currentGridX != breakTargetX || currentGridY != breakTargetY
                    || (GameMap.isSlabBlock(targetBlock) && targetTop != breakTargetTop)) {
                breakTargetX = currentGridX;
                breakTargetY = currentGridY;
                breakTargetTop = targetTop;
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

                if (isBedBlock(brokenType)) {
                    removeBedPartner(currentGridX, currentGridY, currentLayer, brokenType);
                }
                if (GameMap.isDoorBlock(brokenType)) {
                    int baseY = gameMap.doorBaseY(currentGridX, currentGridY, currentLayer);
                    gameMap.setBlock(currentGridX, baseY, currentLayer, GameMap.AIR);
                    gameMap.setBlock(currentGridX, baseY - 1, currentLayer, GameMap.AIR);
                } else if (GameMap.isSlabBlock(brokenType)
                        && gameMap.getSlabState(currentGridX, currentGridY, currentLayer)
                        == GameMap.SLAB_DOUBLE) {
                    //双半砖只掉选中的那一半，另一半留下
                    gameMap.setSlabState(currentGridX, currentGridY, currentLayer,
                            targetTop ? GameMap.SLAB_BOTTOM : GameMap.SLAB_TOP);
                } else {
                    gameMap.setBlock(currentGridX, currentGridY, currentLayer, GameMap.AIR);
                }

                //支撑方块没了，贴在上面的梯子/按钮/拉杆/压力板也跟着掉
                checkComponentSupportAfterBreak(currentGridX, currentGridY, currentLayer);

                //末地水晶碎了会爆炸，顺便把龙打疼并让它来扫射
                if (brokenType == GameMap.END_CRYSTAL) {
                    onEndCrystalDestroyed(currentGridX, currentGridY, currentLayer);
                }

                //能不能挖下东西，取决于手上有没有对路的镐
                int drop = dropOf(brokenType);

                //砂砾有一成几率掉燧石
                if (brokenType == GameMap.GRAVEL && random.nextDouble() < 0.1) {
                    drop = GameMap.FLINT;
                }

                //镶金黑石：有镐时一成概率掉 2~5 金粒，否则掉自己
                if (brokenType == GameMap.GILDED_BLACKSTONE
                        && canHarvest(brokenType) && random.nextDouble() < 0.1) {
                    drop = -1;
                    spawnDroppedItem(GameMap.GOLD_NUGGET, 2 + random.nextInt(4),
                            currentGridX, currentGridY);
                }

                if (drop != -1 && canHarvest(brokenType)) {
                    spawnDroppedItem(drop, 1, currentGridX, currentGridY);
                }

                //萤石掉 2~4 萤石粉，下界金矿掉 2~6 金粒
                if (brokenType == GameMap.GLOWSTONE) {
                    spawnDroppedItem(GameMap.GLOWSTONE_DUST, 2 + random.nextInt(3),
                            currentGridX, currentGridY);
                } else if (brokenType == GameMap.NETHER_GOLD_ORE && canHarvest(brokenType)) {
                    spawnDroppedItem(GameMap.GOLD_NUGGET, 2 + random.nextInt(5),
                            currentGridX, currentGridY);
                }

                ItemStack breakTool = handItem(0);
                useToolOnce(0, breakTool == null ? 0
                        : breakDurabilityCost(breakTool.type, brokenType));

                //挖碎了就崩几块碎屑
                spawnBlockParticles(brokenType, currentGridX, currentGridY);

                //草和蕨的掉落单独算
                if (BlockRenderer.isPlant(brokenType)) {
                    dropPlantLoot(brokenType, currentGridX, currentGridY);
                }

                //作物：按种类和生长阶段给收获物
                if (BlockRenderer.isCrop(brokenType)) {
                    dropCropLoot(brokenType, currentGridX, currentGridY, currentLayer);
                }

                //树叶的掉落单独算
                if (brokenType == GameMap.LEAVES || brokenType == GameMap.BIRCH_LEAVES) {
                    dropLeavesLoot(brokenType, currentGridX, currentGridY);
                }

                //不管拆掉什么，附近悬空的沙子都得塌
                checkFloatingSand(currentGridX, currentGridY, 8);

                //拆的是熔炉就把里面的东西全吐出来
                if (brokenType == GameMap.FURNACE) {
                    dropFurnaceContents(currentGridX, currentGridY);
                }

                //拆箱子只倒出这一半自己的东西，另一半留在原地
                if (brokenType == GameMap.CHEST) {
                    dropChestContents(currentGridX, currentGridY, currentLayer);
                }

                //挖掉黑曜石框后，框着的下界传送门跟着消失
                if (brokenType == GameMap.OBSIDIAN) {
                    removeBrokenNetherPortals(currentGridX, currentGridY, currentLayer);
                }

                //拆完顺手看一眼上面那格还站不站得住
                checkTorchSupport(currentGridX, currentGridY - 1, currentLayer);
                checkTorchSupport(currentGridX, currentGridY, currentLayer);

                //破坏方块：原版每次 0.005 消耗值
                addExhaustion(0.005);

                breakProgress = 0;
                breakTargetX = -1;
            }
        } else {
            breakProgress = 0;
        }
    }

    private boolean hasBackgroundFullBlock(int gridX, int gridY, int layer) {
        for (int l = layer + 1; l < GameMap.OUTER_LAYER; l++) {
            if (isFullBlockForDragonEgg(gridX, gridY, l)) return true;
        }
        return false;
    }

    private boolean hasFullSupport(int gridX, int gridY, int layer) {
        return isFullBlockForDragonEgg(gridX, gridY, layer);
    }

    private void dropAttachedComponent(int x, int y, int layer, int block) {
        if (block == GameMap.AIR) return;
        gameMap.setBlock(x, y, layer, GameMap.AIR);
        spawnDroppedItem(block, 1, x, y);
    }

    private void checkComponentSupportAfterBreak(int x, int y, int layer) {
        //后层方块没了，前面的梯子和背面按钮/拉杆跟着掉
        for (int l = 0; l < layer; l++) {
            int block = gameMap.getBlock(x, y, l);
            if (block == GameMap.LADDER && !hasBackgroundFullBlock(x, y, l)) {
                dropAttachedComponent(x, y, l, block);
            } else if ((GameMap.isButtonBlock(block) || block == GameMap.LEVER)
                    && gameMap.componentOrientation(x, y, l) == GameMap.REDSTONE_BACK
                    && !hasBackgroundFullBlock(x, y, l)) {
                dropAttachedComponent(x, y, l, block);
            }
        }

        //压力板下面的方块没了
        int above = gameMap.getBlock(x, y - 1, layer);
        if (GameMap.isPressurePlateBlock(above) && !isFullBlockForDragonEgg(x, y, layer)) {
            dropAttachedComponent(x, y - 1, layer, above);
        }

        //挂在被挖方块左右/下面的按钮或拉杆
        int left = gameMap.getBlock(x - 1, y, layer);
        if ((GameMap.isButtonBlock(left) || left == GameMap.LEVER)
                && gameMap.componentOrientation(x - 1, y, layer) == GameMap.REDSTONE_RIGHT
                && !isFullBlockForDragonEgg(x, y, layer)) {
            dropAttachedComponent(x - 1, y, layer, left);
        }
        int right = gameMap.getBlock(x + 1, y, layer);
        if ((GameMap.isButtonBlock(right) || right == GameMap.LEVER)
                && gameMap.componentOrientation(x + 1, y, layer) == GameMap.REDSTONE_LEFT
                && !isFullBlockForDragonEgg(x, y, layer)) {
            dropAttachedComponent(x + 1, y, layer, right);
        }
        int aboveBlock = gameMap.getBlock(x, y - 1, layer);
        if ((GameMap.isButtonBlock(aboveBlock) || aboveBlock == GameMap.LEVER)
                && gameMap.componentOrientation(x, y - 1, layer) == GameMap.REDSTONE_DOWN
                && !isFullBlockForDragonEgg(x, y, layer)) {
            dropAttachedComponent(x, y - 1, layer, aboveBlock);
        }

        //门下面的支撑没了，两格门一起掉
        int doorAbove = gameMap.getBlock(x, y - 1, layer);
        if (GameMap.isDoorBlock(doorAbove)
                && gameMap.doorBaseY(x, y - 1, layer) == y - 1) {
            gameMap.setBlock(x, y - 1, layer, GameMap.AIR);
            gameMap.setBlock(x, y - 2, layer, GameMap.AIR);
            spawnDroppedItem(doorAbove, 1, x, y - 1);
        }
    }

    private void consumeHeldItem(ItemStack item) {
        item.count--;
        if (item.count <= 0) setHandItem(useHand, null);
    }

    private boolean tryPlaceLadder(int gridX, int gridY, int layer, ItemStack item) {
        if (gameMap.getBlock(gridX, gridY, layer) != GameMap.AIR) return false;
        if (!hasBackgroundFullBlock(gridX, gridY, layer)) return false;

        gameMap.setBlock(gridX, gridY, layer, GameMap.LADDER);
        consumeHeldItem(item);
        swinging = true;
        swingTime = 0;
        return true;
    }

    private boolean tryPlaceDoor(int gridX, int gridY, int layer, ItemStack item) {
        if (gridY <= 0 || gameMap.getBlock(gridX, gridY, layer) != GameMap.AIR
                || gameMap.getBlock(gridX, gridY - 1, layer) != GameMap.AIR) return false;
        if (!isSolidAt(gridX, gridY + 1, layer)) return false;

        int type = item.type;
        boolean left = cursorLeftHalf(gridX, gridY);
        gameMap.setBlock(gridX, gridY, layer, type);
        gameMap.setBlock(gridX, gridY - 1, layer, type);
        gameMap.registerDoor(gridX, gridY, layer, left);
        consumeHeldItem(item);
        swinging = true;
        swingTime = 0;
        return true;
    }

    private boolean tryPlacePressurePlate(int gridX, int gridY, int layer, ItemStack item) {
        if (gameMap.getBlock(gridX, gridY, layer) != GameMap.AIR) return false;
        if (!isFullBlockForDragonEgg(gridX, gridY + 1, layer)) return false;

        gameMap.setBlock(gridX, gridY, layer, item.type);
        gameMap.registerPlate(gridX, gridY, layer);
        consumeHeldItem(item);
        swinging = true;
        swingTime = 0;
        return true;
    }

    private int redstoneInstallationOrientation(int gridX, int gridY, int layer) {
        boolean leftSupport = isFullBlockForDragonEgg(gridX - 1, gridY, layer);
        boolean rightSupport = isFullBlockForDragonEgg(gridX + 1, gridY, layer);
        boolean belowSupport = isFullBlockForDragonEgg(gridX, gridY + 1, layer);
        boolean backSupport = hasBackgroundFullBlock(gridX, gridY, layer);

        boolean leftHalf = cursorLeftHalf(gridX, gridY);
        boolean topHalf = cursorTopHalf(gridX, gridY);
        int orientation = -1;

        if (backSupport && cursorCenter(gridX, gridY)) orientation = GameMap.REDSTONE_BACK;
        else if (leftHalf && leftSupport) orientation = GameMap.REDSTONE_LEFT;
        else if (!leftHalf && rightSupport) orientation = GameMap.REDSTONE_RIGHT;
        else if (!topHalf && belowSupport) orientation = GameMap.REDSTONE_DOWN;
        else if (backSupport) orientation = GameMap.REDSTONE_BACK;
        else if (leftSupport) orientation = GameMap.REDSTONE_LEFT;
        else if (rightSupport) orientation = GameMap.REDSTONE_RIGHT;
        else if (belowSupport) orientation = GameMap.REDSTONE_DOWN;
        return orientation;
    }

    private boolean tryPlaceRedstoneComponent(int gridX, int gridY, int layer, ItemStack item) {
        if (gameMap.getBlock(gridX, gridY, layer) != GameMap.AIR) return false;

        int orientation = redstoneInstallationOrientation(gridX, gridY, layer);
        if (orientation < 0) return false;

        gameMap.setBlock(gridX, gridY, layer, item.type);
        gameMap.setComponentOrientation(gridX, gridY, layer, orientation);
        consumeHeldItem(item);
        swinging = true;
        swingTime = 0;
        return true;
    }

    //编号在方块区间里才能放到地上
    private boolean isBlock(ItemStack currentItem) {
        //树苗是物品，但能当方块种下去
        if (currentItem.type == GameMap.SAPLING) return true;
        if (currentItem.type == GameMap.BIRCH_SAPLING) return true;

        return GameMap.isBlockType(currentItem.type);
    }

    //半砖物品只有一个编号，放的时候按光标决定上半/下半；同一材料能叠成双半砖
    private int slabPlacementState(int gridX, int gridY, int layer, int slabId, boolean top) {
        int here = gameMap.getBlock(gridX, gridY, layer);
        if (here == GameMap.AIR || here == GameMap.WATER || here == GameMap.LAVA) {
            return top ? GameMap.SLAB_TOP : GameMap.SLAB_BOTTOM;
        }
        if (here == slabId) {
            int oldState = gameMap.getSlabState(gridX, gridY, layer);
            if (top && oldState == GameMap.SLAB_BOTTOM) return GameMap.SLAB_DOUBLE;
            if (!top && oldState == GameMap.SLAB_TOP) return GameMap.SLAB_DOUBLE;
        }
        return -1;
    }

    private boolean tryPlaceSlab(int gridX, int gridY, int layer, ItemStack item, boolean top) {
        int slabId = item.type;
        if (!GameMap.isSlabBlock(slabId)) return false;

        int state = slabPlacementState(gridX, gridY, layer, slabId, top);
        if (state < 0) return false;

        if (layer == 0 && playerOccupiesCell(gridX, gridY)) return false;

        gameMap.setBlock(gridX, gridY, layer, slabId);
        gameMap.setSlabState(gridX, gridY, layer, state);

        item.count--;
        if (item.count <= 0) setHandItem(useHand, null);

        swinging = true;
        swingTime = 0;
        return true;
    }

    //右键放方块，放完扣数量
    private boolean isBedBlock(int block) {
        return block == GameMap.RED_BED || block == GameMap.RED_BED_HEAD;
    }

    //放置方块时看光标在玩家左边还是右边，不沿用上一帧走动/挖掘的朝向
    private boolean placementFacingLeft() {
        double mouseWorldX = cameraX + mouseX / (double) blockSize;
        return mouseWorldX < playerX + 0.25;
    }

    //鼠标落在目标格的上半还是下半、左半还是右半
    private boolean cursorTopHalf(int gridX, int gridY) {
        double mouseWorldY = cameraY + mouseY / (double) blockSize;
        return mouseWorldY - gridY < 0.5;
    }

    private boolean cursorCenter(int gridX, int gridY) {
        double mouseWorldX = cameraX + mouseX / (double) blockSize;
        double mouseWorldY = cameraY + mouseY / (double) blockSize;
        return Math.abs(mouseWorldX - gridX - 0.5) < 0.2
                && Math.abs(mouseWorldY - gridY - 0.5) < 0.2;
    }

    private boolean cursorLeftHalf(int gridX, int gridY) {
        double mouseWorldX = cameraX + mouseX / (double) blockSize;
        return mouseWorldX - gridX < 0.5;
    }

    private int[] bedPartner(int x, int y, int layer, int blockType) {
        int other = blockType == GameMap.RED_BED ? GameMap.RED_BED_HEAD : GameMap.RED_BED;
        int partnerDx = gameMap.getBedPartnerDx(x, y, layer);

        if (partnerDx != 0) {
            int nx = x + partnerDx;
            return gameMap.getBlock(nx, y, layer) == other ? new int[]{nx, y} : null;
        }

        //旧存档没有方向记录，才退回到看左右邻居
        if (gameMap.getBlock(x - 1, y, layer) == other) return new int[]{x - 1, y};
        if (gameMap.getBlock(x + 1, y, layer) == other) return new int[]{x + 1, y};
        return null;
    }

    private void removeBedPartner(int x, int y, int layer, int blockType) {
        int[] partner = bedPartner(x, y, layer, blockType);
        gameMap.clearBedCell(x, y, layer);
        if (partner != null) {
            gameMap.setBlock(partner[0], partner[1], layer, GameMap.AIR);
            gameMap.clearBedCell(partner[0], partner[1], layer);
        }
    }

    private boolean hasSupportBelowAt(int x, int y, int layer) {
        if (y + 1 >= mapHeigh) return true;
        return isSolidAt(x, y + 1, layer);
    }

    private boolean playerOccupiesCell(int x, int y) {
        int pLeft = (int) playerX;
        int pRight = (int) (playerX + 0.5);
        int pTop = (int) (playerY - 1.9);
        int pBottom = (int) playerY;
        return x >= pLeft && x <= pRight && y >= pTop && y <= pBottom;
    }

    //床：脚放在准星格，头朝玩家面向的方向
    private boolean tryPlaceBed(int footX, int footY, int layer, ItemStack item) {
        int headX = footX + (placementFacingLeft() ? -1 : 1);

        if (!isValidGrid(footX, footY) || !isValidGrid(headX, footY)) return false;
        if (gameMap.getBlock(footX, footY, layer) != GameMap.AIR
                || gameMap.getBlock(headX, footY, layer) != GameMap.AIR) return false;
        if (hasBlockBelow(footX, footY, layer) || hasBlockBelow(headX, footY, layer)) return false;
        if (!hasSupportBelowAt(footX, footY, layer)
                || !hasSupportBelowAt(headX, footY, layer)) return false;
        if (layer == 0 && (playerOccupiesCell(footX, footY) || playerOccupiesCell(headX, footY))) {
            return false;
        }

        gameMap.setBlock(footX, footY, layer, GameMap.RED_BED);
        gameMap.setBlock(headX, footY, layer, GameMap.RED_BED_HEAD);
        gameMap.setBedPair(footX, footY, headX, footY, layer);

        item.count--;
        if (item.count <= 0) setHandItem(useHand, null);

        swinging = true;
        swingTime = 0;
        return true;
    }

    private double distanceToBed(int x, int y, int layer) {
        double cx = x + 0.5;
        double cy = y + 0.5;
        double best = Math.sqrt((playerX - cx) * (playerX - cx)
                + (playerY - cy) * (playerY - cy));

        int block = gameMap.getBlock(x, y, layer);
        int[] partner = bedPartner(x, y, layer, block);
        if (partner != null) {
            double px = partner[0] + 0.5;
            double py = partner[1] + 0.5;
            best = Math.min(best, Math.sqrt((playerX - px) * (playerX - px)
                    + (playerY - py) * (playerY - py)));
        }
        return best;
    }

    private boolean monsterNearBed(int x, int y, int layer) {
        double cx = x + 0.5;
        double cy = y + 0.5;

        for (Mob m : mobs) {
            if (m.health <= 0 || m.dying || m.friendly()) continue;
            double dx = m.x - cx;
            double dy = (m.y - m.height() / 2) - cy;
            if (dx * dx + dy * dy <= 8.0 * 8.0) return true;
        }
        return false;
    }

    private boolean tryUseBed(int x, int y, int layer) {
        int block = gameMap.getBlock(x, y, layer);
        if (!isBedBlock(block)) return false;

        if (distanceToBed(x, y, layer) > 3.0) {
            showActionMessage("离床太远", 2.0);
            return true;
        }

        //目前只有下界维度；以后接末地时，这里一起走爆炸分支
        if (gameMap.isNether() || gameMap.isEnd()) {
            explodeBed(x, y, layer, block);
            return true;
        }

        if (monsterNearBed(x, y, layer)) {
            showActionMessage("你现在不能休息，周围有怪物在游荡", 2.5);
            return true;
        }

        if (!isNight() && weather != WEATHER_THUNDER) {
            showActionMessage("你只能在夜间或雷雨时入睡", 2.0);
            return true;
        }

        worldTime = 0.0;
        gameDay++;
        return true;
    }

    private void plantBlock() {
        if (isRightMouseDown) {
            int gridX = getGridX(mouseX);
            int gridY = getGridY(mouseY);

            if (!isValidGrid(gridX, gridY) || !isWithinReach(gridX, gridY)) return;

            if (hasBlockBelow(gridX, gridY, currentLayer)) return;

            ItemStack currentItem = handItem(useHand);
            if (currentItem == null || currentItem.count <= 0) return;

            //锄头整成耕地，铲子压成土径
            int groundType = gameMap.getBlock(gridX, gridY, currentLayer);

            boolean soil = groundType == GameMap.DIRT || groundType == GameMap.GRASS_BLOCK;

            if (soil && isHoe(currentItem.type)) {
                gameMap.setBlock(gridX, gridY, currentLayer, GameMap.FARMLAND);

                useToolOnce(useHand);

                swinging = true;
                swingTime = 0;
                return;
            }

            if (soil && isShovel(currentItem.type)) {
                gameMap.setBlock(gridX, gridY, currentLayer, GameMap.DIRT_PATH);

                useToolOnce(useHand);

                swinging = true;
                swingTime = 0;
                return;
            }

            int here = gameMap.getBlock(gridX, gridY, currentLayer);

            if (currentItem.type == GameMap.RED_BED) {
                tryPlaceBed(gridX, gridY, currentLayer, currentItem);
                return;
            }

            //拿刷怪蛋点地，就生一只出来
            int mobType = mobTypeOfEgg(currentItem.type);

            if (mobType >= 0) {
                //y 是脚底：点的那格当地面，脚站在它顶上
                mobs.add(new Mob(mobType, gridX + 0.5, gridY));

                currentItem.count--;
                if (currentItem.count <= 0) setHandItem(useHand, null);

                swinging = true;
                swingTime = 0;
                return;
            }

            //种子/胡萝卜/马铃薯只能点在耕地上，是物品不是方块，得放在 isBlock 判断之前
            int cropBlock = currentItem.type == GameMap.WHEAT_SEEDS ? GameMap.WHEAT
                    : currentItem.type == GameMap.CARROT ? GameMap.CARROT_CROP
                    : currentItem.type == GameMap.POTATO ? GameMap.POTATO_CROP
                    : -1;

            if (cropBlock != -1) {
                int ground = gameMap.getBlock(gridX, gridY + 1, currentLayer);

                if (ground != GameMap.FARMLAND && ground != GameMap.FARMLAND_WET) return;

                if (here != GameMap.AIR) return;

                gameMap.plantCrop(gridX, gridY, currentLayer, cropBlock);

                //胡萝卜和马铃薯本身也能吃，种下去就把刚才的进食动作停掉
                eating = false;
                eatTime = 0;

                currentItem.count--;
                if (currentItem.count <= 0) setHandItem(useHand, null);

                swinging = true;
                swingTime = 0;
                return;
            }

            //打火石：先看点的是不是黑曜石传送门框，不是就在空气里生火
            if (currentItem.type == GameMap.FLINT_AND_STEEL) {
                if (here == GameMap.TNT) {
                    primeTntBlock(gridX, gridY, currentLayer, 4.0);
                    useWeaponOnce(currentItem);
                    isRightMouseDown = false;
                    swinging = true;
                    swingTime = 0;
                    return;
                }

                if (tryLightNetherPortal(gridX, gridY, currentLayer)) {
                    useWeaponOnce(currentItem);

                    swinging = true;
                    swingTime = 0;
                    return;
                }

                if (here != GameMap.AIR) return;
                if (!isSolidAt(gridX, gridY + 1, currentLayer)) return;

                gameMap.setBlock(gridX, gridY, currentLayer,
                        GameMap.fireForSupport(gameMap.getBlock(gridX, gridY + 1, currentLayer)));
                useWeaponOnce(currentItem);

                swinging = true;
                swingTime = 0;
                return;
            }

            if (!isBlock(currentItem)) return;

            if (currentItem.type == GameMap.LADDER) {
                tryPlaceLadder(gridX, gridY, currentLayer, currentItem);
                return;
            }
            if (GameMap.isDoorBlock(currentItem.type)) {
                tryPlaceDoor(gridX, gridY, currentLayer, currentItem);
                return;
            }
            if (GameMap.isButtonBlock(currentItem.type) || currentItem.type == GameMap.LEVER) {
                tryPlaceRedstoneComponent(gridX, gridY, currentLayer, currentItem);
                return;
            }
            if (GameMap.isPressurePlateBlock(currentItem.type)) {
                tryPlacePressurePlate(gridX, gridY, currentLayer, currentItem);
                return;
            }

            //草和蕨只能种在泥土或草方块上
            if (BlockRenderer.isPlant(currentItem.type)) {
                int below = gameMap.getBlock(gridX, gridY + 1, currentLayer);

                if (below != GameMap.DIRT && below != GameMap.GRASS_BLOCK) return;
            }

            //树苗只能种在泥土或草方块上
            if (currentItem.type == GameMap.SAPLING || currentItem.type == GameMap.BIRCH_SAPLING) {
                int below = gameMap.getBlock(gridX, gridY + 1, currentLayer);

                if (below != GameMap.DIRT && below != GameMap.GRASS_BLOCK) return;
            }

            //火把要么底下有东西托着，要么背后（背景层）有方块可以插
            if (currentItem.type == GameMap.TORCH
                    && !hasSupportBelow(gridX, gridY)
                    && !hasBackgroundBlock(gridX, gridY)) return;

            //半砖先按光标在目标格的上半还是下半来放
            if (GameMap.isSlabBlock(currentItem.type)) {
                tryPlaceSlab(gridX, gridY, currentLayer, currentItem,
                        cursorTopHalf(gridX, gridY));
                return;
            }

            //空气能放；水和岩浆也能放，直接顶掉那格流体
            if (here == GameMap.AIR || here == GameMap.WATER || here == GameMap.LAVA) {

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
                int placeType = currentItem.type;

                if (currentItem.type == GameMap.SAPLING) placeType = GameMap.SAPLING_BLOCK;
                if (currentItem.type == GameMap.BIRCH_SAPLING) placeType = GameMap.BIRCH_SAPLING_BLOCK;

                gameMap.setBlock(gridX, gridY, currentLayer, placeType);
                if (GameMap.isTrapdoorBlock(placeType)) {
                    //活板门按点击的上/下半格放；同一格只放一个，不像半砖那样叠两个
                    gameMap.setTrapdoorTop(gridX, gridY, currentLayer, cursorTopHalf(gridX, gridY));
                }
                if (GameMap.isStairsBlock(placeType)) {
                    //点哪半边，哪半边就是实心；缺口在斜对角
                    gameMap.setStairsFlipped(gridX, gridY, currentLayer,
                            cursorLeftHalf(gridX, gridY));
                    gameMap.setStairsInverted(gridX, gridY, currentLayer,
                            cursorTopHalf(gridX, gridY));
                }
                currentItem.count--;
                if (currentItem.count <= 0) setHandItem(useHand, null);

                //放箱子时没按潜行，才尝试和旁边的箱子合成大箱子
                if (placeType == GameMap.CHEST) {
                    pairNewChest(gridX, gridY, currentLayer);
                }

                //放下去也挥一下手
                swinging = true;
                swingTime = 0;

                //空中放沙子会直接往下掉
                checkSandAt(gridX, gridY, currentLayer);
            }
        }
    }

    //=====下界传送门=====
    private static final int NETHER_PORTAL_MAX_WIDTH = 21;
    private static final int NETHER_PORTAL_MAX_HEIGHT = 21;

    //打火石点框里或者黑曜石框本身，都试着找一圈完整的框
    private boolean tryLightNetherPortal(int clickX, int clickY, int layer) {
        int[][] around = {
                {0, 0}, {0, -1}, {0, 1}, {-1, 0}, {1, 0}
        };

        for (int[] offset : around) {
            if (lightNetherPortalAtInterior(clickX + offset[0], clickY + offset[1], layer)) {
                return true;
            }
        }

        return false;
    }

    //从框内某一格往四周找到黑曜石边，内部至少 2×3
    private boolean lightNetherPortalAtInterior(int ix, int iy, int layer) {
        if (gameMap.getBlock(ix, iy, layer) != GameMap.AIR) return false;

        int leftAir = ix;
        while (leftAir > 0 && gameMap.getBlock(leftAir - 1, iy, layer) == GameMap.AIR) leftAir--;
        int leftFrame = leftAir - 1;
        if (leftFrame < 0 || gameMap.getBlock(leftFrame, iy, layer) != GameMap.OBSIDIAN) return false;

        int rightAir = ix;
        while (rightAir + 1 < mapWidth
                && gameMap.getBlock(rightAir + 1, iy, layer) == GameMap.AIR) rightAir++;
        int rightFrame = rightAir + 1;
        if (rightFrame >= mapWidth
                || gameMap.getBlock(rightFrame, iy, layer) != GameMap.OBSIDIAN) return false;

        int topAir = iy;
        while (topAir > 0 && gameMap.getBlock(ix, topAir - 1, layer) == GameMap.AIR) topAir--;
        int topFrame = topAir - 1;
        if (topFrame < 0 || gameMap.getBlock(ix, topFrame, layer) != GameMap.OBSIDIAN) return false;

        int bottomAir = iy;
        while (bottomAir + 1 < mapHeigh
                && gameMap.getBlock(ix, bottomAir + 1, layer) == GameMap.AIR) bottomAir++;
        int bottomFrame = bottomAir + 1;
        if (bottomFrame >= mapHeigh
                || gameMap.getBlock(ix, bottomFrame, layer) != GameMap.OBSIDIAN) return false;

        int minX = leftFrame + 1;
        int maxX = rightFrame - 1;
        int minY = topFrame + 1;
        int maxY = bottomFrame - 1;

        int width = maxX - minX + 1;
        int height = maxY - minY + 1;

        if (width < 2 || height < 3) return false;
        if (width > NETHER_PORTAL_MAX_WIDTH || height > NETHER_PORTAL_MAX_HEIGHT) return false;

        //上下边框、左右边框都要是黑曜石，框内必须全是空气
        for (int x = minX; x <= maxX; x++) {
            if (gameMap.getBlock(x, minY - 1, layer) != GameMap.OBSIDIAN) return false;
            if (gameMap.getBlock(x, maxY + 1, layer) != GameMap.OBSIDIAN) return false;

            for (int y = minY; y <= maxY; y++) {
                if (gameMap.getBlock(x, y, layer) != GameMap.AIR) return false;
            }
        }

        for (int y = minY; y <= maxY; y++) {
            if (gameMap.getBlock(minX - 1, y, layer) != GameMap.OBSIDIAN) return false;
            if (gameMap.getBlock(maxX + 1, y, layer) != GameMap.OBSIDIAN) return false;
        }

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                gameMap.setBlock(x, y, layer, GameMap.NETHER_PORTAL);
            }
        }

        return true;
    }

    private int[] netherPortalBounds(int px, int py, int layer) {
        if (gameMap.getBlock(px, py, layer) != GameMap.NETHER_PORTAL) return null;

        int minX = px;
        while (minX > 0 && gameMap.getBlock(minX - 1, py, layer) == GameMap.NETHER_PORTAL) minX--;

        int maxX = px;
        while (maxX + 1 < mapWidth
                && gameMap.getBlock(maxX + 1, py, layer) == GameMap.NETHER_PORTAL) maxX++;

        int minY = py;
        while (minY > 0 && gameMap.getBlock(px, minY - 1, layer) == GameMap.NETHER_PORTAL) minY--;

        int maxY = py;
        while (maxY + 1 < mapHeigh
                && gameMap.getBlock(px, maxY + 1, layer) == GameMap.NETHER_PORTAL) maxY++;

        return new int[]{minX, minY, maxX, maxY};
    }

    private boolean isNetherPortalFrameValid(int px, int py, int layer) {
        int[] bounds = netherPortalBounds(px, py, layer);
        if (bounds == null) return false;

        int minX = bounds[0];
        int minY = bounds[1];
        int maxX = bounds[2];
        int maxY = bounds[3];

        if (maxX - minX + 1 < 2 || maxY - minY + 1 < 3) return false;

        for (int x = minX; x <= maxX; x++) {
            if (gameMap.getBlock(x, minY - 1, layer) != GameMap.OBSIDIAN) return false;
            if (gameMap.getBlock(x, maxY + 1, layer) != GameMap.OBSIDIAN) return false;

            for (int y = minY; y <= maxY; y++) {
                if (gameMap.getBlock(x, y, layer) != GameMap.NETHER_PORTAL) return false;
            }
        }

        for (int y = minY; y <= maxY; y++) {
            if (gameMap.getBlock(minX - 1, y, layer) != GameMap.OBSIDIAN) return false;
            if (gameMap.getBlock(maxX + 1, y, layer) != GameMap.OBSIDIAN) return false;
        }

        return true;
    }

    private void clearNetherPortalAt(int px, int py, int layer) {
        int[] bounds = netherPortalBounds(px, py, layer);
        if (bounds == null) return;

        for (int x = bounds[0]; x <= bounds[2]; x++) {
            for (int y = bounds[1]; y <= bounds[3]; y++) {
                if (gameMap.getBlock(x, y, layer) == GameMap.NETHER_PORTAL) {
                    gameMap.setBlock(x, y, layer, GameMap.AIR);
                }
            }
        }
    }

    //黑曜石框被挖掉后，附近不再完整的传送门要跟着灭掉
    private void removeBrokenNetherPortals(int x, int y, int layer) {
        for (int dx = -24; dx <= 24; dx++) {
            for (int dy = -24; dy <= 24; dy++) {
                int px = x + dx;
                int py = y + dy;
                if (px < 0 || py < 0 || px >= mapWidth || py >= mapHeigh) continue;
                if (gameMap.getBlock(px, py, layer) != GameMap.NETHER_PORTAL) continue;

                if (!isNetherPortalFrameValid(px, py, layer)) {
                    clearNetherPortalAt(px, py, layer);
                }
            }
        }
    }

    //拿桶右键：空桶舀水源/岩浆源，水桶岩浆桶往外倒
    private boolean useBucketOnBlock(int handIndex) {
        int gx = getGridX(mouseX);
        int gy = getGridY(mouseY);

        if (!isValidGrid(gx, gy) || !isWithinReach(gx, gy)) return false;

        ItemStack bucket = handItem(handIndex);
        if (bucket == null) return false;

        int here = gameMap.getBlock(gx, gy, currentLayer);

        if (bucket.type == GameMap.BUCKET) {
            //只舀水源，流动的水不行
            if (here == GameMap.WATER && gameMap.getWaterLevel(gx, gy, currentLayer) == 0) {
                gameMap.setBlock(gx, gy, currentLayer, GameMap.AIR);
                setHandItem(handIndex, new ItemStack(GameMap.WATER_BUCKET, 1));
                return true;
            }

            if (here == GameMap.LAVA) {
                gameMap.setBlock(gx, gy, currentLayer, GameMap.AIR);
                setHandItem(handIndex, new ItemStack(GameMap.LAVA_BUCKET, 1));
                return true;
            }

            return false;
        }

        //水桶、岩浆桶：空气或者原来的流体都能顶掉
        if (bucket.type != GameMap.WATER_BUCKET && bucket.type != GameMap.LAVA_BUCKET) return false;

        if (here != GameMap.AIR && here != GameMap.WATER && here != GameMap.LAVA) return false;

        //下界没有水：水桶倒下去立刻蒸发，只留下空桶
        if (bucket.type == GameMap.WATER_BUCKET && gameMap.isNether()) {
            if (here == GameMap.WATER) {
                gameMap.setBlock(gx, gy, currentLayer, GameMap.AIR);
                gameMap.setWaterLevel(gx, gy, currentLayer, 0);
            }

            spawnEvaporateParticles(gx, gy);
            setHandItem(handIndex, new ItemStack(GameMap.BUCKET, 1));
            swinging = true;
            swingTime = 0;
            return true;
        }

        if (bucket.type == GameMap.WATER_BUCKET) {
            gameMap.setBlock(gx, gy, currentLayer, GameMap.WATER);
            gameMap.setWaterLevel(gx, gy, currentLayer, 0);
        } else {
            gameMap.setBlock(gx, gy, currentLayer, GameMap.LAVA);
        }

        setHandItem(handIndex, new ItemStack(GameMap.BUCKET, 1));

        swinging = true;
        swingTime = 0;
        return true;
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

        spawnDroppedItem(stack.type, stack.count, gridX, gridY,
                stack.durability, GameMap.itemDurability(stack.type) > 0);
    }

    //作物收获：熟透按原版数量掉，没熟只掉一个
    private void dropCropLoot(int cropType, int gridX, int gridY, int layer) {
        dropCropLootByStage(cropType, gameMap.getCropStage(gridX, gridY, layer), gridX, gridY);
    }

    private void dropCropLootByStage(int cropType, int stage, int gridX, int gridY) {
        if (cropType == GameMap.WHEAT) {
            if (stage >= 7) {
                spawnDroppedItem(GameMap.WHEAT_ITEM, 1, gridX, gridY);
                spawnDroppedItem(GameMap.WHEAT_SEEDS, 1 + random.nextInt(3), gridX, gridY);
            } else {
                spawnDroppedItem(GameMap.WHEAT_SEEDS, 1, gridX, gridY);
            }
            return;
        }

        if (cropType == GameMap.CARROT_CROP) {
            if (stage >= 7) {
                //原版胡萝卜：固定 2 个，再做 3 次 4/7 概率的额外掉落
                int count = 2;
                for (int i = 0; i < 3; i++) {
                    if (random.nextDouble() < 4.0 / 7.0) count++;
                }
                spawnDroppedItem(GameMap.CARROT, count, gridX, gridY);
            } else {
                spawnDroppedItem(GameMap.CARROT, 1, gridX, gridY);
            }
            return;
        }

        if (cropType == GameMap.POTATO_CROP) {
            if (stage >= 7) {
                //原版马铃薯：固定 2 个，再做 3 次 4/7 概率的额外掉落
                int count = 2;
                for (int i = 0; i < 3; i++) {
                    if (random.nextDouble() < 4.0 / 7.0) count++;
                }
                spawnDroppedItem(GameMap.POTATO, count, gridX, gridY);

                //成熟马铃薯还有 2% 概率额外掉一个毒马铃薯
                if (random.nextDouble() < 0.02) {
                    spawnDroppedItem(GameMap.POISONOUS_POTATO, 1, gridX, gridY);
                }
            } else {
                spawnDroppedItem(GameMap.POTATO, 1, gridX, gridY);
            }
        }
    }

    //草和蕨：拿剪刀整株收走，否则一成半的机会掉小麦种子
    private void dropPlantLoot(int plantType, int gridX, int gridY) {
        //花永远掉自己，不掉种子
        if (plantType >= GameMap.DANDELION && plantType <= GameMap.LILY_OF_THE_VALLEY) {
            spawnDroppedItem(plantType, 1, gridX, gridY);
            return;
        }

        ItemStack hand = hotbar[selectedSlot];

        if (hand != null && hand.type == GameMap.SHEARS) {
            spawnDroppedItem(plantType, 1, gridX, gridY);
            return;
        }

        if (Math.random() < 0.125) {
            spawnDroppedItem(GameMap.WHEAT_SEEDS, 1, gridX, gridY);
        }
    }

    //树叶的掉落：树苗 5%、木棍 2%、苹果 0.5%，拿剪刀就直接掉树叶
    private void dropLeavesLoot(int leafType, int gridX, int gridY) {
        ItemStack hand = hotbar[selectedSlot];

        boolean birch = leafType == GameMap.BIRCH_LEAVES;

        if (hand != null && hand.type == GameMap.SHEARS) {
            spawnDroppedItem(leafType, 1, gridX, gridY);
            return;
        }

        //白桦掉白桦树苗，不掉苹果
        if (Math.random() < 0.05) {
            spawnDroppedItem(birch ? GameMap.BIRCH_SAPLING : GameMap.SAPLING, 1, gridX, gridY);
        }

        if (Math.random() < 0.02) {
            spawnDroppedItem(GameMap.stick, 1, gridX, gridY);
        }

        if (!birch && Math.random() < 0.005) {
            spawnDroppedItem(GameMap.APPLE, 1, gridX, gridY);
        }
    }

    //水在下界蒸发时冒出的白汽
    private void spawnEvaporateParticles(int gridX, int gridY) {
        for (int i = 0; i < 12; i++) {
            double px = gridX + 0.2 + Math.random() * 0.6;
            double py = gridY + 0.2 + Math.random() * 0.6;

            Particle p = new Particle(px, py,
                    (Math.random() - 0.5) * 0.025,
                    -0.012 - Math.random() * 0.025,
                    16 + (int) (Math.random() * 12),
                    new java.awt.Color(205, 218, 224),
                    5);

            p.star = true;
            p.gravity = false;
            particles.add(p);
        }
    }

    //东西烧了，冒几缕黑烟
    private void spawnSmokeParticles(int gridX, int gridY) {
        for (int i = 0; i < 8; i++) {
            double px = gridX + 0.2 + Math.random() * 0.6;
            double py = gridY + 0.2 + Math.random() * 0.6;

            Particle p = new Particle(px, py,
                    (Math.random() - 0.5) * 0.015,
                    -0.01 - Math.random() * 0.02,
                    18 + (int) (Math.random() * 14),
                    new java.awt.Color(60, 60, 60),
                    6);

            p.star = true;
            p.gravity = false;

            particles.add(p);
        }
    }

    //方块碎了，从贴图上抠几块小碎片崩出去
    private void spawnBlockParticles(int blockType, int gridX, int gridY) {
        BufferedImage[] imgs = Textures.BLOCK_IMAGES.get(blockType);
        if (imgs == null || imgs[0] == null) return;

        BufferedImage tex = imgs[0];

        for (int i = 0; i < 8; i++) {
            //随机抠一块 4×4，位置也随机
            int cut = Math.max(2, tex.getWidth() / 4);
            int sx = (int) (Math.random() * Math.max(1, tex.getWidth() - cut));
            int sy = (int) (Math.random() * Math.max(1, tex.getHeight() - cut));

            BufferedImage chip = tex.getSubimage(sx, sy, cut, cut);

            double px = gridX + 0.2 + Math.random() * 0.6;
            double py = gridY + 0.2 + Math.random() * 0.6;

            //往外崩，带一点向上的初速
            double vx = (Math.random() - 0.5) * 0.09;
            double vy = -0.03 - Math.random() * 0.05;

            Particle p = new Particle(px, py, vx, vy, 12 + (int) (Math.random() * 8),
                    java.awt.Color.WHITE, blockSize / 8);

            p.image = chip;

            particles.add(p);
        }
    }

    //撒骨粉的时候，从那一格里蹦出一把绿色小点
    private void spawnBoneMealParticles(int gridX, int gridY) {
        java.awt.Color[] palette = {
                new java.awt.Color(120, 200, 90),
                new java.awt.Color(90, 170, 70),
                new java.awt.Color(200, 240, 180)
        };

        for (int i = 0; i < 12; i++) {
            double px = gridX + 0.15 + Math.random() * 0.7;
            double py = gridY + 0.15 + Math.random() * 0.7;

            //慢慢往上飘，几乎没横向速度
            double vx = (Math.random() - 0.5) * 0.012;
            double vy = -0.008 - Math.random() * 0.012;

            java.awt.Color c = palette[(int) (Math.random() * palette.length)];

            Particle p = new Particle(px, py, vx, vy, 16 + (int) (Math.random() * 12), c, 5);
            p.star = true;
            p.gravity = false;

            particles.add(p);
        }
    }

    //像素爱心，第一次用的时候拼一张
    private static java.awt.image.BufferedImage heartImage = null;

    private static java.awt.image.BufferedImage heartImage() {
        if (heartImage != null) return heartImage;

        int[][] rows = {
                {0, 1, 1, 0, 0, 1, 1, 0},
                {1, 1, 1, 1, 1, 1, 1, 1},
                {1, 1, 1, 1, 1, 1, 1, 1},
                {0, 1, 1, 1, 1, 1, 1, 0},
                {0, 0, 1, 1, 1, 1, 0, 0},
                {0, 0, 0, 1, 1, 0, 0, 0}
        };

        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                8, rows.length, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        int red = new java.awt.Color(255, 70, 100).getRGB();

        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length; x++) {
                if (rows[y][x] == 1) img.setRGB(x, y, red);
            }
        }

        heartImage = img;
        return img;
    }

    //动物发情：头顶冒几个爱心
    private void spawnHeartParticles(double x, double y) {
        for (int i = 0; i < 6; i++) {
            Particle p = new Particle(
                    x + (Math.random() - 0.5) * 0.6,
                    y - Math.random() * 0.2,
                    (Math.random() - 0.5) * 0.01,
                    -0.02 - Math.random() * 0.015,
                    22 + (int) (Math.random() * 10),
                    java.awt.Color.WHITE, Math.max(4, blockSize / 4));

            p.image = heartImage();
            p.gravity = false;
            particles.add(p);
        }
    }

    //喂幼年动物：冒和骨粉催熟一样的绿色小星
    private void spawnGrowParticles(double centerX, double centerY) {
        java.awt.Color[] palette = {
                new java.awt.Color(120, 200, 90),
                new java.awt.Color(90, 170, 70),
                new java.awt.Color(200, 240, 180)
        };

        for (int i = 0; i < 12; i++) {
            double px = centerX + (Math.random() - 0.5) * 0.6;
            double py = centerY + (Math.random() - 0.5) * 0.6;

            double vx = (Math.random() - 0.5) * 0.012;
            double vy = -0.008 - Math.random() * 0.012;

            java.awt.Color c = palette[(int) (Math.random() * palette.length)];

            Particle p = new Particle(px, py, vx, vy, 16 + (int) (Math.random() * 12), c, 5);
            p.star = true;
            p.gravity = false;

            particles.add(p);
        }
    }

    //粒子往下落一点，慢慢淡出
    //火焰粒子：给火把和点着的熔炉偶尔冒一颗，数量比刷怪笼少很多
    private void updateAmbientBlockParticles(double deltaTime) {
        double seconds = deltaTime * 0.016;
        ambientBlockParticleAccum += seconds;
        if (ambientBlockParticleAccum < 0.12) return;
        ambientBlockParticleAccum = 0;

        int centerX = (int) Math.floor(playerX);
        int centerY = (int) Math.floor(playerY);
        int radius = 14;

        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = centerY - radius; y <= centerY + radius; y++) {
                if (!isValidGrid(x, y)) continue;

                for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
                    int block = gameMap.getBlock(x, y, layer);

                    if (block == GameMap.TORCH) {
                        if (random.nextDouble() < 0.045) {
                            spawnAmbientFlameParticle(x, y, false);
                        }
                    } else if (block == GameMap.FURNACE && gameMap.isFurnaceLit(x, y)) {
                        if (random.nextDouble() < 0.065) {
                            spawnAmbientFlameParticle(x, y, true);
                        }
                    }
                }
            }
        }
    }

    private void spawnAmbientFlameParticle(int gridX, int gridY, boolean furnace) {
        java.awt.Color[] colors = {
                new java.awt.Color(255, 205, 65),
                new java.awt.Color(255, 135, 35),
                new java.awt.Color(225, 55, 20)
        };

        double px;
        double py;
        if (furnace) {
            px = gridX + 0.34 + random.nextDouble() * 0.32;
            py = gridY + 0.12 + random.nextDouble() * 0.18;
        } else {
            px = gridX + 0.46 + random.nextDouble() * 0.08;
            py = gridY + 0.10 + random.nextDouble() * 0.10;
        }

        Particle p = new Particle(px, py,
                (random.nextDouble() - 0.5) * 0.004,
                -0.006 - random.nextDouble() * 0.005,
                10 + random.nextInt(9),
                colors[random.nextInt(colors.length)],
                Math.max(1, blockSize / 16));
        p.gravity = false;
        particles.add(p);
    }

    private void updateParticles(double deltaTime) {
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);

            if (p.gravity) p.vy += PARTICLE_GRAVITY * deltaTime;

            //碎屑也得讲道理，别穿墙
            double nextX = p.x + p.vx * deltaTime;
            double nextY = p.y + p.vy * deltaTime;

            if (isSolid((int) Math.floor(nextX), (int) Math.floor(p.y))) {
                nextX = p.x;
                p.vx = -p.vx * 0.3;
            }

            if (isSolid((int) Math.floor(p.x), (int) Math.floor(nextY))) {
                nextY = p.y;
                p.vy = -p.vy * 0.3;

                //慢下来就别再弹了
                if (Math.abs(p.vy) < 0.01) p.vy = 0;
            }

            p.x = nextX;
            p.y = nextY;

            if (--p.life <= 0) particles.remove(i);
        }
    }

    //单独看一格：是沙子或砂砾且下面是空，就让它掉
    private void checkSandAt(int x, int y, int layer) {
        if (!isValidGrid(x, y)) return;

        int type = gameMap.getBlock(x, y, layer);
        if (type != GameMap.SAND && type != GameMap.GRAVEL) return;
        if (y + 1 >= mapHeigh) return;
        if (gameMap.getBlock(x, y + 1, layer) != GameMap.AIR) return;

        gameMap.setBlock(x, y, layer, GameMap.AIR);
        fallingSands.add(new FallingSand(x, y, type, layer));
    }

    //玩家附近有没有悬空的沙子或砂砾，有就让它掉
    private void checkFloatingSand(int centerX, int centerY, int radius) {
        //每一层都查
        for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
            //先从上往下扫，掉下来的才能接着判下面那块
            for (int y = centerY + radius; y >= centerY - radius; y--) {
                for (int x = centerX - radius; x <= centerX + radius; x++) {
                    if (!isValidGrid(x, y)) continue;

                    int type = gameMap.getBlock(x, y, layer);
                    if (type == GameMap.DRAGON_EGG) {
                        if (y + 1 < mapHeigh
                                && gameMap.getBlock(x, y + 1, layer) == GameMap.AIR) {
                            gameMap.setBlock(x, y, layer, GameMap.AIR);
                            fallingSands.add(new FallingSand(x, y, type, layer));
                        }
                        continue;
                    }
                    if (type != GameMap.SAND && type != GameMap.GRAVEL) continue;
                    if (y + 1 >= mapHeigh) continue;

                    //下面是空气才叫悬空
                    if (gameMap.getBlock(x, y + 1, layer) != GameMap.AIR) continue;

                    gameMap.setBlock(x, y, layer, GameMap.AIR);
                    fallingSands.add(new FallingSand(x, y, type, layer));
                }
            }
        }
    }

    private void primeTntBlock(int x, int y, int layer, double fuse) {
        gameMap.setBlock(x, y, layer, GameMap.AIR);
        primedTnts.add(new PrimedTnt(x, y, layer, fuse));
    }

    private void updatePrimedTnts(double deltaTime) {
        double seconds = deltaTime * 0.016;

        for (int i = primedTnts.size() - 1; i >= 0; i--) {
            PrimedTnt tnt = primedTnts.get(i);

            tnt.age += seconds;
            tnt.smokeTimer -= seconds;
            if (tnt.smokeTimer <= 0) {
                tnt.smokeTimer = 0.16 + random.nextDouble() * 0.14;
                spawnTntSmoke(tnt);
            }

            tnt.fuse -= seconds;
            if (tnt.fuse <= 0) {
                primedTnts.remove(i);
                explodeTnt(tnt);
                continue;
            }

            //像砂砾一样：下面没方块就掉，落到方块上就停住
            tnt.velocityY += SAND_GRAVITY * deltaTime;
            if (tnt.velocityY > SAND_MAX_SPEED) tnt.velocityY = SAND_MAX_SPEED;

            double nextY = tnt.y + tnt.velocityY * deltaTime;
            int cellX = (int) Math.floor(tnt.x);
            int belowY = (int) Math.floor(nextY) + 1;
            boolean solidBelow = belowY >= mapHeigh
                    || isSolidAt(cellX, belowY, tnt.layer);

            if (!solidBelow) {
                if (nextY > mapHeigh) {
                    primedTnts.remove(i);
                    explodeTnt(tnt);
                } else {
                    tnt.y = nextY;
                }
            } else {
                tnt.y = belowY - 1;
                tnt.velocityY = 0;
            }
        }
    }

    private void spawnTntSmoke(PrimedTnt tnt) {
        double px = tnt.x + 0.15 + random.nextDouble() * 0.7;
        double py = tnt.y + 0.05 + random.nextDouble() * 0.35;

        Particle p = new Particle(px, py,
                (random.nextDouble() - 0.5) * 0.012,
                -0.006 - random.nextDouble() * 0.012,
                16 + random.nextInt(10),
                new java.awt.Color(48, 48, 48),
                4 + random.nextInt(2));

        p.gravity = false;
        p.snowflake = true;
        particles.add(p);
    }

    //下坠的沙子、砂砾落地就变回方块
    private void updateFallingSand(double deltaTime) {
        for (int i = fallingSands.size() - 1; i >= 0; i--) {
            FallingSand s = fallingSands.get(i);

            //先愣一下，再开始加速
            if (s.delay > 0) {
                s.delay -= deltaTime * 0.016;
                continue;
            }

            s.velocityY += SAND_GRAVITY * deltaTime;
            if (s.velocityY > SAND_MAX_SPEED) s.velocityY = SAND_MAX_SPEED;

            double nextY = s.y + s.velocityY * deltaTime;

            int cellX = (int) Math.floor(s.x);

            //贴图占 [y, y+1)，所以看 y+1 那格有没有东西
            int belowY = (int) Math.floor(nextY) + 1;

            //龙蛋：落在完整方块上就变回方块；落在火把/半砖等不完整方块上直接变成掉落物
            if (s.type == GameMap.DRAGON_EGG) {
                int belowBlock = belowY >= 0 && belowY < mapHeigh
                        ? gameMap.getBlock(cellX, belowY, s.layer) : GameMap.AIR;
                boolean blocked = belowBlock != GameMap.AIR
                        && belowBlock != GameMap.WATER && belowBlock != GameMap.LAVA;

                if (!blocked) {
                    s.y = nextY;
                    continue;
                }

                int landY = belowY - 1;
                if (isFullBlockForDragonEgg(cellX, belowY, s.layer)
                        && isValidGrid(cellX, landY)
                        && gameMap.getBlock(cellX, landY, s.layer) == GameMap.AIR) {
                    gameMap.setBlock(cellX, landY, s.layer, GameMap.DRAGON_EGG);
                } else {
                    spawnDroppedItem(GameMap.DRAGON_EGG, 1, cellX, landY);
                }
                fallingSands.remove(i);
                continue;
            }

            boolean solidBelow = belowY >= mapHeigh || isSolidAt(cellX, belowY, s.layer);

            if (!solidBelow) {
                s.y = nextY;
                continue;
            }

            //落点正好压在方块上沿，别插进地里再被拉回来
            int landY = belowY - 1;

            if (isValidGrid(cellX, landY) && gameMap.getBlock(cellX, landY, s.layer) == GameMap.AIR) {
                gameMap.setBlock(cellX, landY, s.layer, s.type);
            }

            fallingSands.remove(i);
        }
    }
    //在某一格掉一份东西出来
    private void spawnDroppedItem(int type, int count, int gridX, int gridY) {
        spawnDroppedItem(type, count, gridX, gridY, 0, false);
    }

    //带耐久的掉落物版本
    private void spawnDroppedItem(int type, int count, int gridX, int gridY,
                                  int durability, boolean durabilitySet) {
        DroppedItem item = new DroppedItem(gridX + 0.25, gridY + 0.1, type, count);
        item.durability = durability;
        item.durabilitySet = durabilitySet;
        drops.add(item);
    }

    //掉落物往下掉，玩家靠近就捡，捡不完的留在地上
    private void updateDroppedItems(double deltaTime) {
        for (int i = drops.size() - 1; i >= 0; i--) {
            DroppedItem d = drops.get(i);
            d.age++;

            int fluidX = (int) Math.floor(d.x);
            int fluidY = (int) Math.floor(d.y + 0.2);

            boolean inWater = gameMap.getBlock(fluidX, fluidY, 0) == GameMap.WATER;

            if (inWater) {
                //水里会浮，顺着水流方向漂
                d.velocityY -= DROP_GRAVITY * deltaTime * 1.6;
                if (d.velocityY < -0.03) d.velocityY = -0.03;

                int here = gameMap.getFluidLevel(fluidX, fluidY, 0);
                int leftLevel = gameMap.getFluidLevel(fluidX - 1, fluidY, 0);
                int rightLevel = gameMap.getFluidLevel(fluidX + 1, fluidY, 0);

                //水往等级高的那边流，东西也跟着漂
                if (leftLevel > here || rightLevel > here) {
                    double push = 0.012 * deltaTime;
                    d.x += (rightLevel > leftLevel) ? push : -push;
                }
            } else {
                //往下掉，落到方块顶上就停
                d.velocityY += DROP_GRAVITY * deltaTime;
            }

            //扔出去的横向速度，撞墙就停
            if (d.velocityX != 0) {
                double nextX = d.x + d.velocityX * deltaTime;
                int edgeX = (int) Math.floor(nextX + (d.velocityX > 0 ? 0.3 : 0.2));

                if (!isSolid(edgeX, (int) Math.floor(d.y + 0.2))) {
                    d.x = nextX;
                } else {
                    d.velocityX = 0;
                }

                d.velocityX *= 0.97;
                if (Math.abs(d.velocityX) < 0.002) d.velocityX = 0;
            }

            double nextY = d.y + d.velocityY * deltaTime;
            int cellX = (int) Math.floor(d.x);
            int cellY = (int) Math.floor(nextY + 0.2);

            if (isSolid(cellX, cellY)) {
                d.y = cellY - 0.2;
                d.velocityY = 0;
            } else {
                d.y = nextY;
            }

            //掉进岩浆就烧了，顺手冒点烟
            int dropX = (int) Math.floor(d.x);
            int dropY = (int) Math.floor(d.y + 0.2);

            if (gameMap.getBlock(dropX, dropY, 0) == GameMap.LAVA) {
                spawnSmokeParticles(dropX, dropY);
                drops.remove(i);
                continue;
            }

            //掉进火里也会被烧掉
            if (gameMap.getBlock(dropX, dropY, 0) == GameMap.FIRE
                    || gameMap.getBlock(dropX, dropY, 0) == GameMap.SOUL_FIRE) {
                spawnSmokeParticles(dropX, dropY);
                drops.remove(i);
                continue;
            }

            //刚扔出去的那份要等半秒才捡得回来
            if (d.pickupDelay > 0) {
                d.pickupDelay--;
                continue;
            }

            //死了不能捡东西，得重生以后再回来收
            if (dead) continue;

            //离玩家够近就尝试收进背包
            if (Math.abs(d.x - playerX) > 1.2 || Math.abs(d.y - playerY) > 1.4) continue;

            int left = addPickedUpItem(d.type, d.count, d.durability, d.durabilitySet);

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

    //=====箱子=====
    //箱子按 层、x、y 打包，层也放进键里，不同层的箱子互不影响
    private long chestKey(int x, int y, int layer) {
        return ((long) x << 32) | ((long) (y & 0xFFFF) << 8) | (layer & 0xFF);
    }

    private ChestState chestAt(int x, int y, int layer) {
        long key = chestKey(x, y, layer);
        ChestState state = chests.get(key);
        if (state == null) {
            state = new ChestState();
            if (gameMap.isNetherFortressChest(x, y, layer)) {
                fillFortressChestLoot(state);
            }
            chests.put(key, state);
        }
        return state;
    }

    private boolean chestPartnerValid(ChestState s) {
        return s.hasPartner()
                && gameMap.getBlock(s.partnerX, s.partnerY, s.partnerLayer) == GameMap.CHEST;
    }

    private void pairChests(ChestState a, int ax, int ay,
                            ChestState b, int bx, int by, int layer) {
        a.partnerX = bx;
        a.partnerY = by;
        a.partnerLayer = layer;
        b.partnerX = ax;
        b.partnerY = ay;
        b.partnerLayer = layer;
    }

    //新放下的箱子，没按潜行就和左右最近的空箱子配成一对
    private void pairNewChest(int x, int y, int layer) {
        if (sneaking) return;

        ChestState self = chestAt(x, y, layer);
        if (self.hasPartner()) {
            if (chestPartnerValid(self)) return;
            self.clearPartner();
        }

        int[] dirs = {-1, 1};
        for (int dir : dirs) {
            int nx = x + dir;
            if (gameMap.getBlock(nx, y, layer) != GameMap.CHEST) continue;

            ChestState other = chestAt(nx, y, layer);
            if (other.hasPartner()) {
                if (chestPartnerValid(other)) continue;
                other.clearPartner();
            }

            pairChests(self, x, y, other, nx, y, layer);
            return;
        }
    }

    private void openChest(int x, int y, int layer) {
        ChestState self = chestAt(x, y, layer);

        int leftX = x;
        int leftY = y;
        int rightX = -1;
        int rightY = -1;
        boolean doubleChest = false;

        if (self.hasPartner() && chestPartnerValid(self)) {
            int px = self.partnerX;
            int py = self.partnerY;

            if (px < x) {
                leftX = px;
                leftY = py;
                rightX = x;
                rightY = y;
            } else {
                leftX = x;
                leftY = y;
                rightX = px;
                rightY = py;
            }

            doubleChest = true;
        } else if (self.hasPartner()) {
            self.clearPartner();
        }

        //箱子上面压着完整方块就打不开；火把、火焰、水、岩浆、箱子都不算完整方块
        if (isFullBlockForChest(gameMap.getBlock(leftX, leftY - 1, layer))) return;
        if (doubleChest && isFullBlockForChest(gameMap.getBlock(rightX, rightY - 1, layer))) return;

        chestLeftX = leftX;
        chestLeftY = leftY;
        chestRightX = rightX;
        chestRightY = rightY;
        chestDouble = doubleChest;
        chestLayer = layer;
        chestOpen = true;
    }

    private boolean isFullBlockForChest(int blockType) {
        return blockType != GameMap.AIR
                && blockType != GameMap.CHEST
                && !BlockRenderer.isSeeThrough(blockType);
    }

    //箱子被挖掉：只倒出这一半自己的 27 格，并解除配对
    private void dropChestContents(int x, int y, int layer) {
        ChestState s = chests.remove(chestKey(x, y, layer));
        if (s == null) {
            //还没打开过的堡垒箱子被拆，也一样把刚生成的战利品掉出来
            if (!gameMap.isNetherFortressChest(x, y, layer)) return;
            s = new ChestState();
            fillFortressChestLoot(s);
        }

        if (s.hasPartner()) {
            ChestState other = chests.get(chestKey(s.partnerX, s.partnerY, s.partnerLayer));
            if (other != null && other.hasPartner()
                    && other.partnerX == x && other.partnerY == y && other.partnerLayer == layer) {
                other.clearPartner();
            }
        }

        for (ItemStack stack : s.slots) {
            dropStack(stack, x, y);
        }
    }

    private int chestSlotCount() {
        return chestDouble ? 54 : 27;
    }

    private int chestRows() {
        return chestDouble ? 6 : 3;
    }

    private ItemStack getChestSlot(int index) {
        boolean right = chestDouble && index >= 27;
        int local = right ? index - 27 : index;
        int x = right ? chestRightX : chestLeftX;
        int y = right ? chestRightY : chestLeftY;

        if (x < 0 || y < 0) return null;
        return chestAt(x, y, chestLayer).slots[local];
    }

    private void setChestSlot(int index, ItemStack stack) {
        boolean right = chestDouble && index >= 27;
        int local = right ? index - 27 : index;
        int x = right ? chestRightX : chestLeftX;
        int y = right ? chestRightY : chestLeftY;

        if (x < 0 || y < 0) return;
        chestAt(x, y, chestLayer).slots[local] = stack;
    }

    //这份燃料能烧几秒：原版烧几个，这里乘 8 秒
    private double fuelSeconds(int type) {
        if (type == GameMap.COAL || type == GameMap.CHARCOAL) return 8 * 8;
        if (type == GameMap.WOOD || type == GameMap.PLANKS) return 8 * 1.5;
        if (type == GameMap.OAK_TRAPDOOR || type == GameMap.BIRCH_TRAPDOOR) return 8 * 1.5;
        if (type == GameMap.stick) return 8 * 0.5;
        if (type == GameMap.BLAZE_ROD) return 8 * 12;
        if (type == GameMap.LAVA_BUCKET) return 8 * 100;

        if (type == GameMap.wooden_pickaxe || type == GameMap.wooden_axe
                || type == GameMap.wooden_shovel || type == GameMap.wooden_sword) return 8;

        return 0;
    }

    //烧出来是什么，-1 表示烧不了
    private int smeltResult(int type) {
        if (type == GameMap.RAW_IRON) return GameMap.IRON_INGOT;
        if (type == GameMap.RAW_COPPER) return GameMap.COPPER_INGOT;
        if (type == GameMap.RAW_GOLD) return GameMap.GOLD_INGOT;

        //下界方块烧一下：下界岩出下界砖，矿石出对应产物
        if (type == GameMap.NETHERRACK) return GameMap.NETHER_BRICK;
        if (type == GameMap.NETHER_QUARTZ_ORE) return GameMap.QUARTZ;
        if (type == GameMap.NETHER_GOLD_ORE) return GameMap.GOLD_INGOT;

        //原木烧成木炭
        if (type == GameMap.WOOD) return GameMap.CHARCOAL;

        //圆石烧成石头
        if (type == GameMap.COBBLESTONE) return GameMap.STONE;
        //沙子烧成玻璃
        if (type == GameMap.SAND) return GameMap.GLASS;

        //生肉烧成熟肉
        if (type == GameMap.BEEF) return GameMap.COOKED_BEEF;
        if (type == GameMap.PORKCHOP) return GameMap.COOKED_PORKCHOP;
        if (type == GameMap.MUTTON) return GameMap.COOKED_MUTTON;
        if (type == GameMap.CHICKEN_MEAT) return GameMap.COOKED_CHICKEN;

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
                    int fuelType = s.fuel.type;
                    s.fuel.count--;
                    if (s.fuel.count <= 0) s.fuel = null;

                    //岩浆桶烧完在燃料格里留下空桶
                    if (fuelType == GameMap.LAVA_BUCKET && s.fuel == null) {
                        s.fuel = new ItemStack(GameMap.BUCKET, 1);
                    }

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

    //=====箱子界面=====
    private static final int CHEST_PANEL_W = 12 + 9 * SLOT + 12;

    private int chestPanelX() {
        return (getWidth() - CHEST_PANEL_W) / 2;
    }

    private int chestPanelH() {
        return 14 + chestRows() * SLOT + 16 + 4 * SLOT + 14;
    }

    private int chestPanelY() {
        return (getHeight() - chestPanelH()) / 2;
    }

    private void drawChestPanel(Graphics g) {
        int px = chestPanelX();
        int py = chestPanelY();
        int chestStartY = py + 14;

        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(new Color(198, 198, 198));
        g.fillRoundRect(px, py, CHEST_PANEL_W, chestPanelH(), 10, 10);
        g.setColor(Color.DARK_GRAY);
        g.drawRoundRect(px, py, CHEST_PANEL_W, chestPanelH(), 10, 10);

        int chestSlots = chestSlotCount();
        for (int i = 0; i < chestSlots; i++) {
            int col = i % 9;
            int row = i / 9;
            int x = px + 12 + col * SLOT;
            int y = chestStartY + row * SLOT;

            drawSlot(g, x, y);
            ItemStack stack = getChestSlot(i);
            if (stack != null && stack.type != GameMap.AIR) {
                HudRenderer.drawItemIcon(g, stack, x + 4, y + 4, SLOT - 8);
            }
        }

        //大箱子中间画一道分隔线：上面三排是左边那一半，下面三排是右边那一半
        if (chestDouble) {
            int lineY = chestStartY + 3 * SLOT;
            g.setColor(new Color(70, 70, 70));
            g.drawLine(px + 6, lineY, px + CHEST_PANEL_W - 6, lineY);
        }

        int startY = chestStartY + chestRows() * SLOT + 16;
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

        if (cursorStack != null) {
            HudRenderer.drawItemIcon(g, cursorStack, mouseX - 14, mouseY - 14, 28);
        }
    }

    private void clickChestPanel(int mx, int my, boolean right) {
        int px = chestPanelX();
        int py = chestPanelY();
        int chestStartY = py + 14;
        int chestSlots = chestSlotCount();

        for (int i = 0; i < chestSlots; i++) {
            int col = i % 9;
            int row = i / 9;
            if (inside(mx, my, px + 12 + col * SLOT, chestStartY + row * SLOT)) {
                clickChestSlot(i, right);
                return;
            }
        }

        int startY = chestStartY + chestRows() * SLOT + 16;
        for (int i = 0; i < 36; i++) {
            int col = i % 9;
            int row = i / 9;
            if (inside(mx, my, px + 12 + col * SLOT, startY + row * SLOT)) {
                clickSlot(i, right);
                return;
            }
        }
    }

    private void clickChestSlot(int index, boolean right) {
        lastDragSlot = 400 + index;

        if (shiftHeld) {
            quickMoveFromChest(index);
            return;
        }

        ItemStack here = getChestSlot(index);

        if (cursorStack == null) {
            if (here == null) return;

            if (right) {
                int half = (here.count + 1) / 2;
                cursorStack = copyOf(here, half);
                here.count -= half;
                if (here.count <= 0) setChestSlot(index, null);
            } else {
                cursorStack = here;
                setChestSlot(index, null);
            }
            return;
        }

        if (here != null && here.type == cursorStack.type
                && here.count < maxStack(here.type)) {
            int put = right ? 1 : cursorStack.count;
            put = Math.min(put, maxStack(here.type) - here.count);

            here.count += put;
            cursorStack.count -= put;
            if (cursorStack.count <= 0) cursorStack = null;
        } else if (here == null) {
            int put = right ? 1 : Math.min(cursorStack.count, maxStack(cursorStack.type));
            setChestSlot(index, copyOf(cursorStack, put));
            cursorStack.count -= put;
            if (cursorStack.count <= 0) cursorStack = null;
        } else if (!right) {
            setChestSlot(index, cursorStack);
            cursorStack = here;
        }
    }

    private void quickMoveFromChest(int index) {
        ItemStack stack = getChestSlot(index);
        if (stack == null) return;

        int left = moveIntoRange(stack, 0, 36);
        setChestSlot(index, left > 0 ? stack : null);
    }

    private void quickMoveToChest(int index) {
        ItemStack stack = getSlotItem(index);
        if (stack == null) return;

        int left = moveIntoChest(stack);
        setSlotItem(index, left > 0 ? stack : null);
    }

    private int moveIntoChest(ItemStack stack) {
        int count = chestSlotCount();

        for (int i = 0; i < count && stack.count > 0; i++) {
            ItemStack s = getChestSlot(i);
            if (s == null || s.type != stack.type) continue;

            int room = maxStack(s.type) - s.count;
            if (room <= 0) continue;

            int put = Math.min(room, stack.count);
            s.count += put;
            stack.count -= put;
        }

        for (int i = 0; i < count && stack.count > 0; i++) {
            if (getChestSlot(i) != null) continue;

            int put = Math.min(maxStack(stack.type), stack.count);
            setChestSlot(i, copyOf(stack, put));
            stack.count -= put;
        }

        return stack.count;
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

        //三个格子，摆在面板上半部分的中间
        int leftX = px + FURNACE_PANEL_W / 2 - 90;
        int outX = leftX + 110;

        drawSlot(g, leftX, py + 24);
        drawSlot(g, leftX, py + 100);
        drawSlot(g, outX, py + 62);

        if (s.input != null) HudRenderer.drawItemIcon(g, s.input, leftX + 4, py + 28, SLOT - 8);
        if (s.fuel != null) HudRenderer.drawItemIcon(g, s.fuel, leftX + 4, py + 104, SLOT - 8);
        if (s.output != null) HudRenderer.drawItemIcon(g, s.output, outX + 4, py + 66, SLOT - 8);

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
            if (here != null && here.type == cursorStack.type
                    && here.count < maxStack(here.type)) {
                int put = right ? 1 : cursorStack.count;
                put = Math.min(put, maxStack(here.type) - here.count);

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

    //拆掉方块之后看一眼上面的火把、树苗、花草还站不站得住
    private void checkTorchSupport(int gridX, int gridY, int layer) {
        if (!isValidGrid(gridX, gridY)) return;

        int above = gameMap.getBlock(gridX, gridY, layer);
        int below = (gridY + 1 < mapHeigh) ? gameMap.getBlock(gridX, gridY + 1, layer) : GameMap.AIR;

        //作物：底下得是耕地
        if (BlockRenderer.isCrop(above)) {
            if (below != GameMap.FARMLAND && below != GameMap.FARMLAND_WET) {
                gameMap.setBlock(gridX, gridY, layer, GameMap.AIR);
                dropCropLoot(above, gridX, gridY, layer);
            }
            return;
        }

        //草、蕨、花：底下得是土或草，掉落按挖掘那套走
        if (BlockRenderer.isPlant(above)) {
            if (below != GameMap.DIRT && below != GameMap.GRASS_BLOCK) {
                gameMap.setBlock(gridX, gridY, layer, GameMap.AIR);
                dropPlantLoot(above, gridX, gridY);
            }
            return;
        }

        //树苗
        if (above == GameMap.SAPLING_BLOCK || above == GameMap.BIRCH_SAPLING_BLOCK) {
            if (below != GameMap.DIRT && below != GameMap.GRASS_BLOCK) {
                gameMap.setBlock(gridX, gridY, layer, GameMap.AIR);

                int item = above == GameMap.BIRCH_SAPLING_BLOCK
                        ? GameMap.BIRCH_SAPLING
                        : GameMap.SAPLING;

                spawnDroppedItem(item, 1, gridX, gridY);
            }
            return;
        }

        //火把：要么底下有托着的，要么背后有方块能插
        if (above == GameMap.TORCH) {
            if (gameMap.getBlock(gridX, gridY + 1, layer) != GameMap.AIR) return;

            boolean background = layer > 0 && gameMap.getBlock(gridX, gridY, layer - 1) != GameMap.AIR;
            if (background) return;

            gameMap.setBlock(gridX, gridY, layer, GameMap.AIR);
            spawnDroppedItem(GameMap.TORCH, 1, gridX, gridY);
        }
    }

    //身后的背景层有没有实心方块，有就能把火把插上去
    private boolean hasBackgroundBlock(int gridX, int gridY) {
        //最外边那层在镜头前，不是火把背后的支撑
        for (int layer = 1; layer < GameMap.OUTER_LAYER; layer++) {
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

    //床是半格高；楼梯第一级半格高，第二级是整格高
    private double blockTopAtPoint(int cellX, int cellY, int layer, double pointX) {
        if (!isValidGrid(cellX, cellY)) return Double.NaN;
        if (!isSolidAt(cellX, cellY, layer)) return Double.NaN;

        int block = gameMap.getBlock(cellX, cellY, layer);

        //关着的门只有门轴那一侧半格厚；开着的门 isSolidAt 已经返回 false 了
        if (GameMap.isDoorBlock(block)) {
            boolean left = gameMap.isDoorFacingLeft(cellX, cellY, layer);
            if (left ? pointX >= cellX + 0.5 : pointX < cellX + 0.5) return Double.NaN;
        }

        //活板门关着时按上/下半格占位
        if (GameMap.isTrapdoorBlock(block)) {
            return gameMap.isTrapdoorTop(cellX, cellY, layer) ? cellY : cellY + 0.5;
        }

        //围栏/石墙本身有两格高的判定；上方放了任何方块（完整或不完整）就不再额外占第二格
        if (GameMap.isFenceOrWallBlock(block) && fenceUpperCellIsEmpty(cellX, cellY, layer)) {
            return cellY - 1.0;
        }

        if (block == GameMap.RED_BED || block == GameMap.RED_BED_HEAD) {
            return cellY + 0.5;
        }

        if (GameMap.isSlabBlock(block)) {
            return gameMap.getSlabState(cellX, cellY, layer) == GameMap.SLAB_BOTTOM
                    ? cellY + 0.5 : cellY;
        }

        if (GameMap.isStairsBlock(block)) {
            boolean flipped = gameMap.isStairsFlipped(cellX, cellY, layer);
            boolean fullSide = flipped ? pointX < cellX + 0.5 : pointX >= cellX + 0.5;
            if (fullSide) return cellY;
            return gameMap.isStairsInverted(cellX, cellY, layer) ? cellY : cellY + 0.5;
        }

        return cellY;
    }

    private boolean fenceUpperCellIsEmpty(int cellX, int cellY, int layer) {
        if (cellY <= 0) return false;
        int above = gameMap.getBlock(cellX, cellY - 1, layer);
        return above == GameMap.AIR || above == GameMap.WATER || above == GameMap.LAVA;
    }

    //同一格里的方块从哪一行开始算实心：上半砖占上半格，倒置楼梯也有悬空半步
    private double blockBottomAtPoint(int cellX, int cellY, int layer, double pointX) {
        if (!isValidGrid(cellX, cellY)) return Double.NaN;
        if (!isSolidAt(cellX, cellY, layer)) return Double.NaN;

        int block = gameMap.getBlock(cellX, cellY, layer);

        //门只有门轴一侧半格厚
        if (GameMap.isDoorBlock(block)) {
            boolean left = gameMap.isDoorFacingLeft(cellX, cellY, layer);
            if (left ? pointX >= cellX + 0.5 : pointX < cellX + 0.5) return Double.NaN;
        }

        //活板门按上/下半格算底边
        if (GameMap.isTrapdoorBlock(block)) {
            return gameMap.isTrapdoorTop(cellX, cellY, layer) ? cellY + 0.5 : cellY + 1;
        }

        if (GameMap.isSlabBlock(block)) {
            return gameMap.getSlabState(cellX, cellY, layer) == GameMap.SLAB_TOP
                    ? cellY + 0.5 : cellY + 1;
        }

        if (GameMap.isStairsBlock(block)) {
            boolean flipped = gameMap.isStairsFlipped(cellX, cellY, layer);
            boolean fullSide = flipped ? pointX < cellX + 0.5 : pointX >= cellX + 0.5;
            if (fullSide) return cellY + 1;
            return gameMap.isStairsInverted(cellX, cellY, layer) ? cellY + 0.5 : cellY + 1;
        }

        return cellY + 1;
    }

    //按脚掌宽度取样，取能踩到的最高那层；玩家和生物共用
    private double supportTopForSpan(double leftX, double rightX, double feetY, int layer) {
        double best = Double.NaN;
        double width = Math.max(0.2, rightX - leftX);
        int samples = Math.max(3, (int) Math.ceil(width / 0.2) + 1);
        int cellY = (int) Math.floor(feetY);

        for (int i = 0; i < samples; i++) {
            double pointX = leftX + width * i / (samples - 1);
            int cellX = (int) Math.floor(pointX);
            double top = blockTopAtPoint(cellX, cellY, layer, pointX);

            //围栏/石墙的第二格伸进了脚下这一格：脚踩在伸出来的那一格时也要有支撑
            if (Double.isNaN(top)
                    && GameMap.isFenceOrWallBlock(gameMap.getBlock(cellX, cellY + 1, layer))) {
                top = blockTopAtPoint(cellX, cellY + 1, layer, pointX);
            }

            if (Double.isNaN(top) || feetY < top - 0.0001) continue;
            best = Double.isNaN(best) ? top : Math.min(best, top);
        }

        return best;
    }

    //一根柱子上的方块是否和身子的竖直范围相交
    private boolean collidesAtColumn(int cellX, double pointX, double feetY,
                                     double height, int layer) {
        double bodyTop = feetY - height;
        int from = (int) Math.floor(bodyTop);
        int to = (int) Math.floor(feetY - 0.0001);

        for (int y = from; y <= to; y++) {
            double top = blockTopAtPoint(cellX, y, layer, pointX);
            if (Double.isNaN(top)) continue;
            double bottom = blockBottomAtPoint(cellX, y, layer, pointX);
            if (Double.isNaN(bottom)) continue;
            if (top < feetY - 0.0001 && bottom > bodyTop + 0.0001) return true;
        }

        return false;
    }

    //迈步能踩上去的台阶上沿；差超过半格就是墙，不吸上去
    private double stepTopAtColumn(int cellX, double pointX, double feetY) {
        int bodyY = (int) Math.floor(feetY - 0.5);
        double top = blockTopAtPoint(cellX, bodyY, 0, pointX);
        if (Double.isNaN(top)) return Double.NaN;

        double diff = feetY - top;
        if (diff < -0.0001 || diff > 0.5001) return Double.NaN;
        return top;
    }

    private boolean canStepUpAt(int cellX, double pointX, double feetY, double height) {
        double top = stepTopAtColumn(cellX, pointX, feetY);
        if (Double.isNaN(top)) return false;
        return !collidesAtColumn(cellX, pointX, top, height, 0);
    }

    private void playerMove(double deltaTime) {

        //举盾、挖、打的时候朝鼠标；平时走路就朝走的方向
        if (shielding) {
            double mouseWorldX = cameraX + mouseX / (double) blockSize;
            facingLeft = mouseWorldX < playerX + 0.25;
        } else if (swinging) {
            double mouseWorldX = cameraX + mouseX / (double) blockSize;
            facingLeft = mouseWorldX < playerX + 0.25;
        } else {
            if (left && !right) facingLeft = true;
            if (right && !left) facingLeft = false;
        }

        //水里泡着会慢慢沉，岩浆里也一样，只是更黏更慢
        boolean inWater = isInWater();
        boolean inLava = standingIn(GameMap.LAVA);
        boolean swimming = inWater || inLava;

        inWaterState = swimming;

        //灵魂沙减速会黏住：踩上去后即使跳起来也保持，直到落到别的方块上
        updateSoulSandSlow();

        //跑起来乘 1.6，潜行和举盾都只有四成速度
        double moveSpeed = speed;
        if (inLava) moveSpeed *= 0.3;
        else if (inWater) moveSpeed *= 0.5;
        else if (sneaking || shielding) moveSpeed *= 0.4;
        else if (sprinting) moveSpeed *= 1.6;

        //灵魂沙上只剩四成；吃东西和喝药水时最高只能按潜行速度走
        if (soulSandSlow) moveSpeed *= 0.4;
        if (eating) moveSpeed = Math.min(moveSpeed, speed * 0.4);

        //脚下踩的那一格，潜行时用来判断前面还有没有地
        int groundY = (int) Math.floor(playerY);

        //记下这段水平移动距离，给冲刺/游泳计算原版的饱食度消耗
        double moveStartX = playerX;

        //左右分开判，撞墙就贴住墙面，不让自己嵌进方块里
        if (left) {
            double nextX = playerX - moveSpeed * deltaTime;
            int edgeX = (int) Math.floor(nextX);
            double edgePoint = nextX;

            if (collidesAtColumn(edgeX, edgePoint, playerY, 1.9, 0)) {
                double stepTop = (!isJumping && velocityY >= 0)
                        ? stepTopAtColumn(edgeX, edgePoint, playerY) : Double.NaN;
                if (!Double.isNaN(stepTop)
                        && !collidesAtColumn(edgeX, edgePoint, stepTop, 1.9, 0)) {
                    playerY = stepTop;
                    playerX = nextX;
                } else {
                    playerX = edgeX + 1;
                }
            } else if (sneaking && gameMap.getBlock(edgeX, groundY, 0) == GameMap.AIR) {
                //潜行时前面悬空就不挪，站在边缘不会掉下去
            } else {
                playerX = nextX;
            }
        }
        if (right) {
            double nextX = playerX + moveSpeed * deltaTime;
            int edgeX = (int) Math.floor(nextX + 0.49);
            double edgePoint = nextX + 0.49;

            if (collidesAtColumn(edgeX, edgePoint, playerY, 1.9, 0)) {
                double stepTop = (!isJumping && velocityY >= 0)
                        ? stepTopAtColumn(edgeX, edgePoint, playerY) : Double.NaN;
                if (!Double.isNaN(stepTop)
                        && !collidesAtColumn(edgeX, edgePoint, stepTop, 1.9, 0)) {
                    playerY = stepTop;
                    playerX = nextX;
                } else {
                    playerX = edgeX - 0.5;
                }
            } else if (sneaking && gameMap.getBlock(edgeX, groundY, 0) == GameMap.AIR) {
                //同上
            } else {
                playerX = nextX;
            }
        }

        //原版冲刺每米 0.1，但这里冲刺速度比原版快；按当前速度折算成每秒等效消耗
        //（7.5 格/秒 * 0.075 = 0.5625，原版约 5.61 格/秒 * 0.1），游泳仍每米 0.01
        if ((left || right) && !inLava) {
            double moved = Math.abs(playerX - moveStartX);
            if (moved > 0) {
                if (inWater) addExhaustion(0.01 * moved);
                else if (sprinting) addExhaustion(0.075 * moved);
            }
        }

        //击退残留：没人按方向键也会被推着走一段
        if (Math.abs(playerKnockX) > 0.002) {
            double nextX = playerX + playerKnockX * deltaTime;

            boolean blocked;
            if (playerKnockX > 0) {
                int edgeX = (int) Math.floor(nextX + 0.49);
                blocked = collidesAtColumn(edgeX, nextX + 0.49, playerY, 1.9, 0);
            } else {
                int edgeX = (int) Math.floor(nextX);
                blocked = collidesAtColumn(edgeX, nextX, playerY, 1.9, 0);
            }

            if (blocked) {
                playerKnockX = 0;
            } else {
                playerX = nextX;
                playerKnockX *= 0.86;
            }
        } else {
            playerKnockX = 0;
        }

        if (playerX < 0) playerX = 0;
        if (playerY < 0) playerY = 0;
        if (playerX > mapWidth) playerX = mapWidth - 1;


        //竖直先算目的地，头顶撞到就贴住天花板
        boolean onLadder = !swimming && isOnLadder();
        if (onLadder && sneaking) {
            velocityY = 0;
        } else if (onLadder && upHeld) {
            //梯子只能慢慢爬，不能像跳一样窜上去
            velocityY = -0.055 * deltaTime;
        } else if (onLadder) {
            velocityY = 0.025 * deltaTime;
        } else if (swimming) {
            //水里：重力很轻，慢慢沉；按着跳键就往上浮
            double gravityScale = inLava ? (sneaking ? 0.18 : 0.08) : (sneaking ? 0.3 : 0.15);
            velocityY += GRAVITY * gravityScale * deltaTime;

            //潜行时往下压得更快；岩浆里沉得更慢
            double sinkCap = inLava
                    ? (sneaking ? 0.055 : 0.02)
                    : (sneaking ? 0.09 : 0.035);

            if (velocityY > sinkCap) velocityY = sinkCap;

            //岩浆里往上划得也慢
            double swimUp = inLava ? 0.005 : 0.01;
            double swimCap = inLava ? -0.03 : -0.055;

            if (upHeld && velocityY > swimCap) {
                velocityY -= swimUp * deltaTime;
            }
        } else {
            velocityY += GRAVITY * deltaTime;
        }

        //水流会推人：顺流慢悠悠地漂，逆流能走但明显发沉
        if (inWater) {
            int flowX = (int) Math.floor(playerX + 0.25);
            int flowY = (int) Math.floor(playerY - 0.4);

            int here = gameMap.getFluidLevel(flowX, flowY, 0);
            int leftLevel = gameMap.getFluidLevel(flowX - 1, flowY, 0);
            int rightLevel = gameMap.getFluidLevel(flowX + 1, flowY, 0);

            if (leftLevel > here || rightLevel > here) {
                boolean toRight = rightLevel > leftLevel;

                //比走路慢得多，逆流还能顶住
                double push = 0.022 * deltaTime;
                double nextX = playerX + (toRight ? push : -push);

                int edgeX = toRight
                        ? (int) Math.floor(nextX + 0.49)
                        : (int) Math.floor(nextX);

                double edgePoint = toRight ? nextX + 0.49 : nextX;
                if (!collidesAtColumn(edgeX, edgePoint, playerY, 1.9, 0)) {
                    playerX = nextX;
                }
            }
        }
        double nextY = playerY + velocityY * deltaTime;

        if (velocityY < 0) {
            int nextHeadGridY = (int) Math.floor(nextY - 1.9);
            int nextLeftGridX = (int) Math.floor(playerX);
            int nextRightGridX = (int) Math.floor(playerX + 0.49);
            double leftCeiling = blockBottomAtPoint(nextLeftGridX, nextHeadGridY,
                    0, playerX);
            double rightCeiling = blockBottomAtPoint(nextRightGridX, nextHeadGridY,
                    0, playerX + 0.49);
            double ceiling = Double.NaN;

            if (!Double.isNaN(leftCeiling)) ceiling = leftCeiling;
            if (!Double.isNaN(rightCeiling)) {
                ceiling = Double.isNaN(ceiling) ? rightCeiling
                        : Math.max(ceiling, rightCeiling);
            }

            if (!Double.isNaN(ceiling)) {
                playerY = ceiling + 1.9;
                velocityY = 0;
            } else {
                playerY = nextY;
            }
        } else {
            playerY = nextY;
        }

        //脚下任意一只踩实就算落地；往上跳时别把脚吸到半格方块上
        int footGridY = (int) playerY;

        double supportTop = supportTopForSpan(playerX, playerX + 0.49, playerY, 0);

        if (!Double.isNaN(supportTop) && velocityY >= 0) {
            //踩着流体底部又按着跳键：别把人钉在底部，往上顶一下让他浮起来
            if (swimming && upHeld) {
                playerY = footGridY - 0.05;
                velocityY = -0.01;
                isJumping = true;
                fallPeakY = playerY;
            } else {
                playerY = supportTop;
                velocityY = 0;

                //泡在流体里的时候不计摔落高度，落水落岩浆都不受伤
                if (swimming) {
                    fallPeakY = playerY;
                }

                //落地结算摔伤：5 格起步 1 点，每多一格加 1 点
                int fall = swimming ? 0 : (int) Math.floor(playerY - fallPeakY);
                int damage = fall - 4;
                if (damage > 0) hurt(damage);

                fallPeakY = playerY;
                isJumping = false;
            }
        } else {
            isJumping = true;
            if (playerY < fallPeakY) fallPeakY = playerY;
        }

        //末地龙战期间视口拉远 1.5 倍
        updateDragonViewport();

        //摄像机追着玩家跑，乘0.1留一点延迟，制造阻尼感
        double screenGridWidth = getWidth() / (double) blockSize;
        double screenGridHeight = getHeight() / (double) blockSize;

        //刚进游戏或者刚重生，镜头一步到位
        if (!cameraSnapped && getWidth() > 0) {
            cameraSnapped = true;

            double snapX = playerX - screenGridWidth / 2.0;
            double snapY = dragonViewActive
                    ? playerY + DRAGON_CAMERA_BOTTOM - screenGridHeight
                    : playerY - screenGridHeight / 2.0;

            double maxX = mapWidth - screenGridWidth;
            double maxY = mapHeigh - screenGridHeight;

            if (snapX < 0) snapX = 0;
            if (snapY < 0) snapY = 0;
            if (snapX > maxX) snapX = Math.max(0, maxX);
            if (snapY > maxY) snapY = Math.max(0, maxY);

            cameraX = snapX;
            cameraY = snapY;
        }

        double targetCameraX = playerX - screenGridWidth / 2.0;
        double targetCameraY = dragonViewActive
                ? playerY + DRAGON_CAMERA_BOTTOM - screenGridHeight
                : playerY - screenGridHeight / 2.0;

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

    //岩浆里每半秒四滴，出来还烧十五秒
    private void updateLavaDamage(double deltaTime) {
        double seconds = deltaTime * 0.016;

        boolean inLava = standingIn(GameMap.LAVA);
        boolean inWater = standingIn(GameMap.WATER);
        boolean onMagma = standingOn(GameMap.MAGMA_BLOCK);

        //踩进火里也会烧起来
        boolean inFire = standingIn(GameMap.FIRE) || standingIn(GameMap.SOUL_FIRE);

        if (inFire) {
            burnSeconds = Math.max(burnSeconds, 4);
        }

        //火方块本身也会持续烫人，不是只点个着火就完事
        if (inFire) {
            fireBlockAccum += seconds;
            while (fireBlockAccum >= 0.5) {
                fireBlockAccum -= 0.5;
                if (!hasFireResistance()) hurt(1);
            }
        } else {
            fireBlockAccum = 0;
        }

        //岩浆块只烫站在上面的人，不点火
        if (onMagma) {
            magmaAccum += seconds;
            while (magmaAccum >= 0.5) {
                magmaAccum -= 0.5;
                if (!hasFireResistance()) hurt(1);
            }
        } else {
            magmaAccum = 0;
        }

        //进水或者下雨就立刻灭火；岩浆在后面会重新点着
        if (inWater || isRaining()) burnSeconds = 0;

        if (inLava) {
            burnSeconds = 15;

            lavaAccum += seconds;

            while (lavaAccum >= 0.5) {
                lavaAccum -= 0.5;
                //岩浆不是绕过护甲的伤害；后续着火才是 on_fire，绕过护甲
                if (!hasFireResistance()) hurtWithArmor(4);
            }
        } else {
            lavaAccum = 0;
        }

        //火焰帧一直走，烈焰人着火、火把这些也都用得上
        fireFrame += seconds * 8;

        if (burnSeconds > 0) {
            burnSeconds -= seconds;
            burnAccum += seconds;

            while (burnAccum >= 1.0) {
                burnAccum -= 1.0;
                if (!hasFireResistance()) hurt(1);
            }
        } else {
            burnAccum = 0;
        }
    }

    //灵魂沙减速的黏性：在落地状态才更新，跳起来时保持上一次的减速
    private void updateSoulSandSlow() {
        if (!isJumping) {
            soulSandSlow = standingOn(GameMap.SOUL_SAND);
        }
    }

    //脚底踩着的方块
    private boolean standingOn(int type) {
        int gx = (int) Math.floor(playerX + 0.25);
        int gy = (int) Math.floor(playerY);
        return gameMap.getBlock(gx, gy, 0) == type;
    }

    //身上碰到梯子就能攀爬
    private boolean isOnLadder() {
        int x1 = (int) Math.floor(playerX);
        int x2 = (int) Math.floor(playerX + 0.49);
        int from = (int) Math.floor(playerY - 1.9);
        int to = (int) Math.floor(playerY);
        for (int x = x1; x <= x2; x++) {
            for (int y = from; y <= to; y++) {
                if (gameMap.getBlock(x, y, currentLayer) == GameMap.LADDER) return true;
            }
        }
        return false;
    }

    //脚或者头碰到这种方块都算
    private boolean standingIn(int type) {
        int gx = (int) Math.floor(playerX + 0.25);

        int footY = (int) Math.floor(playerY - 0.4);
        int headY = (int) Math.floor(playerY - 1.7);

        if (gameMap.getBlock(gx, footY, 0) == type) return true;

        return gameMap.getBlock(gx, headY, 0) == type;
    }

    //爆炸粒子：往外炸开，带点上下飘
    private void spawnExplosion(Mob m) {
        spawnExplosionAt(m.x, m.y - 0.5);
    }

    private void spawnExplosionAt(double centerX, double centerY) {
        java.awt.Color[] palette = {
                java.awt.Color.WHITE,
                new java.awt.Color(255, 240, 180),
                new java.awt.Color(200, 200, 200),
                new java.awt.Color(255, 160, 60)
        };

        for (int i = 0; i < 40; i++) {
            double ang = Math.random() * Math.PI * 2;
            double spd = 0.03 + Math.random() * 0.08;

            double vx = Math.cos(ang) * spd;
            double vy = Math.sin(ang) * spd - 0.02;

            Particle p = new Particle(centerX, centerY, vx, vy,
                    18 + (int) (Math.random() * 14),
                    palette[(int) (Math.random() * palette.length)],
                    4 + (int) (Math.random() * 4));

            particles.add(p);
        }
    }

    //死亡时冒出一团往上飘、慢慢淡掉的白烟粒子
    private void spawnDeathParticles(double cx, double cy, double width, double height, int count) {
        java.awt.Color[] palette = {
                java.awt.Color.WHITE,
                new java.awt.Color(235, 235, 235),
                new java.awt.Color(210, 210, 210),
                new java.awt.Color(180, 180, 180)
        };

        for (int i = 0; i < count; i++) {
            double px = cx + (Math.random() - 0.5) * Math.max(0.2, width * 0.8);
            double py = cy + (Math.random() - 0.5) * Math.max(0.2, height * 0.8);

            double vx = (Math.random() - 0.5) * 0.035;
            double vy = -0.02 - Math.random() * 0.06;

            Particle p = new Particle(px, py, vx, vy,
                    18 + (int) (Math.random() * 18),
                    palette[(int) (Math.random() * palette.length)],
                    4 + (int) (Math.random() * 3));

            p.gravity = false;
            p.star = Math.random() < 0.35;
            particles.add(p);
        }
    }

    //玩家死了以后先倒下，倒完化成粒子
    private void updatePlayerDeath(double deltaTime) {
        if (!dead || playerDeathGone) return;

        playerDeathTime += deltaTime * 0.016;

        if (playerDeathTime >= PLAYER_DEATH_FALL_TIME) {
            spawnDeathParticles(playerX + 0.25, playerY - 0.95, 0.5, 1.9, 36);
            playerDeathGone = true;
        }
    }

    //吐一发火球：从怪物中间朝玩家身体飞过去
    private void shootFireball(Mob m) {
        shootFireball(m, playerX, playerY - 0.9);
    }

    private void shootFireball(Mob m, double tx, double ty) {
        double sx = m.x;
        double sy = m.y - m.height() / 2;

        double dx = tx - sx;
        double dy = ty - sy;
        double len = Math.sqrt(dx * dx + dy * dy);

        if (len < 0.001) return;

        //恶魂的大火球慢一些，但更疼
        double speed = (m.type == Mob.GHAST) ? 0.10 : 0.16;
        int damage = (m.type == Mob.GHAST) ? 8 : 4;

        Fireball ball = new Fireball(sx, sy,
                dx / len * speed, dy / len * speed,
                m.type == Mob.GHAST, damage);

        //射程拉远之后，火球也得飞得更久才到得了
        ball.life = (m.type == Mob.GHAST) ? 800 : 400;
        ball.owner = m;

        fireballs.add(ball);
    }

    private void damagePlayerByExplosion(double cx, double cy, double radius) {
        double dx = playerX - cx;
        double dy = (playerY - 0.9) - cy;
        double d = Math.sqrt(dx * dx + dy * dy);

        if (d < radius) {
            int dmg = d < 1.0 ? 24 : (d < 2.0 ? 14 : 7);
            hurtFrom(dmg, cx);
        }
    }

    private void spawnExplosionFires(double cx, double cy, double radius, int layer,
                                     int count) {
        java.util.List<int[]> spots = new java.util.ArrayList<>();
        int ix = (int) Math.floor(cx);
        int iy = (int) Math.floor(cy);
        int reach = (int) Math.ceil(radius);

        for (int x = ix - reach; x <= ix + reach; x++) {
            for (int y = iy - reach; y <= iy + reach; y++) {
                if (!isValidGrid(x, y) || y + 1 >= mapHeigh) continue;
                if ((x - cx) * (x - cx) + (y - cy) * (y - cy) > radius * radius) continue;
                if (gameMap.getBlock(x, y, layer) != GameMap.AIR) continue;
                if (!isSolidAt(x, y + 1, layer)) continue;
                spots.add(new int[]{x, y});
            }
        }

        for (int i = 0; i < count && !spots.isEmpty(); i++) {
            int[] spot = spots.remove(random.nextInt(spots.size()));
            gameMap.setBlock(spot[0], spot[1], layer,
                    GameMap.fireForSupport(gameMap.getBlock(spot[0], spot[1] + 1, layer)));
        }
    }

    private void explodeTnt(PrimedTnt tnt) {
        double cx = tnt.x + 0.5;
        double cy = tnt.y + 0.5;

        spawnExplosionAt(cx, cy);
        damagePlayerByExplosion(cx, cy, 3.0);
        damageMobsAround(cx, cy, 3.0, 24);

        //在水里炸只伤人不炸方块
        boolean inWater = gameMap.getBlock((int) Math.floor(cx),
                (int) Math.floor(cy), tnt.layer) == GameMap.WATER
                || gameMap.getBlock((int) Math.floor(tnt.x + 0.5),
                (int) Math.floor(tnt.y), tnt.layer) == GameMap.WATER;
        if (!inWater) {
            explodeBlocksAround(cx, cy, tnt.layer, 3.0, 4.0);
        }
    }

    private void explodeBed(int x, int y, int layer, int blockType) {
        int[] partner = bedPartner(x, y, layer, blockType);
        if (partner != null) {
            gameMap.setBlock(partner[0], partner[1], layer, GameMap.AIR);
            gameMap.clearBedCell(partner[0], partner[1], layer);
        }
        gameMap.setBlock(x, y, layer, GameMap.AIR);
        gameMap.clearBedCell(x, y, layer);

        double cx = x + 0.5;
        double cy = y + 0.5;
        spawnExplosionAt(cx, cy);
        damagePlayerByExplosion(cx, cy, 3.0);
        damageMobsAround(cx, cy, 3.0, 24);
        explodeBlocksAround(cx, cy, layer, 3.0, 4.0);
        spawnExplosionFires(cx, cy, 3.0, layer, 6);
    }

    //爆炸：当前层半径 3，前后相邻层半径是它的一半
    private void explodeCreeperBlocks(Mob m) {
        //在水里炸只伤人不炸方块
        int bodyY = (int) Math.floor(m.y - 0.5);
        int footY = (int) Math.floor(m.y - 0.3);
        if (gameMap.getBlock((int) Math.floor(m.x), bodyY, currentLayer) == GameMap.WATER
                || gameMap.getBlock((int) Math.floor(m.x), footY, currentLayer) == GameMap.WATER) {
            return;
        }
        explodeBlocksAround(m.x, m.y - 0.5, currentLayer, 3.0, 4.0);
    }

    private void explodeBlocksAround(double cx, double cy, int layer,
                                     double radius, double maxHardness) {
        explodeBlocks(cx, cy, radius, maxHardness, layer);

        int rank = GameMap.layerRank(layer);
        for (int dr = -1; dr <= 1; dr += 2) {
            int r = rank + dr;
            if (r < 0 || r >= GameMap.LAYER_ORDER_NEAR_TO_FAR.length) continue;

            int other = GameMap.LAYER_ORDER_NEAR_TO_FAR[r];
            explodeBlocks(cx, cy, radius / 2.0, maxHardness, other);
        }
    }

    //爆炸：球形范围内、硬度不超过上限的方块全部炸掉
    private void explodeBlocks(double cx, double cy, double radius, double maxHardness, int layer) {
        int ix = (int) Math.floor(cx);
        int iy = (int) Math.floor(cy);
        int reach = (int) Math.ceil(radius);

        for (int x = ix - reach; x <= ix + reach; x++) {
            for (int y = iy - reach; y <= iy + reach; y++) {
                if (x < 0 || x >= mapWidth || y < 0 || y >= mapHeigh) continue;

                double dx = x - cx;
                double dy = y - cy;

                if (dx * dx + dy * dy > radius * radius) continue;

                int block = gameMap.getBlock(x, y, layer);
                if (block == GameMap.AIR || block == GameMap.WATER) continue;

                //爆炸不炸毁 TNT，只会把它引燃；连锁引信随机 0.5~1.5 秒
                if (block == GameMap.TNT) {
                    primeTntBlock(x, y, layer, 0.5 + random.nextDouble());
                    continue;
                }

                double h = hardnessOf(block);
                if (h < 0 || h > maxHardness) continue;

                //炸掉的方块按掉落表吐东西；这里不看手上有没有镐
                if (block == GameMap.END_CRYSTAL) endCrystalCount = -1;
                dropBlockLootFromExplosion(block, x, y, layer);
                gameMap.setBlock(x, y, layer, GameMap.AIR);
            }
        }
    }

    //爆炸破坏方块时的掉落：跟正常挖差不多，但不检查镐
    private void dropBlockLootFromExplosion(int blockType, int x, int y, int layer) {
        if (isBedBlock(blockType)) removeBedPartner(x, y, layer, blockType);
        if (blockType == GameMap.FURNACE) dropFurnaceContents(x, y);
        if (blockType == GameMap.CHEST) dropChestContents(x, y, layer);

        int drop = dropOf(blockType);

        //砂砾有一成几率掉燧石
        if (blockType == GameMap.GRAVEL && random.nextDouble() < 0.1) {
            drop = GameMap.FLINT;
        }

        //镶金黑石：一成概率掉 2~5 金粒，否则掉自己
        if (blockType == GameMap.GILDED_BLACKSTONE && random.nextDouble() < 0.1) {
            drop = -1;
            spawnDroppedItem(GameMap.GOLD_NUGGET, 2 + random.nextInt(4), x, y);
        }

        if (drop != -1) {
            spawnDroppedItem(drop, 1, x, y);
        }

        //萤石掉 2~4 萤石粉，下界金矿掉 2~6 金粒
        if (blockType == GameMap.GLOWSTONE) {
            spawnDroppedItem(GameMap.GLOWSTONE_DUST, 2 + random.nextInt(3), x, y);
        } else if (blockType == GameMap.NETHER_GOLD_ORE) {
            spawnDroppedItem(GameMap.GOLD_NUGGET, 2 + random.nextInt(5), x, y);
        }

        //植物、作物、树叶的掉落单独算，作物要趁方块还在时读生长阶段
        if (BlockRenderer.isPlant(blockType)) {
            dropPlantLoot(blockType, x, y);
        }
        if (BlockRenderer.isCrop(blockType)) {
            dropCropLoot(blockType, x, y, layer);
        }
        if (blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES) {
            dropLeavesLoot(blockType, x, y);
        }
    }

    //爆炸对范围内的生物造成伤害，离中心越近越疼
    private void damageMobsAround(double cx, double cy, double radius, int maxDamage) {
        damageMobsAround(cx, cy, radius, maxDamage, true);
    }

    private void damageMobsAround(double cx, double cy, double radius, int maxDamage,
                                  boolean includeDragon) {
        for (int i = mobs.size() - 1; i >= 0; i--) {
            Mob other = mobs.get(i);
            if (other.health <= 0 || other.dying) continue;
            if (other.type == Mob.ENDER_DRAGON && other.dragonPhase == Mob.DRAGON_DYING) continue;
            if (!includeDragon && other.type == Mob.ENDER_DRAGON) continue;

            double dist;
            if (other.type == Mob.ENDER_DRAGON) {
                //龙身体很高、栖息时还抬高了，按判定框离爆炸点的最近距离算
                dist = Double.MAX_VALUE;
                for (double[] box : MobRenderer.dragonHitBoxes(other)) {
                    double nearestX = Math.max(box[0], Math.min(cx, box[2]));
                    double nearestY = Math.max(box[1], Math.min(cy, box[3]));
                    double dx = nearestX - cx;
                    double dy = nearestY - cy;
                    dist = Math.min(dist, Math.sqrt(dx * dx + dy * dy));
                }
            } else {
                double dx = other.x - cx;
                double dy = (other.y - other.height() / 2) - cy;
                dist = Math.sqrt(dx * dx + dy * dy);
            }

            if (dist > radius) continue;

            int dmg = (int) Math.round(maxDamage * (1 - dist / radius));
            if (dmg <= 0) continue;

            other.health -= damageAfterMobArmor(other, dmg);
            other.hurtTime = 5;

            //往炸点外面推，离得越近推得越狠
            double push = 0.35 * (1 - dist / radius);
            other.vx = (other.x >= cx ? 1 : -1) * push;
            if (other.vy > -0.08) other.vy = -0.08;

            //这里只扣血，不直接删。
            //爆炸往往发生在遍历 mobs 的过程中，在这里删会把遍历用的下标搅乱，直接崩
            //血掉光的由主循环的死亡流程统一收拾
        }
    }

    //火球往前飞，撞到人、撞到方块或者飞到头就爆
    private void updateFireballs(double deltaTime) {
        double seconds = deltaTime * 0.016;

        for (int i = fireballs.size() - 1; i >= 0; i--) {
            Fireball f = fireballs.get(i);

            f.x += f.vx * deltaTime;
            f.y += f.vy * deltaTime;
            f.life--;

            //拖一串尾迹
            f.trailTick++;
            if (f.trailTick % 2 == 0) {
                spawnFireTrail(f);
            }

            //末影龙的龙息火球：不直接伤人，命中后留下龙息云
            if (f.dragon) {
                boolean hit = Math.abs(f.x - playerX) < 0.7
                        && Math.abs(f.y - (playerY - 0.9)) < 1.1;

                if (!hit) {
                    for (Mob mm : mobs) {
                        if (mm == f.owner || mm.health <= 0 || mm.dying) continue;
                        if (mm.type == Mob.ENDER_DRAGON && mm.dragonPhase == Mob.DRAGON_DYING) continue;
                        if (Math.abs(f.x - mm.x) < mm.width() / 2 + 0.3
                                && f.y > mm.y - mm.height() && f.y < mm.y) {
                            hit = true;
                            break;
                        }
                    }
                }

                int bx = (int) Math.floor(f.x);
                int by = (int) Math.floor(f.y);
                if (!hit && breakEndCrystalAt(bx, by)) {
                    hit = true;
                }
                if (!hit && (isSolid(bx, by) || gameMap.getBlock(bx, by, 0) == GameMap.WATER)) {
                    hit = true;
                }

                if (hit) {
                    spawnDragonFireballCloud(bx, by);
                    spawnFireBurst(f);
                    fireballs.remove(i);
                    continue;
                }

                if (f.life <= 0 || bx < 0 || bx >= mapWidth || by < 0 || by >= mapHeigh) {
                    fireballs.remove(i);
                }
                continue;
            }

            boolean hitPlayer = Math.abs(f.x - playerX) < 0.7
                    && Math.abs(f.y - (playerY - 0.9)) < 1.1;

            if (hitPlayer) {
                hurtFrom(f.damage, f.x);
                spawnFireBurst(f);

                //恶魂的火球是爆炸，威力很小
                if (f.big) {
                    explodeBlocks(f.x, f.y, 2, 0.6, 0);
                    damageMobsAround(f.x, f.y, 2.0, 8);
                }

                fireballs.remove(i);
                continue;
            }

            //火球打到生物就炸。烈焰人的小火球和恶魂的大火球都算
            {
                Mob victim = null;

                for (Mob mm : mobs) {
                    //别打到放它的人自己
                    if (mm == f.owner) continue;
                    if (mm.health <= 0 || mm.dying) continue;
                    if (mm.type == Mob.ENDER_DRAGON && mm.dragonPhase == Mob.DRAGON_DYING) continue;

                    if (Math.abs(f.x - mm.x) < mm.width() / 2 + 0.3
                            && f.y > mm.y - mm.height() && f.y < mm.y) {
                        victim = mm;
                        break;
                    }
                }

                if (victim != null) {
                    //末影人也会闪开火球：直接传送，火球继续飞
                    if (victim.type == Mob.ENDERMAN && teleportEnderman(victim)) {
                        victim.tpTimer = 0;
                        continue;
                    }

                    //原版里被拍回去的火球直接命中恶魂是秒杀
                    if (f.deflected && victim.type == Mob.GHAST) {
                        victim.health = 0;
                    } else {
                        victim.health -= damageAfterMobArmor(victim, f.damage);
                    }

                    victim.hurtTime = 5;
                    victim.vx = (victim.x >= f.x ? 1 : -1) * 0.3;

                    //火球点了就着，原版还带燃烧；僵尸猪灵免疫火
                    if (!victim.flying() && !victim.fireImmune()) {
                        victim.burnTime = Math.max(victim.burnTime, 5);
                    }

                    spawnFireBurst(f);

                    if (f.big) {
                        explodeBlocks(f.x, f.y, 2, 0.6, 0);
                        damageMobsAround(f.x, f.y, 2.0, 8);
                    }

                    fireballs.remove(i);
                    continue;
                }
            }

            int bx = (int) Math.floor(f.x);
            int by = (int) Math.floor(f.y);

            //普通火球撞水晶也引爆
            if (breakEndCrystalAt(bx, by)) {
                spawnFireBurst(f);
                if (f.big) {
                    explodeBlocks(f.x, f.y, 2, 0.6, 0);
                    damageMobsAround(f.x, f.y, 2.0, 8);
                }
                fireballs.remove(i);
                continue;
            }

            //烈焰人的小火球碰到水就没了
            if (gameMap.getBlock(bx, by, 0) == GameMap.WATER) {
                spawnFireBurst(f);
                fireballs.remove(i);
                continue;
            }

            if (isSolid(bx, by)) {
                spawnFireBurst(f);

                //恶魂的爆炸才能破坏方块，烈焰人的不行
                if (f.big) {
                    explodeBlocks(f.x, f.y, 2, 0.6, 0);
                    damageMobsAround(f.x, f.y, 2.0, 8);
                }

                fireballs.remove(i);
                continue;
            }

            if (f.life <= 0 || bx < 0 || bx >= mapWidth || by < 0 || by >= mapHeigh) {
                spawnFireBurst(f);
                fireballs.remove(i);
            }
        }
    }

    //玩家拉弓：按住右键蓄力，松手放箭
    private void updateBow(double deltaTime) {
        if (!bowAiming) return;

        double seconds = deltaTime * 0.016;

        ItemStack held = handItem(useHand);
        boolean holdingBow = held != null && held.type == GameMap.BOW;

        if (!holdingBow || !hasBowArrow()) {
            bowAiming = false;
            bowTimer = 0;
            return;
        }

        //松手了，够力、还有能用的箭才射出去
        if (!isRightMouseDown) {
            int arrowType = chooseBowArrowType();
            if (bowTimer > 0.15 && arrowType != GameMap.AIR) {
                shootPlayerArrow(arrowType);
                consumeArrow(arrowType);
                useWeaponOnce(held);
            }
            bowAiming = false;
            bowTimer = 0;
            return;
        }

        bowTimer += seconds;
        if (bowTimer > 1.2) bowTimer = 1.2;

        //瞄准方向：玩家肩膀到鼠标
        bowArrow = aimAngleToMouse();
        bowArm = armAngleFor(bowArrow);
        bowPull = Math.min(1, bowTimer / 1.0);
    }

    //瞄准方向：玩家肩膀到鼠标，返回箭的方向（度）
    private double aimAngleToMouse() {
        double shoulderX = playerX;
        double shoulderY = playerY - 1.9 + 1.9 * 8 / 32.0;
        if (sneaking) shoulderY += 1.9 * 4 / 32.0;

        double aimX = cameraX + mouseX / (double) blockSize;
        double aimY = cameraY + mouseY / (double) blockSize;

        double dx = aimX - shoulderX;
        double dy = aimY - shoulderY;

        if (dx * dx + dy * dy < 0.0001) {
            dx = facingLeft ? -1 : 1;
            dy = 0;
        }

        //身体面向瞄准的方向
        if (dx < -0.05) facingLeft = true;
        else if (dx > 0.05) facingLeft = false;

        return Math.toDegrees(Math.atan2(dy, dx));
    }

    //按箭的方向算手臂该摆的角度
    private double armAngleFor(double arrowDeg) {
        double rad = Math.toRadians(arrowDeg);
        return Math.toDegrees(Math.atan2(-Math.cos(rad), Math.sin(rad)));
    }

    //弩：按住右键上弦，拉满了存一支箭进去；上过膛再按右键就打出去
    private void updateCrossbow(double deltaTime) {
        double seconds = deltaTime * 0.016;

        if (crossbowKick > 0) crossbowKick -= seconds;
        if (!crossbowLoading) return;

        ItemStack held = handItem(useHand);
        boolean holding = held != null && held.type == GameMap.CROSSBOW;

        if (!holding || held.loaded || countArrows() <= 0) {
            crossbowLoading = false;
            crossbowPull = 0;
            return;
        }

        //松手了，没拉满就取消
        if (!isRightMouseDown) {
            crossbowLoading = false;
            crossbowPull = 0;
            return;
        }

        crossbowTimer += seconds;
        if (crossbowTimer > CROSSBOW_LOAD_TIME) crossbowTimer = CROSSBOW_LOAD_TIME;

        crossbowArrow = aimAngleToMouse();
        crossbowArm = armAngleFor(crossbowArrow);
        crossbowPull = crossbowTimer / CROSSBOW_LOAD_TIME;

        if (crossbowPull >= 1) {
            //拉满了：从背包拿一支箭存进弩里
            consumeArrow();
            held.loaded = true;

            crossbowLoading = false;
            crossbowTimer = 0;
            crossbowPull = 0;
        }
    }

    //弩发射：朝当前准星方向射一支箭，掉一点耐久
    private void fireCrossbow() {
        ItemStack held = handItem(useHand);
        if (held == null || held.type != GameMap.CROSSBOW || !held.loaded) return;

        crossbowArrow = aimAngleToMouse();
        crossbowArm = armAngleFor(crossbowArrow);

        double rad = Math.toRadians(crossbowArrow);
        double speed = 0.65;

        Arrow arrow = new Arrow(playerX, playerY - 1.4,
                Math.cos(rad) * speed, Math.sin(rad) * speed, 9, null);

        arrow.ownerDelay = 6;

        arrows.add(arrow);

        held.loaded = false;
        useWeaponOnce(held);
        crossbowKick = 0.15;
    }

    //扔一颗末影珍珠，只按一次右键扔一颗，按住不会连发
    private void throwEnderPearl(int hand) {
        ItemStack pearl = handItem(hand);
        if (pearl == null || pearl.type != GameMap.ENDER_PEARL) return;

        double rad = Math.toRadians(aimAngleToMouse());
        double speed = 0.55;

        EnderPearl p = new EnderPearl(playerX, playerY - 1.4,
                Math.cos(rad) * speed, Math.sin(rad) * speed);
        p.ownerDelay = 6;
        enderPearls.add(p);

        pearl.count--;
        if (pearl.count <= 0) setHandItem(hand, null);

        swinging = true;
        swingTime = 0;
    }

    //背包里一共有多少支普通箭
    private int countArrows() {
        return countArrowsOfType(GameMap.ARROW);
    }

    private int countArrowsOfType(int type) {
        int n = 0;

        for (ItemStack s : hotbar) {
            if (s != null && s.type == type) n += s.count;
        }

        for (ItemStack s : storage) {
            if (s != null && s.type == type) n += s.count;
        }

        return n;
    }

    //弓能用的箭：普通箭在背包里优先；副手拿光灵箭时先吃副手
    private int chooseBowArrowType() {
        if (offhand != null && offhand.type == GameMap.SPECTRAL_ARROW
                && offhand.count > 0) {
            return GameMap.SPECTRAL_ARROW;
        }
        if (countArrowsOfType(GameMap.ARROW) > 0) return GameMap.ARROW;
        if (countArrowsOfType(GameMap.SPECTRAL_ARROW) > 0) return GameMap.SPECTRAL_ARROW;
        return GameMap.AIR;
    }

    private boolean hasBowArrow() {
        return chooseBowArrowType() != GameMap.AIR;
    }

    //射出去一支就少一支；普通箭不碰光灵箭，光灵箭在副手时先扣副手
    private void consumeArrow(int type) {
        if (type == GameMap.SPECTRAL_ARROW && offhand != null
                && offhand.type == GameMap.SPECTRAL_ARROW && offhand.count > 0) {
            offhand.count--;
            if (offhand.count <= 0) offhand = null;
            return;
        }

        for (int i = 0; i < hotbar.length; i++) {
            ItemStack s = hotbar[i];
            if (s == null || s.type != type) continue;

            s.count--;
            if (s.count <= 0) hotbar[i] = null;
            return;
        }

        for (int i = 0; i < storage.length; i++) {
            ItemStack s = storage[i];
            if (s == null || s.type != type) continue;

            s.count--;
            if (s.count <= 0) storage[i] = null;
            return;
        }
    }

    private void consumeArrow() {
        consumeArrow(GameMap.ARROW);
    }

    //玩家松手放箭
    private void shootPlayerArrow(int arrowType) {
        double pull = Math.min(1, bowTimer / 1.0);
        double speed = 0.35 + 0.25 * pull;

        double rad = Math.toRadians(bowArrow);

        Arrow arrow = new Arrow(playerX, playerY - 1.4,
                Math.cos(rad) * speed, Math.sin(rad) * speed,
                2 + (int) Math.round(pull * 6), null);

        arrow.spectral = arrowType == GameMap.SPECTRAL_ARROW;
        arrow.ownerDelay = 6;      // 先飞离玩家身体，再开始判自伤

        arrows.add(arrow);
    }

    //箭矢飞行和命中
    private void updateArrows(double deltaTime) {
        for (int i = arrows.size() - 1; i >= 0; i--) {
            Arrow a = arrows.get(i);

            //钉住了：不再飞
            if (a.stuck) {
                //钉在生物上：跟着它走，生物没了箭也消失
                if (a.stuckMob != null) {
                    if (!mobs.contains(a.stuckMob)) {
                        arrows.remove(i);
                        continue;
                    }
                    a.x = a.stuckMob.x + a.relX;
                    a.y = a.stuckMob.y + a.relY;
                    continue;
                }

                //钉在玩家身上：跟着玩家走，过一会儿消失
                if (a.stuckPlayer) {
                    a.x = playerX + a.relX;
                    a.y = playerY + a.relY;
                    a.stuckLife--;
                    if (a.stuckLife <= 0) arrows.remove(i);
                    continue;
                }

                //钉在方块上：玩家和骷髅的箭都会在一段时间后消失
                if (a.stuckLife <= 0) a.stuckLife = STUCK_ARROW_LIFETIME_FRAMES;
                a.stuckLife--;
                if (a.stuckLife <= 0) {
                    arrows.remove(i);
                    continue;
                }

                //玩家自己的箭靠近能捡回来，骷髅的箭不能捡
                if (a.owner == null && !a.fromSkeleton
                        && Math.abs(a.x - playerX) < 1.2
                        && Math.abs(a.y - (playerY - 0.9)) < 1.2) {
                    int left = addPickedUpItem(
                            a.spectral ? GameMap.SPECTRAL_ARROW : GameMap.ARROW, 1, 0, false);
                    if (left == 0) {
                        arrows.remove(i);
                        continue;
                    }
                }

                //插着的方块被挖掉了：箭重新往下掉
                int sbx = (int) Math.floor(a.x);
                int sby = (int) Math.floor(a.y);
                if (!isSolid(sbx, sby)) {
                    a.stuck = false;
                    a.vx = 0;
                    a.vy = 0;
                    a.life = Math.max(a.life, 80);
                }
                continue;
            }

            //稍稍下坠
            a.vy += GRAVITY * 0.35 * deltaTime;

            a.x += a.vx * deltaTime;
            a.y += a.vy * deltaTime;
            a.life--;
            if (a.ownerDelay > 0) a.ownerDelay--;

            boolean touchingPlayer = Math.abs(a.x - playerX) < 0.55
                    && Math.abs(a.y - (playerY - 0.9)) < 1.0;

            if (touchingPlayer && tryReflectArrow(a)) continue;

            if (a.owner == null) {
                //玩家射的箭打生物
                Mob victim = null;

                for (Mob mm : mobs) {
                    if (mm.health <= 0 || mm.dying) continue;
                    if (mm.type == Mob.ENDER_DRAGON && mm.dragonPhase == Mob.DRAGON_DYING) continue;

                    if (arrowHitsMob(a, mm)) {
                        victim = mm;
                        break;
                    }
                }

                if (victim != null) {
                    if (victim.type == Mob.ENDER_DRAGON && isDragonPerched(victim)) {
                        deflectArrowFromDragon(a);
                        continue;
                    }

                    //末影人会闪开箭矢：直接传送走，不受伤，箭继续飞
                    if (victim.type == Mob.ENDERMAN && teleportEnderman(victim)) {
                        victim.angry = true;
                        victim.tpTimer = 0;
                        continue;
                    }

                    victim.health -= damageAfterMobArmor(victim, a.damage);
                    victim.hurtTime = 5;
                    victim.vx = (a.vx >= 0 ? 1 : -1) * 0.06;
                    if (victim.vy > -0.1) victim.vy = -0.1;
                    if (a.spectral) victim.glowingTime = Math.max(victim.glowingTime, 10.0);

                    //中立生物被箭射中也会记仇
                    mobGotAngry(victim);

                    //钉在生物上，跟着它走，捡不回来
                    a.stuck = true;
                    a.stuckMob = victim;
                    a.relX = a.x - victim.x;
                    a.relY = a.y - victim.y;
                    continue;
                }

                //自己射的箭也能扎到自己
                if (a.ownerDelay <= 0
                        && Math.abs(a.x - playerX) < 0.55
                        && Math.abs(a.y - (playerY - 0.9)) < 1.0) {
                    hurtByArrow(a);

                    //钉在自己身上，捡不回来
                    a.stuck = true;
                    a.stuckPlayer = true;
                    a.relX = a.x - playerX;
                    a.relY = a.y - playerY;
                    a.stuckLife = STUCK_ARROW_LIFETIME_FRAMES;
                    continue;
                }
            } else {
                //生物射的箭打玩家
                if (Math.abs(a.x - playerX) < 0.55
                        && Math.abs(a.y - (playerY - 0.9)) < 1.0) {
                    hurtByArrow(a);

                    //钉在玩家身上，捡不回来
                    a.stuck = true;
                    a.stuckPlayer = true;
                    a.relX = a.x - playerX;
                    a.relY = a.y - playerY;
                    a.stuckLife = STUCK_ARROW_LIFETIME_FRAMES;      // 约一分钟（16ms 一帧）
                    continue;
                }

                //骷髅的箭也会误伤别的生物；被打中的会记仇，回头打放箭的骷髅
                Mob victim = null;
                for (Mob mm : mobs) {
                    if (mm == a.owner) continue;
                    if (mm.health <= 0 || mm.dying) continue;
                    if (mm.type == Mob.ENDER_DRAGON && mm.dragonPhase == Mob.DRAGON_DYING) continue;

                    if (arrowHitsMob(a, mm)) {
                        victim = mm;
                        break;
                    }
                }

                if (victim != null) {
                    if (victim.type == Mob.ENDER_DRAGON && isDragonPerched(victim)) {
                        deflectArrowFromDragon(a);
                        continue;
                    }

                    if (victim.type == Mob.ENDERMAN && teleportEnderman(victim)) {
                        victim.angry = true;
                        victim.tpTimer = 0;
                        victim.revengeTarget = a.owner;
                        victim.revengeTime = 30;
                        continue;
                    }

                    victim.health -= damageAfterMobArmor(victim, a.damage);
                    victim.hurtTime = 5;
                    victim.vx = (a.vx >= 0 ? 1 : -1) * 0.06;
                    if (victim.vy > -0.1) victim.vy = -0.1;

                    mobGotAngry(victim, a.owner);

                    //钉在被打中的生物身上，跟着它走
                    a.stuck = true;
                    a.stuckMob = victim;
                    a.relX = a.x - victim.x;
                    a.relY = a.y - victim.y;
                    continue;
                }
            }

            int bx = (int) Math.floor(a.x);
            int by = (int) Math.floor(a.y);

            if (breakEndCrystalAt(bx, by)) {
                arrows.remove(i);
                continue;
            }

            if (isSolid(bx, by)) {
                //钉在方块上，靠近可以捡回来；先记下消失倒计时
                a.stuck = true;
                a.stuckLife = STUCK_ARROW_LIFETIME_FRAMES;
                continue;
            }

            if (a.life <= 0
                    || bx < 0 || bx >= mapWidth || by < 0 || by >= mapHeigh) {
                arrows.remove(i);
            }
        }
    }

    //末影珍珠的飞行、碰撞和传送
    private void updateEnderPearls(double deltaTime) {
        for (int i = enderPearls.size() - 1; i >= 0; i--) {
            EnderPearl p = enderPearls.get(i);

            //比箭矢下坠快一点
            p.vy += GRAVITY * 0.5 * deltaTime;
            p.x += p.vx * deltaTime;
            p.y += p.vy * deltaTime;
            p.life--;
            if (p.ownerDelay > 0) p.ownerDelay--;

            Mob hitMob = null;
            for (Mob m : mobs) {
                if (m.health <= 0 || m.dying) continue;

                if (Math.abs(p.x - m.x) < m.width() / 2 + 0.15
                        && p.y > m.y - m.height() && p.y < m.y) {
                    hitMob = m;
                    break;
                }
            }

            boolean hitPlayer = p.ownerDelay <= 0
                    && Math.abs(p.x - playerX) < 0.55
                    && Math.abs(p.y - (playerY - 0.9)) < 1.0;

            int bx = (int) Math.floor(p.x);
            int by = (int) Math.floor(p.y);
            boolean hitCrystal = breakEndCrystalAt(bx, by);
            boolean hitBlock = isSolid(bx, by);

            if (hitMob != null || hitPlayer || hitBlock || hitCrystal) {
                if (!dead) teleportPlayerByPearl(p);
                enderPearls.remove(i);
                continue;
            }

            if (p.life <= 0
                    || bx < 0 || bx >= mapWidth || by < 0 || by >= mapHeigh) {
                enderPearls.remove(i);
            }
        }
    }

    //末影珍珠撞到东西后，把玩家送到附近最接近的落点，并像原版一样扣 5 点血
    private void teleportPlayerByPearl(EnderPearl p) {
        int cx = (int) Math.floor(p.x);
        int cy = (int) Math.floor(p.y);
        boolean found = false;

        for (int radius = 0; radius <= 6 && !found; radius++) {
            for (int dy = -radius; dy <= radius && !found; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dy)) != radius) continue;

                    int tx = cx + dx;
                    int ty = cy + dy;

                    if (!isPlayerTeleportSpot(tx, ty)) continue;

                    teleportPlayerToSpot(tx, ty);
                    found = true;
                    break;
                }
            }
        }

        //飞在空中打中生物时，下面是空的，就落在珍珠刚才的位置
        if (!found && isPlayerTeleportFree(cx, cy)) {
            teleportPlayerToPoint(p.x, p.y);
        }
    }

    private boolean isPlayerTeleportSpot(int tx, int ty) {
        if (tx < 0 || ty < 2 || tx >= mapWidth || ty >= mapHeigh) return false;
        if (!isSolid(tx, ty)) return false;
        return !isSolid(tx, ty - 1) && !isSolid(tx, ty - 2);
    }

    private boolean isPlayerTeleportFree(int tx, int ty) {
        if (tx < 0 || ty < 2 || tx >= mapWidth || ty >= mapHeigh) return false;
        return !isSolid(tx, ty) && !isSolid(tx, ty - 1) && !isSolid(tx, ty - 2);
    }

    private void teleportPlayerToSpot(int tx, int ty) {
        teleportPlayerToPoint(tx + 0.5, ty);
    }

    private void teleportPlayerToPoint(double x, double y) {
        spawnTeleportParticles(playerX, playerY);

        playerX = x;
        playerY = y;
        velocityY = 0;
        playerKnockX = 0;
        isJumping = false;
        fallPeakY = y;

        spawnTeleportParticles(playerX, playerY);

        //末影珍珠传送的 5 点摔落伤害
        hurt(5);
    }

    //骷髅瞄准目标头部：算出胳膊角度和箭的方向
    private void updateSkeletonAim(Mob m, double targetX, double targetY) {
        double shoulderX = m.x;
        double shoulderY = m.y - m.height() * 0.75;

        double dx = targetX - shoulderX;
        double dy = targetY - shoulderY;

        m.aimArm = Math.toDegrees(Math.atan2(-dx, dy));
        m.aimArrow = Math.toDegrees(Math.atan2(dy, dx));

        //面向瞄准的目标
        m.facingLeft = targetX < shoulderX;
    }

    //骷髅放箭
    private void shootMobArrow(Mob m) {
        double rad = Math.toRadians(m.aimArrow);
        double speed = 0.35;

        double sx = m.x;
        double sy = m.y - m.height() * 0.75;

        Arrow arrow = new Arrow(sx, sy,
                Math.cos(rad) * speed, Math.sin(rad) * speed,
                4, m);
        arrow.fromSkeleton = true;
        arrows.add(arrow);
    }

    //火球飞过的尾迹：橙黄小点，往后飘
    private void spawnFireTrail(Fireball f) {
        java.awt.Color[] palette = f.dragon ? new java.awt.Color[]{
                new java.awt.Color(190, 90, 245),
                new java.awt.Color(140, 55, 210),
                new java.awt.Color(240, 190, 255)
        } : new java.awt.Color[]{
                new java.awt.Color(255, 170, 60),
                new java.awt.Color(255, 120, 30),
                new java.awt.Color(255, 220, 140)
        };

        Particle p = new Particle(
                f.x + (Math.random() - 0.5) * 0.2,
                f.y + (Math.random() - 0.5) * 0.2,
                -f.vx * 0.1 + (Math.random() - 0.5) * 0.01,
                -f.vy * 0.1 + (Math.random() - 0.5) * 0.01,
                10 + (int) (Math.random() * 8),
                palette[(int) (Math.random() * palette.length)],
                f.big ? 5 : 3);

        p.gravity = false;
        particles.add(p);
    }

    //火球炸开：一圈火星
    private void spawnFireBurst(Fireball f) {
        java.awt.Color[] palette = f.dragon ? new java.awt.Color[]{
                new java.awt.Color(210, 120, 255),
                new java.awt.Color(160, 70, 225),
                new java.awt.Color(115, 45, 180),
                new java.awt.Color(250, 220, 255)
        } : new java.awt.Color[]{
                new java.awt.Color(255, 200, 80),
                new java.awt.Color(255, 140, 40),
                new java.awt.Color(255, 90, 20),
                new java.awt.Color(255, 240, 200)
        };

        int count = f.big ? 28 : 14;

        for (int i = 0; i < count; i++) {
            double ang = Math.random() * Math.PI * 2;
            double spd = (0.02 + Math.random() * 0.05) * (f.big ? 1.6 : 1);

            Particle p = new Particle(f.x, f.y,
                    Math.cos(ang) * spd, Math.sin(ang) * spd - 0.01,
                    14 + (int) (Math.random() * 12),
                    palette[(int) (Math.random() * palette.length)],
                    f.big ? 6 : 4);

            particles.add(p);
        }
    }

    //掉血，掉到 0 就进入死亡状态
    //掉血入口：所有伤害都先过无敌时间
    private void hurt(int amount) {
        int effective = hurtAfterInvulnerability(amount);
        if (effective > 0) hurtHp(effective);
    }

    //真正扣血和死亡判断，护甲路径和直接伤害路径都走这里
    private void hurtHp(int amount) {
        if (dead || amount <= 0) return;

        int before = hp;
        hp -= amount;
        if (hp < 0) hp = 0;

        //真掉血了才闪，别拿空气刷特效
        if (hp < before) {
            hurtFlash = 20;
            playerHurtTint = 12;      // 变红短一点，别闪太久
        }

        if (hp <= 0) die();
    }

    //死亡：把身上东西掉在倒下的地方，停住操作
    private void die() {
        if (dead) return;

        dead = true;
        clearMobAggro();
        deathHover = -1;
        paused = false;
        pauseHover = -1;

        playerDeathTime = 0;
        playerDeathGone = false;
        playerDeathFallsLeft = Math.random() < 0.5;

        left = false;
        right = false;
        upHeld = false;
        isJumping = false;
        sprinting = false;
        sneaking = false;
        shielding = false;
        shieldRightHeld = false;
        useHand = 0;
        swinging = false;
        isLeftMouseDown = false;
        isRightMouseDown = false;
        bowAiming = false;
        crossbowLoading = false;
        crossbowKick = 0;
        eating = false;
        eatTime = 0;
        drinkingPotion = false;

        inventoryOpen = false;
        tableOpen = false;
        furnaceOpen = false;
        chestOpen = false;
        chestDouble = false;

        hurtFlash = 0;
        playerHurtTint = 0;

        droppedItemsOnDeath = dropInventoryOnDeath();
    }

    //死亡掉落：快捷栏、背包、合成格和鼠标上的东西都往四周散开
    private boolean dropInventoryOnDeath() {
        java.util.List<ItemStack> stacks = new java.util.ArrayList<>();

        for (int i = 0; i < hotbar.length; i++) {
            if (validDeathDrop(hotbar[i])) stacks.add(hotbar[i]);
            hotbar[i] = null;
        }

        for (int i = 0; i < storage.length; i++) {
            if (validDeathDrop(storage[i])) stacks.add(storage[i]);
            storage[i] = null;
        }

        for (int i = 0; i < craftGrid.length; i++) {
            if (validDeathDrop(craftGrid[i])) stacks.add(craftGrid[i]);
            craftGrid[i] = null;
        }

        for (int i = 0; i < armor.length; i++) {
            if (validDeathDrop(armor[i])) stacks.add(armor[i]);
            armor[i] = null;
        }

        if (validDeathDrop(offhand)) stacks.add(offhand);
        offhand = null;

        if (validDeathDrop(cursorStack)) stacks.add(cursorStack);
        cursorStack = null;

        if (stacks.isEmpty()) return false;

        for (int i = 0; i < stacks.size(); i++) {
            spawnDeathDrop(stacks.get(i), i, stacks.size());
        }
        return true;
    }

    private boolean validDeathDrop(ItemStack stack) {
        return stack != null && stack.type != GameMap.AIR && stack.count > 0;
    }

    //每份东西朝不同方向飞出去，像炸开一样散在四周
    private void spawnDeathDrop(ItemStack stack, int index, int total) {
        double angle = Math.PI * 2.0 * index / Math.max(1, total);

        //每份再稍微偏一点，别排得整整齐齐
        angle += (Math.random() - 0.5) * 0.35;

        double speed = 0.12 + Math.random() * 0.08;

        DroppedItem item = new DroppedItem(playerX + 0.25, playerY - 1.2,
                stack.type, stack.count);
        item.pickupDelay = 30;
        item.durability = stack.durability;
        item.durabilitySet = GameMap.itemDurability(stack.type) > 0;
        item.velocityX = Math.cos(angle) * speed;
        item.velocityY = Math.sin(angle) * speed - 0.05;

        drops.add(item);
    }

    //重生：回到世界出生点，状态回满
    private void respawn() {
        dead = false;
        clearMobAggro();
        deathHover = -1;
        droppedItemsOnDeath = false;
        playerDeathTime = 0;
        playerDeathGone = false;
        shielding = false;
        shieldRightHeld = false;
        useHand = 0;

        hp = maxHp;
        hg = maxHg;
        saturation = 5;
        am = 0;
        air = MAX_AIR;
        airAccum = 0;
        hungerAccum = 0;
        hungerEffectTime = 0;
        hungerEffectAmplifier = 0;
        fireResistanceTime = 0;
        soulSandSlow = false;
        netherPortalTime = 0;
        netherPortalParticleTimer = 0;
        starveTimer = 0;
        regenTimer = 0;
        burnSeconds = 0;
        burnAccum = 0;
        lavaAccum = 0;
        magmaAccum = 0;
        fireBlockAccum = 0;
        foodFlash = 0;
        hurtFlash = 0;
        playerHurtTint = 0;
        hurtCooldown = 0;
        lastHurtRaw = 0;

        playerKnockX = 0;
        currentLayer = 0;
        selectedSlot = 0;
        lastSelectedSlot = selectedSlot;
        hotbarName = null;
        hotbarNameHold = 0;
        hotbarNameFade = 0;
        eating = false;

        //钉在玩家身上的箭跟着这一条命一起清掉，重生后不能带过来
        for (int i = arrows.size() - 1; i >= 0; i--) {
            if (arrows.get(i).stuckPlayer) arrows.remove(i);
        }

        setSpawnOnGround();
    }

    //清理所有生物对玩家的仇恨，以及正在拉弓、蓄力、挥击这些追击动作
    private void clearMobAggro() {
        for (Mob m : mobs) {
            m.angry = false;
            m.walkDir = 0;
            m.aiTimer = 0;

            m.attackTimer = 0;
            m.attackDone = false;

            m.aiming = false;
            m.aimTimer = 0;
            m.aimPull = 0;

            m.fuseTime = 0;

            m.shootStage = 0;
            m.shootTimer = 0;
            m.shotsLeft = 0;

            m.tpTimer = 0;
        }
    }

    //两个生物之间有没有被方块挡住
    private boolean hasLineOfSightToMob(Mob m, Mob target) {
        if (target == null || target.health <= 0 || target.dying) return false;

        double x0 = m.x;
        double y0;
        if (m.type == Mob.SPIDER || m.type == Mob.SHULKER) {
            y0 = m.y - 0.5;
        } else {
            y0 = m.y - Math.max(0.35, m.height() - 0.2);
        }

        double x1 = target.x;
        double y1;
        if (target.type == Mob.SPIDER || target.type == Mob.SHULKER) {
            y1 = target.y - 0.5;
        } else {
            y1 = target.y - Math.max(0.35, target.height() - 0.2);
        }

        int steps = 24;
        for (int i = 1; i < steps; i++) {
            double t = i / (double) steps;
            int bx = (int) Math.floor(x0 + (x1 - x0) * t);
            int by = (int) Math.floor(y0 + (y1 - y0) * t);

            if (isSolid(bx, by)) return false;
        }

        return true;
    }

    //生物和玩家之间有没有被方块挡住：从怪物的头到玩家的头连线
    private boolean hasLineOfSight(Mob m) {
        //玩家倒下了，就不再盯着尸体继续追
        if (dead) return false;

        double x0 = m.x;
        double y0;

        if (m.type == Mob.SPIDER || m.type == Mob.SHULKER) {
            //蜘蛛和潜影贝实际只有一格高，按低一点的身体中间算
            y0 = m.y - 0.5;
        } else {
            y0 = m.y - Math.max(0.35, m.height() - 0.2);
        }

        double x1 = playerX;
        double y1 = playerY - 1.66;

        int steps = 24;
        for (int i = 1; i < steps; i++) {
            double t = i / (double) steps;
            int bx = (int) Math.floor(x0 + (x1 - x0) * t);
            int by = (int) Math.floor(y0 + (y1 - y0) * t);

            if (isSolid(bx, by)) return false;
        }

        return true;
    }

    //玩家头（眼睛）到某个点的连线上有没有方块挡着
    private boolean hasLineOfSightTo(double targetX, double targetY) {
        double x0 = playerX;
        double y0 = playerY - 1.66;      // 头部那格

        int steps = 24;

        for (int i = 1; i < steps; i++) {
            double t = i / (double) steps;

            int bx = (int) Math.floor(x0 + (targetX - x0) * t);
            int by = (int) Math.floor(y0 + (targetY - y0) * t);

            if (isSolid(bx, by)) return false;
        }

        return true;
    }

    //这只怪够不够得着，跟放方块、挖方块是同一个距离
    private boolean isMobWithinReach(Mob m) {
        if (m.type == Mob.ENDER_DRAGON) {
            double pCenterX = playerX + 0.25;
            double pCenterY = playerY - 0.95;

            for (double[] box : MobRenderer.dragonHitBoxes(m)) {
                double closestX = Math.max(box[0], Math.min(pCenterX, box[2]));
                double closestY = Math.max(box[1], Math.min(pCenterY, box[3]));
                double dx = closestX - pCenterX;
                double dy = closestY - pCenterY;
                if (dx * dx + dy * dy <= REACH_DISTANCE * REACH_DISTANCE) return true;
            }
            return false;
        }

        return isWithinReach((int) Math.floor(m.x), (int) Math.floor(m.y - m.height() / 2));
    }

    //攻击来源是不是在举盾的正面
    private boolean isSourceInFront(double sourceX) {
        if (!shielding) return false;
        if (facingLeft) return sourceX <= playerX;
        return sourceX >= playerX;
    }

    //没被盾牌弹走的箭，按普通攻击结算，不按箭头当前位置再判正面
    private void hurtByArrow(Arrow a) {
        if (dead) return;

        //无敌时间内被忽略的箭不要再推玩家
        if (!hurtWithArmor(a.damage)) return;

        double dir = a.vx >= 0 ? 1 : -1;
        playerKnockX = dir * 0.05;
        if (velocityY > -0.12) velocityY = -0.16;
    }

    //箭矢是从举盾的正面飞来的，用飞行方向判断，别用已经越过玩家后的位置
    private boolean isArrowFromFront(Arrow a) {
        if (!shielding) return false;
        if (facingLeft) return a.vx > 0;
        return a.vx < 0;
    }

    //正面来的箭矢用盾牌弹回去，速度、伤害都减半
    private boolean tryReflectArrow(Arrow a) {
        if (!isArrowFromFront(a)) return false;

        a.vx = -a.vx * 0.5;
        a.vy = -a.vy * 0.5;
        a.damage = Math.max(1, a.damage / 2);
        a.owner = null;
        a.ownerDelay = 10;

        damageShield(1);
        return true;
    }

    //护盾挡一次掉耐久
    private void damageShield(int amount) {
        int hand = findShieldHand();
        if (hand < 0) return;

        ItemStack shield = handItem(hand);
        if (!isShield(shield)) return;

        shield.durability -= Math.max(1, amount);

        if (shield.durability <= 0) {
            setHandItem(hand, null);
            shielding = false;
            shieldRightHeld = false;
        }
    }

    //带来源的受伤：顺着反方向把人推开
    private void hurtFrom(int amount, double sourceX) {
        hurtFrom(amount, sourceX, 0.30);      // 默认力度，爆炸用
    }

    //可以自己指定推力的版本，普通攻击用小的
    private void hurtFrom(int amount, double sourceX, double knock) {
        //举盾正面完全挡住攻击和爆炸，背面照常挨打
        if (isSourceInFront(sourceX)) {
            damageShield(1 + amount / 3);
            return;
        }

        //没挡住就由护甲减伤，同时磨护甲耐久
        if (!hurtWithArmor(amount)) return;

        double dir = (playerX >= sourceX) ? 1 : -1;
        playerKnockX = dir * knock;

        //再往上弹一点，像原版那样被打得跳起来
        if (velocityY > -0.12) velocityY = -0.16;
    }

    //夜晚程度：0 白天，1 深夜，中间平滑过渡
    private double nightFactor() {
        double t = worldTime;

        if (t < 0.45 || t >= 0.95) return 0;        // 白天
        if (t < 0.55) return (t - 0.45) / 0.10;     // 日落
        if (t < 0.85) return 1;                     // 深夜
        return (0.95 - t) / 0.10;                   // 日出
    }

    //现在是晚上吗（蜘蛛夜里会变敌对）
    public boolean isNight() {
        if (gameMap != null && (gameMap.isNether() || gameMap.isEnd())) return false;
        return nightFactor() > 0.5;
    }

    //===== 天气 =====
    private boolean isRaining() {
        if (gameMap != null && (gameMap.isNether() || gameMap.isEnd())) return false;
        return weather == WEATHER_RAIN || weather == WEATHER_THUNDER;
    }

    //26.3 的天气计时（秒）：雨开 10~20 分钟、雨停 10 分钟~2.5 小时
    private double rainOnDuration() {
        return 600 + random.nextDouble() * 600;
    }

    private double rainOffDuration() {
        return 600 + random.nextDouble() * 8400;
    }

    //雷旗：开 3~13 分钟、关 10 分钟~2.5 小时
    private double thunderOnDuration() {
        return 180 + random.nextDouble() * 600;
    }

    private double thunderOffDuration() {
        return 600 + random.nextDouble() * 8400;
    }

    private void syncWeatherState() {
        weather = !rainActive ? WEATHER_CLEAR
                : (thunderActive ? WEATHER_THUNDER : WEATHER_RAIN);
    }

    //新世界或旧存档第一次进来时把两个天气开关接上
    private void initWeatherState() {
        //下界和末地没有天气，固定晴天
        if (gameMap != null && (gameMap.isNether() || gameMap.isEnd())) {
            rainActive = false;
            thunderActive = false;
            weather = WEATHER_CLEAR;
            weatherIntensity = 0;
            return;
        }

        //旧存档只有 weather/weatherTimer，没有雨旗雷旗，按旧状态迁一下
        if (!rainActive && !thunderActive && thunderTimer <= 0 && weatherTimer > 0
                && (weather == WEATHER_RAIN || weather == WEATHER_THUNDER)) {
            rainActive = true;
            if (weather == WEATHER_THUNDER) {
                thunderActive = true;
                thunderTimer = weatherTimer;
                weatherTimer = rainOnDuration();
            } else {
                thunderActive = false;
                thunderTimer = thunderOffDuration();
            }
        } else if (!rainActive && !thunderActive && weatherTimer <= 0 && thunderTimer <= 0) {
            //新世界从晴天开始，雨旗和雷旗的计时各自重新起算
            rainActive = false;
            thunderActive = false;
            weatherTimer = rainOffDuration();
            thunderTimer = thunderOffDuration();
            weatherIntensity = 0;
        }

        if (thunderTimer <= 0) thunderTimer = thunderOffDuration();

        syncWeatherState();

        //旧存档里的天气强度如果还没起来，补到对应档位
        if (weather == WEATHER_THUNDER && weatherIntensity <= 0) weatherIntensity = 2;
        else if (weather == WEATHER_RAIN && weatherIntensity <= 0) weatherIntensity = 1;

        if (weather == WEATHER_THUNDER && lightningTimer <= 0) {
            lightningTimer = 2 + random.nextDouble() * 4;
        }
    }

    //夜晚和天气各自算一档天光，取更暗的那一方，不叠加；天气档跟着过渡值走
    private int weatherSkyLight() {
        int nightLevel = (int) Math.round(15 - 11 * nightFactor());
        int weatherLevel = (int) Math.round(15 - weatherIntensity);
        return Math.max(0, Math.min(nightLevel, weatherLevel));
    }

    private void updateWeather(double deltaTime) {
        double seconds = deltaTime * 0.016;

        //雨旗到点翻转；雷旗自己独立计时，雨停的时候雷旗也照样在走
        weatherTimer -= seconds;
        if (weatherTimer <= 0) {
            rainActive = !rainActive;
            weatherTimer = rainActive ? rainOnDuration() : rainOffDuration();
        }

        thunderTimer -= seconds;
        if (thunderTimer <= 0) {
            thunderActive = !thunderActive;
            thunderTimer = thunderActive ? thunderOnDuration() : thunderOffDuration();
        }

        syncWeatherState();

        //雨量、天光和天空颜色都跟着这个强度慢慢变，不会一下子天黑
        double target = weather == WEATHER_THUNDER ? 2
                : (weather == WEATHER_RAIN ? 1 : 0);
        double step = WEATHER_TRANSITION_SPEED * seconds;

        if (weatherIntensity < target) {
            weatherIntensity = Math.min(target, weatherIntensity + step);
        } else if (weatherIntensity > target) {
            weatherIntensity = Math.max(target, weatherIntensity - step);
        }

        if (weather == WEATHER_THUNDER) {
            if (lightningTimer <= 0) lightningTimer = 2 + random.nextDouble() * 4;
            lightningTimer -= seconds;
            if (lightningTimer <= 0) {
                strikeLightning();
                lightningTimer = 4 + random.nextDouble() * 8;
            }
        } else {
            lightningTimer = 0;
        }

        if (lightningFlash > 0) {
            lightningFlash -= seconds;
            if (lightningFlash < 0) lightningFlash = 0;
        }

        updateRain(deltaTime);
    }

    //从地图顶往下找这一层最高的非空气方块
    private int topBlockY(int x, int layer) {
        for (int y = 0; y < mapHeigh; y++) {
            if (gameMap.getBlock(x, y, layer) != GameMap.AIR) return y;
        }
        return mapHeigh;
    }

    //找最高的实心方块，闪电和火会落在它上面
    private int topSolidY(int x, int layer) {
        for (int y = 0; y < mapHeigh; y++) {
            if (isSolidAt(x, y, layer)) return y;
        }
        return -1;
    }

    private void resetRainDrop(RainDrop drop) {
        double viewW = getWidth() / (double) blockSize;
        double viewH = getHeight() / (double) blockSize;
        if (viewW < 1) viewW = 24;
        if (viewH < 1) viewH = 16;

        int minX = (int) Math.floor(cameraX - 1);
        int maxX = (int) Math.ceil(cameraX + viewW + 1);

        int x = minX + random.nextInt(Math.max(1, maxX - minX + 1));
        x = Math.max(0, Math.min(mapWidth - 1, x));

        int top = topBlockY(x, drop.layer);
        if (top >= mapHeigh) top = (int) Math.round(cameraY + viewH * 0.5);

        drop.x = x + random.nextDouble();
        drop.y = top - 1 - random.nextDouble() * (viewH + 2);
        drop.speed = 8 + random.nextDouble() * 6;
    }

    private RainDrop newRainDrop(int layer) {
        RainDrop drop = new RainDrop(0, 0, 10, layer);
        resetRainDrop(drop);
        return drop;
    }

    private void updateRain(double deltaTime) {
        double seconds = deltaTime * 0.016;

        //雨滴数量跟着天气强度从 0 慢慢加到雨天/雷雨天的数量，转晴也慢慢减少
        int target = (int) Math.round(
                RAIN_DROPS_PER_LAYER * Math.min(1.0, weatherIntensity)
                        + (THUNDER_DROPS_PER_LAYER - RAIN_DROPS_PER_LAYER)
                        * Math.max(0.0, weatherIntensity - 1.0));

        if (target <= 0) {
            rainDrops.clear();
        } else {
            int[] counts = new int[4];
            for (RainDrop drop : rainDrops) {
                if (drop.layer >= 0 && drop.layer < 4) counts[drop.layer]++;
            }

            for (int layer = 0; layer < 4; layer++) {
                for (int i = rainDrops.size() - 1; i >= 0 && counts[layer] > target; i--) {
                    if (rainDrops.get(i).layer == layer) {
                        rainDrops.remove(i);
                        counts[layer]--;
                    }
                }

                while (counts[layer] < target) {
                    rainDrops.add(newRainDrop(layer));
                    counts[layer]++;
                }
            }

            double viewW = getWidth() / (double) blockSize;
            double viewH = getHeight() / (double) blockSize;
            if (viewW < 1) viewW = 24;
            if (viewH < 1) viewH = 16;

            for (int i = rainDrops.size() - 1; i >= 0; i--) {
                RainDrop drop = rainDrops.get(i);
                drop.y += drop.speed * seconds;

                if (drop.x < cameraX - 2 || drop.x > cameraX + viewW + 2
                        || drop.y > cameraY + viewH + 2) {
                    resetRainDrop(drop);
                    continue;
                }

                if (drop.y < 0) continue;

                int bx = (int) Math.floor(drop.x);
                int by = (int) Math.floor(drop.y);

                if (bx < 0 || bx >= mapWidth || by >= mapHeigh) {
                    resetRainDrop(drop);
                    continue;
                }

                if (gameMap.getBlock(bx, by, drop.layer) != GameMap.AIR) {
                    spawnRainSplash(drop.x, by, drop.layer);
                    resetRainDrop(drop);
                }
            }
        }

        updateRainSplashes(deltaTime);
    }

    private void spawnRainSplash(double x, double y, int layer) {
        int count = 1 + random.nextInt(3);

        for (int i = 0; i < count; i++) {
            double vx = (random.nextDouble() - 0.5) * 0.06;
            double vy = -0.02 - random.nextDouble() * 0.05;
            int life = 5 + random.nextInt(5);

            rainSplashes.add(new RainSplash(
                    x + (random.nextDouble() - 0.5) * 0.5,
                    y,
                    vx, vy, layer, life));
        }
    }

    private void updateRainSplashes(double deltaTime) {
        for (int i = rainSplashes.size() - 1; i >= 0; i--) {
            RainSplash s = rainSplashes.get(i);
            s.life -= deltaTime;

            if (s.life <= 0) {
                rainSplashes.remove(i);
                continue;
            }

            s.x += s.vx * deltaTime;
            s.y += s.vy * deltaTime;
            s.vy += 0.004 * deltaTime;
        }
    }

    //这一层的这个格子会不会被前面的层挡住；透明方块不算挡
    private boolean weatherVisibleAt(int layer, int x, int y) {
        if (layer <= 0) return true;
        if (x < 0 || x >= mapWidth || y < 0 || y >= mapHeigh) return true;

        for (int front : GameMap.INNER_LAYER_ORDER_NEAR_TO_FAR) {
            if (front == layer) break;

            int block = gameMap.getBlock(x, y, front);
            if (block != GameMap.AIR && !BlockRenderer.isSeeThrough(block)) return false;
        }
        return true;
    }

    //4 层都下：3 层远景先画，0 层最近最后画，越远越淡
    private void drawSnowflakeParticle(Graphics g, int cx, int cy, int size) {
        int r = Math.max(2, size / 2);

        //六条主枝：竖着一条，再加两条斜枝
        g.fillRect(cx, cy - r, 1, r * 2 + 1);
        for (int i = -r; i <= r; i++) {
            g.fillRect(cx + i, cy + i, 1, 1);
            g.fillRect(cx + i, cy - i, 1, 1);
        }

        //两端再岔一点小枝，看起来像雪花，不是四棱星
        if (r >= 2) {
            g.fillRect(cx - 1, cy - r + 1, 3, 1);
            g.fillRect(cx - 1, cy + r - 1, 3, 1);
        }
    }

    private void drawRain(Graphics g) {
        if (weatherIntensity <= 0) return;

        int baseAlpha = (int) Math.round(
                145 * Math.min(1.0, weatherIntensity)
                        + 45 * Math.max(0.0, weatherIntensity - 1.0));
        int length = Math.max(4, blockSize / 4);
        int slant = Math.max(1, blockSize / 30);

        for (int layer = 3; layer >= 0; layer--) {
            int alpha = (int) Math.round(baseAlpha * (1.0 - layer * 0.16));

            for (RainDrop drop : rainDrops) {
                if (drop.layer != layer) continue;
                if (!weatherVisibleAt(layer, (int) Math.floor(drop.x), (int) Math.floor(drop.y))) continue;

                int px = (int) ((drop.x - cameraX) * blockSize);
                int py = (int) ((drop.y - cameraY) * blockSize);

                g.setColor(new Color(155 + layer * 8, 202 + layer * 4,
                        245 - layer * 3, alpha));
                g.drawLine(px + slant, py - length, px, py);
            }

            for (RainSplash s : rainSplashes) {
                if (s.layer != layer) continue;
                if (!weatherVisibleAt(layer, (int) Math.floor(s.x), (int) Math.floor(s.y))) continue;

                int px = (int) ((s.x - cameraX) * blockSize);
                int py = (int) ((s.y - cameraY) * blockSize);
                int fade = (int) Math.round(255.0 * s.life / Math.max(1, s.maxLife));
                int splashAlpha = (int) (fade * alpha / 255.0);
                int size = Math.max(1, blockSize / 30);

                g.setColor(new Color(190, 225, 255, splashAlpha));
                g.fillRect(px, py, size, size);
            }
        }
    }

    private void strikeLightning() {
        int viewHalf = 16;
        int center = (int) playerX;

        for (int attempt = 0; attempt < 10; attempt++) {
            int layer = random.nextInt(4);
            int minX = Math.max(2, center - viewHalf);
            int maxX = Math.min(mapWidth - 3, center + viewHalf);

            if (maxX < minX) return;

            int x = minX + random.nextInt(maxX - minX + 1);
            int top = topSolidY(x, layer);

            if (top <= 0 || top >= mapHeigh) continue;
            if (gameMap.getBlock(x, top - 1, layer) != GameMap.AIR) continue;

            gameMap.setBlock(x, top - 1, layer,
                    GameMap.fireForSupport(gameMap.getBlock(x, top, layer)));

            lightningX = x + 0.5;
            lightningY = top;
            lightningLayer = layer;
            lightningFlash = 0.18;
            return;
        }
    }

    private void drawLightning(Graphics g) {
        if (lightningFlash <= 0) return;

        double ratio = Math.min(1.0, lightningFlash / 0.18);

        int sx = (int) ((lightningX - cameraX) * blockSize);
        int sy = (int) ((lightningY - cameraY) * blockSize);

        boolean onScreen = sx >= -blockSize * 2 && sx <= getWidth() + blockSize * 2
                && sy >= -blockSize * 2 && sy <= getHeight() + blockSize * 2;

        //雷点不在屏幕里，或者离玩家太远，就不整屏爆闪；屏幕外连闪电线也不用画
        if (!onScreen) return;

        double distance = Math.hypot(lightningX - playerX, lightningY - playerY);
        if (distance <= 24.0) {
            g.setColor(new Color(210, 228, 255, (int) Math.round(70 * ratio)));
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        double scale = blockSize / 30.0;
        double layerFade = 1.0 - lightningLayer * 0.12;
        int alpha = (int) Math.round(230 * ratio * layerFade);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new java.awt.BasicStroke(Math.max(2f, (float) (blockSize / 10.0))));
        g2.setColor(new Color(150, 185, 255, alpha));
        drawLightningBolt(g2, sx, sy, scale, lightningLayer);

        g2.setStroke(new java.awt.BasicStroke(Math.max(1f, (float) (blockSize / 20.0))));
        g2.setColor(new Color(245, 250, 255, alpha));
        drawLightningBolt(g2, sx, sy, scale, lightningLayer);

        g2.dispose();
    }

    //闪电也按层做遮挡：被前面不透明方块挡住的线段不画
    private void drawLightningBolt(Graphics2D g2, int sx, int sy, double scale, int layer) {
        int[] offsets = {0, -10, 8, -6, 9, -5, 7, 0};
        int top = -10;
        int segments = offsets.length;
        int steps = 6;

        int prevX = sx;
        int prevY = top;

        for (int i = 1; i < segments; i++) {
            int x0 = sx + (int) Math.round(offsets[i - 1] * scale);
            int y0 = top + (int) Math.round((sy - top) * ((i - 1) / (double) (segments - 1)));
            int x1 = sx + (int) Math.round(offsets[i] * scale);
            int y1 = top + (int) Math.round((sy - top) * (i / (double) (segments - 1)));

            for (int j = 1; j <= steps; j++) {
                int x = (int) Math.round(x0 + (x1 - x0) * j / (double) steps);
                int y = (int) Math.round(y0 + (y1 - y0) * j / (double) steps);

                int midX = (prevX + x) / 2;
                int midY = (prevY + y) / 2;
                int wx = (int) Math.floor(cameraX + midX / (double) blockSize);
                int wy = (int) Math.floor(cameraY + midY / (double) blockSize);

                if (weatherVisibleAt(layer, wx, wy)) {
                    g2.drawLine(prevX, prevY, x, y);
                }

                prevX = x;
                prevY = y;
            }
        }
    }

    private boolean isRedstonePoweredAt(int x, int y, int layer) {
        if (gameMap.isPowerSourceActive(x - 1, y, layer)
                || gameMap.isPowerSourceActive(x + 1, y, layer)
                || gameMap.isPowerSourceActive(x, y - 1, layer)
                || gameMap.isPowerSourceActive(x, y + 1, layer)) return true;

        for (int dl = -1; dl <= 1; dl += 2) {
            int otherLayer = layer + dl;
            if (otherLayer < 0 || otherLayer >= GameMap.LAYER_COUNT) continue;
            if (gameMap.isPowerSourceActive(x, y, otherLayer)) return true;
        }
        return false;
    }

    private double plateDelay(int type) {
        if (type == GameMap.OAK_PRESSURE_PLATE) return 1.0;
        if (type == GameMap.STONE_PRESSURE_PLATE) return 0.75;
        if (type == GameMap.IRON_PRESSURE_PLATE) return 0.5;
        if (type == GameMap.GOLD_PRESSURE_PLATE) return 0.25;
        return 0.5;
    }

    private boolean plateTouchesPlayer(int x, int y, int layer) {
        if (layer != 0) return false;
        return playerX + 0.49 > x && playerX < x + 1
                && playerY > y && playerY - 1.9 < y + 1;
    }

    private boolean plateTouchesMob(int x, int y, int layer, Mob m) {
        if (layer != 0) return false;
        double left = m.x - m.width() / 2.0;
        double right = m.x + m.width() / 2.0;
        double top = m.y - m.height();
        return right > x && left < x + 1 && m.y > y && top < y + 1;
    }

    private boolean isPlateOccupied(int x, int y, int layer, int type) {
        if (plateTouchesPlayer(x, y, layer)) return true;

        if (layer == 0) {
            for (Mob m : mobs) {
                if (m.health > 0 && plateTouchesMob(x, y, layer, m)) return true;
            }
            if (type == GameMap.IRON_PRESSURE_PLATE || type == GameMap.GOLD_PRESSURE_PLATE) {
                for (DroppedItem d : drops) {
                    if (d.x >= x && d.x < x + 1 && d.y >= y && d.y < y + 1) return true;
                }
            }
        }
        return false;
    }

    private void updateRedstone(double seconds) {
        gameMap.tickRedstoneTimers(seconds);

        //压力板：踩上去就保持触发，离开后按材质延迟回弹
        for (Long key : new java.util.ArrayList<>(gameMap.getPlatePositions())) {
            int x = GameMap.componentKeyX(key);
            int y = GameMap.componentKeyY(key);
            int layer = GameMap.componentKeyLayer(key);
            int block = gameMap.getBlock(x, y, layer);
            if (!GameMap.isPressurePlateBlock(block)) {
                gameMap.getPlatePositions().remove(key);
                continue;
            }
            if (isPlateOccupied(x, y, layer, block)) {
                gameMap.touchPlate(x, y, layer, plateDelay(block));
            }
        }

        //活板门也吃红石：铁活板门完全自动；木活板门手动还能开，但拉下红石时会被顶开，断电再合上
        for (Long key : new java.util.ArrayList<>(gameMap.getTrapdoorPositions())) {
            int x = GameMap.componentKeyX(key);
            int y = GameMap.componentKeyY(key);
            int layer = GameMap.componentKeyLayer(key);
            int block = gameMap.getBlock(x, y, layer);
            if (!GameMap.isTrapdoorBlock(block)) {
                gameMap.getTrapdoorPositions().remove(key);
                gameMap.setTrapdoorPowered(x, y, layer, false);
                continue;
            }

            boolean powered = isRedstonePoweredAt(x, y, layer);
            if (block == GameMap.IRON_TRAPDOOR) {
                gameMap.setTrapdoorOpen(x, y, layer, powered);
                gameMap.setTrapdoorPowered(x, y, layer, powered);
                continue;
            }

            boolean wasPowered = gameMap.isTrapdoorPowered(x, y, layer);
            if (powered) {
                gameMap.setTrapdoorOpen(x, y, layer, true);
                gameMap.setTrapdoorPowered(x, y, layer, true);
            } else if (wasPowered) {
                gameMap.setTrapdoorOpen(x, y, layer, false);
                gameMap.setTrapdoorPowered(x, y, layer, false);
            }
        }

        //铁门完全由红石信号控制
        for (Long key : new java.util.ArrayList<>(gameMap.getDoorBases())) {
            int x = GameMap.componentKeyX(key);
            int y = GameMap.componentKeyY(key);
            int layer = GameMap.componentKeyLayer(key);
            int block = gameMap.getBlock(x, y, layer);
            if (!GameMap.isDoorBlock(block)) {
                gameMap.getDoorBases().remove(key);
                continue;
            }
            if (block != GameMap.IRON_DOOR) continue;

            boolean powered = isRedstonePoweredAt(x, y, layer)
                    || isRedstonePoweredAt(x, y - 1, layer);
            gameMap.setDoorOpen(x, y, layer, powered);
        }

        //TNT 旁边有正在输出的按钮、拉杆或压力板就点燃
        igniteTntNearActiveSources();
    }

    private void igniteTntNearActiveSources() {
        for (Long key : new java.util.ArrayList<>(gameMap.getButtonLeverPositions())) {
            int x = GameMap.componentKeyX(key);
            int y = GameMap.componentKeyY(key);
            int layer = GameMap.componentKeyLayer(key);
            int block = gameMap.getBlock(x, y, layer);
            if ((GameMap.isButtonBlock(block) || block == GameMap.LEVER)
                    && gameMap.isPowerSourceActive(x, y, layer)) {
                igniteTntAroundSource(x, y, layer);
            }
        }
        for (Long key : new java.util.ArrayList<>(gameMap.getPlatePositions())) {
            int x = GameMap.componentKeyX(key);
            int y = GameMap.componentKeyY(key);
            int layer = GameMap.componentKeyLayer(key);
            int block = gameMap.getBlock(x, y, layer);
            if (GameMap.isPressurePlateBlock(block)
                    && gameMap.isPowerSourceActive(x, y, layer)) {
                igniteTntAroundSource(x, y, layer);
            }
        }
    }

    private void igniteTntAroundSource(int sourceX, int sourceY, int sourceLayer) {
        igniteTntAt(sourceX - 1, sourceY, sourceLayer);
        igniteTntAt(sourceX + 1, sourceY, sourceLayer);
        igniteTntAt(sourceX, sourceY - 1, sourceLayer);
        igniteTntAt(sourceX, sourceY + 1, sourceLayer);

        for (int dl = -1; dl <= 1; dl += 2) {
            int layer = sourceLayer + dl;
            if (layer >= 0 && layer < GameMap.LAYER_COUNT) {
                igniteTntAt(sourceX, sourceY, layer);
            }
        }
    }

    private void igniteTntAt(int x, int y, int layer) {
        if (!isValidGrid(x, y) || layer < 0 || layer >= GameMap.LAYER_COUNT) return;
        if (gameMap.getBlock(x, y, layer) == GameMap.TNT) {
            primeTntBlock(x, y, layer, 4.0);
        }
    }

    private void updateGame() {

        //装备栏可能被鼠标拖动换过，护甲值跟着刷新
        refreshArmorStats();

        //死了以后世界照常走，只是玩家自己的操作全部停掉

        //水每 10 帧算一次，跟原版一样慢慢流
        waterTick++;
        if (waterTick >= 10) {
            waterTick = 0;
            gameMap.tickWater((int) playerX, (int) playerY, WATER_RADIUS);
        }

        //被水冲掉、被耕地拖累毁掉的东西，都在这里变成掉落物
        for (int[] washed : gameMap.takeWashedItems()) {
            int type = washed[2];

            if (BlockRenderer.isCrop(type)) {
                //作物按种类和阶段给东西，第四个元素记着阶段
                int stage = washed.length > 3 ? washed[3] : 0;
                dropCropLootByStage(type, stage, washed[0], washed[1]);
                continue;
            }

            spawnDroppedItem(type, 1, washed[0], washed[1]);
        }

        //岩浆比水慢得多；下界岩浆流动更快，用一半间隔
        int lavaInterval = gameMap.isNether() ? 15 : 30;
        lavaTick++;
        if (lavaTick >= lavaInterval) {
            lavaTick = 0;
            gameMap.tickLava((int) playerX, (int) playerY, WATER_RADIUS);
        }

        //主手或者副手拿着火把都照亮周围，跟世界里放的火把一个亮度
        ItemStack lightHand = hotbar[selectedSlot];
        boolean torchMain = lightHand != null && lightHand.type == GameMap.TORCH;
        boolean torchOff = offhand != null && offhand.type == GameMap.TORCH;

        if (!dead && (torchMain || torchOff)) {
            gameMap.setHeldLight((int) playerX, (int) (playerY - 1), 14);
        } else {
            gameMap.setHeldLight(-1, -1, 0);
        }

        //走出一段距离，光照窗口跟着挪，不然新地方是黑的
        if (Math.abs(playerX - lightAnchorX) >= 6 || Math.abs(playerY - lightAnchorY) >= 6) {
            lightAnchorX = (int) playerX;
            lightAnchorY = (int) playerY;

            gameMap.markLightDirty();
        }

        //方块动过、或者窗口挪了，就把光照重算一次
        gameMap.refreshLightIfDirty((int) playerX, (int) playerY);

        //随机刻：在玩家周围抽查，草的蔓延和枯萎都走这里
        grassTick++;
        if (grassTick >= 3) {
            grassTick = 0;
            gameMap.randomTick((int) playerX, (int) playerY, GRASS_RADIUS, GRASS_SAMPLES,
                    random, isRaining());

            //亮度够暗的地方才刷怪
            mobSpawnTick++;
            if (mobSpawnTick >= MOB_SPAWN_INTERVAL) {
                mobSpawnTick = 0;
                trySpawnHostile();
            }

            //动物也低频补一些，别让地图上的动物越来越少
            animalSpawnTick++;
            if (animalSpawnTick >= ANIMAL_SPAWN_INTERVAL) {
                animalSpawnTick = 0;
                trySpawnAnimals();
            }

            //刷怪笼按原版节奏每游戏刻走一次倒计时
            tickSpawners();

            //枯掉的树叶按挖掘规则处理掉落
            for (int[] leaf : gameMap.takeDecayedLeaves()) {
                dropLeavesLoot(leaf[2], leaf[0], leaf[1]);

                //叶子没了，压在它上面的沙子也要塌
                checkFloatingSand(leaf[0], leaf[1], 4);
            }
        }

        //背包开着的时候世界照跑，只是不挖不放

        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - lastUpdateTime;
        lastUpdateTime = currentTime;

        double deltaTime = elapsedTime / 16.0;

        if (deltaTime > 3.0) {
            deltaTime = 3.0;
        }

        //统计每秒帧率，给左上角调试信息用
        fpsFrames++;
        if (fpsWindowStart == 0) fpsWindowStart = currentTime;
        long fpsElapsed = currentTime - fpsWindowStart;
        if (fpsElapsed >= 1000) {
            fps = (int) Math.round(fpsFrames * 1000.0 / fpsElapsed);
            fpsFrames = 0;
            fpsWindowStart = currentTime;
        }

        //快捷栏切换时显示的物品名字，计时和渐隐都按秒走
        updateHotbarName(deltaTime);

        //受击后的无敌时间
        updateHurtCooldown(deltaTime);

        //箱子开关盖子的动画
        updateChestAnimations(deltaTime);

        if (gameMap.isNether() || gameMap.isEnd()) {
            //下界/末地没有昼夜和天气，只有岩浆、萤石和手里这些光源
            gameMap.setSkyLight(0);
        } else {
            //昼夜推进：一整天 DAY_LENGTH 秒
            worldTime += deltaTime * 0.016 / DAY_LENGTH;
            while (worldTime >= 1.0) {
                worldTime -= 1.0;
                gameDay++;
            }

            //天气推进；夜里、雨天、雷雨天天空光依次变弱
            updateWeather(deltaTime);
            gameMap.setSkyLight(weatherSkyLight());
        }

        if (!dead) {
            updateShieldState();

            if (!inventoryOpen && !tableOpen && !furnaceOpen && !chestOpen) {
                breakBlock(deltaTime);
                plantBlock();
            }

            updateRedstone(deltaTime * 0.016);
            playerMove(deltaTime);
            updateNetherPortal(deltaTime);
            updateHunger(deltaTime);
            updateStatusEffects(deltaTime);
            updateActionMessage(deltaTime);

            //岩浆烫伤和着火
            updateLavaDamage(deltaTime);
        }

        //动物走动
        updateMobs(deltaTime);

        if (!dead) {
            //玩家拉弓蓄力、松手放箭
            updateBow(deltaTime);

            //玩家弩上弦、上膛
            updateCrossbow(deltaTime);
        }

        //熔炉：关着界面也照烧
        updateFurnaces(deltaTime * 0.016);

        if (!dead) {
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
        }

        if (dead) {
            updatePlayerDeath(deltaTime);
        }

        //粒子飞一会儿就没了
        updateParticles(deltaTime);
        updateAmbientBlockParticles(deltaTime);
        updateDragonDeathRays(deltaTime * 0.016);

        if (!dead) {
            //嘴里嚼东西的动画
            updateEating(deltaTime);
        }

        //火球往前飞，撞到人或方块就炸
        updateFireballs(deltaTime);

        //末影龙留下的龙息云
        updateDragonBreathClouds(deltaTime);

        //箭往前飞，撞到东西就停下
        updateArrows(deltaTime);

        //末影珍珠按抛物线飞，碰到东西就传送玩家
        updateEnderPearls(deltaTime);

        //点燃的 TNT 下落、引信走动
        updatePrimedTnts(deltaTime);

        //沙子往下掉，落到底就变回方块
        updateFallingSand(deltaTime);

        //掉落物下落和拾取
        updateDroppedItems(deltaTime);

        if (!dead) {
            //一帧多少秒，氧气按秒算
            double airSeconds = deltaTime * 0.016;
            updateAir(airSeconds);
        }

        if (hurtFlash > 0) hurtFlash--;
        if (playerHurtTint > 0) playerHurtTint--;
        if (foodFlash > 0) foodFlash--;
        if (airBurstTimer > 0 && --airBurstTimer == 0) airBurstIndex = -1;
    }

    private boolean hasEndEnderDragon() {
        if (gameMap == null || !gameMap.isEnd()) return false;
        for (Mob m : mobs) {
            if (m.type == Mob.ENDER_DRAGON && m.health > 0) return true;
        }
        return false;
    }

    //按是否处于末地龙战切换有效格子大小
    private void updateDragonViewport() {
        boolean want = hasEndEnderDragon();
        int base = ZOOM_BLOCK_SIZES[zoomIndex];
        int target = want ? Math.max(1, (int) Math.round(base / DRAGON_VIEW_ZOOM)) : base;

        if (blockSize == target && dragonViewActive == want) return;

        dragonViewActive = want;
        blockSize = target;
        Textures.scaleBlockImages(blockSize);
        playerWidth = (int) (0.5 * blockSize);
        playerHeight = (int) (1.9 * blockSize);
        cameraSnapped = false;
    }

    //M 键切换视口：默认 30 像素一格，再放大到 20、15 像素一格
    private void cycleZoom() {
        zoomIndex = (zoomIndex + 1) % ZOOM_BLOCK_SIZES.length;
        updateDragonViewport();

        double factor = ZOOM_BLOCK_SIZES[0] / (double) blockSize;
        if (factor > 1.0) {
            showActionMessage(String.format(java.util.Locale.ROOT, "视口已放大 %.1f×", factor), 1.6);
        } else {
            showActionMessage("视口已恢复", 1.6);
        }
    }

    @Override
    //W跳、空格切层、数字键选格子
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        //死了以后只认死亡界面上的按钮
        if (dead) return;

        //暂停菜单开着的时候只认 ESC
        if (paused) {
            if (key == KeyEvent.VK_ESCAPE) {
                paused = false;
                pauseHover = -1;
            }
            return;
        }

        //E 开合背包，开着的时候只认 Esc
        if (key == KeyEvent.VK_E) {
            if (tableOpen || inventoryOpen || furnaceOpen || chestOpen) {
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
        if (inventoryOpen || tableOpen || furnaceOpen || chestOpen) {
            if (key == KeyEvent.VK_ESCAPE || key == KeyEvent.VK_E) {
                closePanel();
            }
            return;
        }

        //ESC 打开暂停菜单
        if (key == KeyEvent.VK_ESCAPE) {
            paused = true;
            updatePauseHover();

            //松手，别一回来人还在走
            left = false;
            right = false;
            isLeftMouseDown = false;
            isRightMouseDown = false;
            return;
        }
        //Q 丢当前物品，按住 Shift 丢一整组
        if (key == KeyEvent.VK_Q) {
            throwSelected(e.isShiftDown());
            return;
        }

        //F 把当前快捷栏物品和副手交换
        if (key == KeyEvent.VK_F && !fHeld) {
            fHeld = true;
            ItemStack main = hotbar[selectedSlot];
            hotbar[selectedSlot] = offhand;
            offhand = main;
            return;
        }

        //M 放大视口，连续按在 1.0/1.5/2.0 倍之间循环
        if (key == KeyEvent.VK_M && !mHeld) {
            mHeld = true;
            cycleZoom();
            return;
        }

        //按住不放会被系统一直送 keyPressed，只有真按下那一次才算
        if (key == KeyEvent.VK_A && !left) {
            left = true;

            //300 毫秒内连按两下 A 才起跑
            long now = System.currentTimeMillis();
            if (now - lastATap <= DOUBLE_TAP_MS && hg > 6) {
                sprinting = true;
            }
            lastATap = now;
        }
        if (key == KeyEvent.VK_D && !right) {
            right = true;

            long now = System.currentTimeMillis();
            if (now - lastDTap <= DOUBLE_TAP_MS && hg > 6) {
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

            //水里和岩浆里都不给起跳，只能慢慢浮，不然触底一按就弹很高
            if (!isInWater() && !standingIn(GameMap.LAVA) && !isJumping) {
                velocityY = JUMP_POWER;
                isJumping = true;

                //普通跳 0.05，冲刺跳 0.2
                addExhaustion(sprinting ? 0.2 : 0.05);
            }
        }

        if (key == KeyEvent.VK_SPACE) {
            cycleLayerAtCursor();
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
        if (key == KeyEvent.VK_F) {
            fHeld = false;
        }
        if (key == KeyEvent.VK_M) {
            mHeld = false;
        }
    }


    @Override
    public void mousePressed(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();

        //死亡界面开着：只认死亡界面上的按钮
        if (dead) {
            if (playerDeathGone) clickDeathScreen(e.getX(), e.getY());
            return;
        }

        //暂停菜单开着：只认菜单上的按钮
        if (paused) {
            clickPauseMenu(e.getX(), e.getY());
            return;
        }

        //中键同时切换方块高亮描边和左上角调试信息，界面开着不管
        if (e.getButton() == MouseEvent.BUTTON2) {
            if (!inventoryOpen && !tableOpen && !furnaceOpen && !chestOpen) {
                hideHighlight = !hideHighlight;
                debugInfoVisible = !debugInfoVisible;
            }
            return;
        }

        //新的一次拖动，从头算
        lastDragSlot = -1;

        shiftHeld = e.isShiftDown();

        //界面开着的时候，左右键都用来搬东西
        if (inventoryOpen || tableOpen) {
            int button = e.getButton();
            if (button == MouseEvent.BUTTON1) {
                if (tableOpen && recipePopupOutput < 0
                        && isRecipeScrollbarAt(e.getX(), e.getY())) {
                    recipeScrollDragging = true;
                    updateRecipeScrollFromMouse(e.getY());
                    return;
                }
                clickPanel(e.getX(), e.getY(), false);
            } else if (button == MouseEvent.BUTTON3) {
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

        if (chestOpen) {
            int button = e.getButton();
            if (button == MouseEvent.BUTTON1) clickChestPanel(e.getX(), e.getY(), false);
            else if (button == MouseEvent.BUTTON3) {
                isRightMouseDown = true;
                clickChestPanel(e.getX(), e.getY(), true);
            }
            return;
        }

        int mouse = e.getButton();
        if (mouse == MouseEvent.BUTTON1) {

            isLeftMouseDown = true;

            //点到动物就先打动物，别去挖它脚下的方块
            double worldX = cameraX + mouseX / (double) blockSize;
            double worldY = cameraY + mouseY / (double) blockSize;

            //点到火球就先打火球，把它弹回去
            Fireball ball = fireballAt(worldX, worldY);

            if (ball != null && ball.big) {
                deflectFireball(ball);
                swinging = true;
                swingTime = 0;
            } else {
                Mob target = mobAt(worldX, worldY);

                if (target != null) {
                    //够不着、或者被方块挡住，就打不到
                    //龙是长条形的，按玩家点中的那一格判够不够得着
                    boolean reach = target.type == Mob.ENDER_DRAGON
                            ? isWithinReach((int) Math.floor(worldX), (int) Math.floor(worldY))
                            : isMobWithinReach(target);

                    if (reach && hasLineOfSightTo(worldX, worldY)) {
                        //打动物时挥动交给 hitMob，冷却没过就不会挥，避免空挥
                        hitMob(target, worldX, worldY);
                    }
                } else {
                    //挖方块不受攻击冷却限制，按下就挥
                    if (!swinging) {
                        swinging = true;
                        swingTime = 0;
                    }
                }
            }
        } else if (mouse == MouseEvent.BUTTON3) {
            //右键工作台/熔炉直接打开界面，空手也能开，不受手里拿什么影响
            int targetX = getGridX(mouseX);
            int targetY = getGridY(mouseY);

            //床要单独处理：远距离右键也要提示，而不是被普通方块交互挡掉
            if (isValidGrid(targetX, targetY)) {
                int bedBlock = gameMap.getBlock(targetX, targetY, currentLayer);
                if (isBedBlock(bedBlock)) {
                    tryUseBed(targetX, targetY, currentLayer);
                    return;
                }
            }

            if (isValidGrid(targetX, targetY) && isWithinReach(targetX, targetY)) {
                int targetBlock = gameMap.getBlock(targetX, targetY, currentLayer);

                //木活板门右键开关；铁活板门只能靠红石，通电时木活板门也按着不让关
                if (GameMap.isTrapdoorBlock(targetBlock)) {
                    if (targetBlock != GameMap.IRON_TRAPDOOR
                            && !isRedstonePoweredAt(targetX, targetY, currentLayer)) {
                        gameMap.toggleTrapdoor(targetX, targetY, currentLayer);
                    }
                    swinging = true;
                    swingTime = 0;
                    return;
                }

                if (targetBlock == GameMap.OAK_DOOR) {
                    gameMap.toggleDoor(targetX, targetY, currentLayer);
                    swinging = true;
                    swingTime = 0;
                    return;
                }

                if (GameMap.isButtonBlock(targetBlock)) {
                    gameMap.pressButton(targetX, targetY, currentLayer,
                            GameMap.isButtonBlock(targetBlock) && targetBlock == GameMap.STONE_BUTTON
                                    ? 0.75 : 1.0);
                    swinging = true;
                    swingTime = 0;
                    return;
                }

                if (targetBlock == GameMap.LEVER) {
                    gameMap.setLeverOn(targetX, targetY, currentLayer,
                            !gameMap.isLeverOn(targetX, targetY, currentLayer));
                    swinging = true;
                    swingTime = 0;
                    return;
                }

                if (targetBlock == GameMap.CRAFTING_TABLE) {
                    tableOpen = true;
                    craftSize = 3;
                    recipeScrollRow = 0;
                    return;
                }

                if (targetBlock == GameMap.FURNACE) {
                    furnaceX = targetX;
                    furnaceY = targetY;
                    furnaceOpen = true;
                    return;
                }

                if (targetBlock == GameMap.CHEST) {
                    openChest(targetX, targetY, currentLayer);
                    return;
                }
            }

            //主手优先；主手没有右键功能才轮到副手
            int hand = chooseRightClickHand();
            useHand = hand;
            shieldRightHeld = false;

            if (hand < 0) {
                isRightMouseDown = true;
                return;
            }

            ItemStack active = handItem(hand);
            if (active == null) {
                isRightMouseDown = true;
                return;
            }

            //一键预览末影龙死亡动画
            if (active.type == GameMap.DRAGON_DEATH_PREVIEW) {
                startDragonDeathPreview();
                swinging = true;
                swingTime = 0;
                return;
            }

            //玻璃瓶右键龙息格：收掉这一格，得到龙息
            if (active.type == GameMap.GLASS_BOTTLE) {
                int breathX = getGridX(mouseX);
                int breathY = getGridY(mouseY);
                if (isValidGrid(breathX, breathY) && isWithinReach(breathX, breathY)
                        && collectDragonBreathAtCell(breathX, breathY)) {
                    active.count--;
                    if (active.count <= 0) setHandItem(hand, null);

                    int left = addItemToInventory(GameMap.DRAGON_BREATH, 1);
                    if (left > 0) {
                        spawnDroppedItem(GameMap.DRAGON_BREATH, left,
                                (int) Math.floor(playerX), (int) Math.floor(playerY - 1));
                    }

                    swinging = true;
                    swingTime = 0;
                    return;
                }
            }

            //打火石右键苦力怕：直接把它点成引信状态，不是只给身上挂火
            if (active.type == GameMap.FLINT_AND_STEEL) {
                double creeperX = cameraX + mouseX / (double) blockSize;
                double creeperY = cameraY + mouseY / (double) blockSize;
                Mob clickedMob = mobAt(creeperX, creeperY);

                if (clickedMob != null && clickedMob.type == Mob.CREEPER) {
                    if (isMobWithinReach(clickedMob)
                            && hasLineOfSightTo(creeperX, creeperY)) {
                        primeCreeper(clickedMob, active);
                    }
                    return;
                }
            }

            //末影珍珠：按下就扔一颗，不进入按住循环
            if (active.type == GameMap.ENDER_PEARL) {
                throwEnderPearl(hand);
                return;
            }

            //盾牌：右键举起来，松手放下
            if (active.type == GameMap.SHIELD) {
                shieldRightHeld = true;
                isRightMouseDown = true;
                return;
            }

            //拿着弓：按住右键开始蓄力，松手放箭
            if (active.type == GameMap.BOW) {
                if (hasBowArrow() && !bowAiming) {
                    bowAiming = true;
                    bowTimer = 0;
                    bowPull = 0;
                }
                isRightMouseDown = true;
                return;
            }

            //拿着弩：上过膛就扣扳机，没上膛就按住上弦
            if (active.type == GameMap.CROSSBOW) {
                if (active.loaded) {
                    fireCrossbow();
                } else if (countArrows() > 0) {
                    crossbowLoading = true;
                    crossbowTimer = 0;
                    crossbowPull = 0;

                    //马上按鼠标方向瞄准，别用上回的旧角度
                    crossbowArrow = aimAngleToMouse();
                    crossbowArm = armAngleFor(crossbowArrow);
                }
                isRightMouseDown = true;
                return;
            }

            //抗火药水：按住右键喝，和吃东西一样读条，但不出食物碎屑
            if (active.type == GameMap.POTION_FIRE_RESISTANCE) {
                if (!eating) {
                    eating = true;
                    drinkingPotion = true;
                    eatTime = 0;
                    eatParticleTick = 0;
                    eatFoodType = active.type;
                }
                isRightMouseDown = true;
                return;
            }

            //手里是能吃的：按住右键开始吃，松开就取消
            if (isFood(active.type)) {
                if (hg < maxHg && !eating) {
                    eating = true;
                    drinkingPotion = false;
                    eatTime = 0;
                    eatParticleTick = 0;
                    eatFoodType = active.type;
                }
                isRightMouseDown = true;
                return;
            }

            //拿桶：空桶舀水源/岩浆源，水桶岩浆桶往外倒
            if (active.type == GameMap.BUCKET || active.type == GameMap.WATER_BUCKET
                    || active.type == GameMap.LAVA_BUCKET) {
                useBucketOnBlock(hand);
                return;
            }

            //右键点动物：拿它爱吃的作物喂它
            double feedWorldX = cameraX + mouseX / (double) blockSize;
            double feedWorldY = cameraY + mouseY / (double) blockSize;
            Mob feedTarget = mobAt(feedWorldX, feedWorldY);

            if (feedTarget != null && isMobWithinReach(feedTarget)
                    && hasLineOfSightTo(feedWorldX, feedWorldY)
                    && feedAnimal(feedTarget)) {
                return;
            }

            //拿金锭右键猪灵：把金锭交给它，开始交易
            if (active.type == GameMap.GOLD_INGOT) {
                if (feedTarget != null && feedTarget.type == Mob.PIGLIN
                        && isMobWithinReach(feedTarget)
                        && hasLineOfSightTo(feedWorldX, feedWorldY)
                        && feedTarget.barterTime <= 0) {
                    startPiglinBarter(feedTarget, playerX);
                    active.count--;
                    if (active.count <= 0) setHandItem(hand, null);
                    swinging = true;
                    swingTime = 0;
                    return;
                }
            }

            //拿骨粉对着树苗、土或者草方块点，都能催
            ItemStack meal = active;
            int mealX = getGridX(mouseX);
            int mealY = getGridY(mouseY);

            boolean mealUsed = false;

            if (meal != null && meal.type == GameMap.BONE_MEAL
                    && isValidGrid(mealX, mealY) && isWithinReach(mealX, mealY)) {

                mealUsed = gameMap.boneMealSapling(mealX, mealY, currentLayer, random)
                        || gameMap.boneMealCrop(mealX, mealY, currentLayer, random)
                        || gameMap.boneMealGround(mealX, mealY, currentLayer, random);

                //点在土上方一格也认，鼠标压着草叶的时候很常见
                if (!mealUsed) {
                    for (int d = 1; d <= 2 && !mealUsed; d++) {
                        mealUsed = gameMap.boneMealGround(mealX, mealY + d, currentLayer, random);
                    }
                }
            }

            if (mealUsed) {

                meal.count--;
                if (meal.count <= 0) setHandItem(hand, null);

                //撒一把绿色的小粒子
                spawnBoneMealParticles(mealX, mealY);

                swinging = true;
                swingTime = 0;
                return;
            }

            //手里拿护甲：直接穿上，原来那件换回手里
            if (GameMap.isArmor(active.type)) {
                tryEquipArmor(hand);
                return;
            }

            //剩下的方块、种子、锄头铲子、打火石之类交给按住右键的 plantBlock
            isRightMouseDown = true;
        }
    }

    @Override
    //滚轮换快捷栏
    public void mouseWheelMoved(MouseWheelEvent e) {
        if (dead || paused) return;

        int rotation = e.getWheelRotation();

        //界面开着时滑轮不能切快捷栏；工作台里用来滚动配方册
        if (inventoryOpen || tableOpen || furnaceOpen || chestOpen) {
            if (tableOpen && recipePopupOutput < 0) {
                int max = recipeMaxScrollRow();
                recipeScrollRow = Math.max(0, Math.min(max, recipeScrollRow + rotation));
            }
            return;
        }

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
            recipeScrollDragging = false;
        } else if (mouse == MouseEvent.BUTTON3) {
            isRightMouseDown = false;
            shieldRightHeld = false;
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (dead || paused) return;

        mouseX = e.getX();
        mouseY = e.getY();

        //按住工作台滚动条时，跟着鼠标一行一行滚
        if (recipeScrollDragging && tableOpen) {
            updateRecipeScrollFromMouse(mouseY);
            return;
        }

        //右键配方菜单开着的时候不拖动分物品
        if (recipePopupOutput >= 0) return;

        //界面里按住右键划过去，一格放一个
        if (!isRightMouseDown) return;

        if (inventoryOpen || tableOpen) dragDistributeInventory();
        else if (furnaceOpen) dragDistributeFurnace();
        else if (chestOpen) dragDistributeChest();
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
        int topY = py + 14;

        //合成格
        int craftX = px + 236;
        int craftY = topY + 14;

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int x = craftX + col * SLOT;
                int y = craftY + row * SLOT;

                if (!inside(mouseX, mouseY, x, y)) continue;

                dropOneToCraft(row * size + col);
                return;
            }
        }

        //背包的装备栏和副手格也能拖着放；工作台这里放的是配方相册，不接拖动
        if (size == 2) {
            for (int i = 0; i < 4; i++) {
                int x = px + 12;
                int y = topY + i * (SLOT + 4);

                if (inside(mouseX, mouseY, x, y)) {
                    dropOneToSlot(36 + i);
                    return;
                }
            }

            if (inside(mouseX, mouseY, px + 184, topY + 140)) {
                dropOneToSlot(40);
                return;
            }
        } else if (mouseX >= px + 12 && mouseX < px + 12 + 212
                && mouseY >= topY && mouseY < topY + PANEL_TOP_H) {
            lastDragSlot = -1;
            return;
        }

        //存储区：先算准落在哪一格，再判断在不在格子里
        int startY = topY + PANEL_TOP_H + 16;
        int bottomX = px + (panelWidth() - 9 * SLOT) / 2;
        int gx = (mouseX - bottomX) / SLOT;
        int gy = (mouseY - startY) / SLOT;

        if (mouseX - bottomX < 0 || mouseY - startY < 0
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

    //箱子界面里右键拖动分物品
    private void dragDistributeChest() {
        if (cursorStack == null) return;

        int px = chestPanelX();
        int py = chestPanelY();
        int chestStartY = py + 14;

        for (int i = 0; i < chestSlotCount(); i++) {
            int col = i % 9;
            int row = i / 9;
            if (inside(mouseX, mouseY, px + 12 + col * SLOT, chestStartY + row * SLOT)) {
                dropOneToChest(i);
                return;
            }
        }

        int startY = chestStartY + chestRows() * SLOT + 16;
        for (int i = 0; i < 36; i++) {
            int col = i % 9;
            int row = i / 9;
            if (!inside(mouseX, mouseY, px + 12 + col * SLOT, startY + row * SLOT)) continue;

            dropOneToSlot(i);
            return;
        }

        lastDragSlot = -1;
    }

    private void dropOneToChest(int index) {
        int code = 400 + index;
        if (cursorStack == null || code == lastDragSlot) return;

        ItemStack here = getChestSlot(index);

        if (here != null && (here.type != cursorStack.type
                || here.count >= maxStack(cursorStack.type))) return;

        ItemStack one = copyOf(cursorStack, 1);
        takeHead();

        if (here == null) setChestSlot(index, one);
        else here.count++;

        lastDragSlot = code;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();

        //死亡界面或暂停菜单开着的时候，看鼠标停在哪个按钮上
        if (dead && playerDeathGone) updateDeathHover();
        else if (paused) updatePauseHover();
    }

    //鼠标停在暂停菜单哪个按钮上，-1 表示哪一个都没有
    private void updatePauseHover() {
        pauseHover = -1;

        for (int i = 0; i < 2; i++) {
            if (pauseButton(i).contains(mouseX, mouseY)) {
                pauseHover = i;
                break;
            }
        }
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
        pauseHover = -1;
        deathHover = -1;
    }


    //测试用 main 方法
    public static void main(String[] args) {
        //入口改走主菜单
        GameApp.main(args);
    }
}

//快捷栏里的一格，类型加数量
class ItemStack implements java.io.Serializable {

    private static final long serialVersionUID = 1L;
    int type;
    int count;
    int durability;

    //弩上了膛、里面存着一支箭
    boolean loaded = false;

    public ItemStack(int type, int count) {
        this.type = type;
        this.count = count;
        this.durability = GameMap.itemDurability(type);

        //工具一格一个，不叠
        if (this.durability > 0) this.count = 1;
    }
}
