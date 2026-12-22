package Online2DGame.Game;

//雨滴打在方块上溅起的小水花
public class RainSplash {
    public double x;
    public double y;
    public double vx;
    public double vy;
    public int layer;
    public int life;
    public int maxLife;

    public RainSplash(double x, double y, double vx, double vy, int layer, int life) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.layer = layer;
        this.life = life;
        this.maxLife = life;
    }
}