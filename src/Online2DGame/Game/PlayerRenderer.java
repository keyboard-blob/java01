package Online2DGame.Game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

//玩家立绘：从原版皮肤里切出各个部位，按 2D 的方式拼起来
public final class PlayerRenderer {

    private PlayerRenderer() {}

    //原版皮肤是 64x64 的展开图，这些是各部位正面那块的左上角
    private static final int HEAD_X = 8, HEAD_Y = 8, HEAD_S = 8;
    private static final int BODY_X = 20, BODY_Y = 20, BODY_W = 8, BODY_H = 12;
    private static final int LIMB_W = 4, LIMB_H = 12;
    private static final int ARM_X = 44, ARM_Y = 20;
    private static final int LEG_X = 4, LEG_Y = 20;

    //侧面各部位
    private static final int SIDE_HEAD_X = 0, SIDE_HEAD_Y = 8;
    private static final int SIDE_BODY_X = 16, SIDE_BODY_Y = 20, SIDE_BODY_W = 4;
    private static final int SIDE_ARM_X = 40, SIDE_ARM_Y = 20;
    private static final int SIDE_LEG_X = 0, SIDE_LEG_Y = 20;

    private static BufferedImage skin;

    //当前画的那把弩是不是上过膛（存着箭）
    private static boolean crossbowLoaded = false;

    public static void setCrossbowLoaded(boolean loaded) {
        crossbowLoaded = loaded;
    }

    public static void load(String path) {
        try {
            skin = ImageIO.read(new File(path));
        } catch (IOException e) {
            System.out.println("皮肤读不到 " + path);
        }
    }

    private static BufferedImage part(int x, int y, int w, int h) {
        if (skin == null) return null;

        return skin.getSubimage(x, y, w, h);
    }

    //一个人总共 32 单位高：头 8、身 12、腿 12
    public static void draw(Graphics g, int screenX, int screenY, int pixelWidth, int pixelHeight,
                            boolean side, boolean facingLeft, boolean moving, double walkPhase,
                            boolean sprinting, int heldType, double armPose, boolean sneaking,
                            boolean aiming, double aimArm, double aimArrow, double bowPull) {
        if (skin == null) return;

        double unit = pixelHeight / 32.0;

        int headH = (int) Math.round(8 * unit);
        int bodyH = (int) Math.round(12 * unit);
        int legH = (int) Math.round(12 * unit);

        int bodyW = (int) Math.round(8 * unit);
        int limbW = (int) Math.round(4 * unit);

        int totalW = bodyW + limbW * 2;
        int left = screenX + (pixelWidth - totalW) / 2;
        int bodyLeft = left + limbW;

        //走起来整个人轻轻起伏一下，潜行的时候不要
        if (side && moving && !sneaking) {
            screenY += (int) Math.round(Math.sin(walkPhase * 2) * unit);
        }

        BufferedImage head = side ? part(SIDE_HEAD_X, SIDE_HEAD_Y, HEAD_S, HEAD_S) : part(HEAD_X, HEAD_Y, HEAD_S, HEAD_S);
        BufferedImage body = side
                ? part(SIDE_BODY_X, SIDE_BODY_Y, SIDE_BODY_W, BODY_H)
                : part(BODY_X, BODY_Y, BODY_W, BODY_H);
        BufferedImage arm = side ? part(SIDE_ARM_X, SIDE_ARM_Y, LIMB_W, LIMB_H) : part(ARM_X, ARM_Y, LIMB_W, LIMB_H);
        BufferedImage leg = side ? part(SIDE_LEG_X, SIDE_LEG_Y, LIMB_W, LIMB_H) : part(LEG_X, LEG_Y, LIMB_W, LIMB_H);

        int headSize = (int) Math.round(8 * unit);

        //潜行就整个人往下蹲，腿跟着变短，脚还踩在地上
        int crouch = sneaking ? (int) Math.round(4 * unit) : 0;

        int top = screenY + crouch;
        int legTop = top + headH + bodyH;
        int crouchLegH = Math.max(1, legH - crouch);

        if (!side) {
            //正面：两条腿并排，胳膊在身体两边，没有动作
            drawPart(g, leg, bodyLeft + bodyW / 2 - limbW, legTop, limbW, crouchLegH, false);
            drawPart(g, leg, bodyLeft + bodyW / 2, legTop, limbW, crouchLegH, true);

            drawPart(g, body, bodyLeft, top + headH, bodyW, bodyH, facingLeft);

            //画面左边那只就是角色的右手，挥的时候它先动
            drawPartRotated(g, arm, left, top + headH, limbW, limbH(unit),
                    armPose, left + limbW / 2, top + headH, false);
            drawPart(g, arm, bodyLeft + bodyW, top + headH, limbW, limbH(unit), true);

            drawPart(g, head, bodyLeft + (bodyW - headSize) / 2, top, headSize, headH, facingLeft);

            //右手那格拿的东西
            int heldSize = (int) Math.round(heldUnits(heldType) * unit);

            int handY = top + headH + limbH(unit) - heldSize / 3;


            //正面就画完整的一张图，方块和材料一样大，工具和木棍大一点
            //正面时工具竖着拿，斜着看着别扭
            //镜像过的图要反过来转，才会是竖的；火把本来就竖，不用转
            double heldAngle = 0;

            if (!GameMap.isBlockType(heldType) && heldType != GameMap.TORCH
                    && heldType != GameMap.FLINT_AND_STEEL) {
                heldAngle = facingLeft ? 135 : -135;
            }

            //正面拿弩：朝下，抓在把柄上（不用侧身那套偏移）
            if (heldType == GameMap.CROSSBOW) {
                //往右挪一点
                int shiftRight = (int) Math.round(heldSize * 0.3);
                drawHeldItem(g, heldType, left + limbW / 2 + shiftRight, handY, heldSize, facingLeft,
                        facingLeft ? 135 : 225, 0, true);
                return;
            }

            drawHeldItem(g, heldType, left + limbW / 2, handY, heldSize, facingLeft, heldAngle);
            return;
        }

        //侧面：远的那对手脚先画，身体压上去，再画近的，这样才有前后
        int centerX = bodyLeft + bodyW / 2;
        int limbX = centerX - limbW / 2;
        int shoulderY = top + headH;
        int armLen = limbH(unit);

        //疾跑的时候手脚甩得更开，潜行的时候收着点
        double amountScale = sneaking ? 0.6 : 1;

        //只有普通走路放大，疾跑和潜行保持原样
        double walkBoost = (sprinting || sneaking) ? 1 : 1.45;

        double legAmount = (sprinting ? 57 : 26) * amountScale * walkBoost;
        double armAmount = (sprinting ? 46 : 20) * amountScale * walkBoost;

        double legSwing = moving ? Math.sin(walkPhase) * legAmount : 0;
        double armSwing = moving ? -Math.sin(walkPhase) * armAmount : 0;

        //远侧那条腿不跟着身子倾
        drawPartRotated(g, leg, limbX, legTop, limbW, crouchLegH, -legSwing, centerX, legTop, facingLeft);

        //潜行时上半身以胯为轴往前倾，头和胳膊一起歪
        Graphics upper = g;
        Graphics2D upper2 = null;

        if (sneaking) {
            upper2 = (Graphics2D) g.create();
            upper2.rotate(Math.toRadians(facingLeft ? -18 : 18), centerX, legTop);
            upper = upper2;
        }

        //拉弓时两只手都抬起来指向目标，其余时候照常摆臂
        double farArmAngle = aiming ? aimArm : -armSwing + (facingLeft ? armPose : 0);
        double nearArmAngle = aiming ? aimArm : armSwing + (facingLeft ? 0 : armPose);

        drawPartRotated(upper, arm, limbX, shoulderY, limbW, armLen,
                farArmAngle, centerX, shoulderY, facingLeft);

        //朝左走的时候，右手在身体后面，东西要压在身体下面
        if (facingLeft) {
            if (aiming) {
                drawAimHeld(upper, heldType, centerX, shoulderY, armLen, aimArm, aimArrow, bowPull, unit);
            } else {
                drawHeldForArm(upper, heldType, centerX, shoulderY, armLen, -armSwing + armPose, true, unit);
            }
        }

        //身体
        drawPart(upper, body, bodyLeft + (bodyW - limbW) / 2, shoulderY, limbW, bodyH, facingLeft);

        //朝右走：东西先画，让近侧的右手压住把柄
        if (!facingLeft) {
            if (aiming) {
                drawAimHeld(upper, heldType, centerX, shoulderY, armLen, aimArm, aimArrow, bowPull, unit);
            } else {
                drawHeldForArm(upper, heldType, centerX, shoulderY, armLen, armSwing + armPose, false, unit);
            }
        }

        drawPartRotated(upper, arm, limbX, shoulderY, limbW, armLen,
                nearArmAngle, centerX, shoulderY, facingLeft);

        if (upper2 != null) upper2.dispose();

        //头跟着身子挪位置，但始终保持竖直，不跟着歪
        int headX = bodyLeft + (bodyW - headSize) / 2;
        int headY = top;

        if (sneaking) {
            double lean = Math.toRadians(facingLeft ? -18 : 18);

            //把头的中心绕胯转一下，转到倾斜后的位置
            double hx = headX + headSize / 2.0 - centerX;
            double hy = headY + headH / 2.0 - legTop;

            int nx = (int) Math.round(hx * Math.cos(lean) - hy * Math.sin(lean) + centerX);
            int ny = (int) Math.round(hx * Math.sin(lean) + hy * Math.cos(lean) + legTop);

            headX = nx - headSize / 2;
            headY = ny - headH / 2;

            //往前探的幅度收一点，缩回一个头的半径
            headX += (facingLeft ? -1 : 1) * (crouch / 2 - headSize / 4);
        }

        drawPart(g, head, headX, headY, headSize, headH, facingLeft);

        //近侧那条腿也不倾
        drawPartRotated(g, leg, limbX, legTop, limbW, crouchLegH, legSwing, centerX, legTop, facingLeft);
    }
    //右手上的东西：从肩关节算到手的位置，再斜着放
    private static void drawHeldForArm(Graphics g, int heldType, int centerX, int shoulderY,
                                       int armLen, double swing, boolean facingLeft, double unit) {
        if (heldType == GameMap.AIR) return;

        int size = (int) Math.round(heldUnits(heldType) * unit);

        double rad = Math.toRadians(swing);
        double handX = centerX - Math.sin(rad) * armLen;
        double handY = shoulderY + Math.cos(rad) * armLen;

        //火把贴手更近一点，而且横着拿；别的往前伸一点点
        boolean torch = heldType == GameMap.TORCH;

        //弓弩有锚点，直接抓在手上，不再额外往前推
        boolean anchored = heldType == GameMap.BOW || heldType == GameMap.CROSSBOW;

        if (!anchored) {
            handX += (facingLeft ? -1 : 1) * size * (torch ? 0.35 : 0.325);
        }

        //朝右用 -45（0 号），朝左用 +45（5 号）
        double baseAngle = torch ? (facingLeft ? -90 : 90) : (facingLeft ? 45 : -45);
        double angle = baseAngle + swing * 0.5;

        drawHeldItem(g, heldType, (int) handX, (int) handY, size, facingLeft, angle);
    }

    //拉弓瞄准：手在手臂末端，手里的弓直接指向目标方向
    private static void drawAimHeld(Graphics g, int heldType, int centerX, int shoulderY,
                                    int armLen, double armAngle, double arrowDeg, double pull,
                                    double unit) {
        if (heldType == GameMap.AIR) return;

        int size = (int) Math.round(heldUnits(heldType) * unit);

        double rad = Math.toRadians(armAngle);
        double handX = centerX - Math.sin(rad) * armLen;
        double handY = shoulderY + Math.cos(rad) * armLen;

        //目标方向角度 + 135 度：贴图的箭矢方向是朝左上的
        drawHeldItem(g, heldType, (int) handX, (int) handY, size, false,
                arrowDeg + 135, pull, true);
    }

    //拿在手里的东西多大：工具和木棍大一些，方块和材料按方块大小
    public static double heldUnits(int type) {
        if (GameMap.isTool(type)) return 13.5;
        if (type == GameMap.stick) return 13.5;

        //弓弩跟工具一样，是长条形的
        if (type == GameMap.BOW || type == GameMap.CROSSBOW) return 13.5;

        //火把跟工具一样大
        if (type == GameMap.TORCH) return 13.5;

        return 4.5;
    }

    //手上拿的东西：方块用方块图，工具用图标，朝左就镜像，还能斜着放
    public static void drawHeldItem(Graphics g, int type, int centerX, int centerY, int size,
                                    boolean flip, double rotateDeg) {
        drawHeldItem(g, type, centerX, centerY, size, flip, rotateDeg, 0, false);
    }

    //带拉弓帧和瞄准模式的重载
    public static void drawHeldItem(Graphics g, int type, int centerX, int centerY, int size,
                                    boolean flip, double rotateDeg, double pull, boolean aimed) {
        if (type == GameMap.AIR) return;

        BufferedImage img = null;

        //拉弓时换成搭箭、拉弓的三帧
        if (type == GameMap.BOW && pull > 0) {
            int f = pull < 0.34 ? 0 : (pull < 0.67 ? 1 : 2);
            if (Textures.BOW_PULL[f] != null) img = Textures.BOW_PULL[f];
        }

        //弩：蓄力用三帧，上膛了显示装箭的图
        if (type == GameMap.CROSSBOW) {
            if (pull > 0) {
                int f = pull < 0.34 ? 0 : (pull < 0.67 ? 1 : 2);
                if (Textures.CROSSBOW_PULL[f] != null) img = Textures.CROSSBOW_PULL[f];
            } else if (crossbowLoaded) {
                if (Textures.CROSSBOW_LOADED != null) img = Textures.CROSSBOW_LOADED;
            }
        }

        if (img == null) {
            if (GameMap.isBlockType(type)) {
                BufferedImage[] arr = Textures.BLOCK_IMAGES.get(type);
                if (arr == null) return;

                img = arr[0];
            } else {
                img = Textures.ITEM_IMAGES.get(type);
            }
        }

        if (img == null) return;

        //手里拿的东西也跟着所在位置的光照变暗
        img = MobRenderer.applyLight(img);

        int x = centerX - size / 2;
        int y = centerY - size / 2;

        //弓：弓弦朝上、弓背朝下
        if (!aimed && type == GameMap.BOW) {
            rotateDeg += 270;
            if (flip) rotateDeg += 180;            // 朝左时才是真正的左右镜像
        }

        //弩：保持原来的朝向，不做上下反转
        if (!aimed && type == GameMap.CROSSBOW) {
            rotateDeg += 270;
            if (flip) rotateDeg += 180;
        }

        //手持锚点：手抓在贴图上的哪个位置（0~16 的贴图像素坐标）
        //默认抓正中间；弩要抓把柄（贴图左下角那段）
        double anchorX = 8;
        double anchorY = 8;
        if (type == GameMap.CROSSBOW) {
            anchorX = 1.5;
            anchorY = 12;
        }

        //锚点相对图片中心的偏移，跟着图片一起转
        double offX = (anchorX - 8) / 16.0 * size;
        double offY = (anchorY - 8) / 16.0 * size;
        if (flip) offX = -offX;      // 图片被水平镜像，锚点也跟着翻

        //平移是接在旋转后面的，得把锚点偏移也转过去，方向才对
        double rad = Math.toRadians(rotateDeg);
        double rotX = offX * Math.cos(rad) - offY * Math.sin(rad);
        double rotY = offX * Math.sin(rad) + offY * Math.cos(rad);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(rad, centerX, centerY);
        g2.translate(-rotX, -rotY);   // 把锚点挪到手上

        //弩再往角色这边靠一丁点，贴着身体拿
        if (!aimed && type == GameMap.CROSSBOW) {
            double nudge = size * 0.18;
            g2.translate(flip ? -nudge : nudge, 0);
        }

        //弩蓄力/刚发射时：往“手臂后方”的右 90° 方向挪
        if (aimed && type == GameMap.CROSSBOW) {
            double off = size * 0.5;
            double arrowRad = rad - Math.toRadians(135);

            //手臂后方的方向（瞄准方向的反方向），屏幕里右转 90°：(x, y) -> (-y, x)
            double bx = -Math.cos(arrowRad);
            double by = -Math.sin(arrowRad);
            double sx = -by * off;
            double sy = bx * off;

            //translate 在旋转后的坐标系里，先把屏幕位移反旋回来
            g2.translate(sx * Math.cos(rad) + sy * Math.sin(rad),
                    -sx * Math.sin(rad) + sy * Math.cos(rad));
        }

        //弓的平移：持握时竖直向上；拉弓时沿瞄准方向往回（朝角色）挪
        if (type == GameMap.BOW) {
            double shift = size * 0.25;
            if (aimed) {
                //箭朝右就往左拉，箭朝左就往右拉，都是往角色这边
                double arrowRad = rad - Math.toRadians(135);
                double sx = -shift * Math.cos(arrowRad);
                double sy = -shift * Math.sin(arrowRad);

                //translate 在旋转后的坐标系里，先把屏幕位移反旋回来
                g2.translate(sx * Math.cos(rad) + sy * Math.sin(rad),
                        -sx * Math.sin(rad) + sy * Math.cos(rad));
            } else {
                g2.translate(-shift * Math.sin(rad), -shift * Math.cos(rad));
            }
        }

        //工具额外做一次上下翻转，方块和材料保持原样
        boolean vertical = GameMap.isTool(type) || type == GameMap.stick;

        int drawX = flip ? x + size : x;
        int drawW = flip ? -size : size;

        int drawY = vertical ? y + size : y;
        int drawH = vertical ? -size : size;

        g2.drawImage(img, drawX, drawY, drawW, drawH, null);

        g2.dispose();
    }

    private static int limbH(double unit) {
        return (int) Math.round(12 * unit);
    }

    //绕关节转一下，走路的摆动就是这么来的
    private static void drawPartRotated(Graphics g, BufferedImage img, int x, int y, int w, int h,
                                        double degrees, int pivotX, int pivotY, boolean flip) {
        if (img == null) return;

        //受击时贴图直接染红，再按所在位置的光照压暗
        img = MobRenderer.tintRed(img);
        img = MobRenderer.applyLight(img);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(degrees), pivotX, pivotY);

        if (flip) g2.drawImage(img, x + w, y, -w, h, null);
        else g2.drawImage(img, x, y, w, h, null);

        g2.dispose();
    }

    //翻转就传负宽度，Java2D 会自动镜像
    private static void drawPart(Graphics g, BufferedImage img, int x, int y, int w, int h, boolean flip) {
        if (img == null) return;

        //受击时贴图直接染红，再按所在位置的光照压暗
        img = MobRenderer.tintRed(img);
        img = MobRenderer.applyLight(img);

        if (flip) g.drawImage(img, x + w, y, -w, h, null);
        else g.drawImage(img, x, y, w, h, null);
    }
}
