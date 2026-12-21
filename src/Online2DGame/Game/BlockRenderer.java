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

    //按中键把高亮关掉，所有层都用最浅的描边
    private final boolean hideHighlight;

    //只画水（玩家之后再补一遍，人才像泡在水里）
    private final boolean waterOnly;

    public BlockRenderer(GameMap map, int blockSize, double cameraX, double cameraY,
            int currentLayer, boolean hideHighlight) {
        this(map, blockSize, cameraX, cameraY, currentLayer, hideHighlight, false);
    }

    public BlockRenderer(GameMap map, int blockSize, double cameraX, double cameraY,
            int currentLayer, boolean hideHighlight, boolean waterOnly) {
        this.map = map;
        this.blockSize = blockSize;
        this.currentLayer = currentLayer;
        this.hideHighlight = hideHighlight;
        this.waterOnly = waterOnly;
        this.offsetX = (int) (cameraX * blockSize);
        this.offsetY = (int) (cameraY * blockSize);
    }

    //叶子有镂空、水是半透明的，后面那层得一起画
    //这些是一碰就碎的小植物
    //小麦也算小植物：不挡光、能透出后层、没碰撞
    public static boolean isCrop(int blockType) {
        return blockType == GameMap.WHEAT;
    }

    public static boolean isPlant(int blockType) {
        return blockType == GameMap.SHORT_GRASS || blockType == GameMap.TALL_GRASS
                || blockType == GameMap.FERN || blockType == GameMap.LARGE_FERN
                //花也走同一套：不挡光、能透出后层、没有碰撞
                || (blockType >= GameMap.DANDELION && blockType <= GameMap.LILY_OF_THE_VALLEY)
                || blockType == GameMap.WHEAT;
    }
    public static boolean isSeeThrough(int blockType) {
        return blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES || blockType == GameMap.WATER
                || isPlant(blockType)
                || blockType == GameMap.LAVA
                || blockType == GameMap.TORCH || blockType == GameMap.SAPLING_BLOCK
                || blockType == GameMap.BIRCH_SAPLING_BLOCK
                || blockType == GameMap.FIRE;
    }

    public void draw(Graphics g, int x, int y, int layer, int blockType, boolean frontLayer) {
        if (blockType == GameMap.AIR) return;

        //流体分两趟画：最前面那层压在人身上，后面的层跟普通方块一起画
        boolean fluid = blockType == GameMap.WATER || blockType == GameMap.LAVA;

        if (fluid) {
            if (waterOnly != (layer == 0)) return;
        } else if (waterOnly) {
            return;
        }

        //世界坐标减摄像机偏移才是屏幕坐标
        int screenX = x * blockSize - offsetX;
        int screenY = y * blockSize - offsetY;

        //岩浆跟水一个道理：按等级决定画多高，只有最上面那格才缩，源是满格
        if (blockType == GameMap.LAVA) {
            int level = map.getFluidLevel(x, y, layer);
            boolean hasAbove = map.getBlock(x, y - 1, layer) == GameMap.LAVA;

            int height = hasAbove || level >= 8
                    ? blockSize
                    : blockSize - level * blockSize / 8;

            BufferedImage img = null;

            if (Textures.LAVA_STILL_FRAMES != null && Textures.LAVA_STILL_FRAMES.length > 0) {
                img = Textures.LAVA_STILL_FRAMES[0];
            }

            if (img != null) {
                g.drawImage(img, screenX, screenY + (blockSize - height), blockSize, height, null);
            }
            return;
        }

        //小麦：按阶段换图，贴着格子下沿画
        if (isCrop(blockType)) {
            int stage = map.getCropStage(x, y, layer);

            if (stage < 0) stage = 0;
            if (stage > 7) stage = 7;

            BufferedImage img = Textures.WHEAT_STAGES[stage];

            if (img != null) {
                int w = blockSize * 2 / 3;
                g.drawImage(img, screenX + (blockSize - w) / 2, screenY + blockSize - blockSize, w, blockSize, null);
            }
            return;
        }

        //草和蕨：一碰就碎的小株，高的再叠一截顶
        if (isPlant(blockType)) {
            BufferedImage[] arr = Textures.BLOCK_IMAGES.get(blockType);

            if (arr != null && arr[layer] != null) {
                boolean tall = blockType == GameMap.TALL_GRASS || blockType == GameMap.LARGE_FERN;

                int w = blockSize * 2 / 3;
                int h = tall ? blockSize * 3 / 2 : blockSize * 2 / 3;

                int px = screenX + (blockSize - w) / 2;

                //上半截先画，下半截盖在上面
                if (tall) {
                    BufferedImage top = blockType == GameMap.TALL_GRASS
                            ? Textures.TALL_GRASS_TOP
                            : Textures.LARGE_FERN_TOP;

                    if (top != null) {
                        int half = h / 2;
                        g.drawImage(top, px, screenY + blockSize - h, w, half, null);
                    }
                }

                int bodyH = tall ? h * 3 / 4 : h;
                g.drawImage(arr[layer], px, screenY + blockSize - bodyH, w, bodyH, null);
            }
            return;
        }

        //树苗也是一小株，贴着格子下沿画
        if (blockType == GameMap.SAPLING_BLOCK || blockType == GameMap.BIRCH_SAPLING_BLOCK) {
            BufferedImage[] sap = Textures.BLOCK_IMAGES.get(blockType);

            if (sap != null && sap[layer] != null) {
                int w = blockSize * 2 / 3;
                g.drawImage(sap[layer], screenX + (blockSize - w) / 2, screenY + blockSize - w, w, w, null);
            }
            return;
        }

        //火把不铺满整格，只画中间一根，也不吃光照
        if (blockType == GameMap.TORCH) {
            BufferedImage[] torch = Textures.BLOCK_IMAGES.get(GameMap.TORCH);

            if (torch != null && torch[layer] != null) {
                int w = blockSize / 2;
                g.drawImage(torch[layer], screenX + (blockSize - w) / 2, screenY, w, blockSize, null);
            }
            return;
        }

        //火：用火焰帧贴图铺满这一格，一直跳动画
        if (blockType == GameMap.FIRE) {
            BufferedImage[] frames = Textures.FIRE_FRAMES_A;

            if (frames != null && frames.length > 0) {
                int frame = (int) ((System.currentTimeMillis() / 90) % frames.length);
                g.drawImage(frames[frame], screenX, screenY, blockSize, blockSize, null);
            }
            return;
        }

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

        //黑到看不见的地方就别贴图了，直接刷一块黑，省一次绘制
        int shadeFirst = shadeAt(x, y, layer);

        if (shadeFirst >= 235 && !isSeeThrough(blockType)) {
            g.setColor(Color.BLACK);
            g.fillRect(screenX, screenY, blockSize, blockSize);
            return;
        }

        //贴图是按层预先压暗的，光再强也只是少叠一层黑
        //所以要真变亮，得挑更靠前那层的图来画
        int imgLayer = layer;
        int bright = Math.min(1, map.getLight(x, y) / 8);

        //最外边那层本来就是最亮的图，不再往里挑
        if (layer != GameMap.OUTER_LAYER) {
            for (int i = 0; i < bright && imgLayer > 0; i++) {
                imgLayer--;
            }
        }

        BufferedImage[] imgs = Textures.BLOCK_IMAGES.get(blockType);
        if (imgs != null && imgs[imgLayer] != null) {
            //叶子每格换个朝向，不然整片一模一样
            if (blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES) {
                Textures.drawLeafTile(g, imgs[imgLayer], screenX, screenY, blockSize, x, y);
            } else if (imgs[imgLayer].getWidth() == blockSize) {
                //贴图已经缩到格子大小，直接 1:1 贴，省掉每帧缩放
                g.drawImage(imgs[imgLayer], screenX, screenY, null);
            } else {
                g.drawImage(imgs[imgLayer], screenX, screenY, blockSize, blockSize, null);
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
            } else if (blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES) {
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

        //深度压暗打底，没光的地方再压一层，背景层比前景更吃光
        int shade = shadeFirst;
        if (shade > 0 && !isSeeThrough(blockType)) {
            g.setColor(shadeColor(shade));
            g.fillRect(screenX, screenY, blockSize, blockSize);
        }

        //只有最前面那层画边框，后面的层画了也被挡住，白花时间
        if (!frontLayer) return;

        //中键关掉高亮时，所有层都画最浅的那一道
        if (hideHighlight) {
            g.setColor(COLOR_LINE_TRANS);
            g.drawRect(screenX, screenY, blockSize, blockSize);
        } else if (layer == currentLayer) {
            g.setColor(new Color(255, 255, 255, 120));
            g.drawRect(screenX + 1, screenY + 1, blockSize - 2, blockSize - 2);
        } else {
            setLineColor(g, layer);
            g.drawRect(screenX, screenY, blockSize, blockSize);
        }
    }

    //每层的压暗系数：越靠后的层，深度压得更狠、也更依赖光照
    //最后一项是最外边那层，和基础亮度一样压，贴图本身已经提亮了一点
    private static final int[] DEPTH_MUL = {6, 4, 3, 2, 6};
    private static final int[] LIGHT_MUL = {3, 9, 12, 15, 3};

    //背景层打底的压暗，光照也压不回去，景深就靠它
    private static final int[] BASE = {0, 48, 64, 82, 0};

    //光照每多一点，能抵消多少深度压暗
    private static final int[] BOOST = {8, 9, 10, 11, 8};

    //压暗用的黑色按透明度缓存一份，省得每块都 new
    private static final Color[] SHADE_COLORS = new Color[256];

    static {
        for (int i = 0; i < SHADE_COLORS.length; i++) {
            SHADE_COLORS[i] = new Color(0, 0, 0, i);
        }
    }

    private static Color shadeColor(int alpha) {
        if (alpha < 0) alpha = 0;
        if (alpha > 255) alpha = 255;

        return SHADE_COLORS[alpha];
    }

    //这一格该压多暗：前景主要看深度，背景主要看有没有光
    private int shadeAt(int gridX, int gridY, int layer) {
        int depth = gridY - map.getSurfaceHeight(gridX);
        if (depth < 0) depth = 0;

        int light = map.getLight(gridX, gridY);

        //光越足，深度那层压暗被抹得越干净：满光直接抹平，没光就原样
        int depthShade = depth * DEPTH_MUL[layer] * (15 - light) / 15;

        return Math.min(225, BASE[layer] + depthShade);
    }

    private void setLineColor(Graphics g, int layer) {
        int d = Math.abs(GameMap.layerRank(currentLayer) - GameMap.layerRank(layer));
        if (d == 0) g.setColor(COLOR_LINE_DARK);
        else if (d == 1) g.setColor(COLOR_LINE_TRANS);
        else if (d == 2) g.setColor(COLOR_LINE_VERY_TRANS);
        else g.setColor(COLOR_LINE_VERY_VERY_TRANS);
    }

    //某个方块在某一层的代表色，没有就返回 null
    public static Color blockColor(int layer, int blockType) {
        return colorOf(layer, blockType, false);
    }

    private static Color slightlyBrighter(Color c) {
        int r = Math.min(255, (int) Math.round(c.getRed() * 1.1));
        int g = Math.min(255, (int) Math.round(c.getGreen() * 1.1));
        int b = Math.min(255, (int) Math.round(c.getBlue() * 1.1));
        return new Color(r, g, b);
    }

    private static Color colorOf(int layer, int blockType, boolean top) {
        if (top) {
            if (layer == GameMap.OUTER_LAYER) return slightlyBrighter(COLOR_GRASS_FG);
            else if (layer == 0) return COLOR_GRASS_FG;
            else if (layer == 1) return COLOR_GRASS_MID;
            else if (layer == 2) return COLOR_GRASS_BG;
            else return COLOR_GRASS_FAR;
        }

        if (blockType == GameMap.DIRT || blockType == GameMap.GRASS_BLOCK) {
            if (layer == GameMap.OUTER_LAYER) return slightlyBrighter(COLOR_DIRT_FG);
            else if (layer == 0) return COLOR_DIRT_FG;
            else if (layer == 1) return COLOR_DIRT_MID;
            else if (layer == 2) return COLOR_DIRT_BG;
            else return COLOR_DIRT_FAR;

        } else if (blockType == GameMap.STONE) {
            if (layer == GameMap.OUTER_LAYER) return slightlyBrighter(COLOR_STONE_FG);
            else if (layer == 0) return COLOR_STONE_FG;
            else if (layer == 1) return COLOR_STONE_MID;
            else if (layer == 2) return COLOR_STONE_BG;
            else return COLOR_STONE_FAR;

        } else if (blockType == GameMap.WOOD) {
            if (layer == GameMap.OUTER_LAYER) return slightlyBrighter(COLOR_WOOD_FG);
            else if (layer == 0) return COLOR_WOOD_FG;
            else if (layer == 1) return COLOR_WOOD_MID;
            else if (layer == 2) return COLOR_WOOD_BG;
            else return COLOR_WOOD_FAR;

        } else if (blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES) {
            if (layer == GameMap.OUTER_LAYER) return slightlyBrighter(COLOR_LEAVES_FG);
            else if (layer == 0) return COLOR_LEAVES_FG;
            else if (layer == 1) return COLOR_LEAVES_MID;
            else if (layer == 2) return COLOR_LEAVES_BG;
            else return COLOR_LEAVES_FAR;

        } else if (blockType == GameMap.PLANKS) {
            if (layer == GameMap.OUTER_LAYER) return slightlyBrighter(COLOR_PLANKS_FG);
            else if (layer == 0) return COLOR_PLANKS_FG;
            else if (layer == 1) return COLOR_PLANKS_MID;
            else if (layer == 2) return COLOR_PLANKS_BG;
            else return COLOR_PLANKS_FAR;

        }
        return null;
    }
}
