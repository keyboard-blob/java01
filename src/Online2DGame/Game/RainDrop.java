package Online2DGame.Game;

//雨滴：在某一层往下落，碰到方块就变成水花
public class RainDrop {
    public double x;
    public double y;
    public double speed;
    public int layer;

    public RainDrop(double x, double y, double speed, int layer) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.layer = layer;
    }
}