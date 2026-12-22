package Online2DGame.Game;

//一次存档的全部内容：世界、玩家、生物、掉在地上的东西
public class GameSave implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    //存档名和创建/最后游玩时间
    public String name;
    public long created;
    public long lastPlayed;

    //整个世界
    public GameMap map;

    //玩家
    public double playerX;
    public double playerY;
    public double velocityY;
    public double playerKnockX;
    public int hp;
    public int hg;
    public int am;
    public int air;
    public double saturation;
    public double hungerAccum;
    public double starveTimer;
    public double worldTime;
    public int gameDay = 1;
    public int weather;
    public double weatherTimer;
    public double weatherIntensity;
    public int currentLayer;
    public int selectedSlot;

    //摔落伤害要用的“空中的最高点”，不存的话读档会被当成从天上掉下来
    public double fallPeakY;
    //在烧着没烧着、岩浆累计、氧气累计、回血计时
    public double burnSeconds;
    public double burnAccum;
    public double lavaAccum;
    public double airAccum;
    public double regenTimer;
    public ItemStack[] hotbar;
    public ItemStack[] storage;
    public ItemStack[] armor;
    public ItemStack offhand;

    //场上的生物和东西
    public java.util.List<Mob> mobs;
    public java.util.List<DroppedItem> drops;
    public java.util.List<Arrow> arrows;
    public java.util.List<FallingSand> fallingSands;
    public java.util.List<Fireball> fireballs;
    public java.util.Map<Long, FurnaceState> furnaces;
    public java.util.Map<Long, ChestState> chests;
}
