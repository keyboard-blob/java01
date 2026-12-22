package Online2DGame.Game;

//一个箱子的内容；大箱子由两个 ChestState 拼起来，各自还是 27 格
public class ChestState implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    public ItemStack[] slots = new ItemStack[27];

    //盖子打开程度，0 关 1 全开；不写进存档，进出游戏从关闭开始
    public transient float lidOpen = 0f;

    //配对的另一半箱子；没有配对时 partnerX 是哨兵值
    public int partnerX = Integer.MIN_VALUE;
    public int partnerY = 0;
    public int partnerLayer = 0;

    public boolean hasPartner() {
        return partnerX != Integer.MIN_VALUE;
    }

    public void clearPartner() {
        partnerX = Integer.MIN_VALUE;
        partnerY = 0;
        partnerLayer = 0;
    }
}