package Online2DGame.Game;

//末影龙的龙息：沿 x 轴横向展开的 5 格，不是圆形云团。
//每一格都能被玻璃瓶单独收掉。
public class DragonBreathCloud implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public static final int WIDTH = 5;

    //最左边一格和所在的那一行
    public int startX;
    public int cellY;
    public boolean[] activeCells = new boolean[WIDTH];

    public double age;
    public double duration;
    public double waitTime;
    public double damage;
    public double damageInterval;
    public double damageTimer;

    public DragonBreathCloud(int centerX, int cellY, double duration,
                             double waitTime, double damage, double damageInterval) {
        this.startX = centerX - WIDTH / 2;
        this.cellY = cellY;
        for (int i = 0; i < WIDTH; i++) {
            this.activeCells[i] = true;
        }
        this.duration = duration;
        this.waitTime = waitTime;
        this.damage = damage;
        this.damageInterval = damageInterval;
    }

    public boolean isActiveAt(int x) {
        if (activeCells == null) return false;
        int index = x - startX;
        return index >= 0 && index < WIDTH && activeCells[index];
    }

    public boolean anyActive() {
        if (activeCells == null) return false;
        for (boolean b : activeCells) {
            if (b) return true;
        }
        return false;
    }
}
