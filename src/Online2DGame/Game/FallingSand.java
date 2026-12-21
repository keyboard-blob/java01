package Online2DGame.Game;

//掉下来的沙子、砂砾，落到地上再变回方块
public class FallingSand implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public double x;
    public double y;
    public double velocityY = 0;

    //先愣一下再掉，别一挖就唰地下来
    public double delay = 0.15;

    //掉的是沙子还是砂砾
    public int type;

    //原来在哪一层，落下去还在这一层
    public int layer;

    public FallingSand(double x, double y) {
        this(x, y, GameMap.SAND, 0);
    }

    public FallingSand(double x, double y, int type, int layer) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.layer = layer;
    }
}