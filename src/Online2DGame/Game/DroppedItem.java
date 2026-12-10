package Online2DGame.Game;

//地上掉着的一份东西，会往下掉，玩家走近了捡
public class DroppedItem {

    public double x;
    public double y;
    public double velocityY = 0;

    public int type;
    public int count;

    //活了多久，以后要做「过一会儿才允许捡」用得上
    public int age = 0;

    public DroppedItem(double x, double y, int type, int count) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.count = count;
    }
}