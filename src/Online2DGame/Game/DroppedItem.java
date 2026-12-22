package Online2DGame.Game;

//地上掉着的一份东西，会往下掉，玩家走近了捡
public class DroppedItem implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public double x;
    public double y;
    public double velocityY = 0;

    //扔出去的时候带一点横向速度
    public double velocityX = 0;

    //还要等几帧才能被捡起来，只有扔出去的才设
    public int pickupDelay = 0;

    public int type;
    public int count;

    //工具、武器掉出来时带的耐久；durabilitySet 为 false 就是新物品满耐久
    public int durability = 0;
    public boolean durabilitySet = false;

    //活了多久，以后要做「过一会儿才允许捡」用得上
    public int age = 0;

    public DroppedItem(double x, double y, int type, int count) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.count = count;
    }
}