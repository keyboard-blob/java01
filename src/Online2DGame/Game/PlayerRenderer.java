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
                            boolean sprinting, int heldType, double armPose, boolean sneaking) {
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

            if (!GameMap.isBlockType(heldType) && heldType != GameMap.TORCH) {
                heldAngle = facingLeft ? 135 : -135;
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

        drawPartRotated(upper, arm, limbX, shoulderY, limbW, armLen,
                -armSwing + (facingLeft ? armPose : 0), centerX, shoulderY, facingLeft);

        //朝左走的时候，右手在身体后面，东西要压在身体下面
        if (facingLeft) {
            drawHeldForArm(upper, heldType, centerX, shoulderY, armLen, -armSwing + armPose, true, unit);
        }

        //身体
        drawPart(upper, body, bodyLeft + (bodyW - limbW) / 2, shoulderY, limbW, bodyH, facingLeft);

        //朝右走：东西先画，让近侧的右手压住把柄
        if (!facingLeft) {
            drawHeldForArm(upper, heldType, centerX, shoulderY, armLen, armSwing + armPose, false, unit);
        }

        drawPartRotated(upper, arm, limbX, shoulderY, limbW, armLen,
                armSwing + (facingLeft ? 0 : armPose), centerX, shoulderY, facingLeft);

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

        handX += (facingLeft ? -1 : 1) * size * (torch ? 0.35 : 0.325);

        //朝右用 -45（0 号），朝左用 +45（5 号）
        double baseAngle = torch ? (facingLeft ? -90 : 90) : (facingLeft ? 45 : -45);
        double angle = baseAngle + swing * 0.5;

        drawHeldItem(g, heldType, (int) handX, (int) handY, size, facingLeft, angle);
    }
    //拿在手里的东西多大：工具和木棍大一些，方块和材料按方块大小
    private static double heldUnits(int type) {
        if (GameMap.isTool(type)) return 13.5;
        if (type == GameMap.stick) return 13.5;

        //火把跟工具一样大
        if (type == GameMap.TORCH) return 13.5;

        return 4.5;
    }

    //手上拿的东西：方块用方块图，工具用图标，朝左就镜像，还能斜着放
    private static void drawHeldItem(Graphics g, int type, int centerX, int centerY, int size,
                                     boolean flip, double rotateDeg) {
        if (type == GameMap.AIR) return;

        BufferedImage img;

        if (GameMap.isBlockType(type)) {
            BufferedImage[] arr = Textures.BLOCK_IMAGES.get(type);
            if (arr == null) return;

            img = arr[0];
        } else {
            img = Textures.ITEM_IMAGES.get(type);
        }

        if (img == null) return;

        int x = centerX - size / 2;
        int y = centerY - size / 2;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(rotateDeg), centerX, centerY);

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

        //受击时贴图直接染红
        img = MobRenderer.tintRed(img);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(degrees), pivotX, pivotY);

        if (flip) g2.drawImage(img, x + w, y, -w, h, null);
        else g2.drawImage(img, x, y, w, h, null);

        g2.dispose();
    }

    //翻转就传负宽度，Java2D 会自动镜像
    private static void drawPart(Graphics g, BufferedImage img, int x, int y, int w, int h, boolean flip) {
        if (img == null) return;

        //受击时贴图直接染红
        img = MobRenderer.tintRed(img);

        if (flip) g.drawImage(img, x + w, y, -w, h, null);
        else g.drawImage(img, x, y, w, h, null);
    }
}
