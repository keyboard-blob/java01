package Online2DGame.Game;

import java.util.Random;

//地图数据，四层方块，地形和树都在构造里生成
public class GameMap {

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
    public static final int LAYER_COUNT = 4;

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

    //方块编号的末尾，超过它就不是方块
    public static final int LAST_BLOCK = TORCH;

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

        //这一轮只处理已有的水，新流出来的下轮再说，才看得出流动
        waterQueue.clear();
        for (int x = fromX; x <= toX; x++) {
            for (int y = fromY; y <= toY; y++) {
                if (map[x][y][0] == WATER) {
                    waterQueue.add(new int[]{x, y});
                }
            }
        }

        while (!waterQueue.isEmpty()) {
            int[] cell = waterQueue.poll();
            int x = cell[0];
            int y = cell[1];

            if (map[x][y][0] != WATER) continue;

            int level = waterLevel[x][y][0];

            int belowType = (y + 1 < height) ? map[x][y + 1][0] : AIR;
            int belowLevel = (y + 1 < height) ? waterLevel[x][y + 1][0] : 0;

            //1. 下落中的水：下面空就继续落；下面已经是水就等着；落到实心才铺开
            if (level == 8) {
                if (belowType == AIR) {
                    setWater(x, y + 1, 8);
                    continue;
                }
                if (belowType == WATER) {
                    //水柱中间：上面还在浇就一直当柱子，上面断了就转成普通流水等它干掉
                    if (y > 0 && map[x][y - 1][0] == WATER) {
                        continue;
                    }

                    waterLevel[x][y][0] = 1;
                    continue;
                }

                waterLevel[x][y][0] = 1;
                spreadWater(x, y, 2);
                continue;
            }

            //2. 普通水：下面空了就往下落，落下去的水记成 8
            if (belowType == AIR) {
                setWater(x, y + 1, 8);

                //流水被往下引之后自己也稀一档，源不受影响
                if (level != 0) {
                    int thinner = level + 1;
                    if (thinner > 7) {
                        map[x][y][0] = AIR;
                        waterLevel[x][y][0] = 0;
                    } else {
                        waterLevel[x][y][0] = thinner;
                    }
                }
                continue;
            }

            //3. 下面还是下落中的水柱：先别横向散开，但该干掉还得干掉
            boolean shaftBelow = belowType == WATER && belowLevel == 8;

            //4. 源：落不下去才往两边铺；给柱子供水的时候不铺
            if (level == 0) {
                if (!shaftBelow) spreadWater(x, y, 1);
                continue;
            }

            //5. 流水：没人养就逐级变浅，浅过 7 就没了
            if (!isFed(x, y, level)) {
                int thinner = level + 1;

                if (thinner > 7) {
                    map[x][y][0] = AIR;
                    waterLevel[x][y][0] = 0;
                } else {
                    waterLevel[x][y][0] = thinner;
                }
                continue;
            }

            if (shaftBelow) continue;

            spreadWater(x, y, level + 1);
        }

    }

    //随机刻：在玩家周围抽查若干格，草的蔓延和枯萎都在这里
    //允许抽到同一格，等于少一次机会，原版也是这样
    public void randomTick(int centerX, int centerY, int radius, int count, java.util.Random rand) {
        int height = map[0].length;

        for (int i = 0; i < count; i++) {
            int x = centerX + rand.nextInt(radius * 2 + 1) - radius;
            int y = centerY + rand.nextInt(radius * 2 + 1) - radius;

            if (x < 0 || x >= map.length || y < 0 || y >= height) continue;

            int here = map[x][y][0];
            boolean openAbove = y > 0 && map[x][y - 1][0] == AIR;

            //泥土旁边有草、上面又是空的，就有机会长草
            if (here == DIRT && openAbove && grassNear(x, y)) {
                if (rand.nextDouble() < 0.35) {
                    map[x][y][0] = GRASS_BLOCK;
                }
            }

            //草被方块压住就枯回泥土
            if (here == GRASS_BLOCK && y > 0 && map[x][y - 1][0] != AIR) {
                map[x][y][0] = DIRT;
            }
        }
    }

    //周围一圈有没有草方块
    private boolean grassNear(int x, int y) {
        int height = map[0].length;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int nx = x + dx;
                int ny = y + dy;

                if (nx < 0 || nx >= map.length || ny < 0 || ny >= height) continue;
                if (map[nx][ny][0] == GRASS_BLOCK) return true;
            }
        }
        return false;
    }

    //放一格水
    private void setWater(int x, int y, int level) {
        map[x][y][0] = WATER;
        waterLevel[x][y][0] = level;
    }

    //这一格还有没有水在供：上面有水浇下来，或者左右有更浅的水
    private boolean isFed(int x, int y, int level) {
        //上面只要有水就算，正在下落的水柱也是来源
        if (y > 0 && map[x][y - 1][0] == WATER) return true;

        if (x > 0 && map[x - 1][y][0] == WATER && waterLevel[x - 1][y][0] < level) return true;
        if (x + 1 < map.length && map[x + 1][y][0] == WATER && waterLevel[x + 1][y][0] < level) return true;

        return false;
    }

    //往左右空气里铺，等级超过 7 就不铺了
    private void spreadWater(int x, int y, int level) {
        if (level > 7) return;

        for (int dx = -1; dx <= 1; dx += 2) {
            int nx = x + dx;
            if (nx < 0 || nx >= map.length) continue;
            if (map[nx][y][0] != AIR) continue;

            setWater(nx, y, level);
        }
    }

    //编号落在方块区间就是方块
    public static boolean isBlockType(int type) {
        return type >= AIR && type <= LAST_BLOCK;
    }

    //工具耐久，原版木 59、石 131，其他东西返回 0
    public static int toolDurability(int type) {
        if (type == wooden_pickaxe || type == wooden_axe || type == wooden_shovel || type == wooden_sword) return 59;
        if (type == stone_pickaxe || type == stone_axe || type == stone_shovel || type == stone_sword) return 131;

        //铜原版没有，取个居中的数；铁 250、金 32、钻石 1561 都是原版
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


    public GameMap(int mapWidth, int mapHeigh) {

        int gridWidth = 0;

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

        //地形铺完，先把深层板岩铺上，交界线随机游走，不会一马平川
        layDeepslate(new Random());

        //再挖矿洞：越深越容易撞上，深的过头又慢慢变少
        Random caveRand = new Random();

        for (int x = 6; x < mapWidth - 6; x += 2) {
            int depth = 10 + caveRand.nextInt(50);

            if (caveRand.nextDouble() >= caveChance(depth)) continue;

            carveCave(x, surfaceHig[x] + depth, caveRand);
        }

        //洞里挖完了，往石头里撒矿
        generateOres(new Random());

        //再在地形上挖湖：每格小概率起一个，宽度和深度都随机
        Random lakeRand = new Random();
        for (int x = 12; x < mapWidth - 12; x++) {
            if (lakeRand.nextDouble() >= 0.02) continue;

            int half = 2 + lakeRand.nextInt(9);
            int maxDepth = 3 + lakeRand.nextInt(4);

            generateLake(x, half, maxDepth);

            //挖完跳过去，免得几个湖叠在一起
            x += half * 2;
        }


        int startX = 0;
        int startY = 0;

        //每隔几格掷一次骰子，掷中了就长一棵
        Random treeRand = new Random();
        for (int x = 5; x < mapWidth - 5; x++) {
            if (treeRand.nextDouble() < 0.1) {
                int h = surfaceHig[x];
                if (map[x][h][0] == GRASS_BLOCK && h > 6) {
                    //树干四到六格高
                    int treeHeight = 4 + treeRand.nextInt(3);

                    for (int i = 1; i <= treeHeight; i++) {
                        map[x][h - i][0] = AIR;
                        map[x][h - i][1] = WOOD;
                        map[x][h - i][2] = AIR;
                        map[x][h - i][3] = AIR;
                    }

                    //树冠是5乘5，四个角要切掉
                    startX = x - 2;
                    startY = h - treeHeight - 4;

                    for (int dx = 0; dx < 5; dx++) {
                        for (int dy = 0; dy < 5; dy++) {
                            int targetX = startX + dx;
                            int targetY = startY + dy;

                            if (targetX >= 0 && targetX < mapWidth && targetY >= 0 && targetY < mapHeigh) {

                                boolean isTopCorner = (dy == 0) && (dx == 0 || dx == 4);
                                boolean isSideMid = (dy == 1 || dy == 4) && (dx == 0 || dx == 4);

                                if (isTopCorner) {
                                    continue;
                                }

                                if (isSideMid) {
                                    map[targetX][targetY][0] = AIR;
                                    map[targetX][targetY][1] = AIR;
                                    map[targetX][targetY][2] = LEAVES;
                                    map[targetX][targetY][3] = AIR;
                                } else {
                                    map[targetX][targetY][0] = AIR;
                                    map[targetX][targetY][1] = LEAVES;
                                    map[targetX][targetY][2] = LEAVES;
                                    map[targetX][targetY][3] = AIR;
                                }
                            }
                        }
                    }
                }
            }
        }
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

                    //背景层的矿更稀疏：第二层四成，第三层两成
                    double layerScale = layer == 0 ? 1.0 : (layer == 1 ? 0.4 : 0.2);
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
    private void generateLake(int centerX, int half, int maxDepth) {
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

    //光脏了就重算一次，玩家挖放方块之后才触发
    public void refreshLightIfDirty() {
        if (!lightDirty) return;

        lightDirty = false;
        computeLight();
    }

    //光是不是挡住：空气和火把透，水叶子和方块挡一部分
    private boolean blocksLight(int blockType) {
        return blockType != AIR && blockType != TORCH;
    }

    //每格透光要扣多少，水扣得多一点
    private int lightCost(int blockType) {
        if (blockType == WATER) return 3;
        if (blockType == LEAVES) return 2;

        return 1;
    }

    //全图重算一次光照：天空光从露天的地方灌下来，火把再各自往外照
    private void computeLight() {
        int height = map[0].length;

        for (int x = 0; x < map.length; x++) {
            for (int y = 0; y < height; y++) {
                light[x][y] = 0;
            }
        }

        java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();

        //天空光：露天的格子直接给满
        for (int x = 0; x < map.length; x++) {
            for (int y = 0; y < height; y++) {
                if (blocksLight(map[x][y][0])) break;

                light[x][y] = 15;
                queue.add(new int[]{x, y, 15});
            }
        }

        //火把：自己那格给 14
        for (int x = 0; x < map.length; x++) {
            for (int y = 0; y < height; y++) {
                int here = map[x][y][0];

                //火把和岩浆都发光，岩浆更亮
                boolean burning = litFurnaces.contains(((long) x << 32) | (y & 0xffffffffL));
                if (here != TORCH && here != LAVA && !burning) continue;

                int source = 15;

                light[x][y] = source;
                queue.add(new int[]{x, y, source});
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

        //从亮的地方往外漫，经过一格扣一点，遇到不透光的就停
        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            int x = cell[0];
            int y = cell[1];
            int level = cell[2];

            if (level <= 1) continue;

            for (int d = 0; d < 4; d++) {
                int nx = x + (d == 0 ? -1 : d == 1 ? 1 : 0);
                int ny = y + (d == 2 ? -1 : d == 3 ? 1 : 0);

                if (nx < 0 || ny < 0 || nx >= map.length || ny >= height) continue;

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
