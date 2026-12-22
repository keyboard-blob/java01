package Online2DGame.Game;

import java.util.Random;
import java.util.function.BiConsumer;

//地图数据，五层方块，地形和树都在构造里生成
public class GameMap implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    //x、y、层，最后一维是三层方块加背景
    private int[][][] map;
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

    //方块编号的末尾，超过它就不是方块
    public static final int LAST_BLOCK = CHEST;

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

    //四套护甲，头盔、胸甲、护腿、靴子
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

        //小麦：底下得是耕地，再按机会长一阶
        if (here == WHEAT) {
            int below = (y + 1 < map[0].length) ? map[x][y + 1][layer] : AIR;

            if (below != FARMLAND && below != FARMLAND_WET) {
                destroyWheat(x, y, layer);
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

                    //耕地荒成泥土，上面种的麦子也跟着毁
                    if (y > 0 && map[x][y - 1][layer] == WHEAT) {
                        destroyWheat(x, y - 1, layer);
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

            boolean covered = above != AIR && !isPlantBlock(above)
                    && above != WATER && above != LAVA;

            if (covered) map[x][y][layer] = DIRT;
        }

        //火：雨天不蔓延，被雨抽中直接熄灭
        if (here == FIRE) {
            if (wetWeather) {
                map[x][y][layer] = AIR;
                lightDirty = true;
                return;
            }

            spreadFire(x, y, layer, rand);
            return;
        }

        //火下面那一格被抽中：晴天可燃的就烧成灰，不可燃的只把火弄灭；雨天只把火浇灭
        if (y > 0 && map[x][y - 1][layer] == FIRE) {
            if (wetWeather) {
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

                map[nx][ny - 1][l] = FIRE;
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

            map[x][y - 1][l] = FIRE;
            lightDirty = true;
        }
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

        //小麦被冲走，按阶段记掉落
        if (block == WHEAT) {
            destroyWheat(x, y, layer);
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
        return type >= AIR && type <= LAST_BLOCK;
    }

    //能不能当燃料烧：木头、木板、工作台、树叶
    public static boolean isBurnable(int block) {
        return block == WOOD || block == BIRCH_WOOD
                || block == PLANKS || block == BIRCH_PLANKS
                || block == CRAFTING_TABLE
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

    //四套护甲：138~153，每四件是一套，顺序头盔、胸甲、护腿、靴子
    public static boolean isArmor(int type) {
        return type >= copper_helmet && type <= diamond_boots;
    }

    public static int armorSlotOf(int type) {
        if (!isArmor(type)) return -1;
        return (type - copper_helmet) % 4;
    }

    //护甲材料：0 铜、1 铁、2 金、3 钻石
    public static int armorMaterialOf(int type) {
        if (!isArmor(type)) return -1;
        return (type - copper_helmet) / 4;
    }

    //26.3 的护甲防御点数，顺序头盔、胸甲、护腿、靴子
    public static int armorDefense(int type) {
        if (!isArmor(type)) return 0;
        int[][] defense = {
                {2, 4, 3, 1},     //铜
                {2, 6, 5, 2},     //铁
                {2, 5, 3, 1},     //金
                {3, 8, 6, 3}      //钻石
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
            int material = mat == 0 ? 11 : (mat == 1 ? 15 : (mat == 2 ? 7 : 33));
            int slot = armorSlotOf(type);
            int unit = slot == 0 ? 11 : (slot == 1 ? 16 : (slot == 2 ? 15 : 13));
            return material * unit;
        }

        return toolDurability(type);
    }


    public GameMap(int mapWidth, int mapHeigh) {
        this(mapWidth, mapHeigh, null);
    }

    //progress 是生成进度回调，后台线程生成时用来更新进度界面
    public GameMap(int mapWidth, int mapHeigh, BiConsumer<Integer, String> progress) {
        report(progress, 2, "正在铺地形...");

        map = new int[mapWidth][mapHeigh][LAYER_COUNT];
        waterLevel = new int[mapWidth][mapHeigh][LAYER_COUNT];
        light = new int[mapWidth][mapHeigh];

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

    //麦子被外因毁掉，记下坐标和阶段，交给外面掉落
    private void destroyWheat(int x, int y, int layer) {
        long key = leafKey(x, y, layer);
        int stage = cropStage.getOrDefault(key, 0);

        map[x][y][layer] = AIR;
        cropStage.remove(key);

        washedItems.add(new int[]{x, y, WHEAT, stage});
    }

    //骨粉催小麦：一次推进两到四阶
    public boolean boneMealWheat(int x, int y, int layer, java.util.Random rand) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return false;
        if (map[x][y][layer] != WHEAT) return false;

        long key = leafKey(x, y, layer);
        int stage = cropStage.getOrDefault(key, 0);

        //熟透了就别浪费骨粉了
        if (stage >= CROP_MAX_STAGE) return false;

        int grow = 2 + rand.nextInt(3);
        int next = Math.min(CROP_MAX_STAGE, stage + grow);

        cropStage.put(key, next);
        return true;
    }

    //种小麦：记下阶段从零开始
    public void plantWheat(int x, int y, int layer) {
        map[x][y][layer] = WHEAT;
        cropStage.put(leafKey(x, y, layer), 0);
    }

    //这几种是草和蕨
    private boolean isPlantBlock(int block) {
        return block == SHORT_GRASS || block == TALL_GRASS
                || block == FERN || block == LARGE_FERN;
    }

    //这几种是花
    private boolean isFlowerBlock(int block) {
        return block >= DANDELION && block <= LILY_OF_THE_VALLEY;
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

    //按深度往石头里撒矿脉：先挑种子点，再在周围长一小团
    private void generateOres(Random rand) {
        int height = map[0].length;

        for (int x = 0; x < map.length; x++) {
            int surface = surfaceHig[x];

            for (int y = surface + 3; y < height; y++) {
                int depth = y - surface;

                //三层都撒，越靠后的层越少
                for (int layer = 0; layer < 3; layer++) {
                    int here = map[x][y][layer];
                    if (here != STONE && here != DEEPSLATE) continue;

                    double roll = rand.nextDouble();

                    //矿洞附近更容易出矿
                    if (nearCave(x, y)) roll *= 0.6;

                    int ore = oreAt(depth, roll, isDeep(x, y));
                    if (ore == 0) continue;

                    //三层各占 50%、40%、10%，按 1 : 0.8 : 0.2 换算
                    double layerScale = layer == 0 ? 1.0 : (layer == 1 ? 0.8 : 0.2);
                    if (layer > 0 && rand.nextDouble() > layerScale) continue;

                    growVein(x, y, ore, rand, layer);
                }
            }
        }
    }

    //按深度选矿种，deep 表示已经在深层板岩里
    private int oreAt(int depth, double roll, boolean deep) {
        if (deep) {
            //深层：钻石和金多一些，煤几乎没了
            if (depth > 48 && roll < 0.000875) return DEEPSLATE_DIAMOND_ORE;
            if (roll < 0.0060) return DEEPSLATE_GOLD_ORE;
            if (roll < 0.0140) return DEEPSLATE_IRON_ORE;
            if (roll < 0.0240) return DEEPSLATE_COPPER_ORE;

            //深层煤跟钻石一样难碰，原版就是这样
            if (roll < 0.024875) return DEEPSLATE_COAL_ORE;

            return 0;
        }

        //浅层：煤多，钻石几乎没有，金子也少
        if (depth > 5 && roll < 0.018) return COAL_ORE;
        if (depth > 10 && roll < 0.029) return COPPER_ORE;
        if (depth > 18 && roll < 0.037) return IRON_ORE;
        if (depth > 28 && roll < 0.040) return GOLD_ORE;
        if (depth > 48 && roll < 0.040175) return DIAMOND_ORE;

        return 0;
    }

    //这一格两格内有没有被挖空的洞
    private boolean nearCave(int x, int y) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                int nx = x + dx;
                int ny = y + dy;

                if (nx < 0 || nx >= map.length || ny < 0 || ny >= map[0].length) continue;
                if (map[nx][ny][0] == AIR) return true;
            }
        }
        return false;
    }

    //从种子往里长一小团矿，只替换同一层的石头和板岩
    private void growVein(int x, int y, int ore, Random rand, int layer) {
        int size = 3 + rand.nextInt(6);

        int cx = x;
        int cy = y;

        for (int i = 0; i < size; i++) {
            if (cx >= 0 && cx < map.length && cy >= 0 && cy < map[0].length) {
                int here = map[cx][cy][layer];

                if (here == STONE || here == DEEPSLATE) {
                    map[cx][cy][layer] = deepOre(ore, isDeep(cx, cy));
                }
            }

            cx += rand.nextInt(3) - 1;
            cy += rand.nextInt(3) - 1;
        }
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
        return light[x][y];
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
        return blockType != AIR && blockType != TORCH && blockType != FIRE;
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
                boolean outerLight = outer == TORCH || outer == LAVA || outer == FIRE;
                if (here != TORCH && here != LAVA && here != FIRE && !outerLight && !burning) continue;

                light[x][y] = 15;
                queue.add(new int[]{x, y, 15});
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
        //光照要跟着变
        lightDirty = true;
        if (x >= 0 && y >= 0 && x < map.length && y < map[0].length && z >= 0 && z < map[0][0].length) {
            map[x][y][z] = blockType;

            //换成不是水的东西，等级跟着归零
            if (blockType != WATER) waterLevel[x][y][z] = 0;
        }
    }
}
