package Online2DGame.Game;

//一只动物：会走会停，被打会掉血、往反方向跑
public class Mob {

    public static final int COW = 0;
    public static final int SHEEP = 1;
    public static final int PIG = 2;
    public static final int CHICKEN = 3;
    public static final int ZOMBIE = 4;
    public static final int SKELETON = 5;
    public static final int CREEPER = 6;
    public static final int SPIDER = 7;
    public static final int PIGLIN = 8;
    public static final int ENDERMAN = 9;
    public static final int WITHER_SKELETON = 10;
    public static final int BLAZE = 11;
    public static final int GHAST = 12;
    public static final int SHULKER = 13;
    public static final int WITHER = 14;
    public static final int ENDER_DRAGON = 15;

    public int type;

    //x 是身体中心，y 是脚底
    public double x;
    public double y;

    public double vx = 0;
    public double vy = 0;

    public int health;
    public int maxHealth;

    public boolean facingLeft = false;
    public boolean onGround = false;
    public boolean moving = false;

    public double walkPhase = 0;

    //会飞的怪悬停的基准高度，出生时那一点
    public double hoverY;

    //潜影贝开盖：下次切换的倒计时、现在是开是合、盖子抬起进度 0~1
    public double lidTimer = 2 + Math.random() * 5;
    public boolean lidOpen = false;
    public double lidLift = 0;

    //还有多久换一次行动
    public double aiTimer = 0;

    //想往哪边走：-1 左、0 停、1 右
    public int walkDir = 0;

    //会飞的怪往哪飘：-1 上、0 停、1 下，跟走路一样走走停停
    public int flyDir = 0;

    //被打之后的闪白帧数
    public int hurtTime = 0;

    //被打了就往反方向跑一会儿
    public double fleeTime = 0;

    public Mob(int type, double x, double y) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.hoverY = y;

        this.maxHealth = maxHealthOf(type);
        this.health = maxHealth;
    }

    //会飞的怪：不受重力，就在 hoverY 附近上下浮动
    public boolean flying() {
        return type == BLAZE || type == GHAST
                || type == WITHER || type == ENDER_DRAGON;
    }

    //潜影贝钉在地上，不会自己走
    public boolean immobile() {
        return type == SHULKER;
    }

    public static int maxHealthOf(int type) {
        switch (type) {
            case COW: return 10;
            case SHEEP: return 8;
            case PIG: return 10;
            case ZOMBIE: return 20;
            case SKELETON: return 20;
            case CREEPER: return 20;
            case SPIDER: return 16;
            case PIGLIN: return 16;
            case ENDERMAN: return 40;
            case WITHER_SKELETON: return 20;
            case BLAZE: return 20;
            case GHAST: return 10;
            case SHULKER: return 30;
            case WITHER: return 300;
            case ENDER_DRAGON: return 200;
            default: return 4;
        }
    }

    public double width() {
        switch (type) {
            case COW: return 0.9;
            case SHEEP: return 0.8;
            case PIG: return 0.8;
            //人形怪比动物窄，原版是 0.6 格
            case ZOMBIE: return 0.6;
            case SKELETON: return 0.6;
            case CREEPER: return 0.6;
            case PIGLIN: return 0.6;
            case ENDERMAN: return 0.6;
            case WITHER_SKELETON: return 0.7;
            //蜘蛛是横着爬的，比别的宽
            case SPIDER: return 1.4;
            //恶魂个头大
            case GHAST: return 1.6;
            case BLAZE: return 0.6;
            case SHULKER: return 1.0;
            case WITHER: return 0.9;
            case ENDER_DRAGON: return 3.0;
            default: return 0.5;
        }
    }

    public double height() {
        switch (type) {
            case COW: return 1.1;
            case SHEEP: return 1.0;
            case PIG: return 0.8;
            case ZOMBIE: return 1.95;
            case SKELETON: return 1.99;
            case CREEPER: return 1.7;
            case PIGLIN: return 1.95;
            //末影人又高又瘦，将近三格
            case ENDERMAN: return 2.9;
            case WITHER_SKELETON: return 2.4;
            case SPIDER: return 0.9;
            case GHAST: return 2.4;
            case BLAZE: return 1.8;
            //潜影贝本来扁，这里拉高一倍才有立体感
            case SHULKER: return 2.0;
            case WITHER: return 3.5;
            case ENDER_DRAGON: return 4.0;
            default: return 0.85;
        }
    }

    //走多快
    public double speed() {
        if (type == ZOMBIE || type == SKELETON) return 0.032;
        if (type == CREEPER) return 0.03;
        if (type == SPIDER) return 0.045;
        if (type == PIGLIN) return 0.035;
        if (type == ENDERMAN) return 0.05;
        if (type == WITHER_SKELETON) return 0.034;
        if (type == BLAZE) return 0.028;
        if (type == GHAST) return 0.018;
        if (type == SHULKER) return 0;
        if (type == WITHER) return 0.022;
        if (type == ENDER_DRAGON) return 0.05;
        return type == CHICKEN ? 0.045 : 0.03;
    }
}
