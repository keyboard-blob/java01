package OnlineGame;

import java.util.Random;

//地图数据，四层方块，地形和树都在构造里生成
public class GameMap {

    //x、y、层，最后一维是三层方块加背景
    private int[][][] map;
    //每一列的地表高度，画图时按深度压暗要用
    private int[] surfaceHig;
    //方块和物品共用一套编号，0是空气
    public static final int AIR = 0;
    public static final int DIRT = 1;
    public static final int GRASS_BLOCK = 2;
    public static final int LAYER_COUNT = 4;
    public static final int STONE = 3;
    public static final int WOOD = 4;
    public static final int LEAVES = 5;
    public static final int PLANKS = 6;

    public static final int stick = 7;
    public static final int wooden_pickaxe = 8;
    public static final int wooden_axe = 9;
    public static final int wooden_shovel = 10;
    public static final int wooden_sword = 11;
    public static final int stone_pickaxe = 12;
    public static final int stone_axe = 13;
    public static final int stone_shovel = 14;
    public static final int stone_sword = 15;

    public static final int CRAFTING_TABLE = 16;
    public static final int APPLE = 17;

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

    public static final int WATER = 17;


    public GameMap(int mapWidth, int mapHeigh) {

        map = new int[mapWidth][mapHeigh][LAYER_COUNT];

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

        for (int x = 0; x < mapWidth; x++) {
            //从上往下铺，草、泥土、石头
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
                } else if (y <= h + 9) {
                    map[x][y][0] = STONE;
                    map[x][y][1] = STONE;
                    map[x][y][2] = STONE;
                    map[x][y][3] = STONE;
                } else {
                    map[x][y][0] = STONE;
                    map[x][y][1] = STONE;
                    map[x][y][2] = STONE;
                    map[x][y][3] = STONE;
                }
            }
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

    //某一列的地表在第几格，越界就返回地图中间
    public int getSurfaceHeight(int x) {
        if (x < 0 || x >= surfaceHig.length) return surfaceHig.length / 2;
        return surfaceHig[x];
    }

    //越界当作实心，调用方就不用每次判边界
    public int getBlock(int x, int y, int z) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) {
            return -1;
        }
        return map[x][y][z];
    }

    public void setBlock(int x, int y, int z, int blockType) {
        if (x >= 0 && y >= 0 && x < map.length && y < map[0].length) {
            map[x][y][z] = blockType;
        }
    }
}
