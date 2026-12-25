package Online2DGame.Game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

//动物绘制：牛羊猪用原版贴图切出来的身体、正面脸和腿
//四条腿单独画，前后各两条，走起来一前一后地摆
public class MobRenderer {

    //身体（不含腿）、正面脸、单条腿。远侧那条腿用压暗的版本
    private static BufferedImage cowBody, cowFace, cowLeg, cowLegDark;
    private static BufferedImage pigBody, pigFace, pigLeg, pigLegDark;
    private static BufferedImage sheepBody, sheepFace, sheepLeg, sheepLegDark;

    //鸡的部件拆得更细：腿和脚掌是分开的，脚掌的高度不会被缩放拉长
    private static BufferedImage chickenBody, chickenFace, chickenLeg, chickenFoot, chickenWing;

    //人形怪：头、身、单条臂、单条腿，画的顺序照抄史蒂夫
    private static BufferedImage zombieHead, zombieBody, zombieArm, zombieLeg;
    private static BufferedImage skeletonHead, skeletonBody, skeletonArm, skeletonLeg;
    private static BufferedImage piglinHead, piglinBody, piglinArm, piglinLeg;
    private static BufferedImage zombifiedPiglinHead, zombifiedPiglinBody,
            zombifiedPiglinArm, zombifiedPiglinLeg;
    private static BufferedImage endermanHead, endermanBody, endermanArm, endermanLeg;
    private static BufferedImage witherSkeletonHead, witherSkeletonBody,
            witherSkeletonArm, witherSkeletonLeg;

    //潜影贝：盖子、基座、里面的核心；烈焰人：头 + 棒子；恶魂：头 + 触手
    private static BufferedImage shulkerLid, shulkerBase, shulkerCore;
    private static BufferedImage blazeHead, blazeRod;
    private static BufferedImage ghastHead, ghastTentacle;
    //恶魂张嘴瞪眼的那张，开火的时候用
    private static BufferedImage ghastHeadShooting;

    //凋零：只要那张正面脸
    private static BufferedImage witherSkull;

    //末影龙：从侧视渲染图上裁下来的头、颈、身、尾；翅膀从另一张侧视成品图抠的上下两节
    private static BufferedImage dragonHead, dragonNeck, dragonBody, dragonTail;
    private static BufferedImage dragonWing;

    //官方模型侧视重制版：身体帧和翅膀帧分层，翅膀按官方扇翅帧切换
    private static BufferedImage[] dragonSideBodyFrames;
    private static BufferedImage[] dragonSideWingNearFrames;
    private static BufferedImage[] dragonSideWingFarFrames;

    //苦力怕：一份头、身子、腿；蜘蛛：头、胸、腹、腿
    private static BufferedImage creeperHead, creeperBody, creeperLeg;
    private static BufferedImage spiderHead, spiderThorax, spiderAbdomen, spiderLeg;

    //猪矮胖，单独给短一点、高一点，不然横向一拉就扁了。牛、羊、猪、鸡
    private static final double[] BODY_LEN = {1.15, 1.15, 1.00, 1.00};
    private static final double[] BODY_H = {0.52, 0.52, 0.6, 0.52};

    private static final double LEG_H = 0.30;
    //腿粗按身体宽的比例算，四条腿才排得开
    private static final double LEG_W = 0.20;

    //头的宽度高度和位置，都按身体的比例算
    private static final double HEAD_W = 0.70;
    private static final double HEAD_H = 0.46;
    private static final double HEAD_TOP = 0.18;
    //头往上抬多少，单位是头高
    private static final double HEAD_LIFT = 0.35;
    //正值表示头探出身体前缘多少（按头宽算），越大越靠前
    private static final double HEAD_OVERLAP = 0.325;

    //后腿、前腿的中心在身体上的位置
    //后腿正好齐着屁股，再往后半腿宽腿就会探出身子，看着像多了条尾巴
    private static final double REAR_HIP = 0.1;
    private static final double FRONT_HIP = 0.85;

    //摆腿跟玩家那套一样：先算一个基础摆幅，远侧的取反
    //平时走路放大一点，逃跑的时候甩得更开，对应史蒂夫的走和跑
    private static final double LEG_WALK = 18;
    private static final double LEG_RUN = 32;
    private static final double LEG_BOOST = 1.45;

    //鸡单独一套：身子矮、腿细、脚掌是一条扁的横杠
    private static final double CHICKEN_BODY_LEN = 1.05;
    private static final double CHICKEN_BODY_H = 0.50;
    private static final double CHICKEN_LEG_H = 0.30;
    private static final double CHICKEN_LEG_W = 0.10;
    private static final double CHICKEN_FOOT_W = 0.30;
    //脚掌厚度，直接给像素，不受腿的缩放影响
    private static final int CHICKEN_FOOT_H = 1;
    private static final double CHICKEN_HEAD_W = 0.72;
    private static final double CHICKEN_HEAD_H = 0.56;
    private static final double CHICKEN_LEG_ANGLE = 20;

    //人形怪沿用史蒂夫的比例：头 8、身 12、腿 12，一共 32 个模型像素
    //脚前后挪多远，按整体高的比例算，腿长的怪摆角会自动收小
    private static final double HUMAN_FOOT_TRAVEL = 0.17;
    private static final double HUMAN_ARM_RATIO = 0.7;
    //僵尸的手臂平举向前，走路也不摆，这是它最好认的地方
    private static final double ZOMBIE_ARM_LIFT = 88;

    //苦力怕：整体 26 个模型像素高（头 8 + 身 12 + 腿 6）
    private static final double CREEPER_LEG_ANGLE = 22;

    //蜘蛛：每条腿的节奏浮动，0.02 就是上下差两个百分点
    private static final double SPIDER_LEG_RATE = 0.02;
    //相邻腿的起始相位差
    private static final double SPIDER_LEG_PHASE = 0.9;

    //烈焰人：一圈棒子慢慢自转
    private static final int BLAZE_ROD_COUNT = 8;
    //转速，数字越小转得越慢
    private static final double BLAZE_SPIN = 10;

    //恶魂：九根触手匀速摆，一直不停
    private static final int GHAST_TENTACLES = 9;
    private static final double GHAST_SWING = 16;
    //触手长度占整体高的比例，短一点更像挂着的
    private static final double GHAST_TENTACLE_LEN = 0.17;
    //摆动频率，越小越慢
    private static final double GHAST_SWING_RATE = 0.4;

    //潜影贝开盖：盖子往上抬多高，进度由 Mob 那边随机控制
    private static final double SHULKER_LID_LIFT = 0.25;

    private MobRenderer() {}

    //贴图自己读，省得外面传一大串参数
    public static void load() {
        cowBody = Textures.loadImage("res/mobs/cow_body.png");
        cowFace = Textures.loadImage("res/mobs/cow_face.png");
        cowLeg = Textures.loadImage("res/mobs/cow_leg.png");
        cowLegDark = Textures.loadImage("res/mobs/cow_leg_dark.png");

        pigBody = Textures.loadImage("res/mobs/pig_body.png");
        pigFace = Textures.loadImage("res/mobs/pig_face.png");
        pigLeg = Textures.loadImage("res/mobs/pig_leg.png");
        pigLegDark = Textures.loadImage("res/mobs/pig_leg_dark.png");

        sheepBody = Textures.loadImage("res/mobs/sheep_body.png");
        sheepFace = Textures.loadImage("res/mobs/sheep_face.png");
        sheepLeg = Textures.loadImage("res/mobs/sheep_leg.png");
        sheepLegDark = Textures.loadImage("res/mobs/sheep_leg_dark.png");

        chickenBody = Textures.loadImage("res/mobs/chicken_body.png");
        chickenFace = Textures.loadImage("res/mobs/chicken_face.png");
        chickenLeg = Textures.loadImage("res/mobs/chicken_leg_only.png");
        chickenFoot = Textures.loadImage("res/mobs/chicken_foot.png");
        chickenWing = Textures.loadImage("res/mobs/chicken_wing.png");

        zombieHead = Textures.loadImage("res/mobs/zombie_head.png");
        zombieBody = Textures.loadImage("res/mobs/zombie_body.png");
        zombieArm = Textures.loadImage("res/mobs/zombie_arm.png");
        zombieLeg = Textures.loadImage("res/mobs/zombie_leg.png");

        skeletonHead = Textures.loadImage("res/mobs/skeleton_head.png");
        skeletonBody = Textures.loadImage("res/mobs/skeleton_body.png");
        skeletonArm = Textures.loadImage("res/mobs/skeleton_arm.png");
        skeletonLeg = Textures.loadImage("res/mobs/skeleton_leg.png");

        creeperHead = Textures.loadImage("res/mobs/creeper_head.png");
        creeperBody = Textures.loadImage("res/mobs/creeper_body.png");
        creeperLeg = Textures.loadImage("res/mobs/creeper_leg.png");

        spiderHead = Textures.loadImage("res/mobs/spider_head.png");
        spiderThorax = Textures.loadImage("res/mobs/spider_thorax.png");
        spiderAbdomen = Textures.loadImage("res/mobs/spider_abdomen.png");
        spiderLeg = Textures.loadImage("res/mobs/spider_leg.png");

        piglinHead = Textures.loadImage("res/mobs/piglin_head.png");
        piglinBody = Textures.loadImage("res/mobs/piglin_body.png");
        piglinArm = Textures.loadImage("res/mobs/piglin_arm.png");
        piglinLeg = Textures.loadImage("res/mobs/piglin_leg.png");
        zombifiedPiglinHead = Textures.loadImage("res/mobs/zombified_piglin_head.png");
        zombifiedPiglinBody = Textures.loadImage("res/mobs/zombified_piglin_body.png");
        zombifiedPiglinArm = Textures.loadImage("res/mobs/zombified_piglin_arm.png");
        zombifiedPiglinLeg = Textures.loadImage("res/mobs/zombified_piglin_leg.png");

        endermanHead = Textures.loadImage("res/mobs/enderman_head.png");
        endermanBody = Textures.loadImage("res/mobs/enderman_body.png");
        endermanArm = Textures.loadImage("res/mobs/enderman_arm.png");
        endermanLeg = Textures.loadImage("res/mobs/enderman_leg.png");

        witherSkeletonHead = Textures.loadImage("res/mobs/wither_skeleton_head.png");
        witherSkeletonBody = Textures.loadImage("res/mobs/wither_skeleton_body.png");
        witherSkeletonArm = Textures.loadImage("res/mobs/wither_skeleton_arm.png");
        witherSkeletonLeg = Textures.loadImage("res/mobs/wither_skeleton_leg.png");

        shulkerLid = Textures.loadImage("res/mobs/shulker_lid.png");
        shulkerBase = Textures.loadImage("res/mobs/shulker_base.png");
        shulkerCore = Textures.loadImage("res/mobs/shulker_core.png");

        blazeHead = Textures.loadImage("res/mobs/blaze_head.png");
        blazeRod = Textures.loadImage("res/mobs/blaze_rod.png");

        ghastHead = Textures.loadImage("res/mobs/ghast_head.png");
        ghastHeadShooting = Textures.loadImage("res/mobs/ghast_head_shooting.png");
        ghastTentacle = Textures.loadImage("res/mobs/ghast_tentacle.png");

        witherSkull = Textures.loadImage("res/mobs/wither_skull.png");

        dragonHead = Textures.loadImage("res/mobs/dragon_head.png");
        dragonNeck = Textures.loadImage("res/mobs/dragon_neck.png");
        dragonBody = Textures.loadImage("res/mobs/dragon_body.png");
        dragonTail = Textures.loadImage("res/mobs/dragon_tail.png");
        dragonWing = Textures.loadImage("res/mobs/dragon_wing.png");

        dragonSideBodyFrames = new BufferedImage[8];
        dragonSideWingNearFrames = new BufferedImage[8];
        dragonSideWingFarFrames = new BufferedImage[8];
        for (int i = 0; i < dragonSideBodyFrames.length; i++) {
            dragonSideBodyFrames[i] = Textures.loadImage("res/mobs/dragon_body_side_" + i + ".png");
            dragonSideWingNearFrames[i] = Textures.loadImage("res/mobs/dragon_wing_near_" + i + ".png");
            dragonSideWingFarFrames[i] = Textures.loadImage("res/mobs/dragon_wing_far_" + i + ".png");
        }
    }

    public static void draw(Graphics g, Mob m, int feetX, int feetY, int unit) {
        int w = (int) Math.round(m.width() * unit);
        int h = (int) Math.round(m.height() * unit);

        //受击或正在倒下时整只染红；末影龙不做这个效果
        hurtTint = (m.hurtTime > 0 || m.dying) && m.type != Mob.ENDER_DRAGON;

        //苦力怕蓄力：越接近爆炸越白，同时鼓起来一点
        if (m.type == Mob.CREEPER && m.fuseTime > 0) {
            whiteMix = Math.min(1, m.fuseTime / Mob.CREEPER_FUSE);

            double grow = 1 + 0.18 * whiteMix;
            w = (int) Math.round(w * grow);
            h = (int) Math.round(h * grow);
        } else {
            whiteMix = 0;
        }

        //鸡是两足，身子比例和腿的摆法都跟四足不一样，单独走一套
        if (m.type == Mob.CHICKEN) {
            drawChicken(g, m, feetX, feetY, w, h);
            return;
        }

        //人形怪：僵尸、骷髅、猪灵、末影人、凋零骷髅，共用同一套四肢逻辑
        if (isHumanoid(m.type)) {
            drawHumanoid(g, m, feetX, feetY, w, h);
            return;
        }

        //苦力怕：四条短腿的方块
        if (m.type == Mob.CREEPER) {
            drawCreeper(g, m, feetX, feetY, w, h);
            return;
        }

        //蜘蛛：八条腿横着爬
        if (m.type == Mob.SPIDER) {
            drawSpider(g, m, feetX, feetY, w, h);
            return;
        }

        //潜影贝：基座 + 核心 + 盖子，钉在地上不动
        if (m.type == Mob.SHULKER) {
            drawShulker(g, m, feetX, feetY, w, h);
            return;
        }

        //烈焰人：头 + 身体，外面一圈棒子自转
        if (m.type == Mob.BLAZE) {
            drawBlaze(g, m, feetX, feetY, w, h);
            return;
        }

        //恶魂：只有一个大头，底下挂一排触手
        if (m.type == Mob.GHAST) {
            drawGhast(g, m, feetX, feetY, w, h);
            return;
        }

        //凋零：一颗身子，顶着三颗骷髅头
        if (m.type == Mob.WITHER) {
            drawWither(g, m, feetX, feetY, w, h);
            return;
        }

        //末影龙：头、身子、翅膀、尾巴
        if (m.type == Mob.ENDER_DRAGON) {
            drawDragon(g, m, feetX, feetY, w, h);
            return;
        }

        BufferedImage body;
        BufferedImage face;
        BufferedImage leg;
        BufferedImage legDark;

        switch (m.type) {
            case Mob.COW:
                body = cowBody;
                face = cowFace;
                leg = cowLeg;
                legDark = cowLegDark;
                break;
            case Mob.PIG:
                body = pigBody;
                face = pigFace;
                leg = pigLeg;
                legDark = pigLegDark;
                break;
            default:
                body = sheepBody;
                face = sheepFace;
                leg = sheepLeg;
                legDark = sheepLegDark;
                break;
        }

        if (body == null || face == null || leg == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        int type = (m.type >= 0 && m.type < BODY_LEN.length) ? m.type : Mob.COW;

        int bodyW = (int) Math.round(w * BODY_LEN[type]);
        int bodyH = (int) Math.round(h * BODY_H[type]);

        //腿长至少给 6 像素，太矮的猪也不会看不见腿
        int legH = Math.max(6, (int) Math.round(h * LEG_H));
        int legW = Math.max(4, (int) Math.round(bodyW * LEG_W));

        int left = feetX - bodyW / 2;
        int bodyTop = feetY - legH - bodyH;
        int legTop = bodyTop + bodyH - 4;

        //跟玩家一个套路：先算一个基础摆幅，远侧取反
        //平时走路放大一点，逃跑的时候甩得更开
        boolean running = m.fleeTime > 0;

        double walkBoost = running ? 1 : LEG_BOOST;
        double legAmount = (running ? LEG_RUN : LEG_WALK) * walkBoost;

        double legSwing = m.moving ? Math.sin(m.walkPhase) * legAmount : 0;

        //朝左时整张图镜像了，转的方向要跟着反，脚才往行进方向摆
        double dir = m.facingLeft ? 1 : -1;
        double base = legSwing * dir;

        //躯干整体上下起伏，频率是步频的两倍，跟玩家一致
        int bob = m.moving
                ? (int) Math.round(Math.sin(m.walkPhase * 2) * h * 0.03)
                : 0;

        bodyTop += bob;
        legTop += bob;

        int rearHip = left + (int) Math.round(bodyW * REAR_HIP) - legW / 2;
        int frontHip = left + (int) Math.round(bodyW * FRONT_HIP) - legW / 2;

        //远侧那两条腿先画，被身子压在后面
        drawLeg(g, legDark, rearHip, legTop, legW, legH + 4, m.facingLeft, base);
        drawLeg(g, legDark, frontHip, legTop, legW, legH + 4, m.facingLeft, -base);

        //身体
        drawSprite(g, body, left, bodyTop, bodyW, bodyH, m.facingLeft);

        //头：压在身体前端一截
        int headW = Math.max(6, (int) Math.round(w * HEAD_W));
        int headH = Math.max(6, (int) Math.round(h * HEAD_H));

        int overlap = (int) Math.round(headW * HEAD_OVERLAP);

        int headX = m.facingLeft
                ? left - overlap
                : left + bodyW - headW + overlap;

        int headY = bodyTop + (int) Math.round(h * HEAD_TOP)
                - (int) Math.round(headH * 0.45)
                - (int) Math.round(headH * HEAD_LIFT);

        drawSprite(g, face, headX, headY, headW, headH, m.facingLeft);

        //近侧那两条腿最后画，盖在身子前面，相位跟远侧相反
        drawLeg(g, leg, rearHip, legTop, legW, legH + 4, m.facingLeft, -base);
        drawLeg(g, leg, frontHip, legTop, legW, legH + 4, m.facingLeft, base);
    }

    //一条腿：绕腿根转，脚才画出弧线，不是整条腿平移
    private static void drawLeg(Graphics g, BufferedImage leg, int x, int y,
                                int w, int h, boolean flip, double angleDeg) {
        if (leg == null || w <= 0 || h <= 0) return;

        if (angleDeg == 0) {
            drawSprite(g, leg, x, y, w, h, flip);
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        //轴心取腿根的正中，也就是藏在身子里的那一点
        g2.rotate(Math.toRadians(angleDeg), x + w / 2.0, y);
        drawSprite(g2, leg, x, y, w, h, flip);

        g2.dispose();
    }

    //===== 受击染色：直接把贴图染红，不做半透明罩子 =====
    private static final java.util.Map<BufferedImage, BufferedImage> RED_CACHE
            = new java.util.HashMap<>();

    //是否正处在受击染色状态，由 draw() 每次进来时设置
    private static boolean hurtTint = false;

    public static void setHurtTint(boolean on) {
        hurtTint = on;
    }

    //把一张贴图整体染红，结果缓存起来，不用每帧重算
    public static BufferedImage tintRed(BufferedImage src) {
        if (!hurtTint || src == null) return src;

        BufferedImage cached = RED_CACHE.get(src);
        if (cached != null) return cached;

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(),
                BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) continue;

                int r = (argb >> 16) & 0xFF;
                int g2 = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                //红色占主体，其余压暗，保留一点明暗层次
                int nr = Math.min(255, (r * 45 + 255 * 55) / 100);
                int ng = g2 * 35 / 100;
                int nb = b * 35 / 100;

                out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }

        RED_CACHE.put(src, out);
        return out;
    }

    //===== 按光照压暗：贴图跟着所在地的光变亮变暗 =====
    private static final java.util.Map<BufferedImage, BufferedImage[]> LIGHT_CACHE
            = new java.util.HashMap<>();
    private static final java.util.Map<BufferedImage, BufferedImage[]> LIGHT_CACHE_END
            = new java.util.HashMap<>();
    private static boolean endAmbient = false;

    public static void setEndAmbient(boolean value) {
        endAmbient = value;
    }

    //当前画的东西所在位置的光，0~15，由外面每次画之前设置
    private static int lightLevel = 15;

    public static void setLightLevel(int level) {
        if (level < 0) level = 0;
        if (level > 15) level = 15;
        lightLevel = level;
    }

    //一张贴图按当前光照压暗，按（原图，等级）缓存
    public static BufferedImage applyLight(BufferedImage src) {
        if (src == null || lightLevel >= 15) return src;

        java.util.Map<BufferedImage, BufferedImage[]> cache = endAmbient ? LIGHT_CACHE_END : LIGHT_CACHE;
        BufferedImage[] arr = cache.get(src);
        if (arr == null) {
            arr = new BufferedImage[16];
            cache.put(src, arr);
        }

        BufferedImage out = arr[lightLevel];
        if (out != null) return out;

        //0 级最暗，15 级原样；末地用原版的 0.25 环境光和方块光曲线
        double keep;
        if (endAmbient) {
            double level = lightLevel / 15.0;
            double blockBrightness = level / (4.0 - 3.0 * level);
            keep = GameMap.END_AMBIENT_LIGHT
                    + (1.0 - GameMap.END_AMBIENT_LIGHT) * blockBrightness;
        } else {
            keep = 0.22 + 0.78 * lightLevel / 15.0;
        }

        out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) continue;

                int r = (int) Math.round(((argb >> 16) & 0xFF) * keep);
                int gg = (int) Math.round(((argb >> 8) & 0xFF) * keep);
                int b = (int) Math.round((argb & 0xFF) * keep);

                out.setRGB(x, y, (a << 24) | (r << 16) | (gg << 8) | b);
            }
        }

        arr[lightLevel] = out;
        return out;
    }

    //苦力怕蓄力时的白色混合量，0 正常，1 纯白
    private static double whiteMix = 0;

    //把贴图往白色混，mix 从 0 到 1
    private static BufferedImage tintWhite(BufferedImage src, double mix) {
        if (mix <= 0 || src == null) return src;

        int w = src.getWidth();
        int h = src.getHeight();

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int m100 = (int) Math.round(Math.min(1, mix) * 100);
        int keep = 100 - m100;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) continue;

                int r = (argb >> 16) & 0xFF;
                int g2 = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                int nr = (r * keep + 255 * m100) / 100;
                int ng = (g2 * keep + 255 * m100) / 100;
                int nb = (b * keep + 255 * m100) / 100;

                out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }

        return out;
    }

    //朝左就把图横过来画，位置不变
    private static void drawSprite(Graphics g, BufferedImage img,
                                   int x, int y, int w, int h, boolean flip) {
        if (img == null || w <= 0 || h <= 0) return;

        img = tintRed(img);
        img = applyLight(img);
        img = tintWhite(img, whiteMix);

        if (flip) {
            g.drawImage(img, x + w, y, -w, h, null);
        } else {
            g.drawImage(img, x, y, w, h, null);
        }
    }

    //贴图没读到时的兜底：纯色块
    private static void drawFallback(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        Color body;

        switch (m.type) {
            case Mob.COW: body = new Color(240, 240, 240); break;
            case Mob.SHEEP: body = new Color(235, 235, 230); break;
            case Mob.PIG: body = new Color(240, 160, 165); break;
            default: body = new Color(245, 245, 245); break;
        }

        int legH = Math.max(3, h * 3 / 10);
        int t = (m.type >= 0 && m.type < BODY_LEN.length) ? m.type : Mob.COW;
        int bw = (int) Math.round(w * BODY_LEN[t]);

        g.setColor(body.darker());
        g.fillRect(feetX - bw / 3, feetY - legH, Math.max(2, w / 6), legH);
        g.fillRect(feetX + bw / 6, feetY - legH, Math.max(2, w / 6), legH);

        g.setColor(body);
        g.fillRect(feetX - bw / 2, feetY - legH - h / 2, bw, h / 2);
    }

    //鸡：两足，腿细，脚掌单独一条扁杠
    private static void drawChicken(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        if (chickenBody == null || chickenFace == null || chickenLeg == null
                || chickenFoot == null || chickenWing == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        int bodyW = (int) Math.round(w * CHICKEN_BODY_LEN);
        int bodyH = (int) Math.round(h * CHICKEN_BODY_H);
        int legH = Math.max(6, (int) Math.round(h * CHICKEN_LEG_H));

        //腿只要一像素宽，脚掌另外按像素给高度
        int legW = Math.max(1, (int) Math.round(bodyW * CHICKEN_LEG_W));
        int footW = Math.max(2, (int) Math.round(bodyW * CHICKEN_FOOT_W));

        int left = feetX - bodyW / 2;
        int bodyTop = feetY - legH - bodyH;
        int legTop = bodyTop + bodyH - 1;

        //跟玩家一个套路：一个基础摆幅，两条腿反相
        double swing = m.moving ? Math.sin(m.walkPhase) * CHICKEN_LEG_ANGLE : 0;
        double dir = m.facingLeft ? 1 : -1;

        //躯干起伏，两倍步频
        int bob = m.moving
                ? (int) Math.round(Math.sin(m.walkPhase * 2) * h * 0.03)
                : 0;

        bodyTop += bob;
        legTop += bob;

        //两条腿一前一后
        drawChickenLeg(g, left + (int) Math.round(bodyW * 0.34), legTop,
                legW, legH, footW, swing * dir, m.facingLeft);

        drawChickenLeg(g, left + (int) Math.round(bodyW * 0.62), legTop,
                legW, legH, footW, -swing * dir, m.facingLeft);

        //身体
        drawSprite(g, chickenBody, left, bodyTop, bodyW, bodyH, m.facingLeft);

        //翅膀压在身子上
        drawSprite(g, chickenWing,
                left + (int) Math.round(bodyW * 0.16),
                bodyTop + (int) Math.round(bodyH * 0.28),
                (int) Math.round(bodyW * 0.44),
                (int) Math.round(bodyH * 0.55),
                m.facingLeft);

        //头：顶在身体前上方
        int headW = Math.max(6, (int) Math.round(w * CHICKEN_HEAD_W));
        int headH = Math.max(6, (int) Math.round(h * CHICKEN_HEAD_H));

        int headX = m.facingLeft
                ? left - headW / 6
                : left + bodyW - headW + headW / 6;

        int headY = bodyTop - (int) Math.round(headH * 0.72);

        drawSprite(g, chickenFace, headX, headY, headW, headH, m.facingLeft);
    }

    //一条鸡腿：腿绕腿根转，脚掌固定成扁的一条，跟着腿根走但不跟着转
    private static void drawChickenLeg(Graphics g, int x, int legTop, int legW, int legH,
                                       int footW, double angleDeg, boolean flip) {
        drawLeg(g, chickenLeg, x, legTop, legW, legH, flip, angleDeg);

        //腿转开以后脚底会往一边偏，脚掌跟着挪过去，但保持水平
        double rad = Math.toRadians(angleDeg);
        int footX = x + legW / 2
                - (int) Math.round(Math.sin(rad) * legH)
                - footW / 2;

        drawSprite(g, chickenFoot, footX, legTop + legH, footW, CHICKEN_FOOT_H, flip);
    }

    //是不是人形：这几种共用一套四肢逻辑，只是贴图和尺寸不同
    private static boolean isHumanoid(int type) {
        return type == Mob.ZOMBIE || type == Mob.SKELETON
                || type == Mob.PIGLIN || type == Mob.ZOMBIFIED_PIGLIN
                || type == Mob.ENDERMAN || type == Mob.WITHER_SKELETON;
    }

    //人形怪：比例和画序照抄史蒂夫，四肢绕各自的根转
    //尺寸全部从贴图自己的宽高推出来，末影人的长手长腿也能自适应
    private static void drawHumanoid(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        BufferedImage head;
        BufferedImage body;
        BufferedImage arm;
        BufferedImage leg;

        switch (m.type) {
            case Mob.PIGLIN:
                head = piglinHead;
                body = piglinBody;
                arm = piglinArm;
                leg = piglinLeg;
                break;
            case Mob.ZOMBIFIED_PIGLIN:
                head = zombifiedPiglinHead;
                body = zombifiedPiglinBody;
                arm = zombifiedPiglinArm;
                leg = zombifiedPiglinLeg;
                break;
            case Mob.ENDERMAN:
                head = endermanHead;
                body = endermanBody;
                arm = endermanArm;
                leg = endermanLeg;
                break;
            case Mob.WITHER_SKELETON:
                head = witherSkeletonHead;
                body = witherSkeletonBody;
                arm = witherSkeletonArm;
                leg = witherSkeletonLeg;
                break;
            case Mob.SKELETON:
                head = skeletonHead;
                body = skeletonBody;
                arm = skeletonArm;
                leg = skeletonLeg;
                break;
            default:
                head = zombieHead;
                body = zombieBody;
                arm = zombieArm;
                leg = zombieLeg;
                break;
        }

        if (head == null || body == null || arm == null || leg == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        //整体高 = 头 + 身 + 腿，直接拿贴图高度加，省得给每种怪记一套比例
        int modelH = head.getHeight() + body.getHeight() + leg.getHeight();
        double u = (double) h / modelH;
        //护甲比身体大一圈，和玩家一样，按模型单位算一个像素的边
        int armorPad = Math.max(1, (int) Math.round(u * 0.5));

        int headH = (int) Math.round(head.getHeight() * u);
        int headW = Math.max(4, (int) Math.round(head.getWidth() * u));

        int bodyH = (int) Math.round(body.getHeight() * u);
        //侧面看身体宽度是「厚度」不是「正面宽」，所以按侧面贴图的宽度来
        int bodyW = Math.max(4, (int) Math.round(body.getWidth() * u));

        int legH = (int) Math.round(leg.getHeight() * u);
        int legW = Math.max(2, (int) Math.round(leg.getWidth() * u));

        //末影人的手和腿一样长，所以手臂长度也按贴图算
        int armLen = (int) Math.round(arm.getHeight() * u);
        int armW = Math.max(2, (int) Math.round(arm.getWidth() * u));

        int top = feetY - h;
        int shoulderY = top + headH;
        int hipY = shoulderY + bodyH;
        int cx = feetX;

        //脚前后挪的距离固定成整体高的一小截，腿越长摆角就越小
        //不这么算的话，末影人三十格长的腿一摆就甩出去一大截
        double swingTarget = modelH * HUMAN_FOOT_TRAVEL;
        double legAngle = Math.toDegrees(Math.asin(
                Math.min(0.9, swingTarget / Math.max(1, leg.getHeight()))));

        //腿左右反相，手臂跟腿反向
        double legSwing = m.moving ? Math.sin(m.walkPhase) * legAngle : 0;

        double armSwing = -legSwing * HUMAN_ARM_RATIO;

        //朝左时镜像了，转的方向跟着反
        double dir = m.facingLeft ? 1 : -1;

        //僵尸、僵尸猪灵和凋零骷髅的手臂都是平举向前的，走路也不摆，摆了就不像了
        boolean armForward = (m.type == Mob.ZOMBIE || m.type == Mob.ZOMBIFIED_PIGLIN
                || m.type == Mob.WITHER_SKELETON);
        double farArm = armForward ? ZOMBIE_ARM_LIFT * dir : -armSwing * dir;
        double nearArm = armForward ? ZOMBIE_ARM_LIFT * dir : armSwing * dir;

        //挥击：猪灵和末影人跟史蒂夫一样是正弦弧
        //僵尸和凋零骷髅手臂本来就举着，走「抬手→砸下」
        if (m.attackTimer > 0) {
            double p = m.attackTimer / Mob.ATTACK_TIME;

            double swingArc;
            if (m.type == Mob.PIGLIN || m.type == Mob.ENDERMAN) {
                swingArc = Math.sin(p * Math.PI) * 55;                    // 史蒂夫那套
            } else {
                if (p < 0.45) swingArc = 85 * (p / 0.45);                 // 抬手
                else swingArc = 85 - 125 * ((p - 0.45) / 0.55);           // 砸下
            }

            //僵尸和凋零骷髅两只手一起抬、一起砸，不能只动近侧那只
            if (armForward) {
                farArm += swingArc * dir;
                nearArm += swingArc * dir;
            } else {
                nearArm += swingArc * dir;
            }
        }

        //拉弓瞄准：两只手都举起来指向目标
        if (m.aiming) {
            farArm = m.aimArm;
            nearArm = m.aimArm;
        }

        //猪灵交易时只让不拿武器的那只手端着金锭略微前伸，拿武器的手保持原姿势
        boolean piglinBarter = m.type == Mob.PIGLIN && m.barterTime > 0;
        if (piglinBarter) {
            farArm = 72 * dir;
        }

        //两条腿站在同一个位置，近侧后画把远侧盖住
        //只有走起来相位相反甩开，远侧那条才露出来

        //远侧的腿和臂先画，被身子压住
        drawLimb(g, leg, cx, hipY, legW, legH, -legSwing * dir, m.facingLeft);
        drawArmorLimb(g, m.armorLegs, 3, cx, hipY, legW, legH, -legSwing * dir, m.facingLeft, armorPad);
        drawArmorLimb(g, m.armorFeet, 3, cx, hipY, legW, legH, -legSwing * dir, m.facingLeft, armorPad);
        drawLimb(g, arm, cx, shoulderY, armW, armLen, farArm, m.facingLeft);
        drawArmorLimb(g, m.armorChest, 2, cx, shoulderY, armW, armLen, farArm, m.facingLeft, armorPad);

        //骷髅的身子只有镂空的肋骨，没脊椎会看着悬空
        //拿手臂那根骨头竖在中线上当脊柱，压在肋骨后面
        if (m.type == Mob.SKELETON || m.type == Mob.WITHER_SKELETON) {
            int spineW = Math.max(2, (int) Math.round(arm.getWidth() * u));
            drawSprite(g, arm, cx - spineW / 2, shoulderY, spineW, bodyH, m.facingLeft);
        }

        //朝左的时候，右手在身体后面，武器先画在身体下面
        if (m.facingLeft && m.heldType != 0) {
            drawMobHeld(g, m, cx, shoulderY, armLen, nearArm, u);
        }

        //身体
        drawSprite(g, body, cx - bodyW / 2, shoulderY, bodyW, bodyH, m.facingLeft);
        drawArmorSprite(g, m.armorChest, 1, cx - bodyW / 2, shoulderY, bodyW, bodyH, m.facingLeft, armorPad);

        //头先画，近侧手臂和手里的东西最后压在头上
        if (piglinBarter) {
            java.awt.Graphics2D headG = (java.awt.Graphics2D) g.create();
            headG.rotate(Math.toRadians(m.facingLeft ? -12 : 12),
                    cx, top + headH / 2.0);
            drawSprite(headG, head, cx - headW / 2, top, headW, headH, m.facingLeft);
            drawArmorSprite(headG, m.armorHead, 0, cx - headW / 2, top,
                    headW, headH, m.facingLeft, armorPad);
            headG.dispose();
        } else {
            drawSprite(g, head, cx - headW / 2, top, headW, headH, m.facingLeft);
            drawArmorSprite(g, m.armorHead, 0, cx - headW / 2, top, headW, headH, m.facingLeft, armorPad);
        }

        //猪灵交易时另一只手端着金锭
        if (piglinBarter) {
            drawMobOffhand(g, m, cx, shoulderY, armLen, farArm, u);
        }

        //朝右的时候，武器在身体和头上面，再让近侧的手臂压住握把
        if (!m.facingLeft && m.heldType != 0) {
            drawMobHeld(g, m, cx, shoulderY, armLen, nearArm, u);
        }

        //近侧的腿和手臂
        drawLimb(g, leg, cx, hipY, legW, legH, legSwing * dir, m.facingLeft);
        drawArmorLimb(g, m.armorLegs, 3, cx, hipY, legW, legH, legSwing * dir, m.facingLeft, armorPad);
        drawArmorLimb(g, m.armorFeet, 3, cx, hipY, legW, legH, legSwing * dir, m.facingLeft, armorPad);
        drawLimb(g, arm, cx, shoulderY, armW, armLen, nearArm, m.facingLeft);
        drawArmorLimb(g, m.armorChest, 2, cx, shoulderY, armW, armLen, nearArm, m.facingLeft, armorPad);
    }

    private static void drawArmorSprite(Graphics g, int armorType, int part,
                                        int x, int y, int w, int h, boolean flip, int pad) {
        if (armorType == 0) return;
        BufferedImage img = PlayerRenderer.armorPart(armorType, true, part);
        if (img != null) {
            drawSprite(g, img, x - pad, y - pad, w + pad * 2, h + pad * 2, flip);
        }
    }

    private static void drawArmorLimb(Graphics g, int armorType, int part, int cx, int pivotY,
                                      int limbW, int limbH, double angleDeg, boolean flip, int pad) {
        if (armorType == 0) return;
        BufferedImage img = PlayerRenderer.armorPart(armorType, true, part);
        if (img == null) return;

        int x = cx - limbW / 2 - pad;
        int y = pivotY - pad;
        int w = limbW + pad * 2;
        int h = limbH + pad * 2;

        if (angleDeg == 0) {
            drawSprite(g, img, x, y, w, h, flip);
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(angleDeg), cx, pivotY);
        drawSprite(g2, img, x, y, w, h, flip);
        g2.dispose();
    }

    //一条胳膊或一条腿：绕根部正中转，跟玩家的写法一致
    private static void drawLimb(Graphics g, BufferedImage img, int cx, int pivotY,
                                 int limbW, int limbH, double angleDeg, boolean flip) {
        drawLeg(g, img, cx - limbW / 2, pivotY, limbW, limbH, flip, angleDeg);
    }

    //手里拿的武器：从肩关节算到手的位置，再斜着放，跟玩家一套算法
    private static void drawMobHeld(Graphics g, Mob m, int cx, int shoulderY,
                                    int armLen, double armAngle, double unit) {
        int held = m.heldType;
        if (held == 0) return;

        int size = (int) Math.round(PlayerRenderer.heldUnits(held) * unit);

        double rad = Math.toRadians(armAngle);
        double handX = cx - Math.sin(rad) * armLen;
        double handY = shoulderY + Math.cos(rad) * armLen;

        //拉弓瞄准：弓直接指向目标方向，不再按普通持握摆
        if (m.aiming) {
            PlayerRenderer.drawHeldItem(g, held, (int) handX, (int) handY, size,
                    false, m.aimArrow + 135, m.aimPull, true);
            return;
        }

        //弓弩有锚点，抓在手上就行，不再往前推
        boolean anchored = held == GameMap.BOW || held == GameMap.CROSSBOW;

        //只有僵尸、僵尸猪灵和凋零骷髅的武器收得靠近身体，别的怪保持原样
        boolean zombieLike = m.type == Mob.ZOMBIE || m.type == Mob.ZOMBIFIED_PIGLIN
                || m.type == Mob.WITHER_SKELETON;
        if (!anchored) {
            handX += (m.facingLeft ? -1 : 1) * size * (zombieLike ? -0.05 : 0.325);
        }

        //朝右用 -45，朝左用 +45
        double baseAngle = m.facingLeft ? 45 : -45;
        double angle = baseAngle + armAngle * 0.5;

        //僵尸和凋零骷髅的武器再往上抬一点，并朝身体方向转 45 度
        if (zombieLike) {
            handY -= size * 0.35;
            angle += m.facingLeft ? 45 : -45;
        }

        PlayerRenderer.drawHeldItem(g, held, (int) handX, (int) handY, size, m.facingLeft, angle);
    }

    //猪灵另一只手里的金锭；手跟着远侧手臂的末端走
    private static void drawMobOffhand(Graphics g, Mob m, int cx, int shoulderY,
                                       int armLen, double armAngle, double unit) {
        int size = (int) Math.round(PlayerRenderer.heldUnits(GameMap.GOLD_INGOT) * unit);
        double rad = Math.toRadians(armAngle);
        double handX = cx - Math.sin(rad) * armLen;
        double handY = shoulderY + Math.cos(rad) * armLen;

        PlayerRenderer.drawHeldItem(g, GameMap.GOLD_INGOT,
                (int) handX, (int) handY, size, m.facingLeft, 0);
    }

    //苦力怕：方块身子加四条短腿，头就是那张标志性的脸
    private static void drawCreeper(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        if (creeperHead == null || creeperBody == null || creeperLeg == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        //头 8、身 12、腿 6，合起来 26 个模型像素
        double u = h / 26.0;

        int headH = (int) Math.round(8 * u);
        int bodyH = (int) Math.round(12 * u);
        int legH = (int) Math.round(6 * u);

        int headW = Math.max(4, (int) Math.round(creeperHead.getWidth() * u));
        int bodyW = Math.max(3, (int) Math.round(creeperBody.getWidth() * u));
        int legW = Math.max(3, (int) Math.round(creeperLeg.getWidth() * u));

        int top = feetY - h;
        int bodyTop = top + headH;
        int legTop = bodyTop + bodyH;
        int cx = feetX;

        double swing = m.moving ? Math.sin(m.walkPhase) * CREEPER_LEG_ANGLE : 0;
        double dir = m.facingLeft ? 1 : -1;

        //前后两对腿错开一点，不然四条全叠在同一个位置
        int spread = Math.max(1, (int) Math.round(1.6 * u));

        int backX = cx - spread - legW / 2;
        int frontX = cx + spread - legW / 2;

        //远侧两条先画
        drawLeg(g, creeperLeg, backX, legTop, legW, legH, m.facingLeft, -swing * dir);
        drawLeg(g, creeperLeg, frontX, legTop, legW, legH, m.facingLeft, swing * dir);

        //身子
        drawSprite(g, creeperBody, cx - bodyW / 2, bodyTop, bodyW, bodyH, m.facingLeft);

        //近侧两条
        drawLeg(g, creeperLeg, backX, legTop, legW, legH, m.facingLeft, swing * dir);
        drawLeg(g, creeperLeg, frontX, legTop, legW, legH, m.facingLeft, -swing * dir);

        //头
        drawSprite(g, creeperHead, cx - headW / 2, top, headW, headH, m.facingLeft);
    }

    //蜘蛛：头胸腹横着串起来，八条腿从胸口放射出去
    private static void drawSpider(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        if (spiderHead == null || spiderThorax == null || spiderAbdomen == null
                || spiderLeg == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        //身子横着排：头在行进方向那头，胸居中，腹拖在后面
        int abdW = Math.max(6, (int) Math.round(w * 0.42));
        int abdH = Math.max(5, (int) Math.round(h * 0.58));
        int thoW = Math.max(4, (int) Math.round(w * 0.18));
        int thoH = Math.max(4, (int) Math.round(h * 0.44));
        int headW = Math.max(4, (int) Math.round(w * 0.20));
        int headH = Math.max(4, (int) Math.round(h * 0.40));

        int cx = feetX;
        int dir = m.facingLeft ? -1 : 1;

        int cy = feetY - (int) Math.round(h * 0.52);

        //三段的中心，沿行进方向往前排
        int thoraxCx = cx;
        int headCx = cx + dir * (thoW / 2 + headW / 2);
        int abdCx = cx - dir * (thoW / 2 + abdW / 2);

        //每条腿都要踩到地，所以长度不能一样：
        //腿长 = 垂直落差 ÷ sin(角度)，中间那条最短、越靠边越长
        int drop = feetY - cy;
        if (drop < 4) drop = 4;

        int maxLen = (int) Math.round(w * 1.1);

        for (int i = 0; i < 8; i++) {
            //45 到 135 度铺开，比之前收得窄，最外侧那两条不会甩太远
            //角度越贴近垂直，sin 越大、腿越短，脚仍然贴地
            double ang = 45 + i * (90.0 / 7.0);

            //每条腿的节奏略有不同：频率上下浮动几个百分点
            //一样快的话走久了会僵成固定图案，有点差异才像活物
            double rate = 1.0 + (i - 3.5) * SPIDER_LEG_RATE;

            //走起来依次摆一下，长度会跟着重算，脚仍然贴地
            if (m.moving) {
                ang += Math.sin(m.walkPhase * rate + i * SPIDER_LEG_PHASE) * 10;
            }

            double rad = Math.toRadians(ang);
            double s = Math.sin(rad);
            if (s < 0.25) s = 0.25;

            int len = (int) Math.round(drop / s);
            if (len > maxLen) len = maxLen;
            if (len < 6) len = 6;

            int thick = Math.max(2, (int) Math.round(h * 0.12));

            //腿根贴着胸口，整条沿角度往外伸，末端正好落在地面
            int x = thoraxCx + (int) Math.round(Math.cos(rad) * len / 2) - len / 2;
            int y = cy + (int) Math.round(Math.sin(rad) * len / 2) - thick / 2;

            drawLeg(g, spiderLeg, x, y, len, thick, m.facingLeft, ang);
        }

        //腹部在最里面，先画
        drawSprite(g, spiderAbdomen, abdCx - abdW / 2, cy - abdH / 2, abdW, abdH, m.facingLeft);
        //胸口压上去
        drawSprite(g, spiderThorax, thoraxCx - thoW / 2, cy - thoH / 2, thoW, thoH, m.facingLeft);
        //头在最前
        drawSprite(g, spiderHead, headCx - headW / 2, cy - headH / 2, headW, headH, m.facingLeft);
    }

    //潜影贝：底下基座，上面盖子，中间露出带脸的核心，钉在原地不动
    private static void drawShulker(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        if (shulkerLid == null || shulkerBase == null || shulkerCore == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        int cx = feetX;

        int baseW = Math.max(6, (int) Math.round(w * 0.92));
        int baseH = Math.max(4, (int) Math.round(h * 0.26));
        int lidW = Math.max(6, (int) Math.round(w * 0.98));
        int lidH = Math.max(4, (int) Math.round(h * 0.40));
        int coreW = Math.max(4, (int) Math.round(w * 0.42));
        int coreH = Math.max(4, (int) Math.round(h * 0.42));

        //基座贴地
        int baseTop = feetY - baseH;

        //开盖进度由 Mob 那边算好，这里只管按进度把盖子抬起来
        int lidLift = (int) Math.round(m.lidLift * h * SHULKER_LID_LIFT);

        //盖子坐在基座上，中间留出核心的位置
        int lidTop = baseTop - lidH + (int) Math.round(h * 0.14) - lidLift;

        //核心从盖子和基座中间探出来，露出带脸的下半截
        int coreTop = baseTop - coreH + (int) Math.round(h * 0.24);

        //盖子扣在上面，先画核心再压盖子，只露出下半张脸
        drawSprite(g, shulkerCore, cx - coreW / 2, coreTop, coreW, coreH, m.facingLeft);
        drawSprite(g, shulkerLid, cx - lidW / 2, lidTop, lidW, lidH, m.facingLeft);
        drawSprite(g, shulkerBase, cx - baseW / 2, baseTop, baseW, baseH, m.facingLeft);
    }

    //烈焰人：头在上，身体在下，一圈棒子绕着身体慢慢自转
    private static void drawBlaze(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        if (blazeHead == null || blazeRod == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        int cx = feetX;

        int headS = Math.max(6, (int) Math.round(w * 0.78));
        int headTop = feetY - h;

        int bodyW = Math.max(4, (int) Math.round(headS * 0.62));
        int bodyH = Math.max(4, (int) Math.round(h * 0.30));
        int bodyTop = headTop + headS - 1;

        //棒子分两层：一半围着下身，一半围着上半身
        int lowerY = bodyTop + bodyH * 2 / 3;
        int upperY = headTop + headS * 2 / 3;
        int lowerRadius = (int) Math.round(bodyW * 1.05);
        int upperRadius = (int) Math.round(headS * 0.55);

        int rodLen = Math.max(6, (int) Math.round(h * 0.26));
        int rodThick = Math.max(2, (int) Math.round(w * 0.11));

        //自转角度，用 walkPhase 一直转，转得慢一点
        double spin = m.walkPhase * BLAZE_SPIN;

        //先画转在后面的（sin 为负，看着在身子后面）
        for (int i = 0; i < BLAZE_ROD_COUNT; i++) {
            double ang = Math.toRadians(spin + i * (360.0 / BLAZE_ROD_COUNT));

            if (Math.sin(ang) >= 0) continue;

            drawBlazeRod(g, cx, i % 2 == 0 ? lowerY : upperY,
                    i % 2 == 0 ? lowerRadius : upperRadius,
                    rodLen, rodThick, ang, m.facingLeft);
        }

        //身体
        drawSprite(g, blazeRod, cx - bodyW / 2, bodyTop, bodyW, bodyH, m.facingLeft);

        //头
        drawSprite(g, blazeHead, cx - headS / 2, headTop, headS, headS, m.facingLeft);

        //前面那几根最后画，压在身体和头上
        for (int i = 0; i < BLAZE_ROD_COUNT; i++) {
            double ang = Math.toRadians(spin + i * (360.0 / BLAZE_ROD_COUNT));

            if (Math.sin(ang) < 0) continue;

            drawBlazeRod(g, cx, i % 2 == 0 ? lowerY : upperY,
                    i % 2 == 0 ? lowerRadius : upperRadius,
                    rodLen, rodThick, ang, m.facingLeft);
        }
    }

    //一根棒子：竖着挂在那一层的旁边，转的时候左右挪、跟着斜一点
    private static void drawBlazeRod(Graphics g, int cx, int centerY,
                                     int radius, int rodLen, int rodThick,
                                     double angRad, boolean flip) {
        int dx = (int) Math.round(Math.cos(angRad) * radius);
        int dy = (int) Math.round(Math.sin(angRad) * rodThick);

        int x = cx + dx - rodThick / 2;
        int y = centerY + dy;

        //转的时候棒子跟着歪，才像绕着一圈转
        double tilt = Math.sin(angRad) * 18;

        drawLeg(g, blazeRod, x, y, rodThick, rodLen, flip, tilt);
    }

    //恶魂：一个大头，底下九根触手匀速摆动
    private static void drawGhast(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        if (ghastHead == null || ghastTentacle == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        int cx = feetX;

        //头占上面大半，下面留给触手
        int headS = Math.max(10, (int) Math.round(h * 0.62));
        int headTop = feetY - h;

        int tentacleLen = Math.max(5, (int) Math.round(h * GHAST_TENTACLE_LEN));
        int tentacleW = Math.max(2, (int) Math.round(headS * 0.10));

        //九根触手从头底排开，匀速摆，不加速
        int span = (int) Math.round(headS * 0.82);

        for (int i = 0; i < GHAST_TENTACLES; i++) {
            int n = GHAST_TENTACLES - 1;

            //从头的左边排到右边
            int tx = cx - span / 2 + (span * i) / Math.max(1, n);

            //相邻触手相位错开，看着像一波一波；节奏放慢，匀速不加速
            double swing = Math.sin(m.walkPhase * GHAST_SWING_RATE + i * 0.8) * GHAST_SWING;

            drawLeg(g, ghastTentacle,
                    tx - tentacleW / 2,
                    headTop + headS - 2,
                    tentacleW, tentacleLen,
                    m.facingLeft, swing);
        }

        //头压在最上面。开火状态换瞪眼张嘴的那张
        BufferedImage face = (m.shootStage > 0 && ghastHeadShooting != null)
                ? ghastHeadShooting : ghastHead;

        drawSprite(g, face, cx - headS / 2, headTop, headS, headS, m.facingLeft);
    }

    //凋零：正面朝着玩家，三张骷髅脸 + 肩杠 + 脊椎 + 肋骨
    private static void drawWither(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        if (witherSkull == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        int cx = feetX;
        int top = feetY - h;

        //脸是方的，中心那颗占身高的一小半
        int headS = Math.max(10, (int) Math.round(h * 0.30));
        int headTop = top + (int) Math.round(h * 0.04);

        int sideS = Math.max(7, (int) Math.round(headS * 0.72));
        int sideTop = headTop + (int) Math.round(headS * 0.30);
        int sideGap = (int) Math.round(headS * 0.95);

        //骨架用的颜色，跟贴图里的最暗处对得上
        Color bone = new Color(21, 21, 21);

        int barW = (int) Math.round(headS * 2.55);
        int barH = Math.max(3, (int) Math.round(headS * 0.24));
        int barY = sideTop + sideS - barH / 2;

        //脊椎：从肩杠一直竖到脚底
        int spineW = Math.max(3, (int) Math.round(headS * 0.28));
        int spineTop = barY;
        int spineBottom = feetY;

        g.setColor(bone);
        g.fillRect(cx - barW / 2, barY, barW, barH);
        g.fillRect(cx - spineW / 2, spineTop, spineW, spineBottom - spineTop);

        //三对肋骨，从脊椎往两边伸
        int ribW = (int) Math.round(headS * 0.62);
        int ribH = Math.max(2, (int) Math.round(headS * 0.18));
        int ribY = barY + barH + (int) Math.round(headS * 0.16);
        int ribGap = (int) Math.round(headS * 0.30);

        for (int i = 0; i < 3; i++) {
            int y = ribY + i * (ribH + ribGap);

            g.fillRect(cx - spineW / 2 - ribW, y, ribW, ribH);
            g.fillRect(cx + spineW / 2, y, ribW, ribH);
        }

        //三张脸压在最上面
        drawSprite(g, witherSkull, cx - sideGap - sideS / 2, sideTop,
                sideS, sideS, m.facingLeft);

        drawSprite(g, witherSkull, cx + sideGap - sideS / 2, sideTop,
                sideS, sideS, m.facingLeft);

        drawSprite(g, witherSkull, cx - headS / 2, headTop, headS, headS, m.facingLeft);
    }

    //末影龙拼装用的度量：原图总宽、切片高、各部件起点、脚底在切片里的 y
    private static final int DRAGON_TOTAL_W = 1642;
    private static final int DRAGON_SLICE_H = 420;
    private static final int DRAGON_HEAD_X = 0;
    private static final int DRAGON_NECK_X = 241;
    private static final int DRAGON_BODY_X = 434;
    private static final int DRAGON_TAIL_X = 1264;
    private static final int DRAGON_FOOT_Y = 411;

    //===== 官方模型侧视重制版素材 =====
    private static final int DRAGON_SIDE_W = 1045;
    private static final int DRAGON_SIDE_H = 756;
    //官方实体模型 y 向下；翻转成正立素材后，模型 y=0 在这一行
    private static final int DRAGON_SIDE_Y0 = 336;
    private static final double DRAGON_SIDE_BODY_BOB = 0.06;
    //死亡时不再扇翅，固定这个姿态
    private static final int DRAGON_DEATH_FRAME = 4;
    //整条龙画多大：数值越大越庞大，跟碰撞箱无关
    //整条龙画多大：这次整体放大 30%（4.4 * 1.3）；判定框也共用这个值
    private static final double DRAGON_SIZE = 4.4 * 1.3;
    //各部件之间互相压住多少（原始像素），用来消掉摆动时的接缝
    private static final double DRAGON_SEAM_OVERLAP = 14;
    //脖子带头的摆动速度，越大摆得越快
    private static final double DRAGON_SWAY_RATE = 0.42;
    //摆动的最大角度（度）
    private static final double DRAGON_SWAY_ANGLE = 3.5;
    //尾巴摆动相对脖子的倍数
    private static final double DRAGON_TAIL_SWAY = 1.4;

    //===== 翅膀压缩拉长，调这四个数就行 =====
    //速度：越大扇得越快
    private static final double DRAGON_DN_FLAP_RATE = 0.5;
    //范围：最扁时的高度比例
    private static final double DRAGON_DN_SQUASH = -0.5;
    //范围：最长时的高度比例
    private static final double DRAGON_DN_STRETCH = 0.5;
    //根部横向位置，占整条龙宽度的比例
    private static final double DRAGON_WRIST_X = 0.50;
    //根部纵向位置，从切片顶往上量，正数往上
    private static final double DRAGON_WRIST_Y = 0.60;
    //翅膀整体上下平移的幅度，占切片高的比例
    private static final double DRAGON_FLAP_BOB = 0.55;
    //身体随扇翅上下摆动的幅度，占切片高的比例；翅膀不跟着身体走
    private static final double DRAGON_BODY_BOB = 0.16;
    //翅膀整体往下挪多少，单位是「整个翼宽」的倍数
    private static final double DRAGON_WING_DROP = 0.28;

    //===== 伸缩的中心轴：0 = 贴图的顶边，1 = 底边，0.5 = 正中 =====
    private static final double DRAGON_DN_PIVOT = 0;

    //带平台段的三角波：0→1 上去，在顶上停一会，再回来，在底下也停一会
    //下半截用它来表现「到头稍等一下」
    private static double flapWave(double phase) {
        double p = phase - Math.floor(phase);

        if (p < 0.10) return 0;
        if (p < 0.40) return (p - 0.10) / 0.30;
        if (p < 0.50) return 1;
        if (p < 0.80) return 1 - (p - 0.50) / 0.30;

        return 0;
    }

    //官方模型侧视版：身体和翅膀分层，翅膀按官方扇翅帧切换。
    //远侧翅膀在身体后面，近侧翅膀在身体前面；三层跟随同一个身体起伏。
    private static void drawDragonSide(Graphics g, Mob m, int feetX, int feetY, int w) {
        int displayW = (int) Math.round(w * DRAGON_SIZE);
        int displayH = (int) Math.round(displayW * (double) DRAGON_SIDE_H / DRAGON_SIDE_W);
        int imageX = feetX - displayW / 2;

        //模型 y=0 落在脚底；素材里 y=0 在 DRAGON_SIDE_Y0 这一行
        double y0 = displayH * (double) DRAGON_SIDE_Y0 / DRAGON_SIDE_H;
        int imageY = feetY - (int) Math.round(y0);

        boolean dying = m.dragonPhase == Mob.DRAGON_DYING;

        double phase = m.walkPhase * DRAGON_DN_FLAP_RATE;
        int frame;
        int bodyBob;

        if (dying) {
            //死亡时翅羽定格，身体也不再上下播动，只剩整个龙往上飘
            frame = DRAGON_DEATH_FRAME % dragonSideWingNearFrames.length;
            bodyBob = 0;
        } else {
            //phase 是弧度，不是 0~1 的圈数；官方扇翅帧按 flapTime=phase/(2π) 取
            double cycle = phase / (Math.PI * 2.0);
            cycle -= Math.floor(cycle);
            frame = (int) Math.floor(cycle * dragonSideWingNearFrames.length + 0.5)
                    % dragonSideWingNearFrames.length;

            //身体和两层翅膀一起上下摆；方向跟官方根骨一致：
            //官方 root.y = (flapY - 2) * 16，flapY = (sin(phase - 1) + 1)^2...
            double s = Math.sin(phase - 1.0) + 1.0;
            double officialRootY = ((s * s + 2.0 * s) * 0.05 - 2.0) * 16.0;
            double bodyBobNorm = (officialRootY + 29.2) / 3.6;
            bodyBob = (int) Math.round(bodyBobNorm * displayH * DRAGON_SIDE_BODY_BOB);
        }

        Graphics2D g2 = (Graphics2D) g.create();
        if (!m.facingLeft) {
            g2.translate(feetX, 0);
            g2.scale(-1, 1);
            g2.translate(-feetX, 0);
        }

        if (dying) {
            int bw = Math.max(1, displayW);
            int bh = Math.max(1, displayH);
            BufferedImage buffer = new BufferedImage(bw, bh, BufferedImage.TYPE_INT_ARGB);
            Graphics2D bg = buffer.createGraphics();

            bg.drawImage(dragonSideWingFarFrames[frame], 0, 0, bw, bh, null);
            bg.drawImage(dragonSideBodyFrames[frame], 0, 0, bw, bh, null);
            bg.drawImage(dragonSideWingNearFrames[frame], 0, 0, bw, bh, null);

            if (m.dragonDeathHoles != null) {
                double holeScale = bw / (double) DRAGON_SIDE_W;
                bg.setComposite(java.awt.AlphaComposite.Clear);
                for (DragonDeathHole hole : m.dragonDeathHoles) {
                    double radius = hole.radiusAt(m.dragonDeathTime) * holeScale;
                    if (radius <= 0) continue;
                    int hx = (int) Math.round(hole.u * bw);
                    int hy = (int) Math.round(hole.v * bh);
                    int hr = (int) Math.max(1, Math.round(radius));
                    bg.fillOval(hx - hr, hy - hr, hr * 2, hr * 2);
                }
                bg.setComposite(java.awt.AlphaComposite.SrcOver);
            }
            bg.dispose();

            //最后 0.8 秒整体淡出，保证完全消散
            double fade = 1.0;
            if (m.dragonDeathTime > 9.2) {
                fade = Math.max(0, (10.0 - m.dragonDeathTime) / 0.8);
            }
            if (fade > 0) {
                g2.setComposite(java.awt.AlphaComposite.getInstance(
                        java.awt.AlphaComposite.SRC_OVER, (float) fade));
                g2.drawImage(buffer, imageX, imageY + bodyBob, bw, bh, null);
            }
            g2.dispose();
            return;
        }

        g2.drawImage(dragonSideWingFarFrames[frame], imageX, imageY + bodyBob, displayW, displayH, null);
        g2.drawImage(dragonSideBodyFrames[frame], imageX, imageY + bodyBob, displayW, displayH, null);
        g2.drawImage(dragonSideWingNearFrames[frame], imageX, imageY + bodyBob, displayW, displayH, null);
        g2.dispose();
    }

    //末影龙：直接用侧视渲染图上裁下来的部件拼装
    //头、颈、身、尾都来自同一张图，所以按原始 x 偏移摆回去就能接上
    private static void drawDragon(Graphics g, Mob m, int feetX, int feetY, int w, int h) {
        if (dragonSideBodyFrames != null && dragonSideWingNearFrames != null
                && dragonSideWingFarFrames != null) {
            drawDragonSide(g, m, feetX, feetY, w);
            return;
        }

        if (dragonHead == null || dragonNeck == null || dragonBody == null
                || dragonTail == null || dragonWing == null) {
            drawFallback(g, m, feetX, feetY, w, h);
            return;
        }

        int cx = feetX;

        //部件是按「朝左」裁的：朝左直接画，朝右才镜像
        Graphics2D g2 = (Graphics2D) g.create();

        if (!m.facingLeft) {
            g2.translate(cx, 0);
            g2.scale(-1, 1);
            g2.translate(-cx, 0);
        }

        double scale = (w * DRAGON_SIZE) / DRAGON_TOTAL_W;

        int sliceW = (int) Math.round(DRAGON_TOTAL_W * scale);
        int sliceH = (int) Math.round(DRAGON_SLICE_H * scale);

        int sliceX = cx - sliceW / 2;
        int sliceY = feetY - (int) Math.round(DRAGON_FOOT_Y * scale);

        //翅膀扇动的同一节拍；身体反向往上顶一下，翅膀本身不跟着身体走
        double phase = m.walkPhase * DRAGON_DN_FLAP_RATE;
        double t = 0.5 + 0.5 * Math.cos(phase);   // 0~1 来回
        int bodyBob = (int) Math.round(-(t - 0.5) * 2 * sliceH * DRAGON_BODY_BOB);
        int bodySliceY = sliceY + bodyBob;

        //===== 脖子带头上下摆动，尾巴也摆 =====
        double sway = Math.sin(m.walkPhase * DRAGON_SWAY_RATE) * DRAGON_SWAY_ANGLE;
        double swayRad = Math.toRadians(sway);

        //脖子根部：脖子这一片接身体的那一头
        int neckPivotX = sliceX + (int) Math.round(DRAGON_BODY_X * scale);
        int neckPivotY = bodySliceY + (int) Math.round(sliceH * 0.45);

        //头原来画在哪，算出它的中心
        int headW = (int) Math.round(dragonHead.getWidth() * scale);
        double headCX = sliceX + (double) DRAGON_HEAD_X * scale + headW / 2.0;
        double headCY = bodySliceY + sliceH / 2.0;

        //把头的中心绕脖子根部转同样角度，头就跟着脖子走
        double hdx = headCX - neckPivotX;
        double hdy = headCY - neckPivotY;
        double headNewCX = neckPivotX + hdx * Math.cos(swayRad) - hdy * Math.sin(swayRad);
        double headNewCY = neckPivotY + hdx * Math.sin(swayRad) + hdy * Math.cos(swayRad);

        //尾巴：绕自己的根部摆，幅度单独可调
        int tailPivotX = sliceX + (int) Math.round(DRAGON_TAIL_X * scale);

        AffineTransform savedTail = g2.getTransform();
        g2.rotate(Math.toRadians(sway * DRAGON_TAIL_SWAY), tailPivotX, neckPivotY);
        drawDragonPart(g2, dragonTail, sliceX, bodySliceY, DRAGON_TAIL_X, sliceH, scale);
        g2.setTransform(savedTail);

        //身体随着翅膀的节拍整体上下摆；头、脖子、尾巴跟着身体一起走
        drawDragonPart(g2, dragonBody, sliceX, bodySliceY, DRAGON_BODY_X, sliceH, scale);

        //脖子：绕根部转
        AffineTransform savedNeck = g2.getTransform();
        g2.rotate(swayRad, neckPivotX, neckPivotY);
        drawDragonPart(g2, dragonNeck, sliceX, bodySliceY, DRAGON_NECK_X, sliceH, scale);
        g2.setTransform(savedNeck);

        //头：只跟着脖子移动位置，角度不变，始终目视前方
        g2.drawImage(dragonHead,
                (int) Math.round(headNewCX - headW / 2.0),
                (int) Math.round(headNewCY - sliceH / 2.0),
                headW, sliceH, null);

        //下半截：顶边钉在根部，只改高度 —— 压缩 / 拉长，不旋转
        //翅膀用固定的 sliceY，不跟身体上下走；身体摆动只作用于上面那组部件
        //按范围在「最扁」和「最长」之间插值
        double sy = DRAGON_DN_SQUASH + t * (DRAGON_DN_STRETCH - DRAGON_DN_SQUASH);

        //每节按原图宽高比缩放
        int upW = Math.max(8, (int) Math.round(sliceW * 0.55));
        int upH = (int) Math.round(upW * dragonWing.getHeight() / (double) dragonWing.getWidth());

        int dnW = Math.max(8, (int) Math.round(sliceW * 0.55));
        int dnH = (int) Math.round(dnW * dragonWing.getHeight() / (double) dragonWing.getWidth());

        //根部位置：横向占 sliceW 的比例，纵向从切片顶往上量 sliceH 的比例
        int wristX = sliceX + (int) Math.round(sliceW * DRAGON_WRIST_X);

        //整体上下平移：直接复用伸缩的插值 t，两边完全同步
        //t 停在两端时，平移也停住；t 跑到最快时，平移也最快
        //(t - 0.5) * 2 把 0~1 映射成 -1~1
        int bob = (int) Math.round((t - 0.5) * 2 * sliceH * DRAGON_FLAP_BOB);

        //再整体下移，位移量按「翼宽的倍数」算
        int drop = (int) Math.round(upW * DRAGON_WING_DROP);

        int wristY = sliceY - (int) Math.round(sliceH * DRAGON_WRIST_Y) + bob + drop;

        //翅膀：单张完整翅膀，围绕中心轴做压缩 / 拉长
        int mag = Math.max(1, (int) Math.round(Math.abs(sy) * dnH));
        int top = wristY - (int) Math.round(mag * DRAGON_DN_PIVOT);

        if (sy >= 0) {
            g2.drawImage(dragonWing,
                    wristX - dnW / 2, top,
                    dnW, mag, null);
        } else {
            // 系数为负时垂直翻转，向反方向长
            g2.drawImage(dragonWing,
                    wristX - dnW / 2, top,
                    wristX + dnW / 2, top + mag,
                    0, dragonWing.getHeight(), dragonWing.getWidth(), 0, null);
        }


        g2.dispose();
    }

    //死亡空洞在固定翅膀帧的实体像素里随机挑一点，保证落在身体或翅膀上
    public static double[] randomDragonDeathHolePoint(java.util.Random random) {
        if (dragonSideBodyFrames == null || dragonSideWingNearFrames == null
                || dragonSideWingFarFrames == null) {
            return new double[]{0.5, 0.5};
        }

        BufferedImage[] layers = {
                dragonSideBodyFrames[DRAGON_DEATH_FRAME],
                dragonSideWingNearFrames[DRAGON_DEATH_FRAME],
                dragonSideWingFarFrames[DRAGON_DEATH_FRAME]
        };

        for (int attempt = 0; attempt < 200; attempt++) {
            BufferedImage img = layers[random.nextInt(layers.length)];
            if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) continue;

            int x = random.nextInt(img.getWidth());
            int y = random.nextInt(img.getHeight());
            int alpha = (img.getRGB(x, y) >>> 24) & 0xff;
            if (alpha > 24) {
                return new double[]{x / (double) img.getWidth(), y / (double) img.getHeight()};
            }
        }
        return new double[]{0.5, 0.5};
    }

    //龙的实际绘制外框，给轮廓描边留画布用（比碰撞箱宽很多）
    public static double[] dragonVisualBounds(Mob m, int feetX, int feetY, int unit) {
        int w = (int) Math.round(m.width() * unit);
        int displayW = (int) Math.round(w * DRAGON_SIZE);
        int displayH = (int) Math.round(displayW * (double) DRAGON_SIDE_H / DRAGON_SIDE_W);
        int imageX = feetX - displayW / 2;
        double y0 = displayH * (double) DRAGON_SIDE_Y0 / DRAGON_SIDE_H;
        int imageY = feetY - (int) Math.round(y0);
        return new double[]{imageX, imageY, displayW, displayH};
    }

    //把贴图坐标里的空洞中心换回世界坐标，给光束当起点
    public static double[] dragonSpritePointToWorld(Mob m, double u, double v) {
        double displayW = m.width() * DRAGON_SIZE;
        double displayH = displayW * DRAGON_SIDE_H / DRAGON_SIDE_W;
        double imageX = m.x - displayW / 2.0;
        double imageY = m.y - displayH * DRAGON_SIDE_Y0 / DRAGON_SIDE_H;

        double worldX = m.facingLeft
                ? imageX + u * displayW
                : imageX + (1.0 - u) * displayW;
        double worldY = imageY + v * displayH;
        return new double[]{worldX, worldY};
    }

    //末影龙的分段判定箱：头、脖、身、尾、翅膀
    //返回 {左, 上, 右, 下}，单位是格，直接按新侧视贴图的像素范围换算
    public static double[][] dragonHitBoxes(Mob m) {
        double displayW = m.width() * DRAGON_SIZE;
        double displayH = displayW * DRAGON_SIDE_H / DRAGON_SIDE_W;
        double left = m.x - displayW / 2.0;
        double top = m.y - displayH * DRAGON_SIDE_Y0 / DRAGON_SIDE_H;

        //{左x, 上y, 右x, 下y}，贴图原始像素
        double[][] parts = {
                {43, 370, 239, 444},    // 头
                {240, 326, 429, 457},   // 脖
                {430, 318, 799, 539},   // 身
                {800, 339, 998, 511},   // 尾
                {324, 40, 765, 689},    // 两侧翅膀（整组）
        };

        double[][] boxes = new double[parts.length][];

        for (int i = 0; i < parts.length; i++) {
            double x0 = parts[i][0];
            double x1 = parts[i][2];

            //朝右时整条龙会水平镜像，判定箱也要跟着换头尾
            if (!m.facingLeft) {
                double oldX0 = x0;
                x0 = DRAGON_SIDE_W - x1;
                x1 = DRAGON_SIDE_W - oldX0;
            }

            boxes[i] = new double[]{
                    left + x0 * displayW / DRAGON_SIDE_W,
                    top + parts[i][1] * displayH / DRAGON_SIDE_H,
                    left + x1 * displayW / DRAGON_SIDE_W,
                    top + parts[i][3] * displayH / DRAGON_SIDE_H
            };
        }

        return boxes;
    }

    //按原始 x 偏移，把一块部件贴进整条龙的坐标系
    private static void drawDragonPart(Graphics2D g2, BufferedImage img,
                                       int sliceX, int sliceY, int offsetX,
                                       int sliceH, double scale) {
        int pad = (int) Math.round(DRAGON_SEAM_OVERLAP * scale);

        int x = sliceX + (int) Math.round(offsetX * scale) - pad;
        int w2 = (int) Math.round(img.getWidth() * scale) + pad * 2;

        g2.drawImage(img, x, sliceY, w2, sliceH, null);
    }
}
