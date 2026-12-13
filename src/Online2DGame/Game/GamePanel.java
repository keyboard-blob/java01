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

    //第一帧或者重生时，镜头直接跳到位，不做缓动
    private boolean cameraSnapped = false;
    //出生点放在世界正中间
    private final int SPAWN_X = mapWidth / 2;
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

    //场上的动物
    private final java.util.List<Mob> mobs = new java.util.ArrayList<>();

    //打一下要冷却，免得一按就连着砍
    private long lastHitTime = 0;

    //各种小粒子，撒骨粉、挖方块都用它
    private final java.util.List<Particle> particles = new java.util.ArrayList<>();

    //粒子受的重力，比方块轻
    private static final double PARTICLE_GRAVITY = 0.006;

    //正在下坠的沙子
    private final java.util.List<FallingSand> fallingSands = new java.util.ArrayList<>();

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
    private static final int GRASS_SAMPLES = 20;

    //岩浆掉血的累计，还有着火的剩余秒数
    private int lavaTick = 0;
    private double lavaAccum = 0;
    private double burnAccum = 0;
    private double burnSeconds = 0;
    private double fireFrame = 0;

    //光照窗口上次算的中心，走远了要挪
    private int lightAnchorX = Integer.MIN_VALUE;
    private int lightAnchorY = Integer.MIN_VALUE;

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
    //玩家身上的受击染色，只有真掉血才触发，回血不碰它
    private int playerHurtTint = 0;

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

        //开局在草地上撒几群动物
        spawnMobs();
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);
        this.addMouseWheelListener(this);

        hotbar[0]=new ItemStack(GameMap.CRAFTING_TABLE,64);
        hotbar[1]=new ItemStack(GameMap.STONE,64);
        hotbar[2]=new ItemStack(GameMap.WATER,64);
        hotbar[3]=new ItemStack(GameMap.diamond_pickaxe,64);
        hotbar[4]=new ItemStack(GameMap.diamond_shovel,1);
        hotbar[5]=new ItemStack(GameMap.diamond_axe,1);
        hotbar[6]=new ItemStack(GameMap.SPAWN_ENDER_DRAGON,1);
        hotbar[7]=new ItemStack(GameMap.SPAWN_COW,64);
        hotbar[8]=new ItemStack(GameMap.SPAWN_PIG,64);

        //背包第一排放刷怪蛋，快捷栏已经满了
        storage[3]=new ItemStack(GameMap.SPAWN_CHICKEN,16);
        storage[4]=new ItemStack(GameMap.SPAWN_ZOMBIE,16);
        storage[5]=new ItemStack(GameMap.SPAWN_SKELETON,16);
        storage[6]=new ItemStack(GameMap.SPAWN_CREEPER,16);
        storage[7]=new ItemStack(GameMap.SPAWN_SPIDER,16);
        storage[8]=new ItemStack(GameMap.SPAWN_PIGLIN,16);
        storage[9]=new ItemStack(GameMap.SPAWN_ENDERMAN,16);
        storage[10]=new ItemStack(GameMap.SPAWN_WITHER_SKELETON,16);
        storage[11]=new ItemStack(GameMap.SPAWN_SHULKER,16);
        storage[12]=new ItemStack(GameMap.SPAWN_BLAZE,16);
        storage[13]=new ItemStack(GameMap.SPAWN_GHAST,16);
        storage[14]=new ItemStack(GameMap.SPAWN_WITHER,16);
        storage[15]=new ItemStack(GameMap.SPAWN_ENDER_DRAGON,16);

        new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateGame();
                repaint();
            }
        }).start();
    }

    //鼠标指着动物时，光标旁画一把半透明的剑，冷却期间由暗变亮
    private void drawAttackIndicator(java.awt.Graphics g) {
        double worldX = cameraX + mouseX / (double) blockSize;
        double worldY = cameraY + mouseY / (double) blockSize;

        if (mobAt(worldX, worldY) == null) return;

        long now = System.currentTimeMillis();

        //0 是刚砍完，1 是冷却好了
        float progress = Math.min(1f, (now - lastHitTime) / 500f);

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

        return -1;
    }

    //开局撒动物：草地上随机几处，每处一群
    private void spawnMobs() {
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

                mobs.add(new Mob(type, mx, y));
            }
        }
    }

    //动物走动、跳跃、掉血
    private void updateMobs(double deltaTime) {
        for (int i = mobs.size() - 1; i >= 0; i--) {
            Mob m = mobs.get(i);

            double seconds = deltaTime * 0.016;

            if (m.hurtTime > 0) m.hurtTime--;
            if (m.fleeTime > 0) m.fleeTime -= seconds;

            //到点了就换个主意
            m.aiTimer -= seconds;

            if (m.aiTimer <= 0) {
                m.aiTimer = 1 + Math.random() * 3;

                double roll = Math.random();

                if (roll < 0.45) m.walkDir = 0;
                else m.walkDir = Math.random() < 0.5 ? -1 : 1;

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

            //===== 地面敌对生物的 AI =====
            if (m.groundHostile() && !m.immobile()) {
                double dist = Math.abs(playerX - m.x);
                int toward = playerX < m.x ? -1 : 1;

                if (m.type == Mob.CREEPER) {
                    if (m.fuseTime > 0) {
                        //已经在蓄力：站着不动，玩家离开 3 格才回退
                        m.walkDir = 0;

                        if (dist > 3.0) m.fuseTime -= seconds * 6;
                        else m.fuseTime += seconds;
                    } else {
                        //没在蓄力：走进 1 格内点火
                        if (dist <= 1.0) {
                            m.walkDir = 0;
                            m.fuseTime = 0.001;
                        } else if (dist <= 15) {
                            m.walkDir = toward;
                        } else {
                            m.walkDir = 0;
                        }
                    }

                    if (m.fuseTime < 0) m.fuseTime = 0;
                } else if (m.type == Mob.SKELETON) {
                    //骷髅：保持 4~6 格。太近就退，太远就追
                    if (dist < 4) m.walkDir = -toward;        // 后退
                    else if (dist > 6) m.walkDir = toward;    // 追击
                    else m.walkDir = 0;
                } else {
                    //近战：15 格内追过来，1 格内停下
                    if (dist <= 15 && dist > 1.0) m.walkDir = toward;
                    else m.walkDir = 0;
                }
            }

            //===== 近战挥击 =====
            if (m.melee()) {
                m.attackCooldown = Math.max(0, m.attackCooldown - seconds);

                double reach = Math.abs(playerX - m.x);

                //没在挥、冷却好了、人就在跟前，就起手
                if (m.attackTimer <= 0 && m.attackCooldown <= 0 && reach <= 1.0) {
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

                        if (Math.abs(playerX - m.x) <= 1.6) hurt(3);
                    }

                    if (m.attackTimer >= Mob.ATTACK_TIME) {
                        m.attackTimer = 0;
                        m.attackCooldown = 0.8;
                    }
                }
            }

            //挨打之后会跑：只有友好生物这样，敌对生物照样追
            boolean fleeing = m.friendly() && m.fleeTime > 0;
            int dir = fleeing ? (m.x < playerX ? -1 : 1) : m.walkDir;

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

                double speed = m.speed() * (fleeing ? 1.8 : 1);
                double nextX = m.x + dir * speed * deltaTime;

                //撞墙判定
                int edgeX = (int) Math.floor(nextX + dir * m.width() / 2);
                int bodyY = (int) Math.floor(m.y - 0.5);
                int footY = (int) Math.floor(m.y);

                //自己现在是不是泡在水里（往下找两格，浮到水面也不会漏判）
                int waterRowY = waterRow(m);
                boolean bodyWet = waterRowY != -999;
                int wetY = bodyWet ? waterRowY : (int) Math.floor(m.y - 0.3);

                //友好生物不下水，除非身上着火（着火反而要找水）
                boolean waterAhead = gameMap.getBlock(edgeX, wetY, 0) == GameMap.WATER;

                if (m.friendly() && !m.burning() && !bodyWet && waterAhead) {
                    m.walkDir = -dir;       // 掉头，别下水
                    m.moving = false;
                } else if (bodyWet && !m.flying()) {
                    //在水里：只挡实心方块，不判地面，可以朝岸边游
                    if (!isSolid(edgeX, bodyY)) {
                        m.x = nextX;
                    } else {
                        m.walkDir = 0;
                        m.moving = false;
                    }
                } else if (m.flying()) {
                    //会飞的：只要不撞墙就随便飘
                    if (!isSolid(edgeX, bodyY)) {
                        m.x = nextX;
                    } else {
                        m.walkDir = 0;
                        m.moving = false;
                    }
                } else {
                    boolean wall = isSolid(edgeX, bodyY);

                    //脚下两格内还有地，就不算悬崖；一格台阶可以走下去
                    boolean hasGround = isSolid(edgeX, footY)
                            || isSolid(edgeX, footY + 1)
                            || isSolid(edgeX, footY + 2);

                    if (wall) {
                        //前面是墙：头顶那格是空的就能跳上去
                        boolean openAbove = !isSolid(edgeX, bodyY - 1);

                        if (openAbove && (m.onGround || m.vy < 0)) {
                            //站地上就起跳，跳起来之后就往前挪
                            if (m.onGround) m.vy = m.jumpPower(MOB_JUMP_POWER);
                            m.x = nextX;
                        } else {
                            m.walkDir = 0;
                            m.moving = false;
                        }
                    } else if (hasGround) {
                        //前面没墙、脚下有地：放心走，一格台阶会自然掉下去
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
                    int edgeY = (int) Math.floor(m.y - 0.5);

                    if (!isSolid(edgeX, edgeY)) {
                        m.x = nx;
                    }
                }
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

                    //身子中间那一格要是实心，说明要撞进方块里了
                    int checkX = (int) Math.floor(m.x);
                    int checkY = (int) Math.floor(nextY - m.height() / 2);
                    boolean intoBlock = isSolid(checkX, checkY);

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

                if (m.vy > 0 && isSolid(cellX, (int) Math.floor(nextY))) {
                    m.y = (int) Math.floor(nextY);
                    m.vy = 0;
                    m.onGround = true;
                } else {
                    m.y = nextY;
                    m.onGround = false;
                }

                //在水里泡着就灭火
                if (wet && m.burnTime > 0) m.burnTime = 0;
            }

            //掉进岩浆：先着火，然后持续掉血
            if (gameMap.getBlock(cellX, (int) Math.floor(m.y - 0.3), 0) == GameMap.LAVA) {
                m.burnTime = Math.max(m.burnTime, 4);
                m.lavaTick -= seconds;
                if (m.lavaTick <= 0) {
                    m.lavaTick = 0.5;
                    m.health -= 2;
                }
            }

            //火会慢慢熄灭
            if (m.burnTime > 0) m.burnTime -= seconds;

            //苦力怕：引信到 2 秒就炸
            if (m.type == Mob.CREEPER && m.fuseTime >= Mob.CREEPER_FUSE) {
                double d = Math.abs(playerX - m.x);

                //离得越近伤害越高，3 格外没事
                if (d < 3.0) {
                    int dmg = d < 1.0 ? 24 : (d < 2.0 ? 14 : 7);
                    hurt(dmg);
                }

                m.exploded = true;
                spawnExplosion(m);

                //交给正常死亡流程，但爆炸不掉东西
                m.health = 0;
            }

            if (m.health <= 0) {
                dropMobLoot(m);
                mobs.remove(i);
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

    //砍一只动物
    private void hitMob(Mob m) {
        long now = System.currentTimeMillis();

        //半秒才能砍一下
        if (now - lastHitTime < 500) return;
        lastHitTime = now;

        m.health -= 4;
        m.hurtTime = 5;
        m.fleeTime = 4;

        //挨打之后往反方向跑
        m.walkDir = m.x < playerX ? -1 : 1;
        m.aiTimer = 0.5;

        swinging = true;
        swingTime = 0;

        if (m.health <= 0) {
            dropMobLoot(m);
            mobs.remove(m);
        }
    }

    //动物死了掉什么
    private void dropMobLoot(Mob m) {
        //炸死的苦力怕什么都不掉
        if (m.exploded) return;

        int x = (int) Math.floor(m.x);
        int y = (int) Math.floor(m.y - 0.3);

        switch (m.type) {
            case Mob.COW:
                dropIf(GameMap.BEEF, 1 + random.nextInt(3), x, y);      // 1~3
                dropIf(GameMap.LEATHER, random.nextInt(3), x, y);       // 0~2
                break;

            case Mob.SHEEP:
                dropIf(GameMap.MUTTON, 1 + random.nextInt(2), x, y);    // 1~2
                dropIf(GameMap.WOOL, 1, x, y);
                break;

            case Mob.PIG:
                dropIf(GameMap.PORKCHOP, 1 + random.nextInt(3), x, y);  // 1~3
                break;

            case Mob.CHICKEN:
                dropIf(GameMap.CHICKEN_MEAT, 1, x, y);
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

            case Mob.ENDERMAN:
                dropIf(GameMap.ENDER_PEARL, random.nextInt(2), x, y);   // 0~1
                break;

            case Mob.WITHER_SKELETON:
                dropIf(GameMap.COAL, random.nextInt(2), x, y);          // 0~1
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
                //原版龙蛋是刷在传送门上的，这里直接掉了，算是简化
                dropIf(GameMap.DRAGON_EGG, 1, x, y);
                break;

            default:
                break;
        }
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

    //鼠标底下有没有动物
    private Mob mobAt(double worldX, double worldY) {
        for (Mob m : mobs) {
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

        spawnThrownItem(held.type, throwCount);

        held.count -= throwCount;
        if (held.count <= 0) hotbar[selectedSlot] = null;

        swinging = true;
        swingTime = 0;
    }

    //把手里拖着的那一堆扔出去，背包界面用
    private void throwCursorStack() {
        if (cursorStack == null) return;

        spawnThrownItem(cursorStack.type, cursorStack.count);
        cursorStack = null;
    }

    //按玩家指向算出方向，生成一个带初速度的掉落物
    private void spawnThrownItem(int type, int count) {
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
        item.velocityX = dx / len * speed;
        item.velocityY = dy / len * speed - 0.05;

        drops.add(item);
    }

    //把玩家放到出生点那一列的地表上
    private void setSpawnOnGround() {
        playerX = SPAWN_X;
        playerY = gameMap.getSurfaceHeight(SPAWN_X);
        velocityY = 0;
        fallPeakY = playerY;

        //镜头下一帧直接对上去，别从左上角飞过来
        cameraSnapped = false;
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
        return block != GameMap.AIR && block != GameMap.WATER && block != GameMap.LAVA
                && block != GameMap.TORCH
                && block != GameMap.SAPLING_BLOCK && block != GameMap.BIRCH_SAPLING_BLOCK
                && block != GameMap.WHEAT
                && !BlockRenderer.isPlant(block);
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

        //下坠中的沙子，画在方块上面
        for (FallingSand s : fallingSands) {
            int sandX = (int) ((s.x - cameraX) * blockSize);
            int sandY = (int) ((s.y - cameraY) * blockSize);

            java.awt.image.BufferedImage[] sand = Textures.BLOCK_IMAGES.get(GameMap.SAND);
            if (sand != null && sand[0] != null) {
                g.drawImage(sand[0], sandX, sandY, blockSize, blockSize, null);
            }
        }

        //粒子画在最上面一层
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
            } else if (p.star) {
                //四棱星：一横一竖拼个十字
                int arm = Math.max(1, p.size / 3);

                g.fillRect(px - p.size / 2, py - arm / 2, p.size, Math.max(1, arm));
                g.fillRect(px - arm / 2, py - p.size / 2, Math.max(1, arm), p.size);
            } else {
                g.fillRect(px, py, p.size, p.size);
            }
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

        //玩家受击时同样把贴图染红
        MobRenderer.setHurtTint(playerHurtTint > 0);

        PlayerRenderer.draw(g, pixelX, pixelY, playerWidth, playerHeight,
                sideView, facingLeft, moving, walkPhase, sprinting && !inWaterState,
                heldType, armPose, sneaking);

        MobRenderer.setHurtTint(false);

        //动物画在方块和掉落物上面、玩家下面
        for (Mob m : mobs) {
            int mobX = (int) ((m.x - cameraX) * blockSize);
            int mobY = (int) ((m.y - cameraY) * blockSize);

            MobRenderer.draw(g, m, mobX, mobY, blockSize);
        }

        //身上着火了：前后各糊一层火苗
        if (burnSeconds > 0) {
            drawFireOverlay(g, pixelX, pixelY, playerWidth, playerHeight);
        }

        //水补画在人后面，泡进去才像是被水包住
        BlockRenderer waterRenderer = new BlockRenderer(gameMap, blockSize, cameraX, cameraY,
                currentLayer, hideHighlight, true);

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

            //鼠标指着动物时画个剑标，表示攻击冷却
            drawAttackIndicator(g);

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
            int block = gameMap.getBlock(gridX, gridY, i);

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
        if (blockType == GameMap.TORCH) return 0;
        if (blockType == GameMap.SAPLING_BLOCK) return 0;
        if (BlockRenderer.isPlant(blockType) || blockType == GameMap.WHEAT) return 0;
        if (blockType == GameMap.BIRCH_SAPLING_BLOCK) return 0;

        if (blockType == GameMap.SNOW) return 0.2;
        if (blockType == GameMap.LEAVES) return 0.2;
        if (blockType == GameMap.BIRCH_LEAVES) return 0.2;

        if (blockType == GameMap.FARMLAND) return 0.6;
        if (blockType == GameMap.FARMLAND_WET) return 0.6;
        if (blockType == GameMap.DIRT_PATH) return 0.65;

        if (blockType == GameMap.DIRT) return 0.5;
        if (blockType == GameMap.GRASS_BLOCK) return 0.5;
        if (blockType == GameMap.SAND) return 0.5;

        if (blockType == GameMap.WOOD) return 2.0;
        if (blockType == GameMap.BIRCH_WOOD) return 2.0;
        if (blockType == GameMap.PLANKS) return 2.0;
        if (blockType == GameMap.BIRCH_PLANKS) return 2.0;
        if (blockType == GameMap.CRAFTING_TABLE) return 2.5;
        if (blockType == GameMap.FURNACE) return 3.5;

        if (blockType == GameMap.STONE) return 1.5;
        if (blockType == GameMap.COBBLESTONE) return 2.0;
        if (blockType == GameMap.OBSIDIAN) return 50;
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

        //剪刀剪树叶，原版是瞬发
        if (hand.type == GameMap.SHEARS
                && (blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES)) return 15;

        //斧头砍木类，镐子敲石头和熔炉，铲子铲土和草
        if (isAxe && (blockType == GameMap.WOOD || blockType == GameMap.PLANKS
                || blockType == GameMap.BIRCH_WOOD || blockType == GameMap.BIRCH_PLANKS
                || blockType == GameMap.CRAFTING_TABLE)) return speed;

        if (isPickaxe && (blockType == GameMap.STONE || blockType == GameMap.COBBLESTONE
                || blockType == GameMap.OBSIDIAN || blockType == GameMap.FURNACE
                || blockType == GameMap.COAL_ORE
                || blockType == GameMap.COPPER_ORE || blockType == GameMap.IRON_ORE
                || blockType == GameMap.GOLD_ORE || blockType == GameMap.DIAMOND_ORE
                || blockType == GameMap.DEEPSLATE || blockType == GameMap.DEEPSLATE_COAL_ORE
                || blockType == GameMap.DEEPSLATE_COPPER_ORE || blockType == GameMap.DEEPSLATE_IRON_ORE
                || blockType == GameMap.DEEPSLATE_GOLD_ORE || blockType == GameMap.DEEPSLATE_DIAMOND_ORE)) return speed;

        if (isShovel && (blockType == GameMap.DIRT || blockType == GameMap.GRASS_BLOCK
                || blockType == GameMap.SAND || blockType == GameMap.SNOW
                || blockType == GameMap.FARMLAND || blockType == GameMap.FARMLAND_WET
                || blockType == GameMap.DIRT_PATH)) return speed;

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
    //吃的东西：苹果四点，面包五点
    private void eatFood() {
        ItemStack hand = hotbar[selectedSlot];
        if (hand == null) return;

        int restore;
        double sat;

        if (hand.type == GameMap.APPLE) {
            restore = 4;
            sat = 2.4;
        } else if (hand.type == GameMap.BREAD) {
            restore = 5;
            sat = 6.0;
        } else {
            return;
        }

        //饱食度满了就吃不下了
        if (hg >= maxHg) return;

        hg = Math.min(maxHg, hg + restore);
        saturation = Math.min(hg, saturation + sat);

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

        //石头挖了给圆石，圆石自己掉自己
        if (blockType == GameMap.STONE) return GameMap.COBBLESTONE;

        //耕地和土径挖了都是泥土
        if (blockType == GameMap.FARMLAND || blockType == GameMap.FARMLAND_WET
                || blockType == GameMap.DIRT_PATH) return GameMap.DIRT;

        //草方块挖了给泥土，跟原版一样
        if (blockType == GameMap.GRASS_BLOCK) return GameMap.DIRT;
        if (blockType == GameMap.TORCH) return GameMap.TORCH;

        //植物和小麦不算方块，掉落单独处理
        if (BlockRenderer.isPlant(blockType) || blockType == GameMap.WHEAT) return -1;

        //树苗种下去是方块，挖回来统一成物品，才叠得起来
        if (blockType == GameMap.SAPLING_BLOCK) return GameMap.SAPLING;
        if (blockType == GameMap.BIRCH_SAPLING_BLOCK) return GameMap.BIRCH_SAPLING;

        //树叶挖了不给，石头和别的方块掉自己
        if (blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES) return -1;

        return blockType;
    }

    //这种方块要几级镐才挖得下东西，0 表示空手也行
    private int requiredPickaxe(int blockType) {
        if (blockType == GameMap.STONE || blockType == GameMap.COAL_ORE || blockType == GameMap.FURNACE
                || blockType == GameMap.DEEPSLATE || blockType == GameMap.DEEPSLATE_COAL_ORE) return 1;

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

                //挖碎了就崩几块碎屑
                spawnBlockParticles(brokenType, currentGridX, currentGridY);

                //草和蕨的掉落单独算
                if (BlockRenderer.isPlant(brokenType)) {
                    dropPlantLoot(brokenType, currentGridX, currentGridY);
                }

                //小麦：熟了给一个麦子加一到三个种子，没熟只给一个种子
                if (brokenType == GameMap.WHEAT) {
                    dropWheatLoot(currentGridX, currentGridY);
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

                //拆完顺手看一眼上面那格还站不站得住
                checkTorchSupport(currentGridX, currentGridY - 1, currentLayer);
                checkTorchSupport(currentGridX, currentGridY, currentLayer);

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
        //树苗是物品，但能当方块种下去
        if (currentItem.type == GameMap.SAPLING) return true;
        if (currentItem.type == GameMap.BIRCH_SAPLING) return true;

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

            //锄头整成耕地，铲子压成土径
            int groundType = gameMap.getBlock(gridX, gridY, currentLayer);

            boolean soil = groundType == GameMap.DIRT || groundType == GameMap.GRASS_BLOCK;

            if (soil && isHoe(currentItem.type)) {
                gameMap.setBlock(gridX, gridY, currentLayer, GameMap.FARMLAND);

                useToolOnce();

                swinging = true;
                swingTime = 0;
                return;
            }

            if (soil && isShovel(currentItem.type)) {
                gameMap.setBlock(gridX, gridY, currentLayer, GameMap.DIRT_PATH);

                useToolOnce();

                swinging = true;
                swingTime = 0;
                return;
            }

            int here = gameMap.getBlock(gridX, gridY, currentLayer);

            //拿刷怪蛋点地，就生一只出来
            int mobType = mobTypeOfEgg(currentItem.type);

            if (mobType >= 0) {
                //y 是脚底：点的那格当地面，脚站在它顶上
                mobs.add(new Mob(mobType, gridX + 0.5, gridY));

                currentItem.count--;
                if (currentItem.count <= 0) hotbar[selectedSlot] = null;

                swinging = true;
                swingTime = 0;
                return;
            }

            //种子只能点在耕地上，种子是物品不是方块，得放在 isBlock 判断之前
            if (currentItem.type == GameMap.WHEAT_SEEDS) {
                int ground = gameMap.getBlock(gridX, gridY + 1, currentLayer);

                if (ground != GameMap.FARMLAND && ground != GameMap.FARMLAND_WET) return;

                if (here != GameMap.AIR) return;

                gameMap.plantWheat(gridX, gridY, currentLayer);

                currentItem.count--;
                if (currentItem.count <= 0) hotbar[selectedSlot] = null;

                swinging = true;
                swingTime = 0;
                return;
            }

            if (!isBlock(currentItem)) return;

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
                hotbar[selectedSlot].count--;
                if (hotbar[selectedSlot].count <= 0) hotbar[selectedSlot] = null;

                //放下去也挥一下手
                swinging = true;
                swingTime = 0;

                //空中放沙子会直接往下掉
                checkSandAt(gridX, gridY);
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

    //小麦：熟了掉一个麦子加一到三个种子，没熟只掉一个种子
    private void dropWheatLoot(int gridX, int gridY) {
        int stage = gameMap.getCropStage(gridX, gridY, currentLayer);

        if (stage >= 7) {
            spawnDroppedItem(GameMap.WHEAT_ITEM, 1, gridX, gridY);
            spawnDroppedItem(GameMap.WHEAT_SEEDS, 1 + random.nextInt(3), gridX, gridY);
        } else {
            spawnDroppedItem(GameMap.WHEAT_SEEDS, 1, gridX, gridY);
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

    //粒子往下落一点，慢慢淡出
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

    //单独看一格：是沙子且下面是空，就让它掉
    private void checkSandAt(int x, int y) {
        if (!isValidGrid(x, y)) return;
        if (gameMap.getBlock(x, y, 0) != GameMap.SAND) return;
        if (y + 1 >= mapHeigh) return;
        if (gameMap.getBlock(x, y + 1, 0) != GameMap.AIR) return;

        gameMap.setBlock(x, y, 0, GameMap.AIR);
        fallingSands.add(new FallingSand(x, y));
    }

    //玩家附近有没有悬空的沙子，有就让它掉
    private void checkFloatingSand(int centerX, int centerY, int radius) {
        //先从上往下扫，掉下来的才能接着判下面那块
        for (int y = centerY + radius; y >= centerY - radius; y--) {
            for (int x = centerX - radius; x <= centerX + radius; x++) {
                if (!isValidGrid(x, y)) continue;
                if (gameMap.getBlock(x, y, 0) != GameMap.SAND) continue;
                if (y + 1 >= mapHeigh) continue;

                //下面是空气才叫悬空
                if (gameMap.getBlock(x, y + 1, 0) != GameMap.AIR) continue;

                gameMap.setBlock(x, y, 0, GameMap.AIR);
                fallingSands.add(new FallingSand(x, y));
            }
        }
    }

    //下坠的沙子落地就变回方块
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
            boolean solidBelow = belowY >= mapHeigh || isSolid(cellX, belowY);

            if (!solidBelow) {
                s.y = nextY;
                continue;
            }

            //落点正好压在方块上沿，别插进地里再被拉回来
            int landY = belowY - 1;

            if (isValidGrid(cellX, landY) && gameMap.getBlock(cellX, landY, 0) == GameMap.AIR) {
                gameMap.setBlock(cellX, landY, 0, GameMap.SAND);
            }

            fallingSands.remove(i);
        }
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

            //刚扔出去的那份要等半秒才捡得回来
            if (d.pickupDelay > 0) {
                d.pickupDelay--;
                continue;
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

        //圆石烧成石头
        if (type == GameMap.COBBLESTONE) return GameMap.STONE;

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

    //拆掉方块之后看一眼上面的火把、树苗、花草还站不站得住
    private void checkTorchSupport(int gridX, int gridY, int layer) {
        if (!isValidGrid(gridX, gridY)) return;

        int above = gameMap.getBlock(gridX, gridY, layer);
        int below = (gridY + 1 < mapHeigh) ? gameMap.getBlock(gridX, gridY + 1, layer) : GameMap.AIR;

        //小麦：底下得是耕地
        if (above == GameMap.WHEAT) {
            if (below != GameMap.FARMLAND && below != GameMap.FARMLAND_WET) {
                gameMap.setBlock(gridX, gridY, layer, GameMap.AIR);
                dropWheatLoot(gridX, gridY);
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

        //水里泡着会慢慢沉，岩浆里也一样，只是更黏更慢
        boolean inWater = isInWater();
        boolean inLava = standingIn(GameMap.LAVA);
        boolean swimming = inWater || inLava;

        inWaterState = swimming;

        //跑起来乘 1.6，潜行只有四成速度
        double moveSpeed = speed;
        if (inLava) moveSpeed *= 0.3;
        else if (inWater) moveSpeed *= 0.5;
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
        if (swimming) {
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

                if (!isSolid(edgeX, bodyGridY) && !isSolid(edgeX, headGridY)) {
                    playerX = nextX;
                }
            }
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
            //踩着流体底部又按着跳键：别把人钉在底部，往上顶一下让他浮起来
            if (swimming && upHeld) {
                playerY = footGridY - 0.05;
                velocityY = -0.01;
                isJumping = true;
                fallPeakY = playerY;
            } else {
                playerY = footGridY;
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

        //摄像机追着玩家跑，乘0.1留一点延迟，制造阻尼感
        double screenGridWidth = getWidth() / (double) blockSize;
        double screenGridHeight = getHeight() / (double) blockSize;

        //刚进游戏或者刚重生，镜头一步到位
        if (!cameraSnapped && getWidth() > 0) {
            cameraSnapped = true;

            double snapX = playerX - screenGridWidth / 2.0;
            double snapY = playerY - screenGridHeight / 2.0;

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

    //岩浆里每半秒四滴，出来还烧十五秒
    private void updateLavaDamage(double deltaTime) {
        double seconds = deltaTime * 0.016;

        boolean inLava = standingIn(GameMap.LAVA);
        boolean inWater = standingIn(GameMap.WATER);

        //进水就灭火
        if (inWater) burnSeconds = 0;

        if (inLava) {
            burnSeconds = 15;

            lavaAccum += seconds;

            while (lavaAccum >= 0.5) {
                lavaAccum -= 0.5;
                hurt(4);
            }
        } else {
            lavaAccum = 0;
        }

        if (burnSeconds > 0) {
            burnSeconds -= seconds;
            fireFrame += seconds * 8;

            burnAccum += seconds;

            while (burnAccum >= 1.0) {
                burnAccum -= 1.0;
                hurt(1);
            }
        } else {
            burnAccum = 0;
        }
    }

    //脚或者头碰到这种方块都算
    private boolean standingIn(int type) {
        int gx = (int) Math.floor(playerX + 0.25);

        int footY = (int) Math.floor(playerY - 0.4);
        int headY = (int) Math.floor(playerY - 1.7);

        if (gameMap.getBlock(gx, footY, 0) == type) return true;

        return gameMap.getBlock(gx, headY, 0) == type;
    }

    //苦力怕爆炸的粒子：往外炸开，带点上下飘
    private void spawnExplosion(Mob m) {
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

            Particle p = new Particle(m.x, m.y - 0.5, vx, vy,
                    18 + (int) (Math.random() * 14),
                    palette[(int) (Math.random() * palette.length)],
                    4 + (int) (Math.random() * 4));

            particles.add(p);
        }
    }

    //掉血，掉到 0 先停住，死亡还没做
    private void hurt(int amount) {
        int before = hp;
        hp -= amount;
        if (hp < 0) hp = 0;

        //真掉血了才闪，别拿空气刷特效
        if (hp < before) {
            hurtFlash = 20;
            playerHurtTint = 12;      // 变红短一点，别闪太久
        }
    }

    private void updateGame() {

        //水每 10 帧算一次，跟原版一样慢慢流
        waterTick++;
        if (waterTick >= 10) {
            waterTick = 0;
            gameMap.tickWater((int) playerX, (int) playerY, WATER_RADIUS);
        }

        //被水冲掉、被耕地拖累毁掉的东西，都在这里变成掉落物
        for (int[] washed : gameMap.takeWashedItems()) {
            int type = washed[2];

            if (type == GameMap.WHEAT) {
                //麦子按阶段给东西，第四个元素记着阶段
                int stage = washed.length > 3 ? washed[3] : 0;

                if (stage >= 7) {
                    spawnDroppedItem(GameMap.WHEAT_ITEM, 1, washed[0], washed[1]);
                    spawnDroppedItem(GameMap.WHEAT_SEEDS, 1 + random.nextInt(3), washed[0], washed[1]);
                } else {
                    spawnDroppedItem(GameMap.WHEAT_SEEDS, 1, washed[0], washed[1]);
                }
                continue;
            }

            spawnDroppedItem(type, 1, washed[0], washed[1]);
        }

        //岩浆比水慢得多，三倍间隔
        lavaTick++;
        if (lavaTick >= 30) {
            lavaTick = 0;
            gameMap.tickLava((int) playerX, (int) playerY, WATER_RADIUS);
        }

        //手里拿着火把就照亮周围，跟世界里放的火把一个亮度
        ItemStack lightHand = hotbar[selectedSlot];

        if (lightHand != null && lightHand.type == GameMap.TORCH) {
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
            gameMap.randomTick((int) playerX, (int) playerY, GRASS_RADIUS, GRASS_SAMPLES, random);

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

        if (!inventoryOpen && !tableOpen && !furnaceOpen) {
            breakBlock(deltaTime);
            plantBlock();
        }

        playerMove(deltaTime);
        updateHunger(deltaTime);

        //岩浆烫伤和着火
        updateLavaDamage(deltaTime);

        //动物走动
        updateMobs(deltaTime);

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

        //粒子飞一会儿就没了
        updateParticles(deltaTime);

        //沙子往下掉，落到底就变回方块
        updateFallingSand(deltaTime);

        //掉落物下落和拾取
        updateDroppedItems(deltaTime);

        //一帧多少秒，氧气按秒算
        double airSeconds = deltaTime * 0.016;
        updateAir(airSeconds);

        if (hurtFlash > 0) hurtFlash--;
        if (playerHurtTint > 0) playerHurtTint--;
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
        //Q 丢当前物品，按住 Shift 丢一整组
        if (key == KeyEvent.VK_Q) {
            throwSelected(e.isShiftDown());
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

            //水里和岩浆里都不给起跳，只能慢慢浮，不然触底一按就弹很高
            if (!isInWater() && !standingIn(GameMap.LAVA) && !isJumping) {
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

            //点到动物就先打动物，别去挖它脚下的方块
            double worldX = cameraX + mouseX / (double) blockSize;
            double worldY = cameraY + mouseY / (double) blockSize;

            Mob target = mobAt(worldX, worldY);
            if (target != null) {
                //打动物时挥动交给 hitMob，冷却没过就不会挥，避免空挥
                hitMob(target);
            } else {
                //挖方块不受攻击冷却限制，按下就挥
                if (!swinging) {
                    swinging = true;
                    swingTime = 0;
                }
            }
        } else if (mouse == MouseEvent.BUTTON3) {
            //手里是苹果就吃掉，别拿去放
            ItemStack handItem = hotbar[selectedSlot];
            if (handItem != null && (handItem.type == GameMap.APPLE || handItem.type == GameMap.BREAD)) {
                eatFood();
                return;
            }

            //拿骨粉对着树苗、土或者草方块点，都能催
            ItemStack meal = hotbar[selectedSlot];
            int mealX = getGridX(mouseX);
            int mealY = getGridY(mouseY);

            boolean mealUsed = false;

            if (meal != null && meal.type == GameMap.BONE_MEAL
                    && isValidGrid(mealX, mealY) && isWithinReach(mealX, mealY)) {

                mealUsed = gameMap.boneMealSapling(mealX, mealY, currentLayer, random)
                        || gameMap.boneMealWheat(mealX, mealY, currentLayer, random)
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
                if (meal.count <= 0) hotbar[selectedSlot] = null;

                //撒一把绿色的小粒子
                spawnBoneMealParticles(mealX, mealY);

                swinging = true;
                swingTime = 0;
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
