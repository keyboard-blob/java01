package Online2DGame.Game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

//状态栏、快捷栏、格子里的图标，全在这儿画
public final class HudRenderer {

    private HudRenderer() {}

    private static final int ICON_SIZE = 16;
    private static final int ICON_GAP = 2;

    //一颗图标代表 2 点数值：满的整颗，剩 1 点的半颗
    private static void drawHalfIconRow(Graphics g, int startX, int startY, int maxCount, int count,
                                        BufferedImage empty, BufferedImage full, BufferedImage fullFlash) {
        int icons = (maxCount + 1) / 2;

        for (int i = 0; i < icons; i++) {
            int x = startX + i * (ICON_SIZE + ICON_GAP);

            if (empty != null) {
                g.drawImage(empty, x, startY, ICON_SIZE, ICON_SIZE, null);
            }

            int remaining = count - i * 2;
            BufferedImage icon = (fullFlash != null) ? fullFlash : full;

            if (remaining >= 2) {
                if (icon != null) g.drawImage(icon, x, startY, ICON_SIZE, ICON_SIZE, null);
            } else if (remaining == 1 && icon != null) {
                //左半边画满的贴图，右半边留空，就是半颗
                java.awt.Shape oldClip = g.getClip();
                g.setClip(x, startY, ICON_SIZE / 2, ICON_SIZE);
                g.drawImage(icon, x, startY, ICON_SIZE, ICON_SIZE, null);
                g.setClip(oldClip);
            }
        }
    }

    //鸡腿栏：普通、饥饿效果、消耗闪烁分别用不同贴图
    private static void drawFoodRow(Graphics g, int startX, int startY, int maxCount, int count,
                                    boolean hungerEffect, boolean blink) {
        int icons = (maxCount + 1) / 2;

        BufferedImage empty;
        BufferedImage half;
        BufferedImage full;

        if (hungerEffect) {
            empty = blink ? Textures.foodHungerEmptyFlashIcon : Textures.foodHungerEmptyIcon;
            half = blink ? Textures.foodHungerHalfFlashIcon : Textures.foodHungerHalfIcon;
            full = blink ? Textures.foodHungerFlashIcon : Textures.foodHungerIcon;
        } else {
            empty = blink ? Textures.foodEmptyFlashIcon : Textures.foodEmptyIcon;
            half = blink ? Textures.foodHalfFlashIcon : Textures.foodHalfIcon;
            full = blink ? Textures.foodFlashIcon : Textures.foodIcon;
        }

        for (int i = 0; i < icons; i++) {
            int x = startX + i * (ICON_SIZE + ICON_GAP);

            if (empty != null) {
                g.drawImage(empty, x, startY, ICON_SIZE, ICON_SIZE, null);
            }

            //原版饥饿条靠右对齐：从左边开始空，剩下的一直贴在右边
            int remaining = count - (icons - 1 - i) * 2;

            if (remaining >= 2) {
                if (full != null) g.drawImage(full, x, startY, ICON_SIZE, ICON_SIZE, null);
            } else if (remaining == 1) {
                if (half != null) g.drawImage(half, x, startY, ICON_SIZE, ICON_SIZE, null);
            }
        }
    }

    //主入口：状态数值和快捷栏都从外面传进来，这里不碰面板状态
    public static void draw(Graphics g, int width, int height,
            int hp, int maxHp, int hg, int maxHg, int am, int maxAm,
            double saturation, int hurtFlash, int foodFlash, boolean hungerEffect,
            ItemStack[] hotbar, int selectedSlot, ItemStack offhand,
            boolean showAir, int air, int airBurstIndex) {
        int slotSize = 40;
        int hotbarWidth = slotSize * 9;
        int startX = (width - hotbarWidth) / 2;
        int startY = height - slotSize - 10;

        //状态栏都挪到快捷栏上方：左边护甲/生命，右边气泡/饥饿
        int groupW = 10 * ICON_SIZE + 9 * ICON_GAP;
        int rightX = startX + hotbarWidth - groupW;
        int bottomY = startY - 22;
        int topY = bottomY - 22;

        boolean flash = hurtFlash > 0 && (hurtFlash / 5) % 2 == 0;
        drawHalfIconRow(g, startX, bottomY, maxHp, hp,
                Textures.heartEmptyIcon, Textures.heartIcon,
                flash ? Textures.heartFlashIcon : null);

        boolean foodBlink = foodFlash > 0 && (foodFlash / 5) % 2 == 0;
        drawFoodRow(g, rightX, bottomY, maxHg, hg, hungerEffect, foodBlink);
        drawSaturation(g, rightX, bottomY, maxHg, saturation);

        if (am > 0) {
            drawHalfIconRow(g, startX, topY, maxAm, am,
                    Textures.armorEmptyIcon, Textures.armorIcon, null);
        }

        if (showAir) {
            drawAirRow(g, rightX, topY, air, airBurstIndex);
        }

        int x;

        for (int i = 0; i < 9; i++) {
            x = startX + i * slotSize;
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(x, startY, slotSize, slotSize);

            if (i == selectedSlot) {
                g.setColor(Color.WHITE);
                g.drawRect(x, startY, slotSize, slotSize);
                g.drawRect(x + 1, startY + 1, slotSize - 2, slotSize - 2);
            } else {
                g.setColor(Color.GRAY);
                g.drawRect(x, startY, slotSize, slotSize);
            }
        }

        for (int i = 0; i < 9; i++) {
            ItemStack stack = hotbar[i];
            if (stack == null || stack.type == GameMap.AIR) continue;

            int slotX = startX + i * slotSize;

            int padding = 4;
            int drawSize = slotSize - padding * 2;
            int drawX = slotX + padding;
            int drawY = startY + padding;

            drawItemIcon(g, stack, drawX, drawY, drawSize);
        }

        //副手格在快捷栏左边，跟原版一样单独摆一格
        int offX = startX - slotSize - 8;
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(offX, startY, slotSize, slotSize);
        g.setColor(Color.GRAY);
        g.drawRect(offX, startY, slotSize, slotSize);

        if (offhand != null && offhand.type != GameMap.AIR) {
            drawItemIcon(g, offhand, offX + 4, startY + 4, slotSize - 8);
        }
    }

    //氧气：一整排气泡，破掉的那颗闪一下碎裂图
    public static void drawAirRow(Graphics g, int startX, int startY, int air, int burstIndex) {
        int bubbles = (air + 1) / 2;
        int firstFull = 10 - bubbles;

        for (int i = 0; i < 10; i++) {
            int x = startX + i * (ICON_SIZE + ICON_GAP);

            //破掉的那颗先画碎裂
            if (i == burstIndex && Textures.airBurstIcon != null) {
                g.drawImage(Textures.airBurstIcon, x, startY, ICON_SIZE, ICON_SIZE, null);
                continue;
            }

            //氧气和饥饿一样从左边开始空，剩下的气泡靠右
            if (i >= firstFull && Textures.airIcon != null) {
                g.drawImage(Textures.airIcon, x, startY, ICON_SIZE, ICON_SIZE, null);
            }
        }
    }

    //饱和度贴着鸡腿的轮廓描边，满一整格用厚的，只剩零头用薄的
    public static void drawSaturation(Graphics g, int startX, int startY, int maxCount, double saturation) {
        int icons = (maxCount + 1) / 2;
        double displaySaturation = saturation / 2.0;

        for (int k = 0; k < icons; k++) {
            double cover = displaySaturation - k;
            if (cover <= 0) return;

            //食物条靠右对齐，饱和度描边也要从右边那几颗开始
            int i = icons - 1 - k;
            int x = startX + i * (ICON_SIZE + ICON_GAP);

            if (cover >= 1.0 && Textures.foodRingThick != null) {
                g.drawImage(Textures.foodRingThick, x - 3, startY - 3, null);
            } else if (Textures.foodRingThin != null) {
                g.drawImage(Textures.foodRingThin, x - 2, startY - 2, null);
            }
        }
    }

    //带耐久的格子走这个，画完图标再补一条耐久
    public static void drawItemIcon(Graphics g, ItemStack stack, int x, int y, int size) {
        //弩上了膛，图标换成装好箭的那张
        if (stack.type == GameMap.CROSSBOW && stack.loaded && Textures.CROSSBOW_LOADED != null) {
            g.drawImage(Textures.CROSSBOW_LOADED, x, y, size, size, null);
        } else {
            drawItemIcon(g, stack.type, stack.count, x, y, size);
        }

        int max = GameMap.itemDurability(stack.type);
        if (max <= 0 || stack.durability >= max) return;

        float percent = stack.durability / (float) max;
        int barY = y + size - 3;

        g.setColor(Color.BLACK);
        g.fillRect(x, barY, size, 3);

        //绿到红，越用越红
        g.setColor(new Color(255 - (int) (percent * 200), (int) (percent * 200), 0));
        g.fillRect(x, barY, Math.max(1, (int) (size * percent)), 2);
    }

    //方块和物品的图标统一从这里画，快捷栏和背包共用
    public static void drawItemIcon(Graphics g, int type, int count, int x, int y, int size) {
        BufferedImage[] icons = Textures.BLOCK_IMAGES.get(type);
        BufferedImage icon = Textures.ITEM_IMAGES.get(type);
        if (icon == null && icons != null) icon = icons[0];

        if (icon != null) {
            g.drawImage(icon, x, y, size, size, null);
        } else {
            Color fallback = BlockRenderer.blockColor(0, type);
            if (fallback == null) return;

            g.setColor(fallback);
            g.fillRect(x, y, size, size);
        }

        //一个的东西不显示数字，原版也是这样
        if (count > 1) {
            String text = String.valueOf(count);

            g.setFont(new Font("Arial", Font.BOLD, 11));

            int textX = x + size - 4 - g.getFontMetrics().stringWidth(text);
            int textY = y + size - 3;

            //先描一圈黑边，浅色图标上才看得清
            g.setColor(Color.BLACK);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) continue;
                    g.drawString(text, textX + dx, textY + dy);
                }
            }

            g.setColor(Color.WHITE);
            g.drawString(text, textX, textY);
        }
    }

}
