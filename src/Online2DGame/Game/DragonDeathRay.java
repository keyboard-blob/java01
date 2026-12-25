package Online2DGame.Game;

//末影龙死亡时从身体各处射出的长条光；越往外越宽、越透明
public class DragonDeathRay {
    public double x;
    public double y;
    public double angle;
    public double length;
    public double duration;
    public double age = 0;
    public int variant;

    public DragonDeathRay(double x, double y, double angle, double length,
                          double duration, int variant) {
        this.x = x;
        this.y = y;
        this.angle = angle;
        this.length = length;
        this.duration = duration;
        this.variant = variant;
    }
}
