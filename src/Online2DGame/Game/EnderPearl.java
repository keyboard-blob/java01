package Online2DGame.Game;

//玩家扔出去的末影珍珠
public class EnderPearl implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public double x;
    public double y;
    public double vx;
    public double vy;

    //飞太久还没碰到东西就消失
    public int life = 240;

    //刚扔出来时先忽略玩家自己，等珍珠飞离身体再开始判定
    public int ownerDelay = 6;

    public EnderPearl(double x, double y, double vx, double vy) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }
}