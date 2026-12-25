package Online2DGame.Game;

//一只动物：会走会停，被打会掉血、往反方向跑
public class Mob implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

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
    public static final int ZOMBIFIED_PIGLIN = 16;

    public int type;

    //幼年体：牛羊猪鸡才有，贴图和碰撞都缩一半
    public boolean baby = false;

    //=====繁殖=====
    //等待繁殖还剩多少秒（原版 30 秒）
    public double loveTime = 0;
    //生完这一胎的繁殖冷却（原版 5 分钟）
    public double breedCooldown = 0;
    //幼年体还要多少秒长大（原版 20 分钟）
    public double growTime = 0;
    //配上的那另一半
    public Mob partner = null;
    //头顶贴在一起之后的计时，-1 表示还没贴一起
    public double breedTimer = -1;

    //x 是身体中心，y 是脚底
    public double x;
    public double y;

    public double vx = 0;
    public double vy = 0;

    //空中到过的最高点，落地时算摔落高度
    public double fallPeakY = 0;

    //手里拿的武器或工具，0 表示空手
    public int heldType = 0;

    //猪灵正在端详金锭的时间（秒），大于 0 时会站着不动、另一只手拿着金锭
    public double barterTime = 0;

    //光灵箭带来的发光描边，剩余秒数
    public double glowingTime = 0;

    //身上穿的护甲，0 表示这个部位空着
    public int armorHead = 0;
    public int armorChest = 0;
    public int armorLegs = 0;
    public int armorFeet = 0;

    //头盔当前耐久，以及白天露天时累计的消耗进度
    public int armorHeadDurability = 0;
    public double armorHeadSunWear = 0;

    //拉弓瞄准：正在拉、拉弓计时、两发之间的冷却
    public boolean aiming = false;
    public double aimTimer = 0;
    public double aimCooldown = 0;
    //手臂角度、箭的方向（屏幕坐标角度，度）、拉弓进度 0~1
    public double aimArm = 0;
    public double aimArrow = 0;
    public double aimPull = 0;

    public double health;
    public int maxHealth;

    //死亡动画：已经开始倒下、已经倒了多久（秒）、朝哪边倒
    public boolean dying = false;
    public double deathTime = 0;
    public boolean deathFallsLeft = false;

    public boolean facingLeft = false;
    public boolean onGround = false;
    public boolean moving = false;

    public double walkPhase = 0;

    //会飞的怪悬停的基准高度，出生时那一点
    public double hoverY;

    //着火剩余时间（秒），大于 0 时身上在烧
    public double burnTime = 0;

    //着火时累计多久掉一次血
    public double burnTick = 0;

    //站在火方块里时，单独累计的持续伤害
    public double fireTick = 0;

    //岩浆里多久掉一次血
    public double lavaTick = 0;

    //站在岩浆块上多久掉一次血
    public double magmaTick = 0;

    //末影人碰到水多久掉一次血
    public double waterTick = 0;

    //末影人挨打后延迟传送的倒计时
    public double tpTimer = 0;
    //末影人平时移动/追杀时，隔一阵子检查一次要不要传送
    public double tpMoveTimer = 0;

    //远程生物蓄力的进度，攒满就放一发
    public double shootTimer = 0;

    //远程攻击的阶段：0 待机，1 蓄力，2 连发
    public int shootStage = 0;
    //这一轮还剩几发
    public int shotsLeft = 0;
    //两轮攻击之间的冷却
    public double shootCooldown = 0;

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

    //没在追人时的随机游荡方向；追人时 walkDir 会被目标方向覆盖
    public int wanderDir = 0;

    //这一帧是不是在追玩家，用来判断游荡时不能随便跳崖
    public boolean chasing = false;

    //会飞的怪往哪飘：-1 上、0 停、1 下，跟走路一样走走停停
    public int flyDir = 0;

    //=====末影龙行为=====
    //原版阶段：盘旋、扫射、降落接近、降落、起飞、喷吐、扫描、撕咬、冲锋、死亡
    public static final int DRAGON_HOLDING = 0;
    public static final int DRAGON_STRAFE = 1;
    public static final int DRAGON_LANDING_APPROACH = 2;
    public static final int DRAGON_LANDING = 3;
    public static final int DRAGON_TAKEOFF = 4;
    public static final int DRAGON_SITTING_FLAMING = 5;
    public static final int DRAGON_SITTING_SCANNING = 6;
    public static final int DRAGON_SITTING_ATTACKING = 7;
    public static final int DRAGON_CHARGING = 8;
    public static final int DRAGON_DYING = 9;
    //冲刺结束后的缓速回收，别再突然折返
    public static final int DRAGON_CHARGE_RECOVER = 10;

    public int dragonPhase = DRAGON_HOLDING;
    public boolean dragonInitialized = false;
    public double dragonPhaseTime = 0;
    public double dragonHoldingTime = 8;
    public double dragonHomeX;
    public double dragonHomeY;
    public double dragonFlightY;
    public double dragonOrbitAngle;
    public double dragonOrbitRadius = 50;
    public double dragonFireCharge = 0;
    public double dragonCrystalTick = 0;
    public double dragonSittingDamage = 0;
    public int dragonFlameCount = 0;
    public boolean dragonFlameSpawned = false;
    public double dragonChargeX;
    public double dragonChargeY;
    public double dragonChargeVx = 0;
    public double dragonChargeVy = 0;
    public boolean dragonChargeGliding = false;
    public double dragonChargeGlideTime = 0;
    public double dragonDeathTime = 0;
    public double dragonDeathTargetX;
    public double dragonDeathTargetY;
    public double dragonDeathFlightTime = 0;
    public boolean dragonDeathExploding = false;
    public double dragonDeathStartY = 0;
    public double dragonDeathRayTimer = 0;
    public double dragonDeathHoleTimer = 0;
    public double dragonDeathBurstTimer = 0;
    public boolean dragonDeathEggPlaced = false;
    public java.util.List<DragonDeathHole> dragonDeathHoles
            = new java.util.ArrayList<>();
    //同一时间只有一颗水晶在给龙回血，用来画原版那种水晶连线
    public boolean dragonHealingCrystal = false;
    public int dragonHealCrystalX;
    public int dragonHealCrystalY;
    public int dragonHealCrystalLayer;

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
        this.fallPeakY = y;

        //手里拿什么，按原版来
        if (type == SKELETON) {
            heldType = GameMap.BOW;                        // 骷髅：弓
        } else if (type == WITHER_SKELETON) {
            heldType = GameMap.stone_sword;                // 凋零骷髅：石剑
        } else if (type == PIGLIN) {
            heldType = GameMap.gold_sword;                 // 猪灵：金剑（弩暂时封存）
        } else if (type == ZOMBIFIED_PIGLIN) {
            //原版 95% 金剑、5% 金矛，金矛还没做，先都发金剑
            heldType = GameMap.gold_sword;
        } else if (type == ZOMBIE) {
            //26.3 普通难度：1% 刷出手持物；6 格里铁剑、铁矛、其余铁锹。
            //铁矛还没做，空出来的那格先给铁锹。
            if (Math.random() < 0.01) {
                int pick = (int) (Math.random() * 6);
                heldType = pick == 0 ? GameMap.iron_sword : GameMap.iron_shovel;
            }
        }

        //僵尸、骷髅：15% 概率带甲；带头盔，胸甲/护腿/靴子各 75% 概率
        if (type == ZOMBIE || type == SKELETON) {
            if (Math.random() < 0.15) {
                int mat = spawnArmorMaterial();
                armorHead = GameMap.armorPiece(mat, 0);
                if (Math.random() < 0.75) armorChest = GameMap.armorPiece(mat, 1);
                if (Math.random() < 0.75) armorLegs = GameMap.armorPiece(mat, 2);
                if (Math.random() < 0.75) armorFeet = GameMap.armorPiece(mat, 3);
            }
        } else if (type == PIGLIN) {
            //猪灵每个部位独立 10% 概率穿金甲
            if (Math.random() < 0.10) armorHead = GameMap.gold_helmet;
            if (Math.random() < 0.10) armorChest = GameMap.gold_chestplate;
            if (Math.random() < 0.10) armorLegs = GameMap.gold_leggings;
            if (Math.random() < 0.10) armorFeet = GameMap.gold_boots;
        }

        //新刷出来的头盔是满耐久，之后露天晒太阳会慢慢磨掉
        if (armorHead != 0) armorHeadDurability = GameMap.itemDurability(armorHead);
    }

    //原版盔甲材质：先随机皮革/铜/金，再三次各 10.87% 概率升一级
    private static int spawnArmorMaterial() {
        int tier = (int) (Math.random() * 3);
        for (int i = 0; i < 3; i++) {
            if (Math.random() < 0.1087) tier++;
        }
        int[] material = {4, 0, 2, 5, 1, 3};    //皮革、铜、金、锁链、铁、钻石
        return material[Math.min(tier, material.length - 1)];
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
                || type == WITHER_SKELETON || type == ZOMBIFIED_PIGLIN;
    }

    //苦力怕的引信，累计到这个秒数就炸
    public static final double CREEPER_FUSE = 1.5;
    public double fuseTime = 0;

    //被打火石直接点着的苦力怕，引信不会因为玩家跑远而后退
    public boolean primed = false;

    //是炸死的还是被打死的，炸死的不掉东西
    public boolean exploded = false;

    //亡灵生物：白天露天会被太阳烧
    public boolean undead() {
        return type == ZOMBIE || type == SKELETON || type == WITHER_SKELETON
                || type == ZOMBIFIED_PIGLIN;
    }

    //原版里不怕火和岩浆的生物：烈焰人、恶魂、凋灵骷髅、僵尸猪灵、凋灵
    public boolean fireImmune() {
        return type == ZOMBIFIED_PIGLIN || type == BLAZE || type == GHAST
                || type == WITHER_SKELETON || type == WITHER;
    }

    //晒太阳掉血的计时
    public double sunTick = 0;

    //===== 近战挥击 =====
    //一次挥击的时长（秒）和出伤时刻（占时长的比例）
    public static final double ATTACK_TIME = 0.24;
    public static final double ATTACK_HIT = 0.55;

    public double attackTimer = 0;     // 正在挥击时递增，0 表示没在挥
    public double attackCooldown = 0;  // 两次挥击之间的间隔
    public boolean attackDone = false; // 这一下是否已经出过伤

    //远程攻击的生物：骷髅（以后拿弩的猪灵也算）
    public boolean ranged() {
        return type == SKELETON;
    }

    //会是拳头打的近战怪（骷髅是远程）
    public boolean melee() {
        return type == ZOMBIE || type == PIGLIN || type == ZOMBIFIED_PIGLIN
                || type == WITHER_SKELETON || type == ENDERMAN || type == SPIDER;
    }

    //中立生物：不惹它就不动手
    public boolean neutral() {
        return type == PIGLIN || type == ZOMBIFIED_PIGLIN || type == ENDERMAN || type == SPIDER;
    }

    //已经被激怒，会无视金盔甲直接追杀
    public boolean angry = false;

    //被别的生物打中后，暂时把仇恨转到打自己的那个生物身上
    public transient Mob revengeTarget = null;
    public double revengeTime = 0;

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
            case ZOMBIFIED_PIGLIN: return 20;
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
        double w;

        switch (type) {
            case COW: w = 0.9; break;
            case SHEEP: w = 0.8; break;
            case PIG: w = 0.8; break;
            //人形怪比动物窄，原版是 0.6 格
            case ZOMBIE: w = 0.6; break;
            case SKELETON: w = 0.6; break;
            case CREEPER: w = 0.6; break;
            case PIGLIN: w = 0.6; break;
            case ZOMBIFIED_PIGLIN: w = 0.6; break;
            case ENDERMAN: w = 0.6; break;
            case WITHER_SKELETON: w = 0.7; break;
            //蜘蛛是横着爬的，比别的宽
            case SPIDER: w = 1.4; break;
            //恶魂个头大
            case GHAST: w = 1.6; break;
            case BLAZE: w = 0.6; break;
            case SHULKER: w = 1.0; break;
            case WITHER: w = 0.9; break;
            case ENDER_DRAGON: w = 3.0; break;
            default: w = 0.5; break;
        }

        return baby ? w * 0.5 : w;
    }

    public double height() {
        double h;

        switch (type) {
            case COW: h = 1.1; break;
            case SHEEP: h = 1.0; break;
            case PIG: h = 0.8; break;
            case ZOMBIE: h = 1.95; break;
            case SKELETON: h = 1.99; break;
            case CREEPER: h = 1.7; break;
            case PIGLIN: h = 1.95; break;
            case ZOMBIFIED_PIGLIN: h = 1.95; break;
            //末影人又高又瘦，将近三格
            case ENDERMAN: h = 2.9; break;
            case WITHER_SKELETON: h = 2.4; break;
            case SPIDER: h = 0.9; break;
            case GHAST: h = 2.4; break;
            case BLAZE: h = 1.8; break;
            //潜影贝本来扁，这里拉高一倍才有立体感
            case SHULKER: h = 2.0; break;
            case WITHER: h = 3.5; break;
            case ENDER_DRAGON: h = 4.0; break;
            default: h = 0.85; break;
        }

        return baby ? h * 0.5 : h;
    }

    //走多快
    public double speed() {
        if (type == ZOMBIE || type == SKELETON || type == ZOMBIFIED_PIGLIN) return 0.032;
        if (type == CREEPER) return 0.03;
        if (type == SPIDER) return 0.0225;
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
