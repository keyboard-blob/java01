package Online2DGame.Game;

import java.awt.Color;
import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

//贴图和图像处理都在这里：读图、压暗、染色、描边，还有各种 HUD 图标
public final class Textures {

    private Textures() {}

    //方块贴图，按类型查，每种四张按层预先压暗
    public static final Map<Integer, BufferedImage[]> BLOCK_IMAGES = new HashMap<>();

    //工具和材料的图标，快捷栏里画这些
    public static final Map<Integer, BufferedImage> ITEM_IMAGES = new HashMap<>();

    //状态栏图标：心、鸡腿、护甲，空的当底
    public static BufferedImage heartIcon;
    public static BufferedImage heartEmptyIcon;
    public static BufferedImage heartFlashIcon;
    public static BufferedImage foodIcon;
    public static BufferedImage foodEmptyIcon;
    public static BufferedImage foodFlashIcon;
    public static BufferedImage armorIcon;
    public static BufferedImage armorEmptyIcon;

    //挖掘裂纹，十张一档一档加重
    public static final BufferedImage[] breakStages = new BufferedImage[10];

    //氧气气泡，满的和破掉的
    public static BufferedImage airIcon;
    public static BufferedImage airBurstIcon;
    public static BufferedImage airEmptyIcon;

    //鸡腿外面套一圈金边，满格用厚的，零头用薄的
    public static BufferedImage foodRingThick;
    public static BufferedImage foodRingThin;

    //每一层的压暗值，越靠后越暗
    private static final int[] LAYER_SHADES = {0, 72, 118, 154};

    //石头类方块单独一套，零层就压暗，看着像埋在深处
    public static final int[] STONE_SHADES = {72, 118, 154, 196};

    public static void loadImages() {
        if (!BLOCK_IMAGES.isEmpty()) return;

        BLOCK_IMAGES.put(GameMap.DIRT, layerImages(loadImage("res/blocks/dirt.png")));
        BLOCK_IMAGES.put(GameMap.GRASS_BLOCK, layerImages(loadImage("res/blocks/grass_block_side.png")));
        BLOCK_IMAGES.put(GameMap.STONE, layerImages(loadImage("res/blocks/stone.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.WOOD, layerImages(loadImage("res/blocks/oak_log.png")));
        BLOCK_IMAGES.put(GameMap.LEAVES, layerImages(tint(loadImage("res/blocks/oak_leaves.png"), new Color(70, 130, 60))));
        BLOCK_IMAGES.put(GameMap.PLANKS, layerImages(loadImage("res/blocks/oak_planks.png")));
        BLOCK_IMAGES.put(GameMap.SAND, layerImages(loadImage("res/blocks/sand.png")));
        //矿石和石头一样，第一层就压暗，看着像埋在石头里
        //煤炭矿的黑点太密，整张图比石头暗一截，提亮一点补回来
        BLOCK_IMAGES.put(GameMap.COAL_ORE, layerImages(brighten(loadImage("res/blocks/coal_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.COPPER_ORE, layerImages(brighten(loadImage("res/blocks/copper_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.IRON_ORE, layerImages(brighten(loadImage("res/blocks/iron_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.GOLD_ORE, layerImages(brighten(loadImage("res/blocks/gold_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DIAMOND_ORE, layerImages(brighten(loadImage("res/blocks/diamond_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.FURNACE, layerImages(loadImage("res/blocks/furnace_front.png")));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE, layerImages(loadImage("res/blocks/deepslate.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_COAL_ORE, layerImages(loadImage("res/blocks/deepslate_coal_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_COPPER_ORE, layerImages(loadImage("res/blocks/deepslate_copper_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_IRON_ORE, layerImages(loadImage("res/blocks/deepslate_iron_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_GOLD_ORE, layerImages(loadImage("res/blocks/deepslate_gold_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_DIAMOND_ORE, layerImages(loadImage("res/blocks/deepslate_diamond_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.SNOW, layerImages(loadImage("res/blocks/snow.png")));
        BLOCK_IMAGES.put(GameMap.LAVA, layerImages(loadImage("res/blocks/lava_still.png")));

        BLOCK_IMAGES.put(GameMap.TORCH, layerImages(loadImage("res/blocks/torch.png")));

        BLOCK_IMAGES.put(GameMap.WATER, layerImages(translucent(
                tint(loadImage("res/blocks/water_still.png"), new Color(70, 130, 220)), 0.72f)));

        BLOCK_IMAGES.put(GameMap.CRAFTING_TABLE, layerImages(loadImage("res/blocks/crafting_table_front.png")));

        ITEM_IMAGES.put(GameMap.stick, loadImage("res/items/stick.png"));
        ITEM_IMAGES.put(GameMap.wooden_pickaxe, loadImage("res/items/wooden_pickaxe.png"));
        ITEM_IMAGES.put(GameMap.wooden_axe, loadImage("res/items/wooden_axe.png"));
        ITEM_IMAGES.put(GameMap.wooden_shovel, loadImage("res/items/wooden_shovel.png"));
        ITEM_IMAGES.put(GameMap.wooden_sword, loadImage("res/items/wooden_sword.png"));
        ITEM_IMAGES.put(GameMap.stone_pickaxe, loadImage("res/items/stone_pickaxe.png"));
        ITEM_IMAGES.put(GameMap.stone_axe, loadImage("res/items/stone_axe.png"));
        ITEM_IMAGES.put(GameMap.stone_shovel, loadImage("res/items/stone_shovel.png"));
        ITEM_IMAGES.put(GameMap.stone_sword, loadImage("res/items/stone_sword.png"));
        ITEM_IMAGES.put(GameMap.APPLE, loadImage("res/items/apple.png"));
        ITEM_IMAGES.put(GameMap.COAL, loadImage("res/items/coal.png"));
        ITEM_IMAGES.put(GameMap.RAW_COPPER, loadImage("res/items/raw_copper.png"));
        ITEM_IMAGES.put(GameMap.RAW_IRON, loadImage("res/items/raw_iron.png"));
        ITEM_IMAGES.put(GameMap.IRON_INGOT, loadImage("res/items/iron_ingot.png"));
        ITEM_IMAGES.put(GameMap.RAW_GOLD, loadImage("res/items/raw_gold.png"));
        ITEM_IMAGES.put(GameMap.GOLD_INGOT, loadImage("res/items/gold_ingot.png"));
        ITEM_IMAGES.put(GameMap.DIAMOND, loadImage("res/items/diamond.png"));
        ITEM_IMAGES.put(GameMap.CHARCOAL, loadImage("res/items/charcoal.png"));
        ITEM_IMAGES.put(GameMap.COPPER_INGOT, loadImage("res/items/copper_ingot.png"));
        ITEM_IMAGES.put(GameMap.copper_pickaxe, loadImage("res/items/copper_pickaxe.png"));
        ITEM_IMAGES.put(GameMap.copper_axe, loadImage("res/items/copper_axe.png"));
        ITEM_IMAGES.put(GameMap.copper_shovel, loadImage("res/items/copper_shovel.png"));
        ITEM_IMAGES.put(GameMap.copper_sword, loadImage("res/items/copper_sword.png"));
        ITEM_IMAGES.put(GameMap.iron_pickaxe, loadImage("res/items/iron_pickaxe.png"));
        ITEM_IMAGES.put(GameMap.iron_axe, loadImage("res/items/iron_axe.png"));
        ITEM_IMAGES.put(GameMap.iron_shovel, loadImage("res/items/iron_shovel.png"));
        ITEM_IMAGES.put(GameMap.iron_sword, loadImage("res/items/iron_sword.png"));
        ITEM_IMAGES.put(GameMap.gold_pickaxe, loadImage("res/items/gold_pickaxe.png"));
        ITEM_IMAGES.put(GameMap.gold_axe, loadImage("res/items/gold_axe.png"));
        ITEM_IMAGES.put(GameMap.gold_shovel, loadImage("res/items/gold_shovel.png"));
        ITEM_IMAGES.put(GameMap.gold_sword, loadImage("res/items/gold_sword.png"));
        ITEM_IMAGES.put(GameMap.diamond_pickaxe, loadImage("res/items/diamond_pickaxe.png"));
        ITEM_IMAGES.put(GameMap.diamond_axe, loadImage("res/items/diamond_axe.png"));
        ITEM_IMAGES.put(GameMap.diamond_shovel, loadImage("res/items/diamond_shovel.png"));
        ITEM_IMAGES.put(GameMap.diamond_sword, loadImage("res/items/diamond_sword.png"));

        heartIcon = loadImage("res/hud/heart_full.png");
        heartEmptyIcon = loadImage("res/hud/heart_container.png");
        heartFlashIcon = loadImage("res/hud/heart_full_blinking.png");
        foodIcon = loadImage("res/hud/food_full.png");
        foodFlashIcon = loadImage("res/hud/food_full_flash.png");

        foodRingThick = makeOutlined(foodIcon, 16, 3, Color.YELLOW);
        foodRingThin = makeOutlined(foodIcon, 16, 2, Color.YELLOW);
        foodEmptyIcon = loadImage("res/hud/food_empty.png");
        armorIcon = loadImage("res/hud/armor_full.png");
        armorEmptyIcon = loadImage("res/hud/armor_empty.png");

        for (int i = 0; i < breakStages.length; i++) {
            breakStages[i] = loadImage("res/blocks/destroy_stage_" + i + ".png");
        }

        airIcon = loadImage("res/hud/air.png");
        airBurstIcon = loadImage("res/hud/air_bursting.png");
        airEmptyIcon = loadImage("res/hud/air_empty.png");
    }

    //把所有方块贴图先缩放到格子大小，画的时候就是 1:1，省掉每帧的缩放
    public static void scaleBlockImages(int size) {
        if (size <= 0) return;

        for (java.util.Map.Entry<Integer, BufferedImage[]> entry : BLOCK_IMAGES.entrySet()) {
            BufferedImage[] arr = entry.getValue();
            if (arr == null) continue;

            for (int i = 0; i < arr.length; i++) {
                if (arr[i] == null) continue;
                if (arr[i].getWidth() == size && arr[i].getHeight() == size) continue;

                arr[i] = scale(arr[i], size);
            }
        }

        //裂纹图也要缩放，画的时候才是 1:1
        for (int i = 0; i < breakStages.length; i++) {
            if (breakStages[i] != null) breakStages[i] = scale(breakStages[i], size);
        }

        //水面是按等级裁高度的，这里保住原图，不参与缩放
        BufferedImage[] water = BLOCK_IMAGES.get(GameMap.WATER);
        if (water != null) {
            BLOCK_IMAGES.put(GameMap.WATER, water);
        }
    }

    //按目标边长等比缩放一张图
    private static BufferedImage scale(BufferedImage src, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);

        java.awt.Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(src, 0, 0, size, size, null);
        g2.dispose();

        return opaque(out);
    }

    //全不透明的图转成 RGB，画的时候不用逐像素混合，快一大截
    private static BufferedImage opaque(BufferedImage src) {
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                if ((src.getRGB(x, y) >>> 24) != 0xff) return src;
            }
        }

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);

        java.awt.Graphics2D g2 = out.createGraphics();
        g2.drawImage(src, 0, 0, null);
        g2.dispose();

        return out;
    }

    public static BufferedImage loadImage(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            System.out.println("贴图读不到 " + path);
            return null;
        }
    }

    public static BufferedImage tint(BufferedImage src, Color color) {
        if (src == null) return null;

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xff;
                int r = ((argb >> 16) & 0xff) * color.getRed() / 255;
                int gg = ((argb >> 8) & 0xff) * color.getGreen() / 255;
                int b = (argb & 0xff) * color.getBlue() / 255;
                out.setRGB(x, y, (a << 24) | (r << 16) | (gg << 8) | b);
            }
        }
        return out;
    }

    public static void drawLeafTile(Graphics g, BufferedImage img, int screenX, int screenY, int size, int gridX, int gridY) {
        int v1 = tileHash(gridX, gridY, 1) & 3;
        //第二层从另外三个朝向里挑一个，保证和第一层不一样
        int v2 = (v1 + 1 + tileHash(gridX, gridY, 2) % 3) & 3;

        drawLeafOnce(g, img, screenX, screenY, size, v1, 1.0f);
        drawLeafOnce(g, img, screenX, screenY, size, v2, 0.7f);
    }

    public static int tileHash(int gridX, int gridY, int salt) {
        int h = gridX * 374761393 + gridY * 668265263 + salt * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h = h ^ (h >>> 16);
        return Math.abs(h);
    }

    public static void drawLeafOnce(Graphics g, BufferedImage img, int screenX, int screenY, int size, int v, float alpha) {
        int sx1 = 0;
        int sy1 = 0;
        int sx2 = img.getWidth();
        int sy2 = img.getHeight();

        if ((v & 1) != 0) {
            sx1 = img.getWidth();
            sx2 = 0;
        }
        if ((v & 2) != 0) {
            sy1 = img.getHeight();
            sy2 = 0;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.drawImage(img, screenX, screenY, screenX + size, screenY + size, sx1, sy1, sx2, sy2, null);
        g2.dispose();
    }

    public static BufferedImage[] layerImages(BufferedImage base) {
        return layerImages(base, LAYER_SHADES);
    }

    public static BufferedImage[] layerImages(BufferedImage base, int[] shades) {
        BufferedImage[] arr = new BufferedImage[GameMap.LAYER_COUNT];
        if (base == null) return arr;

        for (int layer = 0; layer < GameMap.LAYER_COUNT; layer++) {
            arr[layer] = darken(base, shades[layer]);
        }
        return arr;
    }

    public static BufferedImage darken(BufferedImage src, int shade) {
        if (shade <= 0) return src;

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        double keep = 1.0 - shade / 255.0;
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xff;
                int r = (int) (((argb >> 16) & 0xff) * keep);
                int gg = (int) (((argb >> 8) & 0xff) * keep);
                int b = (int) ((argb & 0xff) * keep);
                out.setRGB(x, y, (a << 24) | (r << 16) | (gg << 8) | b);
            }
        }
        return out;
    }

    public static int layerShade(int layer) {
        if (layer == 0) return 0;
        else if (layer == 1) return 72;
        else if (layer == 2) return 118;
        else return 154;
    }

    public static BufferedImage tintImage(BufferedImage src, Color color) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xff;
                if (a == 0) continue;

                out.setRGB(x, y, (a << 24) | (color.getRGB() & 0x00ffffff));
            }
        }
        return out;
    }

    public static BufferedImage translucent(BufferedImage src, float alpha) {
        if (src == null) return null;

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int a = (int) (255 * alpha);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                out.setRGB(x, y, (a << 24) | (argb & 0x00ffffff));
            }
        }
        return out;
    }

    public static BufferedImage brighten(BufferedImage src, double factor) {
        if (src == null) return null;

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xff;
                if (a == 0) continue;

                int r = Math.min(255, (int) (((argb >> 16) & 0xff) * factor));
                int g = Math.min(255, (int) (((argb >> 8) & 0xff) * factor));
                int b = Math.min(255, (int) ((argb & 0xff) * factor));

                out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return out;
    }

    public static BufferedImage makeOutlined(BufferedImage icon, int size, int ring, Color color) {
        if (icon == null) return null;

        BufferedImage base = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D bg = base.createGraphics();
        bg.drawImage(icon, 0, 0, size, size, null);
        bg.dispose();

        BufferedImage tinted = tintImage(base, color);
        BufferedImage out = new BufferedImage(size + ring * 2, size + ring * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();

        //八个方向各铺一遍，就是一圈跟着轮廓走的边
        for (int dx = -ring; dx <= ring; dx++) {
            for (int dy = -ring; dy <= ring; dy++) {
                if (dx * dx + dy * dy > ring * ring) continue;
                g2.drawImage(tinted, ring + dx, ring + dy, null);
            }
        }

        //中间挖空，只留外面那一圈，画的时候就不会盖住鸡腿本身
        g2.setComposite(AlphaComposite.DstOut);
        g2.drawImage(base, ring, ring, null);
        g2.setComposite(AlphaComposite.SrcOver);

        g2.dispose();
        return out;
    }

}
