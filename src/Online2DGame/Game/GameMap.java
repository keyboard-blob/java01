package Online2DGame.Game;

import java.util.Random;
import java.util.function.BiConsumer;

//地图数据，五层方块，地形和树都在构造里生成
public class GameMap implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    //x、y、层，最后一维是三层方块加背景
    private int[][][] map;

    //这张图是不是下界；旧存档里没有这个字段，读进来默认 false
    private boolean nether;

    //末地维度；旧存档没有这个字段，默认 false
    private boolean end;

    //下界预览的出生列，-1 表示还没找过
    private int netherSpawnX = -1;

    //末地出生列，中央祭坛旁边
    private int endSpawnX = -1;

    //下界堡垒的范围和桥面高度，用来让堡垒里刷对应的怪
    private int netherFortressMinX = -1;
    private int netherFortressMaxX = -1;
    private int netherFortressDeckY = -1;

    //堡垒里真正生成出来的箱子；旧存档没有这份标记，就按堡垒范围和桥面高度兜底
    private java.util.Set<Long> fortressChests = new java.util.HashSet<>();

    //床两半的相对方向只在放下时记一次，避免旁边再放别的床时被临时接上
    private java.util.Map<Long, Integer> bedPartnerDx = new java.util.HashMap<>();

    //半砖在格子里是下半、上半还是双半
    private java.util.Map<Long, Integer> slabStates = new java.util.HashMap<>();
    //每一列的地表高度，画图时按深度压暗要用
    private int[] surfaceHig;

    //每一列深层板岩从第几行开始，交界线是歪的
    private int[] deepslateTop;

    //每一格的光照，0 全黑 15 全亮，只算当前这层
    private int[][] light;

    //正在燃烧的熔炉，位置编码成 long，光照要把它们当光源
    private final java.util.Set<Long> litFurnaces = new java.util.HashSet<>();

    //手里举着的光源，比如拿着的火把
    private int heldLightX = -1;
    private int heldLightY = -1;
    private int heldLightLevel = 0;

    //方块变了就把光照标脏，下一帧重算一次
    private boolean lightDirty = true;

    //水的等级：0 是源，1~7 越来越浅，8 是正在下落
    private int[][][] waterLevel;

    //灌水用的队列，别每次新建
    private final java.util.ArrayDeque<int[]> waterQueue = new java.util.ArrayDeque<>();
    public static final int LAYER_COUNT = 5;

    //最外面贴着镜头的那一层，目前只放末地传送门
    public static final int OUTER_LAYER = 4;

    //玩家能切换、参与流淌和随机刻的层；第 3 层是远景背景，不参与
    public static final int[] PLAYABLE_LAYERS = {0, 1, 2, OUTER_LAYER};

    //从近到远的视觉顺序，渲染和遮挡判断都按这个来
    public static final int[] LAYER_ORDER_NEAR_TO_FAR = {OUTER_LAYER, 0, 1, 2, 3};

    //里面四层的远近顺序，最外边那层单独在玩家和生物之后画
    public static final int[] INNER_LAYER_ORDER_NEAR_TO_FAR = {0, 1, 2, 3};

    //某一层在视觉上的远近排名，0 最近
    public static int layerRank(int layer) {
        for (int i = 0; i < LAYER_ORDER_NEAR_TO_FAR.length; i++) {
            if (LAYER_ORDER_NEAR_TO_FAR[i] == layer) return i;
        }
        return LAYER_ORDER_NEAR_TO_FAR.length;
    }

    //方块从 0 开始一个挨一个，判断“是不是方块”只要比大小
    public static final int AIR = 0;
    public static final int DIRT = 1;
    public static final int GRASS_BLOCK = 2;
    public static final int STONE = 3;
    public static final int WOOD = 4;
    public static final int LEAVES = 5;
    public static final int PLANKS = 6;
    public static final int CRAFTING_TABLE = 7;
    public static final int WATER = 8;
    public static final int LAVA = 9;
    public static final int SAND = 10;
    public static final int SNOW = 11;
    public static final int COAL_ORE = 12;
    public static final int COPPER_ORE = 13;
    public static final int IRON_ORE = 14;
    public static final int GOLD_ORE = 15;
    public static final int DIAMOND_ORE = 16;
    public static final int FURNACE = 17;
    public static final int DEEPSLATE = 18;
    public static final int DEEPSLATE_COAL_ORE = 19;
    public static final int DEEPSLATE_COPPER_ORE = 20;
    public static final int DEEPSLATE_IRON_ORE = 21;
    public static final int DEEPSLATE_GOLD_ORE = 22;
    public static final int DEEPSLATE_DIAMOND_ORE = 23;
    public static final int TORCH = 24;
    public static final int SAPLING_BLOCK = 25;
    public static final int BONE_BLOCK = 26;
    public static final int COBBLESTONE = 27;
    public static final int OBSIDIAN = 28;
    public static final int BIRCH_WOOD = 29;
    public static final int BIRCH_LEAVES = 30;
    public static final int BIRCH_PLANKS = 31;
    public static final int BIRCH_SAPLING_BLOCK = 32;
    public static final int FARMLAND = 33;
    public static final int DIRT_PATH = 34;
    public static final int FARMLAND_WET = 35;

    //草丛系列，都是一碰就碎的装饰植物
    public static final int SHORT_GRASS = 36;
    public static final int TALL_GRASS = 37;
    public static final int FERN = 38;
    public static final int LARGE_FERN = 39;

    //草地上自然生成的花，一口气十二种
    public static final int DANDELION = 40;
    public static final int POPPY = 41;
    public static final int BLUE_ORCHID = 42;
    public static final int ALLIUM = 43;
    public static final int AZURE_BLUET = 44;
    public static final int RED_TULIP = 45;
    public static final int ORANGE_TULIP = 46;
    public static final int WHITE_TULIP = 47;
    public static final int PINK_TULIP = 48;
    public static final int OXEYE_DAISY = 49;
    public static final int CORNFLOWER = 50;
    public static final int LILY_OF_THE_VALLEY = 51;

    //小麦，生长阶段单独记
    public static final int WHEAT = 52;

    //火：透明、会蔓延、能照亮
    public static final int FIRE = 53;

    //砂砾：跟沙子一样会往下掉
    public static final int GRAVEL = 54;

    //木箱
    public static final int CHEST = 55;

    //下界传送门方块
    public static final int NETHER_PORTAL = 56;

    //胡萝卜和马铃薯作物
    public static final int CARROT_CROP = 57;
    public static final int POTATO_CROP = 58;

    //橡木、桦木活板门
    public static final int OAK_TRAPDOOR = 59;
    public static final int BIRCH_TRAPDOOR = 60;

    //下界方块
    public static final int SPAWNER = 61;
    public static final int NETHERRACK = 62;
    public static final int BLACKSTONE = 63;
    public static final int GILDED_BLACKSTONE = 64;
    public static final int SOUL_SAND = 65;
    public static final int SOUL_SOIL = 66;
    public static final int NETHER_BRICKS = 67;
    public static final int NETHER_BRICK_STAIRS = 68;
    public static final int NETHER_BRICK_FENCE = 69;
    public static final int NETHER_QUARTZ_ORE = 70;
    public static final int QUARTZ_BLOCK = 71;
    public static final int GLOWSTONE = 72;
    public static final int NETHER_GOLD_ORE = 73;
    public static final int MAGMA_BLOCK = 74;
    public static final int BEDROCK = 75;

    //灵魂火：灵魂沙/灵魂土上的蓝色火，也放到末尾避免改动旧存档编号
    public static final int SOUL_FIRE = 76;

    //猪灵交易会掉的两个下界方块
    public static final int CRYING_OBSIDIAN = 77;
    public static final int DRIED_GHAST = 78;

    //床分脚和头两格；TNT 是普通的可放置方块
    public static final int RED_BED = 79;
    public static final int RED_BED_HEAD = 80;
    public static final int TNT = 81;

    //橡木、桦木、圆石、深板岩楼梯
    public static final int OAK_STAIRS = 82;
    public static final int BIRCH_STAIRS = 83;
    public static final int COBBLESTONE_STAIRS = 84;
    public static final int DEEPSLATE_STAIRS = 85;

    //半砖：每种材料一个编号，上半/下半/双半砖记在格子状态里
    public static final int OAK_SLAB = 86;
    public static final int BIRCH_SLAB = 87;
    public static final int COBBLESTONE_SLAB = 88;
    public static final int DEEPSLATE_SLAB = 89;
    public static final int NETHER_BRICK_SLAB = 90;

    //末地会用到的方块
    public static final int END_STONE = 91;
    public static final int IRON_BARS = 92;
    public static final int END_CRYSTAL = 93;

    //木围栏和圆石墙，和铁栏杆/下界砖围栏一样是连接型透明方块
    public static final int OAK_FENCE = 94;
    public static final int BIRCH_FENCE = 95;
    public static final int COBBLESTONE_WALL = 96;
    public static final int GLASS = 97;
    public static final int WHITE_CARPET = 98;

    //新的门、梯子和红石元件。物品编号从 100 开始，所以这些新方块放到 241 以后
    public static final int LADDER = 241;
    public static final int OAK_DOOR = 242;
    public static final int IRON_DOOR = 243;
    public static final int OAK_BUTTON = 244;
    public static final int STONE_BUTTON = 245;
    public static final int LEVER = 246;
    public static final int OAK_PRESSURE_PLATE = 247;
    public static final int STONE_PRESSURE_PLATE = 248;
    public static final int IRON_PRESSURE_PLATE = 249;
    public static final int GOLD_PRESSURE_PLATE = 250;
    public static final int IRON_TRAPDOOR = 251;
    public static final int EXTRA_BLOCK_START = LADDER;
    public static final int EXTRA_BLOCK_END = IRON_TRAPDOOR;

    public static final int SLAB_BOTTOM = 0;
    public static final int SLAB_TOP = 1;
    public static final int SLAB_DOUBLE = 2;

    //方块编号的末尾，超过它就不是方块
    public static final int LAST_BLOCK = WHITE_CARPET;

    public static boolean isStairsBlock(int block) {
        return block == NETHER_BRICK_STAIRS || block == OAK_STAIRS
                || block == BIRCH_STAIRS || block == COBBLESTONE_STAIRS
                || block == DEEPSLATE_STAIRS;
    }

    public static boolean isSlabBlock(int block) {
        return block >= OAK_SLAB && block <= NETHER_BRICK_SLAB;
    }

    public static boolean isWoodStairsOrSlab(int block) {
        return block == OAK_STAIRS || block == BIRCH_STAIRS
                || block == OAK_SLAB || block == BIRCH_SLAB;
    }

    //有两格高判定的围栏和石墙；铁栏杆只占一格
    public static boolean isFenceOrWallBlock(int block) {
        return block == NETHER_BRICK_FENCE || block == OAK_FENCE
                || block == BIRCH_FENCE || block == COBBLESTONE_WALL;
    }

    //需要画成“柱子+横栏”的围栏/石墙；铁栏杆还是用自己的铁栏杆贴图
    public static boolean isFencePostBlock(int block) {
        return block == NETHER_BRICK_FENCE || block == OAK_FENCE
                || block == BIRCH_FENCE || block == COBBLESTONE_WALL;
    }

    //下界环境光的最低亮度
    public static final int NETHER_MIN_LIGHT = 8;
    //原版末地环境光 0.25；光照图里用环境光兜底，不再把光照等级硬抬到4级
    public static final double END_AMBIENT_LIGHT = 0.25;
    public static final int END_MIN_LIGHT = 0;

    //物品和工具从 100 起，同样一个挨一个
    public static final int stick = 100;
    public static final int wooden_pickaxe = 101;
    public static final int wooden_axe = 102;
    public static final int wooden_shovel = 103;
    public static final int wooden_sword = 104;
    public static final int stone_pickaxe = 105;
    public static final int stone_axe = 106;
    public static final int stone_shovel = 107;
    public static final int stone_sword = 108;
    public static final int APPLE = 109;
    public static final int COAL = 110;
    public static final int RAW_COPPER = 111;
    public static final int RAW_IRON = 112;
    public static final int IRON_INGOT = 113;
    public static final int RAW_GOLD = 114;
    public static final int GOLD_INGOT = 115;
    public static final int DIAMOND = 116;
    public static final int CHARCOAL = 117;
    public static final int COPPER_INGOT = 118;

    //铜铁金钻四套工具，每套四件
    public static final int copper_pickaxe = 119;
    public static final int copper_axe = 120;
    public static final int copper_shovel = 121;
    public static final int copper_sword = 122;

    public static final int iron_pickaxe = 123;
    public static final int iron_axe = 124;
    public static final int iron_shovel = 125;
    public static final int iron_sword = 126;

    public static final int gold_pickaxe = 127;
    public static final int gold_axe = 128;
    public static final int gold_shovel = 129;
    public static final int gold_sword = 130;

    public static final int diamond_pickaxe = 131;
    public static final int diamond_axe = 132;
    public static final int diamond_shovel = 133;
    public static final int diamond_sword = 134;

    public static final int SHEARS = 135;
    public static final int BUCKET = 136;
    public static final int SAPLING = 137;
    public static final int BONE = 154;
    public static final int BONE_MEAL = 155;
    public static final int BIRCH_SAPLING = 156;

    //六把锄头
    public static final int wooden_hoe = 157;
    public static final int stone_hoe = 158;
    public static final int copper_hoe = 159;
    public static final int iron_hoe = 160;
    public static final int gold_hoe = 161;
    public static final int diamond_hoe = 162;

    public static final int WHEAT_SEEDS = 163;
    public static final int WHEAT_ITEM = 164;
    public static final int BREAD = 165;

    //动物掉落
    public static final int BEEF = 166;
    public static final int LEATHER = 167;
    public static final int PORKCHOP = 168;
    public static final int MUTTON = 169;
    public static final int CHICKEN_MEAT = 170;
    public static final int FEATHER = 171;
    public static final int WOOL = 172;

    //刷怪蛋，测试用
    public static final int SPAWN_COW = 173;
    public static final int SPAWN_SHEEP = 174;
    public static final int SPAWN_PIG = 175;
    public static final int SPAWN_CHICKEN = 176;
    public static final int SPAWN_ZOMBIE = 177;
    public static final int SPAWN_SKELETON = 178;
    public static final int SPAWN_CREEPER = 179;
    public static final int SPAWN_SPIDER = 180;
    public static final int SPAWN_PIGLIN = 181;
    public static final int SPAWN_ENDERMAN = 182;
    public static final int SPAWN_WITHER_SKELETON = 183;
    public static final int SPAWN_SHULKER = 184;
    public static final int SPAWN_BLAZE = 185;
    public static final int SPAWN_GHAST = 186;
    public static final int SPAWN_WITHER = 187;
    public static final int SPAWN_ENDER_DRAGON = 188;

    //生物掉落物
    public static final int ROTTEN_FLESH = 189;
    public static final int STRING = 190;
    public static final int SPIDER_EYE = 191;
    public static final int GUNPOWDER = 192;
    public static final int ARROW = 193;
    public static final int ENDER_PEARL = 194;
    public static final int BLAZE_ROD = 195;
    public static final int GHAST_TEAR = 196;
    public static final int SHULKER_SHELL = 197;
    public static final int NETHER_STAR = 198;
    public static final int WITHER_SKULL = 199;
    public static final int DRAGON_EGG = 200;
    public static final int CARROT = 201;
    public static final int POTATO = 202;
    public static final int BOW = 203;
    public static final int CROSSBOW = 204;
    public static final int FLINT_AND_STEEL = 205;
    public static final int FLINT = 206;

    //熟肉
    public static final int COOKED_BEEF = 207;
    public static final int COOKED_PORKCHOP = 208;
    public static final int COOKED_MUTTON = 209;
    public static final int COOKED_CHICKEN = 210;

    //桶
    public static final int WATER_BUCKET = 211;
    public static final int LAVA_BUCKET = 212;
    public static final int SHIELD = 213;
    public static final int POISONOUS_POTATO = 214;
    public static final int GOLD_NUGGET = 224;
    public static final int SPAWN_ZOMBIFIED_PIGLIN = 223;
    public static final int NETHER_BRICK = 225;
    public static final int QUARTZ = 226;
    public static final int GLOWSTONE_DUST = 227;
    public static final int IRON_NUGGET = 228;
    public static final int COPPER_NUGGET = 229;

    //猪灵交易表里原先没有的物品
    public static final int FIRE_CHARGE = 230;
    public static final int SPECTRAL_ARROW = 231;
    public static final int WATER_BOTTLE = 232;
    public static final int POTION_FIRE_RESISTANCE = 233;
    public static final int SPLASH_POTION_FIRE_RESISTANCE = 234;
    public static final int ENCHANTED_BOOK = 235;
    public static final int GLASS_BOTTLE = 236;
    public static final int BLAZE_POWDER = 237;
    public static final int ENDER_EYE = 238;
    public static final int DRAGON_BREATH = 239;
    public static final int DRAGON_DEATH_PREVIEW = 240;

    //四套基础护甲，头盔、胸甲、护腿、靴子
    public static final int copper_helmet = 138;
    public static final int copper_chestplate = 139;
    public static final int copper_leggings = 140;
    public static final int copper_boots = 141;

    public static final int iron_helmet = 142;
    public static final int iron_chestplate = 143;
    public static final int iron_leggings = 144;
    public static final int iron_boots = 145;

    public static final int gold_helmet = 146;
    public static final int gold_chestplate = 147;
    public static final int gold_leggings = 148;
    public static final int gold_boots = 149;

    public static final int diamond_helmet = 150;
    public static final int diamond_chestplate = 151;
    public static final int diamond_leggings = 152;
    public static final int diamond_boots = 153;

    //僵尸和骷髅还会穿的皮革、锁链甲
    public static final int leather_helmet = 215;
    public static final int leather_chestplate = 216;
    public static final int leather_leggings = 217;
    public static final int leather_boots = 218;

    public static final int chainmail_helmet = 219;
    public static final int chainmail_chestplate = 220;
    public static final int chainmail_leggings = 221;
    public static final int chainmail_boots = 222;

    //水的等级，越靠近源越小
    public int getWaterLevel(int x, int y, int z) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return -1;
        return waterLevel[x][y][z];
    }

    public void setWaterLevel(int x, int y, int z, int level) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;
        waterLevel[x][y][z] = level;
    }

    //每个 tick 让水往前走一步：先下落，落到底再往两边铺，越铺越浅
    //只算玩家周围这一圈，走远了就冻住，回来接着流
    public void tickWater(int centerX, int centerY, int radius) {
        int height = map[0].length;

        int fromX = Math.max(0, centerX - radius);
        int toX = Math.min(map.length - 1, centerX + radius);
        int fromY = Math.max(0, centerY - radius);
        int toY = Math.min(height - 1, centerY + radius);

        //下界不留水：老存档里要是带着水，也趁这个 tick 直接清掉
        if (nether) {
            for (int x = fromX; x <= toX; x++) {
                for (int y = fromY; y <= toY; y++) {
                    for (int layer : PLAYABLE_LAYERS) {
                        if (map[x][y][layer] == WATER) setBlock(x, y, layer, AIR);
                    }
                }
            }
            waterQueue.clear();
            return;
        }

        //每层各跑一遍，最外边那层也流
        for (int layer : PLAYABLE_LAYERS) {
            tickWaterLayer(fromX, toX, fromY, toY, height, layer);
        }
    }

    private void tickWaterLayer(int fromX, int toX, int fromY, int toY, int height, int layer) {
        //这一轮只处理已有的水，新流出来的下轮再说，才看得出流动
        waterQueue.clear();
        for (int x = fromX; x <= toX; x++) {
            for (int y = fromY; y <= toY; y++) {
                if (map[x][y][layer] == WATER) {
                    waterQueue.add(new int[]{x, y});
                }
            }
        }

        while (!waterQueue.isEmpty()) {
            int[] cell = waterQueue.poll();
            int x = cell[0];
            int y = cell[1];

            if (map[x][y][layer] != WATER) continue;

            int level = waterLevel[x][y][layer];

            //水挨着岩浆，就把岩浆浇掉
            quenchAround(x, y, layer);

            //水碰到火把和草就冲垮
            washAround(x, y, layer);

            int belowType = (y + 1 < height) ? map[x][y + 1][layer] : AIR;
            int belowLevel = (y + 1 < height) ? waterLevel[x][y + 1][layer] : 0;

            //1. 下落中的水：下面空就继续落；下面已经是水就等着；落到实心才铺开
            if (level == 8) {
                if (belowType == AIR && y + 1 < height) {
                    setWater(x, y + 1, 8, layer);
                    continue;
                }
                if (belowType == WATER) {
                    //水柱中间：上面还在浇就一直当柱子，上面断了就转成普通流水等它干掉
                    if (y > 0 && map[x][y - 1][layer] == WATER) {
                        continue;
                    }

                    waterLevel[x][y][layer] = 1;
                    continue;
                }

                waterLevel[x][y][layer] = 1;
                spreadWater(x, y, 2, layer);
                continue;
            }

            //2. 普通水：下面空了就往下落，落下去的水记成 8
            if (belowType == AIR && y + 1 < height) {
                setWater(x, y + 1, 8, layer);

                //流水被往下引之后自己也稀一档，源不受影响
                if (level != 0) {
                    int thinner = level + 1;
                    if (thinner > 7) {
                        map[x][y][layer] = AIR;
                        waterLevel[x][y][layer] = 0;
                    } else {
                        waterLevel[x][y][layer] = thinner;
                    }
                }
                continue;
            }

            //3. 下面还是下落中的水柱：先别横向散开，但该干掉还得干掉
            boolean shaftBelow = belowType == WATER && belowLevel == 8;

            //4. 源：落不下去才往两边铺；给柱子供水的时候不铺
            if (level == 0) {
                if (!shaftBelow) spreadWater(x, y, 1, layer);
                continue;
            }

            //5. 流水：没人养就逐级变浅，浅过 7 就没了
            if (!isFed(x, y, level, layer)) {
                int thinner = level + 1;

                if (thinner > 7) {
                    map[x][y][layer] = AIR;
                    waterLevel[x][y][layer] = 0;
                } else {
                    waterLevel[x][y][layer] = thinner;
                }
                continue;
            }

            if (shaftBelow) continue;

            spreadWater(x, y, level + 1, layer);
        }
    }
    //随机刻：在玩家周围抽查若干格，草的蔓延和枯萎都在这里
    //允许抽到同一格，等于少一次机会，原版也是这样
    public void randomTick(int centerX, int centerY, int radius, int count, java.util.Random rand) {
        randomTick(centerX, centerY, radius, count, rand, false);
    }

    //wetWeather 是雨天/雷雨天，火会被雨浇灭、耕地会被雨淋湿
    public void randomTick(int centerX, int centerY, int radius, int count,
                           java.util.Random rand, boolean wetWeather) {
        int height = map[0].length;

        for (int i = 0; i < count; i++) {
            int x = centerX + rand.nextInt(radius * 2 + 1) - radius;
            int y = centerY + rand.nextInt(radius * 2 + 1) - radius;

            if (x < 0 || x >= map.length || y < 0 || y >= height) continue;

            //可玩的层都更新，第 3 层是远景，玩家碰不到
            for (int layer : PLAYABLE_LAYERS) {
                tickCell(x, y, layer, rand, wetWeather);
            }
        }
    }

    //给一格做随机更新
    private void tickCell(int x, int y, int layer, java.util.Random rand, boolean wetWeather) {
        int here = map[x][y][layer];
        int height = map[0].length;

        //上面长着草、蕨不算被盖住
        boolean openAbove = y > 0
                && (map[x][y - 1][layer] == AIR || isPlantBlock(map[x][y - 1][layer]));

        //泥土旁边有草、上面又是空的，就有机会长草
        if (here == DIRT && openAbove && grassNear(x, y, layer)) {
            if (rand.nextDouble() < 0.35) {
                map[x][y][layer] = GRASS_BLOCK;
            }
            return;
        }

        //树苗被抽中就往长大走一步
        if (here == SAPLING_BLOCK || here == BIRCH_SAPLING_BLOCK) {
            tryGrowSapling(x, y, layer, rand);
            return;
        }

        //树叶离开原木就枯掉
        if ((here == LEAVES || here == BIRCH_LEAVES) && !leafHasLog(x, y, layer)) {
            map[x][y][layer] = AIR;
            waterLevel[x][y][layer] = 0;
            lightDirty = true;

            decayedLeaves.add(new int[]{x, y, here});
            return;
        }

        //作物：底下得是耕地，再按机会长一阶
        if (isCropBlock(here)) {
            int below = (y + 1 < map[0].length) ? map[x][y + 1][layer] : AIR;

            if (below != FARMLAND && below != FARMLAND_WET) {
                destroyCrop(x, y, layer);
                return;
            }

            //太暗不长
            if (light[x][y] < 9) return;

            int stage = cropStage.getOrDefault(leafKey(x, y, layer), 0);

            //四分之一的机会长一阶，跟原版的节奏差不多
            if (stage < CROP_MAX_STAGE && rand.nextDouble() < 0.25) {
                cropStage.put(leafKey(x, y, layer), stage + 1);
            }
            return;
        }

        //耕地：雨天直接变湿；平时有水就润，湿的没水退回干的，干的再荒成泥土
        if (here == FARMLAND || here == FARMLAND_WET) {
            if (wetWeather) {
                if (here == FARMLAND) map[x][y][layer] = FARMLAND_WET;
                return;
            }

            boolean watered = waterNear(x, y, layer, 5);

            if (watered) {
                if (here == FARMLAND) map[x][y][layer] = FARMLAND_WET;
            } else {
                if (here == FARMLAND_WET) {
                    map[x][y][layer] = FARMLAND;
                } else {
                    map[x][y][layer] = DIRT;

                    //耕地荒成泥土，上面种的作物也跟着毁
                    if (y > 0 && isCropBlock(map[x][y - 1][layer])) {
                        destroyCrop(x, y - 1, layer);
                    }
                }
            }
            return;
        }

        //土径被压住就变回泥土
        if (here == DIRT_PATH && y > 0 && map[x][y - 1][layer] != AIR) {
            map[x][y][layer] = DIRT;
            return;
        }

        //草块只被实心方块压住才枯，长了草不算
        if (here == GRASS_BLOCK && y > 0) {
            int above = map[x][y - 1][layer];

            boolean covered = above != AIR && !isIncompleteCover(above);

            if (covered) map[x][y][layer] = DIRT;
        }

        //火：雨天不蔓延，被雨抽中直接熄灭；下界岩/灵魂沙/灵魂土上的火不灭
        if (here == FIRE || here == SOUL_FIRE) {
            int support = y + 1 < height ? map[x][y + 1][layer] : AIR;

            if ((support == SOUL_SAND || support == SOUL_SOIL) && here == FIRE) {
                map[x][y][layer] = SOUL_FIRE;
                here = SOUL_FIRE;
            }

            if (wetWeather && !isPersistentFireBase(support)) {
                map[x][y][layer] = AIR;
                lightDirty = true;
                return;
            }

            spreadFire(x, y, layer, rand);
            return;
        }

        //火下面那一格被抽中：晴天可燃的就烧成灰，不可燃的会把火弄灭；雨天也会浇灭
        if (y > 0 && isFireBlock(map[x][y - 1][layer])) {
            if (isPersistentFireBase(here)) {
                if ((here == SOUL_SAND || here == SOUL_SOIL)
                        && map[x][y - 1][layer] == FIRE) {
                    map[x][y - 1][layer] = SOUL_FIRE;
                    lightDirty = true;
                }
            } else if (wetWeather) {
                map[x][y - 1][layer] = AIR;
                lightDirty = true;
            } else if (isBurnable(here)) {
                map[x][y][layer] = AIR;
                map[x][y - 1][layer] = AIR;
                lightDirty = true;
            } else {
                map[x][y - 1][layer] = AIR;
                lightDirty = true;
            }
        }

        //岩浆也会引燃边上能烧的东西
        if (here == LAVA) {
            spreadFire(x, y, layer, rand);
        }
    }

    //往 x、y、z 相邻的可燃方块上引火
    //z 方向就是同一坐标的另一层
    private void spreadFire(int x, int y, int layer, java.util.Random rand) {
        //每次随机刻不是必烧，给个几率，不然会瞬间烧光
        if (rand.nextDouble() > 0.35) return;

        int height = map[0].length;

        int[][] dirs = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        for (int[] d : dirs) {
            int nx = x + d[0];
            int ny = y + d[1];

            if (nx < 0 || nx >= map.length || ny < 0 || ny >= height) continue;

            for (int l : PLAYABLE_LAYERS) {
                if (!isBurnable(map[nx][ny][l])) continue;
                if (ny <= 0 || map[nx][ny - 1][l] != AIR) continue;

                map[nx][ny - 1][l] = fireForSupport(map[nx][ny][l]);
                lightDirty = true;
            }
        }

        //同一坐标前后相邻层的可燃方块也点着
        int rank = layerRank(layer);
        for (int dr = -1; dr <= 1; dr++) {
            if (dr == 0) continue;

            int r = rank + dr;
            if (r < 0 || r >= LAYER_ORDER_NEAR_TO_FAR.length) continue;

            int l = LAYER_ORDER_NEAR_TO_FAR[r];
            if (l == 3) continue;

            if (!isBurnable(map[x][y][l])) continue;
            if (y <= 0 || map[x][y - 1][l] != AIR) continue;

            map[x][y - 1][l] = fireForSupport(map[x][y][l]);
            lightDirty = true;
        }
    }

    public static int fireForSupport(int support) {
        return support == SOUL_SAND || support == SOUL_SOIL ? SOUL_FIRE : FIRE;
    }

    private static boolean isFireBlock(int block) {
        return block == FIRE || block == SOUL_FIRE;
    }

    private static boolean isPersistentFireBase(int block) {
        return block == NETHERRACK || block == SOUL_SAND || block == SOUL_SOIL;
    }

    //拿骨粉催树苗：45% 概率推进一阶，空间不够就白撒
    public boolean boneMealSapling(int x, int y, int layer, java.util.Random rand) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return false;
        int sapling = map[x][y][layer];

        if (sapling != SAPLING_BLOCK && sapling != BIRCH_SAPLING_BLOCK) return false;

        //太暗也不长，但骨粉照样没了
        if (light[x][y] < 9) return true;

        long key = leafKey(x, y, layer);
        int stage = saplingGrowth.getOrDefault(key, 0);

        //跟原版一样，一次四成半的机会推进一阶
        if (rand.nextDouble() < 0.45) {
            stage++;
        }

        if (stage < SAPLING_STAGES) {
            saplingGrowth.put(key, stage);
            return true;
        }

        int trunk = 4 + rand.nextInt(3);

        if (!canGrowTree(x, y, layer, trunk)) {
            saplingGrowth.put(key, SAPLING_STAGES);
            return true;
        }

        saplingGrowth.remove(key);
        growTree(x, y, layer, trunk, sapling);

        lightDirty = true;
        return true;
    }

    //树苗被随机刻抽到：进度加一，够了就试着长大
    private void tryGrowSapling(int x, int y, int layer, java.util.Random rand) {
        //跟原版一样，太暗就不长
        if (light[x][y] < 9) return;

        long key = leafKey(x, y, layer);

        int stage = saplingGrowth.getOrDefault(key, 0) + 1;

        if (stage < SAPLING_STAGES) {
            saplingGrowth.put(key, stage);
            return;
        }

        //到点了先掷一次骰子决定这棵树多高
        int trunk = 4 + rand.nextInt(3);

        //地方不够就不长，留着下次再试
        if (!canGrowTree(x, y, layer, trunk)) {
            saplingGrowth.put(key, SAPLING_STAGES);
            return;
        }

        saplingGrowth.remove(key);
        growTree(x, y, layer, trunk, map[x][y][layer]);

        lightDirty = true;
    }

    //看看这块地够不够长一棵指定高度的树，判的格子和 buildTree 写的格子一致
    private boolean canGrowTree(int x, int y, int layer, int trunk) {
        int trunkLayer = layer;
        int frontLayer;
        int backLayer;
        if (layer == OUTER_LAYER) {
            frontLayer = OUTER_LAYER;
            backLayer = 0;
        } else {
            frontLayer = (layer >= 2) ? 1 : layer;
            backLayer = Math.min(layer + 1, 2);
        }

        //从树苗那格算起，和 buildTree 一个基准
        int baseY = y + 1;

        //树干
        for (int i = 1; i <= trunk; i++) {
            int ny = baseY - i;
            if (ny < 0) return false;

            int block = map[x][ny][trunkLayer];

            //最底下那格就是树苗自己，当然算能占
            if (i == 1 && block == SAPLING_BLOCK) continue;

            if (!canHoldTree(block)) return false;
        }

        //树冠
        int startX = x - 2;
        int startY = baseY - trunk - 4;

        for (int dx = 0; dx < 5; dx++) {
            for (int dy = 0; dy < 5; dy++) {
                int tx = startX + dx;
                int ty = startY + dy;

                if (tx < 0 || tx >= map.length || ty < 0) return false;

                boolean topCorner = (dy == 0) && (dx == 0 || dx == 4);
                boolean sideMid = (dy == 1 || dy == 4) && (dx == 0 || dx == 4);

                if (topCorner) continue;

                if (sideMid) {
                    if (!canHoldTree(map[tx][ty][backLayer])) return false;
                } else {
                    if (!canHoldTree(map[tx][ty][frontLayer])) return false;
                    if (!canHoldTree(map[tx][ty][backLayer])) return false;
                }
            }
        }

        return true;
    }

    //长树的时候能盖过去的方块：空气或者树叶
    private boolean canHoldTree(int block) {
        return block == AIR || block == LEAVES || block == BIRCH_LEAVES;
    }
    //真长一棵树：树干和表层树叶在前层，背景树叶往后一层
    private void growTree(int x, int y, int layer, int trunk, int saplingType) {
        int trunkLayer = layer;
        int frontLayer;
        int backLayer;
        if (layer == OUTER_LAYER) {
            frontLayer = OUTER_LAYER;
            backLayer = 0;
        } else {
            frontLayer = (layer >= 2) ? 1 : layer;
            backLayer = Math.min(layer + 1, 2);
        }

        boolean birch = saplingType == BIRCH_SAPLING_BLOCK;

        int logType = birch ? BIRCH_WOOD : WOOD;
        int leafType = birch ? BIRCH_LEAVES : LEAVES;

        //树苗自己那格就是“地面”，树干从这一格往上长
        buildTree(x, y + 1, trunk, trunkLayer, frontLayer, backLayer, logType, leafType);
    }

    //长一棵树，形状和世界生成时完全一样，层号由调用方给
    private void buildTree(int x, int baseY, int trunkHeight,
                           int trunkLayer, int frontLeafLayer, int backLeafLayer,
                           int logType, int leafType) {
        //树干
        for (int i = 1; i <= trunkHeight; i++) {
            int ny = baseY - i;
            if (ny < 0) return;

            map[x][ny][trunkLayer] = logType;
        }

        //树冠 5×5，上面两个角切掉，两侧中间那格只留背景叶
        int startX = x - 2;
        int startY = baseY - trunkHeight - 4;

        for (int dx = 0; dx < 5; dx++) {
            for (int dy = 0; dy < 5; dy++) {
                int tx = startX + dx;
                int ty = startY + dy;

                if (tx < 0 || tx >= map.length || ty < 0 || ty >= map[0].length) continue;

                boolean topCorner = (dy == 0) && (dx == 0 || dx == 4);
                boolean sideMid = (dy == 1 || dy == 4) && (dx == 0 || dx == 4);

                if (topCorner) continue;

                if (sideMid) {
                    map[tx][ty][backLeafLayer] = leafType;
                } else {
                    map[tx][ty][frontLeafLayer] = leafType;
                    map[tx][ty][backLeafLayer] = leafType;
                }
            }
        }
    }
    //周围几格之内有没有水，水源流水都算
    private boolean waterNear(int x, int y, int layer, int radius) {
        int height = map[0].length;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                int nx = x + dx;
                int ny = y + dy;

                if (nx < 0 || ny < 0 || nx >= map.length || ny >= height) continue;

                //可玩的层都有水就能润到，不然隔一层就浇不到
                for (int l : PLAYABLE_LAYERS) {
                    if (map[nx][ny][l] == WATER) return true;
                }
            }
        }

        return false;
    }

    //这片树叶还连不连着原木：上下左右和前后层都要找，碰到原木就算活着
    private boolean leafHasLog(int x, int y, int layer) {
        java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();
        java.util.HashSet<Long> seen = new java.util.HashSet<>();

        queue.add(new int[]{x, y, layer});
        seen.add(leafKey(x, y, layer));

        //原版是按“离原木几步”判的，树冠加上跨层，得给足距离
        int limit = 12;

        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            int cx = cell[0];
            int cy = cell[1];
            int cl = cell[2];

            for (int d = 0; d < 6; d++) {
                int nx = cx;
                int ny = cy;
                int nl = cl;

                if (d == 0) nx--;
                else if (d == 1) nx++;
                else if (d == 2) ny--;
                else if (d == 3) ny++;

                if (nx < 0 || ny < 0 || nl < 0) continue;
                if (nx >= map.length || ny >= map[0].length) continue;

                if (d >= 4) {
                    int rank = layerRank(cl) + (d == 4 ? -1 : 1);
                    if (rank < 0 || rank >= LAYER_ORDER_NEAR_TO_FAR.length) continue;
                    nl = LAYER_ORDER_NEAR_TO_FAR[rank];
                }

                int block = map[nx][ny][nl];

                //哪一层的原木都算，橡木白桦都行
                if (block == WOOD || block == BIRCH_WOOD) return true;
                if (block != LEAVES && block != BIRCH_LEAVES) continue;

                if (Math.abs(nx - x) + Math.abs(ny - y)
                        + Math.abs(layerRank(nl) - layerRank(layer)) > limit) continue;

                if (!seen.add(leafKey(nx, ny, nl))) continue;

                queue.add(new int[]{nx, ny, nl});
            }
        }

        return false;
    }

    //三层一起打包成一个键
    private long leafKey(int x, int y, int layer) {
        return ((long) x << 40) | ((long) y << 8) | layer;
    }
    //周围一圈有没有草方块
    private boolean grassNear(int x, int y, int layer) {
        int height = map[0].length;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int nx = x + dx;
                int ny = y + dy;

                if (nx < 0 || nx >= map.length || ny < 0 || ny >= height) continue;

                //按视觉远近找相邻层，前景的草能感染背景的泥土；第 3 层是远景，不参与
                int rank = layerRank(layer);
                for (int dr = -1; dr <= 1; dr++) {
                    int r = rank + dr;
                    if (r < 0 || r >= LAYER_ORDER_NEAR_TO_FAR.length) continue;

                    int nl = LAYER_ORDER_NEAR_TO_FAR[r];
                    if (nl == 3) continue;

                    if (map[nx][ny][nl] == GRASS_BLOCK) return true;
                }
            }
        }
        return false;
    }

    //放一格水
    private void setWater(int x, int y, int level, int layer) {
        map[x][y][layer] = WATER;
        waterLevel[x][y][layer] = level;
    }

    //流体四邻的火把、草、蕨都会被冲垮
    private void washAround(int x, int y, int layer) {
        washAt(x - 1, y, layer);
        washAt(x + 1, y, layer);
        washAt(x, y - 1, layer);
        washAt(x, y + 1, layer);
    }

    private void washAt(int x, int y, int layer) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;

        int block = map[x][y][layer];

        //火把冲断了自己掉下来
        if (block == TORCH) {
            map[x][y][layer] = AIR;
            waterLevel[x][y][layer] = 0;
            lightDirty = true;

            washedItems.add(new int[]{x, y, TORCH});
            return;
        }

        //作物被冲走，按种类和阶段记掉落
        if (isCropBlock(block)) {
            destroyCrop(x, y, layer);
            return;
        }

        //草、蕨、花直接没了，什么都不掉
        if (block == SHORT_GRASS || block == TALL_GRASS || block == FERN || block == LARGE_FERN
                || (block >= DANDELION && block <= LILY_OF_THE_VALLEY)) {
            map[x][y][layer] = AIR;
            waterLevel[x][y][layer] = 0;
        }
    }

    //水碰到岩浆：岩浆源变黑曜石，流动的岩浆变圆石
    private void quenchAround(int x, int y, int layer) {
        quenchAt(x - 1, y, layer);
        quenchAt(x + 1, y, layer);
        quenchAt(x, y - 1, layer);
        quenchAt(x, y + 1, layer);
    }

    private void quenchAt(int x, int y, int layer) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;
        if (map[x][y][layer] != LAVA) return;

        boolean source = waterLevel[x][y][layer] == 0;

        map[x][y][layer] = source ? OBSIDIAN : COBBLESTONE;
        waterLevel[x][y][layer] = 0;
        lightDirty = true;
    }

    //岩浆流动：逻辑和水一样，只是慢、一次涨两阶
    public void tickLava(int centerX, int centerY, int radius) {
        int height = map[0].length;

        int fromX = Math.max(0, centerX - radius);
        int toX = Math.min(map.length - 1, centerX + radius);
        int fromY = Math.max(0, centerY - radius);
        int toY = Math.min(height - 1, centerY + radius);

        //可玩的层都流
        for (int layer : PLAYABLE_LAYERS) {
            tickLavaLayer(fromX, toX, fromY, toY, height, layer);
        }
    }

    private void tickLavaLayer(int fromX, int toX, int fromY, int toY, int height, int layer) {
        java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();

        for (int x = fromX; x <= toX; x++) {
            for (int y = fromY; y <= toY; y++) {
                if (map[x][y][layer] == LAVA) {
                    queue.add(new int[]{x, y});
                }
            }
        }

        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            int x = cell[0];
            int y = cell[1];

            if (map[x][y][layer] != LAVA) continue;

            int level = waterLevel[x][y][layer];

            int belowType = (y + 1 < height) ? map[x][y + 1][layer] : AIR;
            int belowLevel = (y + 1 < height) ? waterLevel[x][y + 1][layer] : 0;

            //岩浆也会把火把和草烧掉
            washAround(x, y, layer);

            //1. 下落中的岩浆
            if (level == 8) {
                if (belowType == AIR && y + 1 < height) {
                    setLava(x, y + 1, 8, layer);
                    continue;
                }
                if (belowType == LAVA) {
                    if (y > 0 && map[x][y - 1][layer] == LAVA) {
                        continue;
                    }

                    waterLevel[x][y][layer] = 2;
                    continue;
                }

                waterLevel[x][y][layer] = 2;
                spreadLava(x, y, 4, layer);
                continue;
            }

            //2. 普通岩浆：下面空了就往下落
            if (belowType == AIR && y + 1 < height) {
                setLava(x, y + 1, 8, layer);

                if (level != 0) {
                    int thinner = level + 2;
                    if (thinner > 7) {
                        map[x][y][layer] = AIR;
                        waterLevel[x][y][layer] = 0;
                        lightDirty = true;
                    } else {
                        waterLevel[x][y][layer] = thinner;
                    }
                }
                continue;
            }

            //3. 下面是下落中的岩浆柱：先别横铺
            boolean shaftBelow = belowType == LAVA && belowLevel == 8;

            //4. 源：落不下去才往两边铺
            if (level == 0) {
                if (!shaftBelow) spreadLava(x, y, 2, layer);
                continue;
            }

            //5. 流动的岩浆：没人养就逐级变浅
            if (!lavaFed(x, y, level, layer)) {
                int thinner = level + 2;

                if (thinner > 7) {
                    map[x][y][layer] = AIR;
                    waterLevel[x][y][layer] = 0;
                    lightDirty = true;
                } else {
                    waterLevel[x][y][layer] = thinner;
                }
                continue;
            }

            if (shaftBelow) continue;

            if (level + 2 <= 7) spreadLava(x, y, level + 2, layer);
        }
    }

    //这格岩浆还有没有来源：上面落下来，或者旁边更浅
    private boolean lavaFed(int x, int y, int level, int layer) {
        if (y > 0 && map[x][y - 1][layer] == LAVA) return true;

        if (x > 0 && map[x - 1][y][layer] == LAVA && waterLevel[x - 1][y][layer] < level) return true;
        if (x + 1 < map.length && map[x + 1][y][layer] == LAVA && waterLevel[x + 1][y][layer] < level) return true;

        return false;
    }

    //往左右空气里铺
    private void spreadLava(int x, int y, int level, int layer) {
        if (level > 7) return;

        for (int dx = -1; dx <= 1; dx += 2) {
            int nx = x + dx;
            if (nx < 0 || nx >= map.length) continue;
            if (map[nx][y][layer] != AIR) continue;

            setLava(nx, y, level, layer);
        }
    }

    private void setLava(int x, int y, int level, int layer) {
        map[x][y][layer] = LAVA;
        waterLevel[x][y][layer] = level;
        lightDirty = true;
    }
    //给渲染用：这一格的流体等级，0 是源
    public int getFluidLevel(int x, int y, int layer) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return 0;

        return waterLevel[x][y][layer];
    }

    //这一格还有没有水在供：上面有水浇下来，或者左右有更浅的水
    private boolean isFed(int x, int y, int level, int layer) {
        //上面只要有水就算，正在下落的水柱也是来源
        if (y > 0 && map[x][y - 1][layer] == WATER) return true;

        if (x > 0 && map[x - 1][y][layer] == WATER && waterLevel[x - 1][y][layer] < level) return true;
        if (x + 1 < map.length && map[x + 1][y][layer] == WATER && waterLevel[x + 1][y][layer] < level) return true;

        return false;
    }

    //往左右空气里铺，等级超过 7 就不铺了
    private void spreadWater(int x, int y, int level, int layer) {
        if (level > 7) return;

        for (int dx = -1; dx <= 1; dx += 2) {
            int nx = x + dx;
            if (nx < 0 || nx >= map.length) continue;
            if (map[nx][y][layer] != AIR) continue;

            setWater(nx, y, level, layer);
        }
    }

    //编号落在方块区间就是方块
    public static boolean isBlockType(int type) {
        return (type >= AIR && type <= LAST_BLOCK)
                || (type >= EXTRA_BLOCK_START && type <= EXTRA_BLOCK_END);
    }

    public static boolean isDoorBlock(int type) {
        return type == OAK_DOOR || type == IRON_DOOR;
    }

    public static boolean isButtonBlock(int type) {
        return type == OAK_BUTTON || type == STONE_BUTTON;
    }

    public static boolean isPressurePlateBlock(int type) {
        return type == OAK_PRESSURE_PLATE || type == STONE_PRESSURE_PLATE
                || type == IRON_PRESSURE_PLATE || type == GOLD_PRESSURE_PLATE;
    }

    public static boolean isRedstoneComponent(int type) {
        return isButtonBlock(type) || isPressurePlateBlock(type) || type == LEVER;
    }

    //能不能当燃料烧：木头、木板、工作台、树叶
    public static boolean isBurnable(int block) {
        return block == WOOD || block == BIRCH_WOOD
                || block == PLANKS || block == BIRCH_PLANKS
                || block == CRAFTING_TABLE
                || block == OAK_TRAPDOOR || block == BIRCH_TRAPDOOR
                || block == LEAVES || block == BIRCH_LEAVES;
    }

    //工具耐久，原版木 59、石 131，其他东西返回 0
    public static int toolDurability(int type) {
        if (type == wooden_pickaxe || type == wooden_axe || type == wooden_shovel || type == wooden_sword) return 59;
        if (type == stone_pickaxe || type == stone_axe || type == stone_shovel || type == stone_sword) return 131;

        //铜原版没有，取个居中的数；铁 250、金 32、钻石 1561 都是原版
        //锄头的耐久和同材质的其它工具一样
        if (type == wooden_hoe) return 59;
        if (type == stone_hoe) return 131;
        if (type == copper_hoe) return 190;
        if (type == iron_hoe) return 250;
        if (type == gold_hoe) return 32;
        if (type == diamond_hoe) return 1561;

        //剪刀也有耐久，原版是 238
        if (type == SHEARS) return 238;

        if (type == copper_pickaxe || type == copper_axe || type == copper_shovel || type == copper_sword) return 190;
        if (type == iron_pickaxe || type == iron_axe || type == iron_shovel || type == iron_sword) return 250;
        if (type == gold_pickaxe || type == gold_axe || type == gold_shovel || type == gold_sword) return 32;
        if (type == diamond_pickaxe || type == diamond_axe || type == diamond_shovel || type == diamond_sword) return 1561;
        return 0;
    }

    //工具不能叠，一格一个
    public static boolean isTool(int type) {
        return toolDurability(type) > 0;
    }

    //六套护甲，每四件是一套，顺序头盔、胸甲、护腿、靴子
    public static boolean isArmor(int type) {
        return (type >= copper_helmet && type <= diamond_boots)
                || (type >= leather_helmet && type <= leather_boots)
                || (type >= chainmail_helmet && type <= chainmail_boots);
    }

    public static int armorSlotOf(int type) {
        if (!isArmor(type)) return -1;
        if (type >= copper_helmet && type <= diamond_boots) return (type - copper_helmet) % 4;
        if (type >= leather_helmet && type <= leather_boots) return (type - leather_helmet) % 4;
        return (type - chainmail_helmet) % 4;
    }

    //护甲材料：0 铜、1 铁、2 金、3 钻石、4 皮革、5 锁链
    public static int armorMaterialOf(int type) {
        if (!isArmor(type)) return -1;
        if (type >= copper_helmet && type <= diamond_boots) return (type - copper_helmet) / 4;
        if (type >= leather_helmet && type <= leather_boots) return 4;
        return 5;
    }

    //按材料序号和部位取护甲物品，怪物刷装备时用
    public static int armorPiece(int material, int slot) {
        switch (material) {
            case 0: return copper_helmet + slot;
            case 1: return iron_helmet + slot;
            case 2: return gold_helmet + slot;
            case 3: return diamond_helmet + slot;
            case 4: return leather_helmet + slot;
            case 5: return chainmail_helmet + slot;
            default: return AIR;
        }
    }

    //26.3 的护甲防御点数，顺序头盔、胸甲、护腿、靴子
    public static int armorDefense(int type) {
        if (!isArmor(type)) return 0;
        int[][] defense = {
                {2, 4, 3, 1},     //铜
                {2, 6, 5, 2},     //铁
                {2, 5, 3, 1},     //金
                {3, 8, 6, 3},     //钻石
                {1, 3, 2, 1},     //皮革
                {2, 5, 4, 1}      //锁链
        };
        return defense[armorMaterialOf(type)][armorSlotOf(type)];
    }

    //钻石甲每件 +2 韧性，其他材质没有
    public static double armorToughness(int type) {
        return armorMaterialOf(type) == 3 ? 2.0 : 0.0;
    }

    //物品的耐久上限：弓 384、弩 465 是原版的，其它按工具表
    public static int itemDurability(int type) {
        if (type == BOW) return 384;
        if (type == CROSSBOW) return 465;
        if (type == FLINT_AND_STEEL) return 64;
        if (type == SHIELD) return 336;

        //护甲耐久：材料基数 × 部位系数（26.3）
        if (isArmor(type)) {
            int mat = armorMaterialOf(type);
            int[] materials = {11, 15, 7, 33, 5, 15};
            int slot = armorSlotOf(type);
            int unit = slot == 0 ? 11 : (slot == 1 ? 16 : (slot == 2 ? 15 : 13));
            return materials[mat] * unit;
        }

        return toolDurability(type);
    }


    //只给后台存档快照用，不走地形生成
    private GameMap() {}

    public GameMap(int mapWidth, int mapHeigh) {
        this(mapWidth, mapHeigh, null);
    }

    //progress 是生成进度回调，后台线程生成时用来更新进度界面
    public GameMap(int mapWidth, int mapHeigh, BiConsumer<Integer, String> progress) {
        this(mapWidth, mapHeigh, progress, false);
    }

    public GameMap(int mapWidth, int mapHeigh, BiConsumer<Integer, String> progress, boolean nether) {
        this(mapWidth, mapHeigh, progress, nether, false);
    }

    public GameMap(int mapWidth, int mapHeigh, BiConsumer<Integer, String> progress,
                   boolean nether, boolean end) {
        report(progress, 2, end ? "正在铺末地地形..." : (nether ? "正在铺下界地形..." : "正在铺地形..."));

        map = new int[mapWidth][mapHeigh][LAYER_COUNT];
        waterLevel = new int[mapWidth][mapHeigh][LAYER_COUNT];
        light = new int[mapWidth][mapHeigh];
        this.nether = nether;
        this.end = end;

        if (end) {
            generateEnd(progress);
            return;
        }

        if (nether) {
            generateNether(progress);
            return;
        }

        //地表高度随机游走，走偏了就夹回中间
        surfaceHig = new int[mapWidth];
        int baseHig = mapHeigh / 3;
        double currentHig = baseHig;
        Random random = new Random();

        for (int x = 0; x < mapWidth; x++) {
            currentHig += (random.nextDouble() - 0.5) * 2;
            if (currentHig < 10) currentHig = 10;
            if (currentHig > mapHeigh - 10) currentHig = mapHeigh - 10;

            surfaceHig[x] = (int) currentHig;
        }

        //先把地形老老实实铺一遍
        for (int x = 0; x < mapWidth; x++) {
            int h = surfaceHig[x];

            for (int y = 0; y < mapHeigh; y++) {
                if (y < h) {
                    map[x][y][0] = AIR;
                    map[x][y][1] = AIR;
                    map[x][y][2] = AIR;
                    map[x][y][3] = AIR;
                } else if (y == h) {
                    map[x][y][0] = GRASS_BLOCK;
                    map[x][y][1] = DIRT;
                    map[x][y][2] = DIRT;
                    map[x][y][3] = AIR;
                } else if (y <= h + 4) {
                    map[x][y][0] = DIRT;
                    map[x][y][1] = DIRT;
                    map[x][y][2] = DIRT;
                    map[x][y][3] = AIR;
                } else if (y <= h + 6) {
                    map[x][y][0] = STONE;
                    map[x][y][1] = STONE;
                    map[x][y][2] = STONE;
                    map[x][y][3] = DIRT;
                } else {
                    map[x][y][0] = STONE;
                    map[x][y][1] = STONE;
                    map[x][y][2] = STONE;
                    map[x][y][3] = STONE;
                }
            }
        }

        report(progress, 18, "正在铺深层板岩...");

        //地形铺完，先把深层板岩铺上，交界线随机游走，不会一马平川
        layDeepslate(new Random());

        report(progress, 26, "正在挖矿洞...");

        //再挖矿洞：越深越容易撞上，深的过头又慢慢变少
        Random caveRand = new Random();

        for (int x = 6; x < mapWidth - 6; x += 2) {
            int depth = 10 + caveRand.nextInt(50);

            if (caveRand.nextDouble() >= caveChance(depth)) continue;

            carveCave(x, surfaceHig[x] + depth, caveRand);
        }

        report(progress, 44, "正在种草和花...");

        //草方块上撒点草和蕨
        generatePlants(new Random());

        report(progress, 50, "正在灌岩浆...");

        //洞挖完了，先在深坑底部积点岩浆
        generateLava(new Random());

        report(progress, 57, "正在撒矿脉...");

        //再往石头里撒矿
        generateOres(new Random());

        report(progress, 72, "正在撒砂砾...");

        //矿洞里偶尔有一小堆砂砾
        generateGravelPatches(new Random());

        report(progress, 78, "正在挖湖泊...");

        //再在地形上挖湖：每格小概率起一个，宽度和深度都随机
        Random lakeRand = new Random();
        for (int x = 12; x < mapWidth - 12; x++) {
            if (lakeRand.nextDouble() >= 0.02) continue;

            int half = 2 + lakeRand.nextInt(9);
            int maxDepth = 3 + lakeRand.nextInt(4);

            generateLake(x, half, maxDepth, lakeRand);

            //挖完跳过去，免得几个湖叠在一起
            x += half * 2;
        }

        report(progress, 90, "正在清理浮空植物...");

        //湖把地形挖掉了，留下来的草和蕨得清一遍
        fixFloatingPlants();

        report(progress, 94, "正在种树...");

        //每隔几格掷一次骰子，掷中了就长一棵
        Random treeRand = new Random();
        for (int x = 5; x < mapWidth - 5; x++) {
            if (treeRand.nextDouble() < 0.1) {
                int h = surfaceHig[x];
                if (map[x][h][0] == GRASS_BLOCK && h > 6) {
                    //树干四到六格高，树形交给 buildTree 统一处理
                    int treeHeight = 4 + treeRand.nextInt(3);

                    //三成是白桦
                    boolean birch = treeRand.nextDouble() < 0.3;

                    int logType = birch ? BIRCH_WOOD : WOOD;
                    int leafType = birch ? BIRCH_LEAVES : LEAVES;

                    buildTree(x, h, treeHeight, 1, 1, 2, logType, leafType);
                }
            }
        }

        report(progress, 100, "地形生成完成");
    }

    //=====下界荒地生成=====
    //下界没有天空，地形是洞顶+地面+中间空腔；layers 按同一张底图做垂直错位
    //末地主岛：只有 4/0/1/2 层有岛，最远的 3 层留空；中央祭坛和最外层留空
    private void generateEnd(BiConsumer<Integer, String> progress) {
        int width = map.length;
        int height = map[0].length;
        int centerX = width / 2;
        int radius = Math.min(100, Math.min(centerX - 6, width - centerX - 6));
        int baseTop = height / 2 - 9;
        int[] topY = new int[width];
        int[] bottomY = new int[width];
        surfaceHig = new int[width];

        for (int x = 0; x < width; x++) {
            topY[x] = baseTop;
            bottomY[x] = baseTop;
            surfaceHig[x] = baseTop;
        }

        report(progress, 20, "正在铺末地石...");

        Random rand = new Random();

        //中心最高，顶面用三次方往两边压低：中间一大片接近水平，外圈才变陡。
        //中心的厚度 35，边缘只剩 3；32 格厚度差里，12 格从顶面降下去，
        //剩下 20 格让底面收，底面仍比顶面的陡坡缓。
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            int dx = x - centerX;
            double u = Math.abs(dx) / (double) radius;
            double u2 = u * u;
            double u3 = u2 * u;

            int topDrop = (int) Math.round(12.0 * u3);
            int thickness = 3 + (int) Math.round(32.0 * (1.0 - u2));

            topY[x] = baseTop + topDrop;
            bottomY[x] = topY[x] + thickness - 1;
            surfaceHig[x] = topY[x];
        }

        int groundY = baseTop;

        //主岛实体铺在 0/1/2 层；1、2 层偶尔整体错低一格，像下界那样有层差。
        //只在顶面、底面都平的地方换层高，避免局部突然出现两格台阶。
        int[] shift1 = new int[width];
        int[] shift2 = new int[width];
        for (int layer = 1; layer <= 2; layer++) {
            int[] shift = layer == 1 ? shift1 : shift2;
            int current = 0;

            for (int x = centerX - radius; x <= centerX + radius; x++) {
                boolean flat = x > centerX - radius
                        && topY[x] == topY[x - 1]
                        && bottomY[x] == bottomY[x - 1];

                if (Math.abs(x - centerX) <= 4) {
                    current = 0;
                } else if (flat) {
                    if (current == 1) {
                        if (rand.nextDouble() < 0.5) current = 0;
                    } else if (rand.nextDouble() < 0.12) {
                        current = 1;
                    }
                }
                shift[x] = current;
            }
        }

        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = topY[x]; y <= bottomY[x]; y++) {
                map[x][y][0] = END_STONE;
                map[x][y + shift1[x]][1] = END_STONE;
                map[x][y + shift2[x]][2] = END_STONE;
            }
        }

        //第 4 层不再整片复制主岛，只在岛中间零星铺一些小片，增加前后景深。
        for (int i = 0; i < 18; i++) {
            int cx = centerX - 45 + rand.nextInt(91);
            int top = topY[cx];
            int bottom = bottomY[cx];

            int rx = 2 + rand.nextInt(4);
            int ry = 1 + rand.nextInt(3);
            int cy = top + 1 + rand.nextInt(Math.max(1, (bottom - top) / 2));

            for (int dx = -rx; dx <= rx; dx++) {
                int x = cx + dx;
                if (x < centerX - radius || x > centerX + radius) continue;

                for (int dy = -ry; dy <= ry; dy++) {
                    double nx = dx / (double) rx;
                    double ny = dy / (double) ry;
                    if (nx * nx + ny * ny > 1.0) continue;

                    int y = cy + dy;
                    if (y < topY[x] || y > bottomY[x]) continue;

                    //别把祭坛中间糊住
                    if (Math.abs(x - centerX) <= 3 && y >= groundY - 2 && y <= groundY + 6) {
                        continue;
                    }
                    map[x][y][GameMap.OUTER_LAYER] = END_STONE;
                }
            }
        }

        //出生点放到主岛旁边：和岛边隔 5 格空地，再铺一个 4×4 的黑曜石平台。
        //平台占 4 个 x 和 4 个 z 层，和主岛边缘同高；第 4 层只算一小片。
        int spawnPlatformY = topY[centerX + radius];
        int platformLeft = centerX + radius + 6;
        int[] platformLayers = {0, 1, 2, GameMap.OUTER_LAYER};
        for (int x = platformLeft; x < platformLeft + 4; x++) {
            for (int layer : platformLayers) {
                map[x][spawnPlatformY][layer] = OBSIDIAN;
            }
            surfaceHig[x] = spawnPlatformY;
        }
        endSpawnX = platformLeft + 1;

        report(progress, 55, "正在立末地祭坛...");

        int[] zOrder = LAYER_ORDER_NEAR_TO_FAR;

        //5x5 传送门框：用全部 5 层 z 轴，去掉四个角；中心 3x3 留空
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int layer = zOrder[dz + 2];
                if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                    map[centerX + dx][groundY][layer] = AIR;
                    continue;
                }
                if (Math.abs(dx) != 2 && Math.abs(dz) != 2) continue;
                map[centerX + dx][groundY][layer] = BEDROCK;
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int layer = zOrder[dz + 2];
                map[centerX + dx][groundY][layer] = AIR;
            }
        }

        //柱子下面的 3x3 基岩平台
        int platformY = groundY + 1;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int layer = zOrder[dz + 2];
                map[centerX + dx][platformY][layer] = BEDROCK;
            }
        }

        //中央 3 格高基岩柱，最低一格和地面同高
        for (int y = groundY - 2; y <= groundY; y++) {
            map[centerX][y][1] = BEDROCK;
        }

        report(progress, 78, "正在竖黑曜石柱...");

        //9 根柱子：最外 2 根固定 1 层；往里逐组拆分，让 4/1/2 各 3 根
        int[] pillarOffset = {-190, -150, -110, -65, 25, 65, 110, 150, 190};
        int[] pillarX = new int[pillarOffset.length];
        for (int i = 0; i < pillarOffset.length; i++) {
            //柱子只放在中间平坦区域，外圈陡坡基本不放
            pillarX[i] = centerX + (int) Math.round(pillarOffset[i] * radius * 0.56 / 200.0);
        }
        int[] pillarLayer = new int[9];
        pillarLayer[0] = 1;
        pillarLayer[8] = 1;

        if (rand.nextBoolean()) {
            pillarLayer[1] = 1;
            pillarLayer[7] = 2;
        } else {
            pillarLayer[1] = 2;
            pillarLayer[7] = 1;
        }
        if (rand.nextBoolean()) {
            pillarLayer[2] = 2;
            pillarLayer[6] = 4;
        } else {
            pillarLayer[2] = 4;
            pillarLayer[6] = 2;
        }

        int[] inner = {2, 4, 4};
        for (int i = inner.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int t = inner[i];
            inner[i] = inner[j];
            inner[j] = t;
        }
        pillarLayer[3] = inner[0];
        pillarLayer[4] = inner[1];
        pillarLayer[5] = inner[2];

        boolean[] caged = new boolean[9];
        int cageA = rand.nextInt(9);
        int cageB;
        do {
            cageB = rand.nextInt(9);
        } while (cageB == cageA);
        caged[cageA] = true;
        caged[cageB] = true;

        for (int i = 0; i < pillarX.length; i++) {
            int x = pillarX[i];
            if (x < 2 || x >= width - 2) continue;

            int layer = pillarLayer[i];
            int baseY = topY[x];
            if (layer == 1) {
                baseY += shift1[x];
            } else if (layer == 2) {
                baseY += shift2[x];
            }
            int pillarHeight = 10 + rand.nextInt(11);
            int topRowY = baseY - pillarHeight + 1;

            //第 4 层是零星小片，柱子底下补一小块同样的末地石；别让柱子悬空
            if (layer == GameMap.OUTER_LAYER) {
                for (int bx = x - 1; bx <= x + 1; bx++) {
                    for (int by = baseY; by <= baseY + 2; by++) {
                        if (by >= topY[bx] && by <= bottomY[bx]) {
                            map[bx][by][GameMap.OUTER_LAYER] = END_STONE;
                        }
                    }
                }
            }

            for (int bx = x - 1; bx <= x + 1; bx++) {
                for (int y = topRowY; y <= baseY; y++) {
                    map[bx][y][layer] = OBSIDIAN;
                }
            }

            int bedrockY = topRowY - 1;
            map[x][bedrockY][layer] = BEDROCK;
            map[x][bedrockY - 1][layer] = END_CRYSTAL;

            if (caged[i]) {
                for (int y = bedrockY - 1; y <= bedrockY; y++) {
                    map[x - 1][y][layer] = IRON_BARS;
                    map[x + 1][y][layer] = IRON_BARS;
                }
            }
        }

        report(progress, 100, "末地地形生成完成");
        moveEndTopBlocksToLayer0();
    }

    //末地柱顶的基岩、水晶、铁栏杆都归到玩家能直接挖的第 0 层
    public void moveEndTopBlocksToLayer0() {
        if (!isEnd()) return;

        int width = map.length;
        int height = map[0].length;

        //先挪柱顶水晶和铁栏杆
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (int layer = 1; layer < LAYER_COUNT; layer++) {
                    int block = map[x][y][layer];
                    if (block != END_CRYSTAL && block != IRON_BARS) continue;

                    map[x][y][0] = block;
                    map[x][y][layer] = AIR;
                }
            }
        }

        //只挪柱子上的基岩：它正下方那格还是黑曜石，祭坛周围的基岩不动
        for (int x = 0; x < width; x++) {
            for (int y = 0; y + 1 < height; y++) {
                for (int layer = 1; layer < LAYER_COUNT; layer++) {
                    if (map[x][y][layer] != BEDROCK) continue;
                    if (map[x][y + 1][layer] != OBSIDIAN) continue;

                    map[x][y][0] = BEDROCK;
                    map[x][y][layer] = AIR;
                }
            }
        }
    }

    private void generateNether(BiConsumer<Integer, String> progress) {
        int width = map.length;
        int height = map[0].length;

        //高度 128 时：岩浆海在游戏坐标 96（对应原版 Y=31）
        int lavaY = height - 32;
        int bedrockBottom = height - 6;   //122
        int bedrockTop = 5;               //顶部 0~5 层基岩

        skyLight = 0;

        long seed = new Random().nextLong();
        Random rand = new Random(seed ^ 0x5DEECE66DL);

        double[] ceilBase = new double[width];
        double[] floorBase = new double[width];
        boolean[] land = new boolean[width];
        surfaceHig = new int[width];

        report(progress, 7, "正在雕刻下界洞顶...");

        //有些地方整段没有陆地，只剩洞顶和岩浆海
        for (int x = 0; x < width; x++) {
            double landNoise = Noise.fbm1D(x * 0.008, seed + 900, 3)
                    + (Noise.fbm1D(x * 0.065, seed + 901, 2) - 0.5) * 0.18;
            boolean hasLand = landNoise > 0.47;
            land[x] = hasLand;

            //天花板：高频率锯齿 + 往下垂的钟乳石
            double c = 8 + Noise.fbm1D(x * 0.040, seed + 101, 4) * 32;
            double down = Noise.fbm1D(x * 0.130, seed + 102, 3);
            c += Math.max(0, down - 0.54) * 70;
            if (c < 6) c = 6;
            if (c > height - 54) c = height - 54;

            //地面：没有陆地的列直接不生成地面
            double f = height;
            if (hasLand) {
                f = 70 + Noise.fbm1D(x * 0.035, seed + 202, 4) * 46;

                //从地面往上长的尖柱
                double up = Noise.fbm1D(x * 0.160, seed + 203, 3);
                f -= Math.max(0, up - 0.54) * 70;

                if (f < c + 8) f = c + 8;
                if (f > height - 8) f = height - 8;
            }

            ceilBase[x] = c;
            floorBase[x] = f;
        }

        //先生成一张基础地形，再按层做垂直错位
        int[][] base = new int[width][height];

        for (int x = 0; x < width; x++) {
            int c = (int) ceilBase[x];
            int f = (int) floorBase[x];
            int blobBottom = Math.min(f - 2, lavaY - 2);

            for (int y = 0; y < height; y++) {
                if (y < c || (land[x] && y >= f)) base[x][y] = NETHERRACK;
            }

            //主空腔里塞扭曲的岩块和竖着的石柱，不要把洞做成两条平线
            for (int y = c + 3; y < blobBottom; y++) {
                double blob = Noise.fbm2D(x * 0.110, y * 0.130, seed + 303, 4);
                double pillar = Noise.fbm2D(x * 0.155, y * 0.045, seed + 304, 3);
                if (blob > 0.70 || pillar > 0.74) base[x][y] = NETHERRACK;
            }
        }

        //浮空岛：在离地面和洞顶都有距离的空中塞几块大石头
        int islands = Math.max(14, width / 40);
        for (int i = 0; i < islands; i++) {
            int x = rand.nextInt(width);
            int f = (int) floorBase[x];
            int topLimit = (int) ceilBase[x] + 6;
            int bottomLimit = Math.min(land[x] ? f - 6 : height, lavaY - 4);

            int radiusX = 5 + rand.nextInt(12);
            int radiusY = 3 + rand.nextInt(5);
            if (bottomLimit - topLimit < radiusY * 2 + 4) continue;

            int centerY = topLimit + radiusY
                    + rand.nextInt(bottomLimit - topLimit - radiusY * 2);
            int[] islandBottom = new int[radiusX * 2 + 1];
            java.util.Arrays.fill(islandBottom, -1);

            for (int dx = -radiusX; dx <= radiusX; dx++) {
                for (int dy = -radiusY; dy <= radiusY; dy++) {
                    int xx = x + dx;
                    int yy = centerY + dy;
                    if (xx < 0 || xx >= width || yy < 0 || yy >= height) continue;

                    double nx = dx / (double) radiusX;
                    double ny = dy / (double) radiusY;
                    double edge = 1.0 + (Noise.fbm2D(xx * 0.20, yy * 0.20,
                            seed + 305, 2) - 0.5) * 0.45;
                    if (nx * nx + ny * ny <= edge) {
                        base[xx][yy] = NETHERRACK;
                        islandBottom[dx + radiusX] = Math.max(islandBottom[dx + radiusX], yy);
                    }
                }
            }

            //浮空岛底部挂几根萤石
            for (int dx = -radiusX; dx <= radiusX; dx++) {
                int bottom = islandBottom[dx + radiusX];
                if (bottom < 0 || rand.nextDouble() > 0.42) continue;

                int xx = x + dx;
                int gy = bottom + 1;
                if (xx < 0 || xx >= width || gy < 0 || gy >= height) continue;
                if (base[xx][gy] != AIR) continue;

                base[xx][gy] = GLOWSTONE;
                if (rand.nextDouble() < 0.32 && gy + 1 < height && base[xx][gy + 1] == AIR) {
                    base[xx][gy + 1] = GLOWSTONE;
                }
            }
        }

        //每列每层随机错开 1~2 格；layer3 沿用主地形，再整体往上抬 5~6 格
        int[] shift0 = new int[width];
        int[] shift1 = new int[width];
        int[] shift2 = new int[width];
        int[] shift3 = new int[width];
        for (int x = 0; x < width; x++) {
            shift0[x] = 1 + rand.nextInt(2);
            shift1[x] = 1 + rand.nextInt(2);
            shift2[x] = 1 + rand.nextInt(2);
            shift3[x] = shift0[x] - (5 + rand.nextInt(2));
        }

        int[][] shifts = {shift0, shift1, shift2, shift3};
        for (int layer = 0; layer < 4; layer++) {
            int[] shift = shifts[layer];

            for (int x = 0; x < width; x++) {
                int dy = shift[x];

                for (int y = 0; y < height; y++) {
                    int block = base[x][y];
                    if (block == AIR) continue;

                    int targetY = y + dy;
                    if (targetY >= 0 && targetY < height) map[x][targetY][layer] = block;
                }
            }
        }

        //每层天然陆地的实际地面高度（含贴在岸边的岩块），后面用它做海岸台阶
        int[][] floorByLayer = new int[4][width];
        for (int layer = 0; layer < 4; layer++) {
            for (int x = 0; x < width; x++) {
                if (!land[x]) {
                    floorByLayer[layer][x] = -1;
                    continue;
                }

                int yy = height - 1;
                while (yy >= 0 && map[x][yy][layer] == AIR) yy--;
                while (yy >= 0 && map[x][yy][layer] != AIR) yy--;
                int top = yy + 1;
                floorByLayer[layer][x] = top < height
                        ? top : (int) floorBase[x] + shifts[layer][x];
            }
        }

        //主层和两个背景层：岩浆海岸按每列4~6格往下落，不要直接断崖
        for (int layer = 0; layer <= 2; layer++) {
            addNetherCoastFloors(layer, land, floorByLayer[layer], lavaY, rand,
                    4, 6, 0, false, lavaY + 6);
        }

        //layer3：岩浆湖位置也补上地面，按每列2~4格下降，最多比岸边低8格
        addNetherCoastFloors(3, land, floorByLayer[3], lavaY, rand,
                2, 4, 8, true, Integer.MAX_VALUE);

        //layer0 错位后的地面和洞顶，后面的特征都按它来放
        int[] floor0 = new int[width];
        int[] ceil0 = new int[width];
        for (int x = 0; x < width; x++) {
            floor0[x] = land[x] ? (int) floorBase[x] + shift0[x] : height;
            ceil0[x] = (int) ceilBase[x] + shift0[x];

            if (floor0[x] < 0) floor0[x] = 0;
            if (floor0[x] > height) floor0[x] = height;
            if (ceil0[x] < 0) ceil0[x] = 0;
            if (ceil0[x] >= height) ceil0[x] = height - 1;
            surfaceHig[x] = floor0[x];
        }

        report(progress, 48, "正在埋下界矿石...");

        //石英多，金矿少；不做古旧残骸
        int quartzBlobs = Math.max(8, width / 7);
        for (int i = 0; i < quartzBlobs; i++) {
            placeNetherOre(QUARTZ, rand, 3 + rand.nextInt(4), 3);
        }

        int goldBlobs = Math.max(3, width / 22);
        for (int i = 0; i < goldBlobs; i++) {
            placeNetherOre(NETHER_GOLD_ORE, rand, 2 + rand.nextInt(3), 2);
        }

        //岩浆海：游戏坐标 96 以下，主层里的空气全部填成岩浆源
        report(progress, 58, "正在倒岩浆海...");
        for (int x = 0; x < width; x++) {
            for (int y = lavaY; y < height; y++) {
                if (map[x][y][0] == AIR) {
                    map[x][y][0] = LAVA;
                    waterLevel[x][y][0] = 0;
                }
            }
        }

        report(progress, 68, "正在铺下界地表...");

        //下界荒地的地表细节：岩浆块、火、萤石，以及岩浆海边的灵魂沙和沙砾
        for (int x = 0; x < width; x++) {
            int f = floor0[x];
            boolean ground = land[x] && f > bedrockTop + 2 && f < bedrockBottom - 2
                    && map[x][f][0] == NETHERRACK;

            if (ground) {
                int mcSurface = height - 1 - f;

                //灵魂沙：下界荒地岩浆海边的四格深表层
                if (mcSurface >= 30 && mcSurface <= 35
                        && Noise.fbm1D(x * 0.060, seed + 700, 2) > 0.50) {
                    for (int k = 0; k < 4 && f + k < height; k++) {
                        if (map[x][f + k][0] == NETHERRACK) {
                            map[x][f + k][0] = SOUL_SAND;
                        }
                    }
                } else if (mcSurface >= 32 && mcSurface <= 34
                        && Noise.fbm1D(x * 0.070, seed + 701, 2) > 0.56) {
                    //沙砾：荒地岩浆海边的一格薄层
                    map[x][f][0] = GRAVEL;
                }

                //岩浆块成片铺在地面
                if (map[x][f][0] == NETHERRACK) {
                    double magmaNoise = Noise.fbm2D(x * 0.055, f * 0.085, seed + 602, 2);
                    if (magmaNoise > 0.64) map[x][f][0] = MAGMA_BLOCK;
                }

                //随机点火：下界岩上火，灵魂沙/灵魂土上直接长灵魂火
                int fireBase = map[x][f][0];
                if (f > 1 && map[x][f - 1][0] == AIR
                        && (fireBase == NETHERRACK || fireBase == SOUL_SAND
                        || fireBase == SOUL_SOIL)) {
                    double fireChance = (fireBase == SOUL_SAND || fireBase == SOUL_SOIL)
                            ? 0.060 : 0.030;
                    if (rand.nextDouble() < fireChance) {
                        map[x][f - 1][0] = fireForSupport(fireBase);
                    }
                }
            }

            //洞顶挂萤石
            if (rand.nextDouble() < 0.050) {
                int gy = ceil0[x];
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy <= 2; dy++) {
                        int xx = x + dx;
                        int yy = gy + dy;
                        if (xx < 0 || xx >= width || yy < 0 || yy >= height) continue;
                        if (map[xx][yy][0] == AIR || map[xx][yy][0] == NETHERRACK) {
                            if (rand.nextDouble() < 0.75) map[xx][yy][0] = GLOWSTONE;
                        }
                    }
                }
            }
        }

        //下界岩内部的隐藏岩浆袋
        int lavaPockets = Math.max(6, width / 55);
        for (int i = 0; i < lavaPockets; i++) {
            int x = rand.nextInt(width);
            int y = bedrockTop + 8 + rand.nextInt(Math.max(1, height - bedrockTop - 20));

            for (int k = 0; k < 2 + rand.nextInt(3); k++) {
                int xx = x + rand.nextInt(3) - 1;
                int yy = y + rand.nextInt(3) - 1;
                if (xx < 0 || xx >= width || yy < 0 || yy >= height) continue;
                if (map[xx][yy][0] == NETHERRACK) {
                    map[xx][yy][0] = LAVA;
                    waterLevel[xx][yy][0] = 0;
                }
            }
        }

        report(progress, 82, "正在准备出生点...");

        //出生点：优先找离中心最近的天然陆地，没有才搭一小块平台
        int spawnX = -1;
        int center = width / 2;
        for (int d = 0; d <= width / 2 && spawnX < 0; d++) {
            for (int side = 0; side < 2; side++) {
                int x = side == 0 ? center - d : center + d;
                if (x < 0 || x >= width) continue;

                int f = floor0[x];
                if (x > 0 && x + 1 < width && land[x - 1] && land[x + 1]
                        && f < lavaY - 2 && f > bedrockTop + 8
                        && map[x][f][0] == NETHERRACK
                        && map[x][f - 1][0] == AIR) {
                    spawnX = x;
                    break;
                }
            }
        }

        boolean naturalLand = spawnX >= 0;
        int spawnY;
        if (naturalLand) {
            spawnY = floor0[spawnX];
            netherSpawnX = spawnX;
        } else {
            spawnX = center;
            spawnY = lavaY - 8;
            netherSpawnX = spawnX;
        }

        spawnY = Math.max(spawnY, bedrockTop + 8);

        if (naturalLand) {
            //天然陆地：清一小块头顶，留个能站人的地方
            for (int x = Math.max(0, spawnX - 2); x <= Math.min(width - 1, spawnX + 2); x++) {
                for (int y = Math.max(0, spawnY - 4); y < spawnY; y++) {
                    map[x][y][0] = AIR;
                }
                map[x][spawnY][0] = NETHERRACK;
                surfaceHig[x] = spawnY;
            }
        } else {
            for (int x = Math.max(0, spawnX - 4); x <= Math.min(width - 1, spawnX + 4); x++) {
                for (int y = Math.max(0, spawnY - 5); y < spawnY; y++) {
                    map[x][y][0] = AIR;
                }
                for (int y = spawnY; y <= spawnY + 3 && y < height; y++) {
                    map[x][y][0] = NETHERRACK;
                }
                surfaceHig[x] = spawnY;
            }
        }

        report(progress, 90, "正在搭下界堡垒...");
        generateNetherFortress(width, height, spawnX, spawnY, rand);

        //顶部和底部基岩补在主层和两个背景层；layer3 保留自己的错位地形
        for (int x = 0; x < width; x++) {
            for (int layer = 0; layer <= 2; layer++) {
                for (int y = 0; y <= bedrockTop; y++) {
                    map[x][y][layer] = BEDROCK;
                }
                for (int y = bedrockBottom; y < height; y++) {
                    map[x][y][layer] = BEDROCK;
                }
            }
        }

        report(progress, 100, "下界地形生成完成");
    }

    //岩浆海岸的台阶：靠近陆地的无陆地区域，按列往下落。
    //fillWholeLake=true 时整片湖都补地面（layer3 用），否则只补到接近岩浆面的岸边。
    private void addNetherCoastFloors(int layer, boolean[] land, int[] landFloor,
                                      int lavaY, Random rand, int stepMin, int stepMax,
                                      int maxDrop, boolean fillWholeLake, int maxFillY) {
        int width = map.length;
        int x = 0;

        while (x < width) {
            if (land[x]) {
                x++;
                continue;
            }

            int a = x;
            while (x < width && !land[x]) x++;
            int b = x - 1;
            int leftShore = (a > 0 && land[a - 1]) ? a - 1 : -1;
            int rightShore = (b + 1 < width && land[b + 1]) ? b + 1 : -1;
            int n = b - a + 1;
            int[] target = new int[n];
            java.util.Arrays.fill(target, Integer.MAX_VALUE);

            if (leftShore >= 0) {
                int f = landFloor[leftShore];
                int cap = maxDrop > 0 ? landFloor[leftShore] + maxDrop : Integer.MAX_VALUE;
                for (int xx = a; xx <= b; xx++) {
                    f += stepMin + rand.nextInt(stepMax - stepMin + 1);
                    if (maxDrop > 0 && f > cap) f = cap;
                    target[xx - a] = Math.min(target[xx - a], f);
                }
            }

            if (rightShore >= 0) {
                int f = landFloor[rightShore];
                int cap = maxDrop > 0 ? landFloor[rightShore] + maxDrop : Integer.MAX_VALUE;
                for (int xx = b; xx >= a; xx--) {
                    f += stepMin + rand.nextInt(stepMax - stepMin + 1);
                    if (maxDrop > 0 && f > cap) f = cap;
                    target[xx - a] = Math.min(target[xx - a], f);
                }
            }

            if (leftShore < 0 && rightShore < 0) {
                if (!fillWholeLake) continue;
                for (int xx = a; xx <= b; xx++) {
                    target[xx - a] = lavaY + (maxDrop > 0 ? maxDrop : 8);
                }
            }

            for (int xx = a; xx <= b; xx++) {
                int f = target[xx - a];
                if (f == Integer.MAX_VALUE) continue;
                if (!fillWholeLake && f > maxFillY) continue;
                fillNetherFloor(xx, layer, f);
            }
        }
    }

    private void fillNetherFloor(int x, int layer, int top) {
        int height = map[0].length;
        if (top < 0) top = 0;
        if (top >= height) return;

        //从目标高度一直铺到底，把湖底原有的浮空碎块也压成平缓的湖床
        for (int y = top; y < height; y++) {
            map[x][y][layer] = NETHERRACK;
        }

        //湖床上方如果粘着原来的浮空岩块，削到第一格空气为止，避免岸边高度乱跳
        for (int y = top - 1; y >= 0 && map[x][y][layer] != AIR; y--) {
            map[x][y][layer] = AIR;
        }
    }

    //下界堡垒：起点在出生点上方，只向左右长；斜桥、转弯、楼梯和疣房都先不做
    private void generateNetherFortress(int width, int height, int spawnX, int spawnY, Random rand) {
        int deckY = spawnY - 8;
        if (deckY < 12) deckY = 12;
        if (deckY > height - 14) deckY = height - 14;

        int leftBridge = 2 + rand.nextInt(3);
        int leftCorridor = 1 + rand.nextInt(3);
        int rightBridge = 2 + rand.nextInt(3);
        int rightCorridor = 1 + rand.nextInt(3);

        //中心段两侧各接一段直桥，再往里分别是内部走廊，最后是刷怪笼平台
        int leftBridgeStart = spawnX - 3 - leftBridge * 5 + 1;
        int leftCorridorStart = leftBridgeStart - leftCorridor * 5;
        int leftSpawnerStart = leftCorridorStart - 7;

        int rightBridgeStart = spawnX + 3;
        int rightCorridorStart = rightBridgeStart + rightBridge * 5;
        int rightSpawnerStart = rightCorridorStart + rightCorridor * 5;

        netherFortressMinX = leftSpawnerStart;
        netherFortressMaxX = rightSpawnerStart + 6;
        netherFortressDeckY = deckY;

        buildFortressBridgeSegment(spawnX - 2, 5, deckY);

        boolean[] leftChests = fortressChestPlan(leftCorridor, rand);
        for (int i = 0; i < leftCorridor; i++) {
            buildFortressCorridorSegment(leftCorridorStart + i * 5, 5, deckY,
                    leftChests[i], rand);
        }
        for (int i = 0; i < leftBridge; i++) {
            buildFortressBridgeSegment(leftBridgeStart + i * 5, 5, deckY);
        }
        buildFortressSpawnerArea(leftSpawnerStart, 7, deckY);

        for (int i = 0; i < rightBridge; i++) {
            buildFortressBridgeSegment(rightBridgeStart + i * 5, 5, deckY);
        }
        boolean[] rightChests = fortressChestPlan(rightCorridor, rand);
        for (int i = 0; i < rightCorridor; i++) {
            buildFortressCorridorSegment(rightCorridorStart + i * 5, 5, deckY,
                    rightChests[i], rand);
        }
        buildFortressSpawnerArea(rightSpawnerStart, 7, deckY);
    }

    private boolean[] fortressChestPlan(int segments, Random rand) {
        boolean[] plan = new boolean[segments];
        boolean any = false;

        for (int i = 0; i < segments; i++) {
            plan[i] = rand.nextDouble() < 0.34;
            any |= plan[i];
        }
        if (!any) plan[rand.nextInt(segments)] = true;
        return plan;
    }

    //外部直桥：0层地面，4层和第1层围栏；桥墩只放第1层
    private void buildFortressBridgeSegment(int startX, int length, int deckY) {
        int width = map.length;
        int height = map[0].length;

        for (int x = startX; x < startX + length; x++) {
            if (x < 0 || x >= width) continue;

            if (deckY >= 0 && deckY < height) map[x][deckY][0] = NETHER_BRICKS;

            for (int y = deckY - 1; y >= deckY - 4; y--) {
                if (y < 0 || y >= height) continue;
                map[x][y][0] = AIR;
                map[x][y][OUTER_LAYER] = AIR;
                map[x][y][1] = AIR;
            }

            int fenceY = deckY - 1;
            if (fenceY >= 0 && fenceY < height) {
                map[x][fenceY][OUTER_LAYER] = NETHER_BRICK_FENCE;
                map[x][fenceY][1] = NETHER_BRICK_FENCE;
            }
        }

        placeFortressPier(startX + length / 2, deckY);
    }

    //内部小走廊：有天花板；4层和第1层是墙，墙上留窗格放围栏；宝箱放0层走廊地面
    private void buildFortressCorridorSegment(int startX, int length, int deckY,
                                              boolean chest, Random rand) {
        int width = map.length;
        int height = map[0].length;

        for (int x = startX; x < startX + length; x++) {
            if (x < 0 || x >= width) continue;

            if (deckY >= 0 && deckY < height) {
                map[x][deckY][0] = NETHER_BRICKS;
                //内部地面也加一层，宝箱放在这层
                map[x][deckY][1] = NETHER_BRICKS;
            }
            if (deckY - 5 >= 0 && deckY - 5 < height) {
                map[x][deckY - 5][0] = NETHER_BRICKS;
            }

            for (int y = deckY - 1; y >= deckY - 4; y--) {
                if (y < 0 || y >= height) continue;
                map[x][y][0] = AIR;
                map[x][y][1] = AIR;
                //内墙在第二层，外墙(覆盖层)在第四层
                map[x][y][2] = NETHER_BRICKS;
                map[x][y][OUTER_LAYER] = NETHER_BRICKS;
            }
        }

        int windowX = startX + 2;
        if (windowX >= 0 && windowX < width) {
            int windowY = deckY - 2;
            if (windowY >= 0 && windowY < height) {
                map[windowX][windowY][2] = NETHER_BRICK_FENCE;
                map[windowX][windowY][OUTER_LAYER] = NETHER_BRICK_FENCE;
            }
        }

        if (chest) {
            int chestX = startX + 2;
            int chestY = deckY - 1;
            if (chestX >= 0 && chestX < width && chestY >= 0 && chestY < height) {
                map[chestX][chestY][1] = CHEST;
                if (fortressChests == null) fortressChests = new java.util.HashSet<>();
                fortressChests.add(fortressChestKey(chestX, chestY));
                //正面墙保持完整，玩家走进来、覆盖层变透明后才能看到箱子
            }
        }

        placeFortressPier(startX + 2, deckY);
    }

    //刷怪笼平台：平台和刷怪笼在1层，围栏在2层，不占0层
    private void buildFortressSpawnerArea(int startX, int length, int deckY) {
        int width = map.length;
        int height = map[0].length;

        for (int x = startX; x < startX + length; x++) {
            if (x < 0 || x >= width) continue;

            for (int y = deckY; y >= deckY - 4; y--) {
                if (y < 0 || y >= height) continue;
                map[x][y][0] = AIR;
                map[x][y][OUTER_LAYER] = AIR;
                if (y < deckY) {
                    map[x][y][1] = AIR;
                    map[x][y][2] = AIR;
                }
            }

            if (deckY >= 0 && deckY < height) {
                //0层给玩家走，1层保留平台和刷怪笼
                map[x][deckY][0] = NETHER_BRICKS;
                map[x][deckY][1] = NETHER_BRICKS;
            }
            int fenceY = deckY - 1;
            if (fenceY >= 0 && fenceY < height) {
                map[x][fenceY][1] = AIR;
                map[x][fenceY][2] = NETHER_BRICK_FENCE;
                //覆盖层也补一圈栏杆
                map[x][fenceY][OUTER_LAYER] = NETHER_BRICK_FENCE;
            }
        }

        int center = startX + length / 2;
        int spawnerY = deckY - 1;
        if (center >= 0 && center < width && spawnerY >= 0 && spawnerY < height) {
            map[center][spawnerY][1] = SPAWNER;
        }

        placeFortressPier(center, deckY);
    }

    //支撑桥墩、走廊和刷怪笼平台都只落在第1层，不挡0层玩家
    private void placeFortressPier(int x, int deckY) {
        int width = map.length;
        int height = map[0].length;
        if (x < 0 || x >= width) return;

        int ground = deckY + 1;
        while (ground < height) {
            int block = map[x][ground][0];
            if (block != AIR && block != LAVA && block != WATER
                    && block != FIRE && block != SOUL_FIRE) {
                break;
            }
            ground++;
        }
        if (ground >= height) ground = height - 1;

        for (int y = deckY + 1; y <= ground && y < height; y++) {
            map[x][y][1] = NETHER_BRICKS;
        }
    }

    //下界矿石团：只替换下界岩
    private void placeNetherOre(int ore, Random rand, int size, int maxLayer) {
        int width = map.length;
        int height = map[0].length;

        int cx = rand.nextInt(width);
        int cy = 12 + rand.nextInt(Math.max(1, height - 24));
        int layer = rand.nextInt(Math.max(1, maxLayer));

        for (int i = 0; i < size; i++) {
            int x = cx + rand.nextInt(5) - 2;
            int y = cy + rand.nextInt(5) - 2;

            if (x < 0 || x >= width || y < 0 || y >= height) continue;
            if (map[x][y][layer] == NETHERRACK) map[x][y][layer] = ore;
        }
    }

    private static void report(BiConsumer<Integer, String> progress, int percent, String message) {
        if (progress != null) progress.accept(percent, message);
    }

    //旧存档只有四层，读进来的时候在最外边补一层空的
    public void ensureLayerCount() {
        if (map == null || map.length == 0 || map[0].length == 0) return;
        int have = map[0][0].length;
        if (have == LAYER_COUNT) return;

        int[][][] newMap = new int[map.length][map[0].length][LAYER_COUNT];
        int[][][] newWater = new int[waterLevel.length][waterLevel[0].length][LAYER_COUNT];

        int copy = Math.min(have, LAYER_COUNT);
        for (int x = 0; x < map.length; x++) {
            for (int y = 0; y < map[0].length; y++) {
                for (int l = 0; l < copy; l++) {
                    newMap[x][y][l] = map[x][y][l];
                    newWater[x][y][l] = waterLevel[x][y][l];
                }
            }
        }

        map = newMap;
        waterLevel = newWater;
        lightDirty = true;
    }

    //把深处的石头换成深层板岩，交界线跟着随机游走，有点起伏
    private void layDeepslate(Random rand) {
        int height = map[0].length;

        deepslateTop = new int[map.length];

        double current = height / 2.0;

        for (int x = 0; x < map.length; x++) {
            current += rand.nextInt(3) - 1;

            //夹住：太浅不像深层，太深就没了
            double min = surfaceHig[x] + 18;
            double max = height - 8;

            if (current < min) current = min;
            if (current > max) current = max;

            int top = (int) current;
            deepslateTop[x] = top;

            //四个层一起换，不然背景还是石头色，看着对不上
            for (int y = top; y < height; y++) {
                for (int layer = 0; layer < LAYER_COUNT; layer++) {
                    if (map[x][y][layer] == STONE) {
                        map[x][y][layer] = DEEPSLATE;
                    }
                }
            }
        }
    }

    //某一行是不是在深层板岩里
    private boolean isDeep(int x, int y) {
        return deepslateTop != null && x >= 0 && x < map.length && y >= deepslateTop[x];
    }

    //作物被外因毁掉，记下坐标、种类和阶段，交给外面掉落
    private void destroyCrop(int x, int y, int layer) {
        long key = leafKey(x, y, layer);
        int stage = cropStage.getOrDefault(key, 0);
        int cropType = map[x][y][layer];

        map[x][y][layer] = AIR;
        cropStage.remove(key);

        washedItems.add(new int[]{x, y, cropType, stage});
    }

    //骨粉催作物：一次推进两到四阶
    public boolean boneMealCrop(int x, int y, int layer, java.util.Random rand) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return false;
        if (!isCropBlock(map[x][y][layer])) return false;

        long key = leafKey(x, y, layer);
        int stage = cropStage.getOrDefault(key, 0);

        //熟透了就别浪费骨粉了
        if (stage >= CROP_MAX_STAGE) return false;

        int grow = 2 + rand.nextInt(3);
        int next = Math.min(CROP_MAX_STAGE, stage + grow);

        cropStage.put(key, next);
        return true;
    }

    //种作物：记下阶段从零开始
    public void plantCrop(int x, int y, int layer, int cropType) {
        map[x][y][layer] = cropType;
        cropStage.put(leafKey(x, y, layer), 0);
    }

    //小麦、胡萝卜、马铃薯都是作物
    public static boolean isCropBlock(int block) {
        return block == WHEAT || block == CARROT_CROP || block == POTATO_CROP;
    }

    //这几种是草和蕨
    private static boolean isPlantBlock(int block) {
        return block == SHORT_GRASS || block == TALL_GRASS
                || block == FERN || block == LARGE_FERN;
    }

    //这几种是花
    private static boolean isFlowerBlock(int block) {
        return block >= DANDELION && block <= LILY_OF_THE_VALLEY;
    }

    //这些方块没占满一整格，不该算把下面的草块压死
    private static boolean isIncompleteCover(int block) {
        if (block == AIR || block == WATER || block == LAVA) return true;
        if (block == TORCH || block == FIRE || block == SOUL_FIRE || block == NETHER_PORTAL) return true;
        if (block == SAPLING_BLOCK || block == BIRCH_SAPLING_BLOCK) return true;
        if (isCropBlock(block) || isPlantBlock(block) || isFlowerBlock(block)) return true;
        return isTrapdoorBlock(block);
    }

    //草和蕨底下没土了就清掉，挖湖之后要跑一遍
    private void fixFloatingPlants() {
        int height = map[0].length;

        for (int x = 0; x < map.length; x++) {
            for (int y = 0; y < height; y++) {
                for (int layer = 0; layer < 3; layer++) {
                    int block = map[x][y][layer];

                    boolean plant = isPlantBlock(block) || isFlowerBlock(block);

                    if (!plant) continue;

                    if (y + 1 >= height) {
                        map[x][y][layer] = AIR;
                        continue;
                    }

                    int below = map[x][y + 1][layer];

                    if (below != GRASS_BLOCK && below != DIRT) {
                        map[x][y][layer] = AIR;
                    }
                }
            }
        }
    }

    //随机挑一株草或花：花占四分之一
    private int randomPlant(java.util.Random rand) {
        if (rand.nextDouble() < 0.25) {
            return DANDELION + rand.nextInt(LILY_OF_THE_VALLEY - DANDELION + 1);
        }

        double pick = rand.nextDouble() * 15;

        if (pick < 8) return SHORT_GRASS;
        if (pick < 10) return TALL_GRASS;
        if (pick < 14) return FERN;

        return LARGE_FERN;
    }

    //骨粉撒在土或草上：三层半径三格内八成的机会长出花草
    public boolean boneMealGround(int x, int y, int layer, java.util.Random rand) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return false;

        int here = map[x][y][layer];

        if (here != GRASS_BLOCK && here != DIRT) return false;

        //被方块压住的土不长东西
        if (y > 0 && map[x][y - 1][layer] != AIR) return false;

        int height = map[0].length;
        int radius = 3;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                int nx = x + dx;
                int ny = y + dy;

                if (nx < 0 || ny < 0 || nx >= map.length || ny >= height) continue;

                for (int l : PLAYABLE_LAYERS) {
                    int ground = map[nx][ny][l];

                    if (ground != GRASS_BLOCK && ground != DIRT) continue;
                    if (ny <= 0 || map[nx][ny - 1][l] != AIR) continue;

                    if (rand.nextDouble() >= 0.8) continue;

                    map[nx][ny - 1][l] = randomPlant(rand);
                }
            }
        }

        return true;
    }

    //草方块上撒草和蕨，十五成里八草二高草四蕨一高蕨
    private void generatePlants(java.util.Random rand) {
        for (int x = 0; x < map.length; x++) {
            int h = surfaceHig[x];

            if (h <= 1 || h >= map[0].length) continue;

            //三层都撒，概率一样
            for (int layer = 0; layer < 3; layer++) {
                int ground = map[x][h][layer];

                //前层只认草方块，背景层草还没长过来，土也认
                boolean soil = ground == GRASS_BLOCK
                        || (layer > 0 && ground == DIRT);

                if (!soil) continue;
                if (map[x][h - 1][layer] != AIR) continue;

                if (rand.nextDouble() >= 0.12) continue;

                map[x][h - 1][layer] = randomPlant(rand);
            }
        }
    }

    //矿洞底部会积岩浆，越深越多
    private void generateLava(java.util.Random rand) {
        int height = map[0].length;

        for (int x = 0; x < map.length; x++) {
            int surface = surfaceHig[x];

            for (int y = surface + 20; y < height - 1; y++) {
                if (map[x][y][0] != AIR) continue;

                //底下得是实心的，才有“积在坑底”的样子
                if (map[x][y + 1][0] == AIR) continue;

                int depth = y - surface;

                //越深越容易碰到，浅处基本没有；概率压低，但一出就是一大片
                double chance = 0.01;
                if (depth > 45) chance = 0.035;

                if (rand.nextDouble() >= chance) continue;

                //铺得长一些，三到十二格
                int len = 3 + rand.nextInt(10);

                for (int i = 0; i < len && x + i < map.length; i++) {
                    if (map[x + i][y][0] != AIR) break;
                    if (map[x + i][y + 1][0] == AIR) break;

                    map[x + i][y][0] = LAVA;
                }
            }
        }
    }

    //=====矿脉生成=====
    //按原版的思路：每个 16 列为一段，每种矿按配置做几次尝试，每次生成一个紧凑矿团。
    //这是 2.5D 世界，矿团随机落在前/中/后三层，保持 50% / 40% / 10% 的层次感。
    private static final int ORE_SEGMENT_WIDTH = 16;

    private static final class OrePass {
        final int ore;
        final int attempts;
        final int size;
        final int minDepth;
        final int maxDepth;
        final boolean triangle;
        final double airDiscard;

        OrePass(int ore, int attempts, int size, int minDepth, int maxDepth,
                boolean triangle, double airDiscard) {
            this.ore = ore;
            this.attempts = attempts;
            this.size = size;
            this.minDepth = minDepth;
            this.maxDepth = maxDepth;
            this.triangle = triangle;
            this.airDiscard = airDiscard;
        }
    }

    //大小比原版 3D 略微缩一点，次数也按 2.5D 的可见面积调过
    private static final OrePass[] ORE_PASSES = {
            new OrePass(COAL_ORE, 12, 12, 8, 58, true, 0.5),

            new OrePass(COPPER_ORE, 10, 8, 18, 105, true, 0.0),

            new OrePass(IRON_ORE, 7, 5, 15, 95, false, 0.0),
            new OrePass(IRON_ORE, 7, 8, 35, 150, true, 0.0),

            new OrePass(GOLD_ORE, 4, 6, 70, 180, true, 0.5),

            new OrePass(DIAMOND_ORE, 2, 4, 100, 220, true, 0.5),
            new OrePass(DIAMOND_ORE, 1, 6, 120, 220, true, 0.7)
    };

    private void generateOres(Random rand) {
        int height = map[0].length;

        for (int startX = 0; startX < map.length; startX += ORE_SEGMENT_WIDTH) {
            int endX = Math.min(startX + ORE_SEGMENT_WIDTH, map.length);
            int segmentWidth = endX - startX;

            for (OrePass pass : ORE_PASSES) {
                for (int attempt = 0; attempt < pass.attempts; attempt++) {
                    int x = startX + rand.nextInt(segmentWidth);
                    int surface = surfaceHig[x];
                    int available = height - 1 - surface;

                    //这一列下面没有足够深度，就跳过这次
                    if (available < pass.minDepth) continue;

                    int hi = Math.min(pass.maxDepth, available);
                    int lo = Math.min(pass.minDepth, hi);
                    int depth = pass.triangle
                            ? triangleDepth(lo, hi, rand)
                            : lo + rand.nextInt(hi - lo + 1);

                    int y = surface + depth;
                    int layer = oreLayer(rand);

                    growOreBlob(x, y, pass, layer, rand);
                }
            }
        }
    }

    //三角分布：中间最密，两头最稀
    private int triangleDepth(int min, int max, Random rand) {
        if (min >= max) return min;

        double center = (min + max) / 2.0;
        double u = rand.nextDouble();
        double f = u < 0.5
                ? Math.sqrt(2 * u) - 1
                : 1 - Math.sqrt(2 * (1 - u));

        int depth = (int) Math.round(center + f * (f < 0 ? center - min : max - center));
        return Math.max(min, Math.min(max, depth));
    }

    //2.5D：三个深度层，越靠前越多
    private int oreLayer(Random rand) {
        double roll = rand.nextDouble();
        if (roll < 0.5) return 0;
        if (roll < 0.9) return 1;
        return 2;
    }

    //先长出一个紧凑的矿团形状，再只往石头/深板岩里放
    private void growOreBlob(int cx, int cy, OrePass pass, int layer, Random rand) {
        java.util.HashSet<Long> blob = new java.util.HashSet<>();
        java.util.ArrayList<Long> frontier = new java.util.ArrayList<>();

        long centerKey = orePointKey(cx, cy);
        blob.add(centerKey);
        addOreNeighbors(frontier, cx, cy);

        while (blob.size() < pass.size && !frontier.isEmpty()) {
            int index = rand.nextInt(frontier.size());
            long key = frontier.remove(index);

            if (!blob.add(key)) continue;

            int x = (int) (key >>> 32);
            int y = (int) key;
            addOreNeighbors(frontier, x, y);
        }

        for (long key : blob) {
            int x = (int) (key >>> 32);
            int y = (int) key;

            if (x < 0 || x >= map.length || y < 0 || y >= map[0].length) continue;

            int here = map[x][y][layer];
            if (here != STONE && here != DEEPSLATE) continue;

            //原版的空气暴露惩罚：靠近洞壁的矿按概率跳过
            if (pass.airDiscard > 0 && oreTouchesAir(x, y, layer)
                    && rand.nextDouble() < pass.airDiscard) continue;

            map[x][y][layer] = deepOre(pass.ore, isDeep(x, y));
        }
    }

    private long orePointKey(int x, int y) {
        return ((long) x << 32) | (y & 0xffffffffL);
    }

    private void addOreNeighbors(java.util.ArrayList<Long> frontier, int x, int y) {
        int width = map.length;
        int height = map[0].length;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;

                int nx = x + dx;
                int ny = y + dy;
                if (nx < 0 || nx >= width || ny < 0 || ny >= height) continue;

                frontier.add(orePointKey(nx, ny));
            }
        }
    }

    //同一层上下左右有空气就算暴露
    private boolean oreTouchesAir(int x, int y, int layer) {
        if (x > 0 && map[x - 1][y][layer] == AIR) return true;
        if (x + 1 < map.length && map[x + 1][y][layer] == AIR) return true;
        if (y > 0 && map[x][y - 1][layer] == AIR) return true;
        return y + 1 < map[0].length && map[x][y + 1][layer] == AIR;
    }

    //同一种矿在深层和浅层用不同的方块
    private int deepOre(int ore, boolean deep) {
        if (!deep) return ore;

        if (ore == COAL_ORE) return DEEPSLATE_COAL_ORE;
        if (ore == COPPER_ORE) return DEEPSLATE_COPPER_ORE;
        if (ore == IRON_ORE) return DEEPSLATE_IRON_ORE;
        if (ore == GOLD_ORE) return DEEPSLATE_GOLD_ORE;
        if (ore == DIAMOND_ORE) return DEEPSLATE_DIAMOND_ORE;

        return ore;
    }

        //越深越容易出洞，过了三十来格又开始变少，钟形曲线
    private double caveChance(int depth) {
        if (depth < 8) return 0;

        double peak = 32;
        double spread = 20;
        double d = (depth - peak) / spread;

        return 0.35 * Math.exp(-d * d);
    }

    //矿洞里偶尔有一小堆砂砾，7~8 个，铺在洞底
    private void generateGravelPatches(Random rand) {
        int mapH = map[0].length;

        for (int x = 8; x < map.length - 8; x++) {
            for (int y = 4; y < mapH - 4; y++) {
                //只找地下的洞底：这格是空气、下面是实心，而且在地表以下
                if (map[x][y][0] != AIR) continue;
                if (y <= surfaceHig[x] + 2) continue;
                if (map[x][y + 1][0] == AIR) continue;
                if (map[x][y + 1][0] == WATER || map[x][y + 1][0] == LAVA) continue;

                //很小的概率
                if (rand.nextDouble() >= 0.0012) continue;

                int total = 7 + rand.nextInt(2);
                int placed = 0;

                //顺着洞底往旁边铺几列，铺够就停
                for (int dx = 0; dx < 12 && placed < total; dx++) {
                    int xx = x + dx;
                    if (xx >= map.length) break;

                    for (int yy = y - 2; yy <= y + 2; yy++) {
                        if (yy <= surfaceHig[xx] + 2 || yy + 1 >= mapH) continue;
                        if (map[xx][yy][0] != AIR) continue;
                        if (map[xx][yy + 1][0] == AIR) continue;
                        if (map[xx][yy + 1][0] == WATER || map[xx][yy + 1][0] == LAVA) continue;

                        map[xx][yy][0] = GRAVEL;
                        placed++;
                        break;
                    }
                }
            }
        }
    }

    //从一点开始挖一条洞：够长、够高，偶尔把背景层也挖穿，做出纵深
    private void carveCave(int startX, int startY, Random rand) {
        int mapH = map[0].length;

        int x = startX;
        int y = startY;

        int length = 18 + rand.nextInt(26);        //洞长 18~43 格
        int dy = rand.nextBoolean() ? 1 : -1;
        int belly = 2 + rand.nextInt(2);           //洞高 2~3 格

        for (int i = 0; i < length; i++) {
            if (x < 0 || x >= map.length) break;

            for (int oy = 0; oy < belly; oy++) {
                digCave(x, y + oy, rand);

                //偶尔再往右扩一格，洞不会是一条细缝
                if (rand.nextDouble() < 0.3) {
                    digCave(x + 1, y + oy, rand);
                }
            }

            x++;

            if (rand.nextDouble() < 0.5) y += dy;
            if (rand.nextDouble() < 0.2) y += dy;

            //快到地表就往回走，别顶穿地面
            int cx = Math.min(Math.max(x, 0), map.length - 1);
            if (y <= surfaceHig[cx] + 2) dy = 1;

            //快挖到地图底也往回走
            if (y + belly >= mapH) dy = -1;
        }
    }

    //挖一格洞：不碰地表、不碰水，一部分连背景层一起挖掉
    private void digCave(int x, int y, Random rand) {
        if (x < 0 || x >= map.length || y < 0 || y >= map[0].length) return;
        if (y <= surfaceHig[x] + 1) return;
        if (map[x][y][0] == WATER) return;

        map[x][y][0] = AIR;

        if (rand.nextDouble() < 0.35 && map[x][y][1] != WATER) {
            map[x][y][1] = AIR;
        }
    }

        //在地形上挖一个湖：湖面平，岸边做成缓坡，每列最多差一格，走得上走得过
    private void generateLake(int centerX, int half, int maxDepth, Random rand) {
        int[] original = surfaceHig.clone();

        //宽度超过 16 格算大湖，湖底和岸边换成沙子
        boolean sandy = half * 2 + 1 > 16;
        int bedBlock = sandy ? SAND : DIRT;

        //水面取这片里最深的那一列：岸只会比水面高，绝不会低，水就漏不出去
        int surfaceY = original[centerX];
        for (int dx = -half - 2; dx <= half + 2; dx++) {
            int x = centerX + dx;
            if (x < 0 || x >= map.length) continue;

            surfaceY = Math.max(surfaceY, original[x]);
        }

        //1. 湖面这一片先挖到水面高度
        for (int dx = -half; dx <= half; dx++) {
            int x = centerX + dx;
            if (x < 0 || x >= map.length) continue;

            adjustColumnTop(x, surfaceY);
        }

        //2. 两岸做缓坡：从水面往上爬，一次一格，追上原地形就停
        int margin = Math.max(2, half / 2) + 8;

        for (int side = -1; side <= 1; side += 2) {
            int prev = surfaceY;

            for (int dx = half + 1; dx <= half + margin; dx++) {
                int x = centerX + side * dx;
                if (x < 0 || x >= map.length) break;

                int want = original[x];
                int h = (want < prev) ? Math.max(want, prev - 1) : Math.min(want, prev + 1);

                adjustColumnTop(x, h);
                prev = h;

                if (h == want) break;
            }
        }

        //3. 按抛物线往下灌水
        for (int dx = -half; dx <= half; dx++) {
            int x = centerX + dx;
            if (x < 0 || x >= map.length) continue;

            double ratio = (double) dx / half;
            int depth = (int) (maxDepth * (1 - ratio * ratio));
            int bottom = surfaceY + Math.max(depth, 1);

            for (int y = surfaceY; y < bottom && y < map[0].length; y++) {
                map[x][y][0] = WATER;
                map[x][y][1] = sandy ? SAND : DIRT;   //背景那层跟沙滩一样
                map[x][y][2] = DIRT;
                map[x][y][3] = AIR;

                waterLevel[x][y][0] = 0;
            }

            //湖底补土，免得底下本来空着
            for (int y = bottom; y < bottom + 2 && y < map[0].length; y++) {
                if (map[x][y][0] != AIR) continue;

                map[x][y][0] = DIRT;
                map[x][y][1] = DIRT;
                map[x][y][2] = DIRT;
            }

            //大湖：水底那层泥土换成沙子，碰到石头就停
            if (sandy) {
                for (int y = bottom; y < map[0].length; y++) {
                    if (map[x][y][0] == STONE) break;
                    if (map[x][y][0] != DIRT) break;

                    map[x][y][0] = SAND;
                }
            }

            surfaceHig[x] = surfaceY;
        }

        //4. 整片修草：露天的土变草，埋在下面的一律是土
        fixGrass(centerX - half - margin - 1, centerX + half + margin + 1);

        //5. 大湖的岸边铺沙：靠水的两格铺两层，到草地交界处收成一层
        if (sandy) {
            for (int dx = -half - 3; dx <= half + 3; dx++) {
                int x = centerX + dx;
                if (x < 0 || x >= map.length) continue;

                int away = Math.abs(dx) - half;
                if (away <= 0) continue;

                int top = topSolidY(x);
                if (top < 0) continue;

                //离水两格以内铺两层，再往外只有一层，和草地接得自然
                int layers = (away <= 2) ? 2 : 1;

                for (int i = 0; i < layers; i++) {
                    int y = top + i;
                    if (y >= map[0].length) break;

                    int block = map[x][y][0];
                    if (block != GRASS_BLOCK && block != DIRT) break;

                    map[x][y][0] = SAND;

                    //背景层跟着铺一层沙，再往后那层还是泥土
                    if (map[x][y][1] == DIRT) {
                        map[x][y][1] = SAND;
                    }
                }
            }
        }

        //6. 有沙滩的大湖有 35% 的几率整片换成砂砾：沙滩、湖底的沙子都换，各层都换
        if (sandy && rand.nextDouble() < 0.35) {
            for (int x = centerX - half - 3; x <= centerX + half + 3; x++) {
                if (x < 0 || x >= map.length) continue;

                for (int y = 0; y < map[0].length; y++) {
                    for (int layer = 0; layer < LAYER_COUNT; layer++) {
                        if (map[x][y][layer] == SAND) {
                            map[x][y][layer] = GRAVEL;
                        }
                    }
                }
            }
        }
    }

    //把一列的地表改到 target：往上就填土，往下就挖空，只动表层
    private void adjustColumnTop(int x, int target) {
        int h = surfaceHig[x];

        if (target == h) return;

        if (target > h) {
            //往下挖：地表到新地表之间挖空
            for (int y = h; y < target; y++) {
                map[x][y][0] = AIR;
                map[x][y][1] = AIR;
                map[x][y][2] = AIR;
                map[x][y][3] = AIR;
            }
        } else {
            //往上填：新地表到原地表之间堆土
            for (int y = target; y < h; y++) {
                map[x][y][0] = DIRT;
                map[x][y][1] = DIRT;
                map[x][y][2] = DIRT;
                map[x][y][3] = AIR;
            }
        }

        //新地表铺草
        map[x][target][0] = GRASS_BLOCK;
        map[x][target][1] = DIRT;
        map[x][target][2] = DIRT;
        map[x][target][3] = AIR;

        surfaceHig[x] = target;
    }

    //这一列最上面那格实心方块是第几行，没有就返回 -1
    private int topSolidY(int x) {
        for (int y = 0; y < map[0].length; y++) {
            if (map[x][y][0] != AIR) return y;
        }
        return -1;
    }

    //露天的土铺成草，埋在下面的草一律变土
    private void fixGrass(int fromX, int toX) {
        int height = map[0].length;

        for (int x = Math.max(0, fromX); x <= Math.min(map.length - 1, toX); x++) {
            int top = -1;

            for (int y = 0; y < height; y++) {
                if (map[x][y][0] == AIR) continue;

                top = y;
                break;
            }

            if (top < 0) continue;

            if (map[x][top][0] == DIRT) {
                map[x][top][0] = GRASS_BLOCK;
            }

            for (int y = top + 1; y < height; y++) {
                if (map[x][y][0] == GRASS_BLOCK) {
                    map[x][y][0] = DIRT;
                }
            }
        }
    }

        //这一格现在多亮，0 到 15
    public int getLight(int x, int y) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return 15;
        int level = light[x][y];
        //下界没有天光，最低亮度固定为 8 级；末地最低等级不抬，环境光 0.25 由渲染层兜底
        if (nether && level < NETHER_MIN_LIGHT) return NETHER_MIN_LIGHT;
        if (end && level < END_MIN_LIGHT) return END_MIN_LIGHT;
        return level;
    }

    //手里拿着会发光的东西，位置变了才重算
    public void setHeldLight(int x, int y, int level) {
        if (x == heldLightX && y == heldLightY && level == heldLightLevel) return;

        heldLightX = x;
        heldLightY = y;
        heldLightLevel = level;

        lightDirty = true;
    }

    //熔炉点着了、灭掉了，都从这里通知光照
    public void setFurnaceLit(int x, int y, boolean lit) {
        long key = ((long) x << 32) | (y & 0xffffffffL);

        if (lit) {
            if (litFurnaces.add(key)) lightDirty = true;
        } else {
            if (litFurnaces.remove(key)) lightDirty = true;
        }
    }

    //render 用：这个位置的熔炉是不是正在烧
    public boolean isFurnaceLit(int x, int y) {
        return litFurnaces.contains(((long) x << 32) | (y & 0xffffffffL));
    }

    //种下的树苗各长到第几步
    private final java.util.Map<Long, Integer> saplingGrowth = new java.util.HashMap<>();

    //抽中几次才长大
    private static final int SAPLING_STAGES = 5;

    //被水冲垮、掉的出来的东西，交给外面生成实体
    private final java.util.List<int[]> washedItems = new java.util.ArrayList<>();

    //取走这一轮冲下来的东西
    public java.util.List<int[]> takeWashedItems() {
        if (washedItems.isEmpty()) return washedItems;

        java.util.List<int[]> out = new java.util.ArrayList<>(washedItems);
        washedItems.clear();

        return out;
    }

    //小麦长到第几阶段了
    private final java.util.Map<Long, Integer> cropStage = new java.util.HashMap<>();

    //哪些活板门是打开的；所有活板门位置和上次是否由红石供电
    private java.util.Set<Long> openTrapdoors = new java.util.HashSet<>();
    private java.util.Set<Long> trapdoorPositions = new java.util.HashSet<>();
    private java.util.Set<Long> poweredTrapdoors = new java.util.HashSet<>();
    //哪些活板门放在格子的上半格
    private java.util.Set<Long> topTrapdoors = new java.util.HashSet<>();

    public static boolean isTrapdoorBlock(int blockType) {
        return blockType == OAK_TRAPDOOR || blockType == BIRCH_TRAPDOOR
                || blockType == IRON_TRAPDOOR;
    }

    private static void ensureTrapdoorSets(GameMap map) {
        if (map.openTrapdoors == null) map.openTrapdoors = new java.util.HashSet<>();
        if (map.trapdoorPositions == null) map.trapdoorPositions = new java.util.HashSet<>();
        if (map.poweredTrapdoors == null) map.poweredTrapdoors = new java.util.HashSet<>();
        if (map.topTrapdoors == null) map.topTrapdoors = new java.util.HashSet<>();
    }

    public java.util.Set<Long> getTrapdoorPositions() {
        ensureTrapdoorSets(this);
        return trapdoorPositions;
    }

    public boolean isTrapdoorPowered(int x, int y, int layer) {
        ensureTrapdoorSets(this);
        return poweredTrapdoors.contains(leafKey(x, y, layer));
    }

    public void setTrapdoorPowered(int x, int y, int layer, boolean powered) {
        ensureTrapdoorSets(this);
        long key = leafKey(x, y, layer);
        if (powered) poweredTrapdoors.add(key);
        else poweredTrapdoors.remove(key);
    }

    public void registerTrapdoor(int x, int y, int layer) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;
        if (!isTrapdoorBlock(map[x][y][layer])) return;
        ensureTrapdoorSets(this);
        trapdoorPositions.add(leafKey(x, y, layer));
    }

    public boolean isTrapdoorTop(int x, int y, int layer) {
        ensureTrapdoorSets(this);
        return topTrapdoors.contains(leafKey(x, y, layer));
    }

    public void setTrapdoorTop(int x, int y, int layer, boolean top) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;
        if (!isTrapdoorBlock(map[x][y][layer])) return;
        ensureTrapdoorSets(this);
        long key = leafKey(x, y, layer);
        if (top) topTrapdoors.add(key);
        else topTrapdoors.remove(key);
    }

    //读档后把老存档里的活板门也登记进来，红石才找得到它们
    public void registerExistingTrapdoors() {
        ensureTrapdoorSets(this);
        trapdoorPositions.clear();
        for (int x = 0; x < map.length; x++) {
            for (int y = 0; y < map[0].length; y++) {
                for (int layer = 0; layer < map[0][0].length; layer++) {
                    if (isTrapdoorBlock(map[x][y][layer])) {
                        trapdoorPositions.add(leafKey(x, y, layer));
                    }
                }
            }
        }
    }

    public boolean isTrapdoorOpen(int x, int y, int layer) {
        if (openTrapdoors == null || x < 0 || y < 0 || x >= map.length || y >= map[0].length) return false;
        return openTrapdoors.contains(leafKey(x, y, layer));
    }

    public void setTrapdoorOpen(int x, int y, int layer, boolean open) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;
        if (!isTrapdoorBlock(map[x][y][layer])) return;

        ensureTrapdoorSets(this);
        registerTrapdoor(x, y, layer);
        long key = leafKey(x, y, layer);

        if (open) openTrapdoors.add(key);
        else openTrapdoors.remove(key);
    }

    public void toggleTrapdoor(int x, int y, int layer) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;
        if (!isTrapdoorBlock(map[x][y][layer])) return;

        setTrapdoorOpen(x, y, layer, !isTrapdoorOpen(x, y, layer));
    }

    //===== 门、梯子、按钮、压力板、拉杆 =====
    public static final int REDSTONE_BACK = 0;
    public static final int REDSTONE_LEFT = 1;
    public static final int REDSTONE_RIGHT = 2;
    public static final int REDSTONE_DOWN = 3;

    private java.util.Set<Long> doorBases = new java.util.HashSet<>();
    private java.util.Set<Long> openDoors = new java.util.HashSet<>();
    private java.util.Set<Long> leftDoors = new java.util.HashSet<>();
    private java.util.Set<Long> leversOn = new java.util.HashSet<>();
    private java.util.Map<Long, Double> buttonTimers = new java.util.HashMap<>();
    private java.util.Map<Long, Double> plateTimers = new java.util.HashMap<>();
    private java.util.Set<Long> platePositions = new java.util.HashSet<>();
    private java.util.Map<Long, Integer> componentOrientation = new java.util.HashMap<>();

    private static long componentKey(int x, int y, int layer) {
        return ((long) x << 40) | ((long) y << 8) | layer;
    }

    private static void ensureDoorSets(GameMap map) {
        if (map == null) return;
        if (map.doorBases == null) map.doorBases = new java.util.HashSet<>();
        if (map.openDoors == null) map.openDoors = new java.util.HashSet<>();
        if (map.leftDoors == null) map.leftDoors = new java.util.HashSet<>();
        if (map.leversOn == null) map.leversOn = new java.util.HashSet<>();
        if (map.buttonTimers == null) map.buttonTimers = new java.util.HashMap<>();
        if (map.plateTimers == null) map.plateTimers = new java.util.HashMap<>();
        if (map.platePositions == null) map.platePositions = new java.util.HashSet<>();
        if (map.componentOrientation == null) map.componentOrientation = new java.util.HashMap<>();
    }

    public static int componentKeyX(long key) {
        return (int) (key >> 40);
    }

    public static int componentKeyY(long key) {
        return (int) ((key >> 8) & 0xFFFFFF);
    }

    public static int componentKeyLayer(long key) {
        return (int) (key & 0xFF);
    }

    public java.util.Set<Long> getDoorBases() {
        ensureDoorSets(this);
        return doorBases;
    }

    public java.util.Set<Long> getPlatePositions() {
        ensureDoorSets(this);
        return platePositions;
    }

    public void registerPlate(int x, int y, int layer) {
        ensureDoorSets(this);
        platePositions.add(componentKey(x, y, layer));
    }

    //门有上下两格，状态记在下面那一格
    public int doorBaseY(int x, int y, int layer) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length
                || layer < 0 || layer >= map[0][0].length) return y;
        int block = map[x][y][layer];
        if (!isDoorBlock(block)) return y;
        if (y + 1 < map[0].length && map[x][y + 1][layer] == block) return y + 1;
        return y;
    }

    public boolean isDoorOpen(int x, int y, int layer) {
        ensureDoorSets(this);
        int baseY = doorBaseY(x, y, layer);
        return openDoors.contains(componentKey(x, baseY, layer));
    }

    public void setDoorOpen(int x, int y, int layer, boolean open) {
        ensureDoorSets(this);
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length
                || layer < 0 || layer >= map[0][0].length) return;
        int baseY = doorBaseY(x, y, layer);
        if (!isDoorBlock(map[x][baseY][layer])) return;
        long key = componentKey(x, baseY, layer);
        doorBases.add(key);
        if (open) openDoors.add(key);
        else openDoors.remove(key);
    }

    public void toggleDoor(int x, int y, int layer) {
        if (!isDoorBlock(getBlock(x, y, layer))) return;
        setDoorOpen(x, y, layer, !isDoorOpen(x, y, layer));
    }

    public boolean isDoorFacingLeft(int x, int y, int layer) {
        ensureDoorSets(this);
        int baseY = doorBaseY(x, y, layer);
        return leftDoors.contains(componentKey(x, baseY, layer));
    }

    public void setDoorFacingLeft(int x, int y, int layer, boolean left) {
        ensureDoorSets(this);
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length
                || layer < 0 || layer >= map[0][0].length) return;
        int baseY = doorBaseY(x, y, layer);
        if (!isDoorBlock(map[x][baseY][layer])) return;
        long key = componentKey(x, baseY, layer);
        doorBases.add(key);
        if (left) leftDoors.add(key);
        else leftDoors.remove(key);
    }

    public void registerDoor(int x, int y, int layer, boolean left) {
        ensureDoorSets(this);
        long key = componentKey(x, y, layer);
        doorBases.add(key);
        openDoors.remove(key);
        if (left) leftDoors.add(key);
        else leftDoors.remove(key);
    }

    public boolean isLeverOn(int x, int y, int layer) {
        ensureDoorSets(this);
        return leversOn.contains(componentKey(x, y, layer));
    }

    public void setLeverOn(int x, int y, int layer, boolean on) {
        ensureDoorSets(this);
        long key = componentKey(x, y, layer);
        if (on) leversOn.add(key);
        else leversOn.remove(key);
    }

    public boolean isButtonDown(int x, int y, int layer) {
        ensureDoorSets(this);
        return buttonTimers.getOrDefault(componentKey(x, y, layer), 0.0) > 0;
    }

    public void pressButton(int x, int y, int layer, double delay) {
        ensureDoorSets(this);
        buttonTimers.put(componentKey(x, y, layer), Math.max(delay, 0.01));
    }

    public boolean isPlateDown(int x, int y, int layer) {
        ensureDoorSets(this);
        return plateTimers.getOrDefault(componentKey(x, y, layer), 0.0) > 0;
    }

    public void touchPlate(int x, int y, int layer, double delay) {
        ensureDoorSets(this);
        plateTimers.put(componentKey(x, y, layer), Math.max(delay, 0.01));
    }

    public int componentOrientation(int x, int y, int layer) {
        ensureDoorSets(this);
        return componentOrientation.getOrDefault(componentKey(x, y, layer), REDSTONE_BACK);
    }

    public void setComponentOrientation(int x, int y, int layer, int orientation) {
        ensureDoorSets(this);
        componentOrientation.put(componentKey(x, y, layer), orientation);
    }

    //按钮和拉杆的位置，红石引燃 TNT 时也从这些位置找
    public java.util.Set<Long> getButtonLeverPositions() {
        ensureDoorSets(this);
        return componentOrientation.keySet();
    }

    public void tickRedstoneTimers(double seconds) {
        ensureDoorSets(this);
        java.util.Iterator<java.util.Map.Entry<Long, Double>> it = buttonTimers.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<Long, Double> e = it.next();
            double left = e.getValue() - seconds;
            if (left <= 0) it.remove();
            else e.setValue(left);
        }
        it = plateTimers.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<Long, Double> e = it.next();
            double left = e.getValue() - seconds;
            if (left <= 0) it.remove();
            else e.setValue(left);
        }
    }

    public boolean isPowerSourceActive(int x, int y, int layer) {
        ensureDoorSets(this);
        int block = getBlock(x, y, layer);
        if (isButtonBlock(block)) return isButtonDown(x, y, layer);
        if (block == LEVER) return isLeverOn(x, y, layer);
        if (isPressurePlateBlock(block)) return isPlateDown(x, y, layer);
        return false;
    }

    private void clearComponentState(int x, int y, int layer, int oldBlock) {
        ensureDoorSets(this);
        long key = componentKey(x, y, layer);
        openDoors.remove(key);
        leftDoors.remove(key);
        leversOn.remove(key);
        buttonTimers.remove(key);
        plateTimers.remove(key);
        componentOrientation.remove(key);
        doorBases.remove(key);
        if (isPressurePlateBlock(oldBlock)) platePositions.remove(key);
        if (isDoorBlock(oldBlock)) {
            int baseY = y;
            if (y + 1 < map[0].length && getBlock(x, y + 1, layer) == oldBlock) baseY = y + 1;
            long baseKey = componentKey(x, baseY, layer);
            doorBases.remove(baseKey);
            openDoors.remove(baseKey);
            leftDoors.remove(baseKey);
        }
    }

    //楼梯默认朝右，放的时候玩家朝左就翻成朝左
    private java.util.Set<Long> flippedStairs = new java.util.HashSet<>();
    private java.util.Set<Long> invertedStairs = new java.util.HashSet<>();

    public boolean isStairsInverted(int x, int y, int layer) {
        if (invertedStairs == null || x < 0 || y < 0
                || x >= map.length || y >= map[0].length) return false;
        return invertedStairs.contains(leafKey(x, y, layer));
    }

    public void setStairsInverted(int x, int y, int layer, boolean inverted) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;
        if (!isStairsBlock(map[x][y][layer])) return;

        if (invertedStairs == null) invertedStairs = new java.util.HashSet<>();
        long key = leafKey(x, y, layer);

        if (inverted) invertedStairs.add(key);
        else invertedStairs.remove(key);
    }

    public boolean isStairsFlipped(int x, int y, int layer) {
        if (flippedStairs == null || x < 0 || y < 0
                || x >= map.length || y >= map[0].length) return false;
        return flippedStairs.contains(leafKey(x, y, layer));
    }

    public void setStairsFlipped(int x, int y, int layer, boolean flipped) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;
        if (!isStairsBlock(map[x][y][layer])) return;

        if (flippedStairs == null) flippedStairs = new java.util.HashSet<>();
        long key = leafKey(x, y, layer);

        if (flipped) flippedStairs.add(key);
        else flippedStairs.remove(key);
    }

    //一共八个阶段，七就是熟了
    private static final int CROP_MAX_STAGE = 7;

    //给渲染用
    public int getCropStage(int x, int y, int layer) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return 0;

        return cropStage.getOrDefault(leafKey(x, y, layer), 0);
    }

    //这一轮枯萎掉的树叶，交给外面去处理掉落
    private final java.util.List<int[]> decayedLeaves = new java.util.ArrayList<>();

    //取走并清空这一轮的枯萎记录
    public java.util.List<int[]> takeDecayedLeaves() {
        if (decayedLeaves.isEmpty()) return decayedLeaves;

        java.util.List<int[]> out = new java.util.ArrayList<>(decayedLeaves);
        decayedLeaves.clear();

        return out;
    }

    //玩家走远了，光照窗口也要跟着挪
    //天空光照强度，白天 15，夜里调低
    private int skyLight = 15;

    public int getSkyLight() {
        return skyLight;
    }

    public void setSkyLight(int level) {
        if (level < 0) level = 0;
        if (level > 15) level = 15;

        if (level != skyLight) {
            skyLight = level;
            markLightDirty();
        }
    }

    public void markLightDirty() {
        lightDirty = true;
    }

    //光照只算玩家周围这一圈，视野外的黑了也看不见
    private static final int LIGHT_RADIUS = 56;

    //光脏了就重算一次，玩家挖放方块之后才触发
    public void refreshLightIfDirty(int centerX, int centerY) {
        if (!lightDirty) return;

        lightDirty = false;
        computeLight(centerX, centerY, LIGHT_RADIUS);
    }

    //光是不是挡住：空气和火把透，水叶子和方块挡一部分
    private boolean blocksLight(int blockType) {
        return blockType != AIR && blockType != TORCH && blockType != FIRE && blockType != SOUL_FIRE;
    }

    //每格透光要扣多少，水扣得多一点
    private int lightCost(int blockType) {
        if (blockType == WATER) return 3;
        if (blockType == LEAVES) return 2;

        return 1;
    }

    //全图重算一次光照：天空光从露天的地方灌下来，火把再各自往外照
    private void computeLight(int centerX, int centerY, int radius) {
        int height = map[0].length;

        int fromX = Math.max(0, centerX - radius);
        int toX = Math.min(map.length - 1, centerX + radius);
        int fromY = Math.max(0, centerY - radius);
        int toY = Math.min(height - 1, centerY + radius);

        //只清这一块，外面的光照留着不管，反正看不见
        for (int x = fromX; x <= toX; x++) {
            for (int y = fromY; y <= toY; y++) {
                light[x][y] = 0;
            }
        }

        java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();

        //天空光：露天格子按当前天空光强度给；比地表低的地方越深越暗
        for (int x = fromX; x <= toX; x++) {
            int surface = surfaceHig[x];

            for (int y = 0; y <= toY; y++) {
                if (blocksLight(map[x][y][0])) break;

                if (y >= fromY) {
                    //地下的露天处（比如竖井）也跟着深度变暗，和别的光一样一格少一点
                    int depth = y - surface;
                    int level = depth <= 0 ? skyLight : skyLight - depth;
                    if (level < 0) level = 0;

                    light[x][y] = level;
                    if (level > 1) queue.add(new int[]{x, y, level});
                }
            }
        }

        //火把、岩浆、着着的熔炉
        for (int x = fromX; x <= toX; x++) {
            for (int y = fromY; y <= toY; y++) {
                int here = map[x][y][0];
                int outer = map[x][y][OUTER_LAYER];

                boolean burning = litFurnaces.contains(((long) x << 32) | (y & 0xffffffffL));
                boolean outerNormalLight = outer == TORCH || outer == LAVA || outer == FIRE
                        || outer == GLOWSTONE;
                boolean outerSoulLight = outer == SOUL_FIRE;
                boolean soulLight = here == SOUL_FIRE || outerSoulLight;
                boolean normalLight = here == TORCH || here == LAVA || here == FIRE
                        || here == NETHER_PORTAL || here == GLOWSTONE || outerNormalLight || burning;
                boolean magmaGlow = here == MAGMA_BLOCK || outer == MAGMA_BLOCK;
                if (!normalLight && !soulLight && !magmaGlow) continue;

                int sourceLevel = normalLight ? 15 : (soulLight ? 10 : 3);
                if (sourceLevel <= light[x][y]) continue;
                light[x][y] = sourceLevel;
                queue.add(new int[]{x, y, sourceLevel});
            }
        }

        //手里拿着火把，人也算一个光源
        if (heldLightLevel > 0 && heldLightX >= 0 && heldLightY >= 0
                && heldLightX < map.length && heldLightY < height) {
            if (light[heldLightX][heldLightY] < heldLightLevel) {
                light[heldLightX][heldLightY] = heldLightLevel;
                queue.add(new int[]{heldLightX, heldLightY, heldLightLevel});
            }
        }

        //从亮的地方往外漫，出了这块就不再传
        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            int x = cell[0];
            int y = cell[1];
            int level = cell[2];

            if (level <= 1) continue;

            for (int d = 0; d < 4; d++) {
                int nx = x + (d == 0 ? -1 : d == 1 ? 1 : 0);
                int ny = y + (d == 2 ? -1 : d == 3 ? 1 : 0);

                if (nx < fromX || nx > toX || ny < fromY || ny > toY) continue;

                int next = level - lightCost(map[nx][ny][0]);
                if (next <= light[nx][ny]) continue;

                light[nx][ny] = next;

                if (blocksLight(map[nx][ny][0])) continue;

                queue.add(new int[]{nx, ny, next});
            }
        }
    }
    //某一列的地表在第几格，越界就返回地图中间
    public int getSurfaceHeight(int x) {
        if (x < 0 || x >= surfaceHig.length) return surfaceHig.length / 2;
        return surfaceHig[x];
    }

    public boolean isNether() {
        return nether;
    }

    public boolean isEnd() {
        return end;
    }

    public int getEndSpawnX() {
        return endSpawnX;
    }

    //末地中央祭坛最上面的基岩；龙蛋就放在它上面一格
    public int getEndAltarTopY() {
        if (!isEnd()) return -1;
        int x = map.length / 2;
        for (int y = 0; y < map[0].length; y++) {
            for (int layer = 0; layer < LAYER_COUNT; layer++) {
                if (map[x][y][layer] == BEDROCK) return y;
            }
        }
        return -1;
    }

    public int getEndAltarTopLayer() {
        if (!isEnd()) return 0;
        int x = map.length / 2;
        for (int y = 0; y < map[0].length; y++) {
            for (int layer = 0; layer < LAYER_COUNT; layer++) {
                if (map[x][y][layer] == BEDROCK) return layer;
            }
        }
        return 0;
    }

    public int getNetherSpawnX() {
        return netherSpawnX;
    }

    public boolean isNetherFortressX(int x) {
        return netherFortressMinX >= 0 && x >= netherFortressMinX && x <= netherFortressMaxX;
    }

    private static long fortressChestKey(int x, int y) {
        return ((long) x << 32) | (y & 0xffffffffL);
    }

    private static long bedKey(int x, int y, int layer) {
        return ((long) x << 32) | ((long) (y & 0xffff) << 8) | (layer & 0xff);
    }

    public int getSlabState(int x, int y, int layer) {
        if (slabStates == null) return SLAB_BOTTOM;
        Integer state = slabStates.get(leafKey(x, y, layer));
        return state == null ? SLAB_BOTTOM : state;
    }

    public void setSlabState(int x, int y, int layer, int state) {
        if (!isSlabBlock(map[x][y][layer])) return;
        if (slabStates == null) slabStates = new java.util.HashMap<>();
        slabStates.put(leafKey(x, y, layer), state);
    }

    public void setBedPair(int footX, int footY, int headX, int headY, int layer) {
        if (bedPartnerDx == null) bedPartnerDx = new java.util.HashMap<>();
        bedPartnerDx.put(bedKey(footX, footY, layer), headX - footX);
        bedPartnerDx.put(bedKey(headX, headY, layer), footX - headX);
    }

    public int getBedPartnerDx(int x, int y, int layer) {
        if (bedPartnerDx == null) return 0;
        Integer dx = bedPartnerDx.get(bedKey(x, y, layer));
        return dx == null ? 0 : dx;
    }

    public void clearBedCell(int x, int y, int layer) {
        if (bedPartnerDx != null) bedPartnerDx.remove(bedKey(x, y, layer));
    }

    public boolean isNetherFortressChest(int x, int y, int layer) {
        if (layer != 1) return false;
        if (fortressChests != null && fortressChests.contains(fortressChestKey(x, y))) {
            return true;
        }
        //老存档没有标记时，只认堡垒走廊桥面高度上的箱子
        return isNetherFortressX(x) && netherFortressDeckY >= 0 && y == netherFortressDeckY - 1;
    }

    public int getNetherFortressDeckY() {
        return netherFortressDeckY;
    }

    //地图的实际宽高，读旧存档时要跟着存档的尺寸走
    public int getMapWidth() {
        return map.length;
    }

    public int getMapHeight() {
        return map.length == 0 ? 0 : map[0].length;
    }

    //越界当作实心，调用方就不用每次判边界
    public int getBlock(int x, int y, int z) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length || z < 0 || z >= map[0][0].length) {
            return -1;
        }
        return map[x][y][z];
    }

    public void setBlock(int x, int y, int z, int blockType) {
        //下界没有水：水一放进来就直接化成空气
        if (nether && blockType == WATER) blockType = AIR;

        //光照要跟着变
        lightDirty = true;
        if (x >= 0 && y >= 0 && x < map.length && y < map[0].length && z >= 0 && z < map[0][0].length) {
            int oldBlock = map[x][y][z];
            clearComponentState(x, y, z, oldBlock);
            map[x][y][z] = blockType;

            //新放下的活板门默认关闭，旧位置也不留打开状态
            long trapdoorKey = leafKey(x, y, z);
            ensureTrapdoorSets(this);
            openTrapdoors.remove(trapdoorKey);
            trapdoorPositions.remove(trapdoorKey);
            poweredTrapdoors.remove(trapdoorKey);
            topTrapdoors.remove(trapdoorKey);
            if (isTrapdoorBlock(blockType)) trapdoorPositions.add(trapdoorKey);
            //旧位置的楼梯朝向也清掉
            if (flippedStairs != null) flippedStairs.remove(leafKey(x, y, z));
            if (invertedStairs != null) invertedStairs.remove(leafKey(x, y, z));
            if (slabStates != null) slabStates.remove(leafKey(x, y, z));

            //换成不是水的东西，等级跟着归零
            if (blockType != WATER) waterLevel[x][y][z] = 0;
        }
    }

    //=====后台存档快照=====
    //后台线程不能直接读正在被游戏改的地图，所以先在这里复制一份
    GameMap copyForSave() {
        GameMap copy = new GameMap();

        copy.map = copy3D(map);
        copy.nether = nether;
        copy.end = end;
        copy.netherSpawnX = netherSpawnX;
        copy.endSpawnX = endSpawnX;
        copy.netherFortressMinX = netherFortressMinX;
        copy.netherFortressMaxX = netherFortressMaxX;
        copy.netherFortressDeckY = netherFortressDeckY;
        copy.fortressChests = fortressChests == null ? null : new java.util.HashSet<>(fortressChests);
        copy.bedPartnerDx = bedPartnerDx == null ? null : new java.util.HashMap<>(bedPartnerDx);
        copy.surfaceHig = surfaceHig == null ? null : surfaceHig.clone();
        copy.deepslateTop = deepslateTop == null ? null : deepslateTop.clone();
        copy.light = copy2D(light);
        copy.litFurnaces.addAll(litFurnaces);
        copy.heldLightX = heldLightX;
        copy.heldLightY = heldLightY;
        copy.heldLightLevel = heldLightLevel;
        copy.lightDirty = lightDirty;
        copy.waterLevel = copy3D(waterLevel);

        for (int[] cell : waterQueue) {
            copy.waterQueue.add(cell == null ? null : cell.clone());
        }

        copy.saplingGrowth.putAll(saplingGrowth);
        copy.washedItems.addAll(copyIntLists(washedItems));
        copy.cropStage.putAll(cropStage);
        if (openTrapdoors != null) copy.openTrapdoors.addAll(openTrapdoors);
        if (trapdoorPositions != null) copy.trapdoorPositions.addAll(trapdoorPositions);
        if (poweredTrapdoors != null) copy.poweredTrapdoors.addAll(poweredTrapdoors);
        if (topTrapdoors != null) copy.topTrapdoors.addAll(topTrapdoors);
        if (doorBases != null) copy.doorBases.addAll(doorBases);
        if (openDoors != null) copy.openDoors.addAll(openDoors);
        if (leftDoors != null) copy.leftDoors.addAll(leftDoors);
        if (leversOn != null) copy.leversOn.addAll(leversOn);
        if (buttonTimers != null) copy.buttonTimers.putAll(buttonTimers);
        if (plateTimers != null) copy.plateTimers.putAll(plateTimers);
        if (platePositions != null) copy.platePositions.addAll(platePositions);
        if (componentOrientation != null) copy.componentOrientation.putAll(componentOrientation);
        if (flippedStairs != null) copy.flippedStairs.addAll(flippedStairs);
        if (invertedStairs != null) copy.invertedStairs.addAll(invertedStairs);
        if (slabStates != null) copy.slabStates.putAll(slabStates);
        copy.decayedLeaves.addAll(copyIntLists(decayedLeaves));
        copy.skyLight = skyLight;

        return copy;
    }

    private static int[][][] copy3D(int[][][] src) {
        if (src == null) return null;

        int[][][] out = new int[src.length][][];
        for (int x = 0; x < src.length; x++) {
            if (src[x] == null) continue;

            out[x] = new int[src[x].length][];
            for (int y = 0; y < src[x].length; y++) {
                if (src[x][y] != null) out[x][y] = src[x][y].clone();
            }
        }

        return out;
    }

    private static int[][] copy2D(int[][] src) {
        if (src == null) return null;

        int[][] out = new int[src.length][];
        for (int i = 0; i < src.length; i++) {
            if (src[i] != null) out[i] = src[i].clone();
        }

        return out;
    }

    private static java.util.List<int[]> copyIntLists(java.util.List<int[]> src) {
        java.util.List<int[]> out = new java.util.ArrayList<>(src.size());
        for (int[] item : src) {
            out.add(item == null ? null : item.clone());
        }
        return out;
    }
}
