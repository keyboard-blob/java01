package OnlineGame;

public class GameMap {

    private int[][] map;
    public static final int AIR = 0;
    public static final int DIRT = 1;
    public static final int GRASSBLOCK = 2;

    public GameMap(int mapWidth, int mapHeigh) {

        map = new int[mapWidth][mapHeigh];

        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeigh; y++) {
                if (y < 5) {
                    map[x][y] = AIR;
                } else if (y == 5) {
                    map[x][y] = GRASSBLOCK;
                } else if (y > 5) {
                    map[x][y] = DIRT;
                }
            }
        }
    }

    public int getBlock(int x, int y) {
        if (x < 0 || y < 0 || x >= map.length || y >= map[0].length) {
            return -1;
        }
        return map[x][y];
    }

    public void setBlock(int x, int y, int blockType) {
        if (x >= 0 && y >= 0 && x < map.length && y < map[0].length) {
            map[x][y] = blockType;
        }
    }
}
