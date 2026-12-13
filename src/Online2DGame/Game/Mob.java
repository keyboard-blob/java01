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

    //着火剩余时间（秒），大于 0 时身上在烧
    public double burnTime = 0;

    //岩浆里多久掉一次血
    public double lavaTick = 0;

    //在水里时：往哪边上岸，以及多久重新找一次
    public int escapeDir = 0;
    public double escapeTimer = 0;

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

    //友好生物：牛羊猪鸡，不会主动攻击
    public boolean friendly() {
        return type == COW || type == SHEEP || type == PIG || type == CHICKEN;
    }

    //地面上的敌对生物：会主动接近玩家（会飞的不算）
    public boolean groundHostile() {
        return type == ZOMBIE || type == SKELETON || type == CREEPER
                || type == SPIDER || type == PIGLIN || type == ENDERMAN
                || type == WITHER_SKELETON;
    }

    //苦力怕的引信，累计到这个秒数就炸
    public static final double CREEPER_FUSE = 1.5;
    public double fuseTime = 0;

    //是炸死的还是被打死的，炸死的不掉东西
    public boolean exploded = false;

    //===== 近战挥击 =====
    //一次挥击的时长（秒）和出伤时刻（占时长的比例）
    public static final double ATTACK_TIME = 0.24;
    public static final double ATTACK_HIT = 0.55;

    public double attackTimer = 0;     // 正在挥击时递增，0 表示没在挥
    public double attackCooldown = 0;  // 两次挥击之间的间隔
    public boolean attackDone = false; // 这一下是否已经出过伤

    //会用拳头打的近战怪（蜘蛛没手，骷髅是远程）
    public boolean melee() {
        return type == ZOMBIE || type == PIGLIN
                || type == WITHER_SKELETON || type == ENDERMAN;
    }

    //身上还烧着，会主动往水里跑
    public boolean burning() {
        return burnTime > 0;
    }

    //重力倍率：鸡轻飘飘的，掉得比别的慢得多
    //1/4 的重力配一半的起跳力度，跳跃高度不变，滞空时间翻倍
    public double gravityScale() {
        return type == CHICKEN ? 0.25 : 1.0;
    }

    //起跳力度：鸡的重力小，力度同比缩小，跳跃高度才不变
    //高度 = v² / (2g)，g 变成 1/4 时 v 取一半就等高
    public double jumpPower(double base) {
        return type == CHICKEN ? base * 0.5 : base;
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
