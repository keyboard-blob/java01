package OnlineGame;

import java.util.Random;

//地图数据，四层方块，地形和树都在构造里生成
public class GameMap {

    //x、y、层，最后一维是三层方块加背景
    private int[][][] map;
    //每一列的地表高度，画图时按深度压暗要用
    private int[] surfaceHig;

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

    //方块编号的末尾，超过它就不是方块
    public static final int LAST_BLOCK = SNOW;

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

    //水的等级，越靠近源越小
    public int getWaterLevel(int x, int y, int z) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return -1;
        return waterLevel[x][y][z];
    }

    public void setWaterLevel(int x, int y, int z, int level) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) return;
        waterLevel[x][y][z] = level;
    }

    //每调一次就把流动水重算一遍：先清干净，再从源方块重新灌
    //每个 tick 让水往前走一步：先下落，落到底再往两边铺，越铺越浅
    //照原版的规矩走一步：源往下供、往两边铺；流水没有更足的支撑就逐级变浅
    public void tickWater() {
        int height = map[0].length;

        //这一轮只处理已有的水，新流出来的下轮再说，才看得出流动
        waterQueue.clear();
        for (int x = 0; x < map.length; x++) {
            for (int y = 0; y < height; y++) {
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

    //在地形上挖一个湖：湖面平，岸边做成缓坡，每列最多差一格，走得上走得过
    private void generateLake(int centerX, int half, int maxDepth) {
        int[] original = surfaceHig.clone();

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
                map[x][y][1] = DIRT;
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

            surfaceHig[x] = surfaceY;
        }

        //4. 整片修草：露天的土变草，埋在下面的一律是土
        fixGrass(centerX - half - margin - 1, centerX + half + margin + 1);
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
        if (x >= 0 && y >= 0 && x < map.length && y < map[0].length && z >= 0 && z < map[0][0].length) {
            map[x][y][z] = blockType;

            //换成不是水的东西，等级跟着归零
            if (blockType != WATER) waterLevel[x][y][z] = 0;
        }
    }
}
