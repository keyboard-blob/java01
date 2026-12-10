package Online2DGame.Game;

//一个熔炉里装着的东西和烧到哪了
public class FurnaceState {

    public ItemStack input;
    public ItemStack fuel;
    public ItemStack output;

    //这份燃料还能烧几秒
    public double burnLeft = 0;

    //这份燃料一共能烧几秒，画进度条用
    public double burnTotal = 0;

    //手上这块东西已经烧了几秒
    public double cookTime = 0;

    public boolean isBurning() {
        return burnLeft > 0;
    }
}