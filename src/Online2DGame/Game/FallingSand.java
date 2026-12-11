package Online2DGame.Game;

//掉下来的沙子，落到地上再变回方块
public class FallingSand {

    public double x;
    public double y;
    public double velocityY = 0;

    //先愣一下再掉，别一挖就唰地下来
    public double delay = 0.15;

    public FallingSand(double x, double y) {
        this.x = x;
        this.y = y;
    }
}