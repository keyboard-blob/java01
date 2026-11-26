package OnlineGame;

import java.util.Random;

public class GameMap {

    private int[][][] map;
    public static final int AIR = 0;
    public static final int DIRT = 1;
    public static final int GRASSBLOCK = 2;
    public static final int LAYER_COUNT = 4;

    public GameMap(int mapWidth, int mapHeigh) {

        map = new int[mapWidth][mapHeigh][LAYER_COUNT];

        int[] surfaceHig = new int[mapWidth];
        int baseHig = mapHeigh/3;
        double currentHig = baseHig;
        Random random= new Random();

        for (int x=0;x<mapWidth;x++){
            currentHig+=(random.nextDouble()-0.5)*2;
            if (currentHig<10)currentHig=10;
            if (currentHig>mapHeigh-10)currentHig=mapHeigh-10;

            surfaceHig[x]=(int)currentHig;
        }

        for (int x = 0; x < mapWidth; x++) {
            int h=surfaceHig[x];
            for (int y = 0; y < mapHeigh; y++) {
                if (y < h) {
                    map[x][y][0] = AIR;
                    map[x][y][1] = AIR;
                    map[x][y][2] = AIR;
                } else if (y == h) {
                    map[x][y][0] = GRASSBLOCK;
                    map[x][y][1] = DIRT;
                    map[x][y][2] = DIRT;
                } else {
                    map[x][y][0] = DIRT;
                    map[x][y][1] = DIRT;
                    map[x][y][2] = DIRT;
                }
                //第四层是纯背景层，天空位置留空，地面以下才填深色泥土，切层到不了所以挖不掉
                if (y < h) map[x][y][3] = AIR;
                else map[x][y][3] = DIRT;
            }
        }
    }

    public int getBlock(int x, int y) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) {
            return -1;
        }
        return map[x][y][0];
    }

    public int getBlock(int x, int y,int z) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) {
            return -1;
        }
        return map[x][y][z];
    }

    public void setBlock(int x, int y, int blockType) {
        if (x >= 0 && y >= 0 && x < map.length && y < map[0].length) {
            map[x][y][0] = blockType;
        }
    }

    public void setBlock(int x, int y, int z, int blockType) {
        if (x >= 0 && y >= 0 && x < map.length && y < map[0].length) {
            map[x][y][z] = blockType;
        }
    }
}
