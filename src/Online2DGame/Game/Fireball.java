package Online2DGame.Game;

//恶魂和烈焰人吐出来的火球
public class Fireball implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public double x;
    public double y;

    //飞行速度
    public double vx;
    public double vy;

    //还能飞几帧，飞完就散
    public int life = 160;

    //恶魂的大火球还是烈焰人的小火球
    public boolean big;

    //命中造成多少伤害
    public int damage;

    //尾迹的计时
    public int trailTick = 0;

    //被玩家打回来的火球，会反过来伤生物
    public boolean deflected = false;

    //是谁放的火球，自己不会打到主人
    public Mob owner;

    //末影龙的龙息火球：命中不直接炸，而是留下龙息云
    public boolean dragon;

    public Fireball(double x, double y, double vx, double vy, boolean big, int damage) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.big = big;
        this.damage = damage;
    }
}
