package Online2DGame.Game;

//玩家或骷髅射出去的箭
public class Arrow implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public double x;
    public double y;

    public double vx;
    public double vy;

    //还能飞几帧
    public int life = 200;

    //命中造成多少伤害
    public int damage;

    //光灵箭：命中后给目标发光效果
    public boolean spectral = false;

    //是谁射的，null 表示玩家
    public Mob owner;

    //骷髅射的箭不能捡；被盾弹回来之后 owner 会变成 null，但这个标记还在
    public boolean fromSkeleton = false;

    //钉住了：不再飞，插在方块、生物或玩家身上
    public boolean stuck = false;

    //钉在哪个生物上（只用来跟着它走，死了箭也就没了）
    public Mob stuckMob;

    //是不是钉在玩家身上
    public boolean stuckPlayer = false;

    //钉住时相对生物/玩家的偏移
    public double relX;
    public double relY;

    //钉在玩家身上还剩多少帧就消失
    public int stuckLife = 0;

    //刚射出去时先不撞主人，飞出玩家身体再算
    public int ownerDelay = 0;

    public Arrow(double x, double y, double vx, double vy, int damage, Mob owner) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.owner = owner;
    }
}
