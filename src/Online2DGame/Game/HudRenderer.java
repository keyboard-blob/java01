package Online2DGame.Game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

//状态栏、快捷栏、格子里的图标，全在这儿画
public final class HudRenderer {

    private HudRenderer() {}

    //血量、饥饿、护甲，一行一格图标
    public static void drawIconRow(Graphics g, int startX, int startY, int maxCount, int count,
                             BufferedImage empty, BufferedImage full) {
        drawIconRow(g, startX, startY, maxCount, count, empty, full, null);
    }

    //fullFlash 不为空时，有值的那几格改用闪烁图
    public static void drawIconRow(Graphics g, int startX, int startY, int maxCount, int count,
                             BufferedImage empty, BufferedImage full, BufferedImage fullFlash) {
        int size = 16;
        int gap = 4;

        for (int i = 0; i < maxCount; i++) {
            int x = startX + i * (size + gap);

            if (empty != null) {
                g.drawImage(empty, x, startY, size, size, null);
            }

            if (i < count) {
                BufferedImage icon = (fullFlash != null) ? fullFlash : full;
                if (icon != null) {
                    g.drawImage(icon, x, startY, size, size, null);
                }
            }
        }
    }

    //主入口：状态数值和快捷栏都从外面传进来，这里不碰面板状态
    public static void draw(Graphics g, int width, int height,
            int hp, int maxHp, int hg, int maxHg, int am, int maxAm,
            double saturation, int hurtFlash, int foodFlash,
            ItemStack[] hotbar, int selectedSlot,
            boolean showAir, int air, int airBurstIndex) {
        //最上面一行留给气泡，水下才出来
        if (showAir) {
            drawAirRow(g, 20, 8, air, airBurstIndex);
        }

        //血量在下面一行，饥饿再下面，护甲穿上才显示
        boolean flash = hurtFlash > 0 && (hurtFlash / 5) % 2 == 0;
        drawIconRow(g, 20, 28, maxHp, hp, Textures.heartEmptyIcon, Textures.heartIcon, flash ? Textures.heartFlashIcon : null);
        boolean foodBlink = foodFlash > 0 && (foodFlash / 5) % 2 == 0;
        drawIconRow(g, 20, 48, maxHg, hg, Textures.foodEmptyIcon, Textures.foodIcon, foodBlink ? Textures.foodFlashIcon : null);
        drawSaturation(g, 20, 48, maxHg, saturation);

        if (am > 0) {
            drawIconRow(g, 20, 68, maxAm, am, Textures.armorEmptyIcon, Textures.armorIcon);
        }

        int x;

        int slotSize = 40;
        int hotbarWidth = slotSize * 9;
        int startX = (width - hotbarWidth) / 2;
        int startY = height - slotSize - 10;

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

    }

    //氧气：一整排气泡，破掉的那颗闪一下碎裂图
    public static void drawAirRow(Graphics g, int startX, int startY, int air, int burstIndex) {
        int size = 16;
        int gap = 4;

        for (int i = 0; i < 20; i++) {
            int x = startX + i * (size + gap);

            //破掉的那颗先画碎裂
            if (i == burstIndex && Textures.airBurstIcon != null) {
                g.drawImage(Textures.airBurstIcon, x, startY, size, size, null);
                continue;
            }

            if (i < air && Textures.airIcon != null) {
                g.drawImage(Textures.airIcon, x, startY, size, size, null);
            }
        }
    }

    //饱和度贴着鸡腿的轮廓描边，满一整格用厚的，只剩零头用薄的
    public static void drawSaturation(Graphics g, int startX, int startY, int maxCount, double saturation) {
        int size = 16;
        int gap = 4;

        for (int i = 0; i < maxCount; i++) {
            double cover = saturation - i;
            if (cover <= 0) return;

            int x = startX + i * (size + gap);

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
