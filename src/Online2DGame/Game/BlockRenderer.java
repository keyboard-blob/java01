package Online2DGame.Game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

//方块怎么画都在这儿：贴图、没有贴图时的纯色块、描边、深浅压暗
public final class BlockRenderer {

    //泥土
    private static final Color COLOR_DIRT_FG = new Color(139, 69, 19);
    private static final Color COLOR_DIRT_MID = new Color(110, 55, 15);
    private static final Color COLOR_DIRT_BG = new Color(90, 45, 10);
    private static final Color COLOR_DIRT_FAR = new Color(70, 35, 8);

    //草方块的草部分
    private static final Color COLOR_GRASS_FG = Color.green;
    private static final Color COLOR_GRASS_MID = new Color(0, 130, 0);
    private static final Color COLOR_GRASS_BG = new Color(0, 100, 0);
    private static final Color COLOR_GRASS_FAR = new Color(0, 72, 0);

    //石头
    private static final Color COLOR_STONE_FG = new Color(130, 130, 130);
    private static final Color COLOR_STONE_MID = new Color(90, 90, 90);
    private static final Color COLOR_STONE_BG = new Color(60, 60, 60);
    private static final Color COLOR_STONE_FAR = new Color(35, 35, 35);

    //木头
    private static final Color COLOR_WOOD_FG = new Color(101, 67, 33);
    private static final Color COLOR_WOOD_MID = new Color(70, 45, 20);
    private static final Color COLOR_WOOD_BG = new Color(50, 30, 10);
    private static final Color COLOR_WOOD_FAR = new Color(38, 25, 10);

    //树叶
    private static final Color COLOR_LEAVES_FG = new Color(34, 139, 34);
    private static final Color COLOR_LEAVES_MID = new Color(25, 110, 25);
    private static final Color COLOR_LEAVES_BG = new Color(18, 78, 18);
    private static final Color COLOR_LEAVES_FAR = new Color(13, 59, 13);

    //木板
    private static final Color COLOR_PLANKS_FG = new Color(184, 148, 95);
    private static final Color COLOR_PLANKS_MID = new Color(143, 110, 66);
    private static final Color COLOR_PLANKS_BG = new Color(99, 78, 45);
    private static final Color COLOR_PLANKS_FAR = new Color(70, 65, 40);

    //方块描边
    private static final Color COLOR_LINE_DARK = new Color(50, 50, 50);
    private static final Color COLOR_LINE_TRANS = new Color(50, 50, 50, 50);
    private static final Color COLOR_LINE_VERY_TRANS = new Color(50, 50, 50, 75);
    private static final Color COLOR_LINE_VERY_VERY_TRANS = new Color(50, 50, 50, 90);

    //描边查表，行是当前选中层，列是方块所在层，越远越淡
    private static final Color[][] LINE_TABLE = {
            {COLOR_LINE_DARK, COLOR_LINE_TRANS, COLOR_LINE_VERY_TRANS, COLOR_LINE_VERY_VERY_TRANS},
            {COLOR_LINE_TRANS, COLOR_LINE_DARK, COLOR_LINE_TRANS, COLOR_LINE_VERY_TRANS},
            {COLOR_LINE_VERY_TRANS, COLOR_LINE_TRANS, COLOR_LINE_DARK, COLOR_LINE_TRANS},
    };

    private final GameMap map;
    private final int blockSize;
    private final int currentLayer;

    //摄像机偏移，直接算好，省得每块都乘
    private final int offsetX;
    private final int offsetY;

    public BlockRenderer(GameMap map, int blockSize, double cameraX, double cameraY, int currentLayer) {
        this.map = map;
        this.blockSize = blockSize;
        this.currentLayer = currentLayer;
        this.offsetX = (int) (cameraX * blockSize);
        this.offsetY = (int) (cameraY * blockSize);
    }

    //叶子有镂空、水是半透明的，后面那层得一起画
    public static boolean isSeeThrough(int blockType) {
        return blockType == GameMap.LEAVES || blockType == GameMap.WATER;
    }

    public void draw(Graphics g, int x, int y, int layer, int blockType) {
        if (blockType == GameMap.AIR) return;

        //世界坐标减摄像机偏移才是屏幕坐标
        int screenX = x * blockSize - offsetX;
        int screenY = y * blockSize - offsetY;

        //水按等级决定画多高，只有最上面那格才按等级缩，下面的都是满格
        if (blockType == GameMap.WATER) {
            int level = map.getWaterLevel(x, y, layer);
            boolean hasWaterAbove = map.getBlock(x, y - 1, layer) == GameMap.WATER;

            int height = hasWaterAbove || level >= 8
                    ? blockSize
                    : blockSize - level * blockSize / 8;

            BufferedImage[] water = Textures.BLOCK_IMAGES.get(GameMap.WATER);
            if (water != null && water[layer] != null) {
                g.drawImage(water[layer], screenX, screenY + (blockSize - height), blockSize, height, null);
            } else {
                g.setColor(new Color(70, 130, 220, 190));
                g.fillRect(screenX, screenY + (blockSize - height), blockSize, height);
            }
            return;
        }

        BufferedImage[] imgs = Textures.BLOCK_IMAGES.get(blockType);
        if (imgs != null && imgs[layer] != null) {
            //叶子每格换个朝向，不然整片一模一样
            if (blockType == GameMap.LEAVES) {
                Textures.drawLeafTile(g, imgs[layer], screenX, screenY, blockSize, x, y);
            } else {
                g.drawImage(imgs[layer], screenX, screenY, blockSize, blockSize, null);
            }
        } else {
            //没有贴图就退回纯色块
            if (blockType == GameMap.CRAFTING_TABLE) {
                //木板色打两个叉，一眼认出是工作台
                g.setColor(COLOR_PLANKS_FG);
                g.fillRect(screenX, screenY, blockSize, blockSize);
                g.setColor(COLOR_PLANKS_BG);
                g.drawLine(screenX, screenY, screenX + blockSize, screenY + blockSize);
                g.drawLine(screenX + blockSize, screenY, screenX, screenY + blockSize);
            } else if (blockType == GameMap.LEAVES) {
                g.setColor(new Color(70, 130, 60, 190));
                g.fillRect(screenX, screenY, blockSize, blockSize);
            } else {
                Color fallback = colorOf(layer, blockType, false);
                if (fallback == null) return;
                g.setColor(fallback);
                g.fillRect(screenX, screenY, blockSize, blockSize);

                if (blockType == GameMap.GRASS_BLOCK) {
                    g.setColor(colorOf(layer, blockType, true));
                    g.fillRect(screenX, screenY, blockSize, blockSize / 3);
                }
            }
        }

        //越往下越暗，不透明才有这一层，叶子留空免得镂空发黑
        int shade = depthShade(x, y);
        if (shade > 0 && !isSeeThrough(blockType)) {
            g.setColor(new Color(0, 0, 0, shade));
            g.fillRect(screenX, screenY, blockSize, blockSize);
        }

        setLineColor(g, layer);
        g.drawRect(screenX, screenY, blockSize, blockSize);
    }

    //离地表每深一格多压一点，最多压到 110
    private int depthShade(int gridX, int gridY) {
        int depth = gridY - map.getSurfaceHeight(gridX);
        if (depth <= 0) return 0;

        int shade = depth * 7;
        return Math.min(shade, 110);
    }

    private void setLineColor(Graphics g, int layer) {
        g.setColor(LINE_TABLE[currentLayer][layer]);
    }

    //某个方块在某一层的代表色，没有就返回 null
    public static Color blockColor(int layer, int blockType) {
        return colorOf(layer, blockType, false);
    }

    private static Color colorOf(int layer, int blockType, boolean top) {
        if (top) {
            if (layer == 0) return COLOR_GRASS_FG;
            else if (layer == 1) return COLOR_GRASS_MID;
            else if (layer == 2) return COLOR_GRASS_BG;
            else return COLOR_GRASS_FAR;
        }

        if (blockType == GameMap.DIRT || blockType == GameMap.GRASS_BLOCK) {
            if (layer == 0) return COLOR_DIRT_FG;
            else if (layer == 1) return COLOR_DIRT_MID;
            else if (layer == 2) return COLOR_DIRT_BG;
            else return COLOR_DIRT_FAR;

        } else if (blockType == GameMap.STONE) {
            if (layer == 0) return COLOR_STONE_FG;
            else if (layer == 1) return COLOR_STONE_MID;
            else if (layer == 2) return COLOR_STONE_BG;
            else return COLOR_STONE_FAR;

        } else if (blockType == GameMap.WOOD) {
            if (layer == 0) return COLOR_WOOD_FG;
            else if (layer == 1) return COLOR_WOOD_MID;
            else if (layer == 2) return COLOR_WOOD_BG;
            else return COLOR_WOOD_FAR;

        } else if (blockType == GameMap.LEAVES) {
            if (layer == 0) return COLOR_LEAVES_FG;
            else if (layer == 1) return COLOR_LEAVES_MID;
            else if (layer == 2) return COLOR_LEAVES_BG;
            else return COLOR_LEAVES_FAR;

        } else if (blockType == GameMap.PLANKS) {
            if (layer == 0) return COLOR_PLANKS_FG;
            else if (layer == 1) return COLOR_PLANKS_MID;
            else if (layer == 2) return COLOR_PLANKS_BG;
            else return COLOR_PLANKS_FAR;

        }
        return null;
    }
}
