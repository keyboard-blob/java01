package Online2DGame.Game;

//点燃后的 TNT 实体：会像砂砾一样下落，引信走完就爆炸
public class PrimedTnt implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public double x;
    public double y;
    public double velocityY = 0;
    public double fuse = 4.0;
    public double age = 0;
    public double smokeTimer = 0;
    public int layer = 0;

    public PrimedTnt(double x, double y, int layer, double fuse) {
        this.x = x;
        this.y = y;
        this.layer = layer;
        this.fuse = fuse;
    }
}
