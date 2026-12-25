package Online2DGame.Game;

//末影龙死亡时在贴图上逐渐扩大的空洞；u/v 是 0~1 的贴图坐标
public class DragonDeathHole implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    public double u;
    public double v;
    public double startTime;
    public double maxRadius;
    public double growRate;

    public DragonDeathHole(double u, double v, double startTime,
                           double maxRadius, double growRate) {
        this.u = u;
        this.v = v;
        this.startTime = startTime;
        this.maxRadius = maxRadius;
        this.growRate = growRate;
    }

    public double radiusAt(double deathTime) {
        if (deathTime <= startTime) return 0;
        return Math.min(maxRadius, (deathTime - startTime) * growRate);
    }
}
