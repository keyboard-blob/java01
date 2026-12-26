package Online2DGame.Game;

//放置前的虚影：只记录要画哪些格子、每个格子该用什么朝向/状态，不真正改地图
public final class PlacementPreview {
    public static final class Cell {
        public int x;
        public int y;
        public int layer;
        public int block;
        public int slabState = GameMap.SLAB_BOTTOM;
        public boolean stairsFlipped;
        public boolean stairsInverted;
        public boolean trapdoorOpen;
        public boolean trapdoorTop;
        public boolean doorOpen;
        public boolean doorFacingLeft;
        public int doorBaseY = -1;
        public int orientation = GameMap.REDSTONE_BACK;
        public boolean plateDown;
        public boolean buttonDown;
        public boolean leverOn;
        public int bedPartnerDx;
    }

    public final java.util.List<Cell> cells = new java.util.ArrayList<>();

    public Cell add(int x, int y, int layer, int block) {
        Cell c = new Cell();
        c.x = x;
        c.y = y;
        c.layer = layer;
        c.block = block;
        cells.add(c);
        return c;
    }
}
