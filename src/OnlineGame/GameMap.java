package OnlineGame;

public class GameMap {

    private int[][][] map;
    public static final int AIR = 0;
    public static final int DIRT = 1;
    public static final int GRASSBLOCK = 2;

    public GameMap(int mapWidth, int mapHeigh) {

        map = new int[mapWidth][mapHeigh][3];

        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeigh; y++) {
                if (y < 5) {
                    map[x][y][0] = AIR;
                    map[x][y][1] = AIR;
                    map[x][y][2] = AIR;
                } else if (y == 5) {
                    map[x][y][0] = GRASSBLOCK;
                    map[x][y][1] = GRASSBLOCK;
                    map[x][y][2] = GRASSBLOCK;
                } else if (y > 5) {
                    map[x][y][0] = DIRT;
                    map[x][y][1] = DIRT;
                    map[x][y][2] = DIRT;
                }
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
