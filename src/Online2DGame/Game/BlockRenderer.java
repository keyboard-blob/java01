package Online2DGame.Game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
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

    //箱子的配对和盖子打开程度都从这里查
    private java.util.Map<Long, ChestState> chestStates;

    //只用于画放置虚影的那个格子，不影响真实地图状态
    private PlacementPreview.Cell previewCell;

    public void setChestStates(java.util.Map<Long, ChestState> chestStates) {
        this.chestStates = chestStates;
    }

    public void drawPreviewCell(Graphics g, PlacementPreview.Cell cell) {
        previewCell = cell;
        draw(g, cell.x, cell.y, cell.layer, cell.block, false);
        previewCell = null;
    }

    private PlacementPreview.Cell previewAt(int x, int y, int layer) {
        if (previewCell == null) return null;
        if (previewCell.x == x && previewCell.y == y && previewCell.layer == layer) return previewCell;
        return null;
    }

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
    //作物不挡光、能透出后层、没碰撞
    public static boolean isCrop(int blockType) {
        return blockType == GameMap.WHEAT
                || blockType == GameMap.CARROT_CROP
                || blockType == GameMap.POTATO_CROP;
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
                || isCrop(blockType)
                || blockType == GameMap.LAVA
                || blockType == GameMap.TORCH || blockType == GameMap.SAPLING_BLOCK
                || blockType == GameMap.BIRCH_SAPLING_BLOCK
                || blockType == GameMap.FIRE
                || blockType == GameMap.SOUL_FIRE
                || blockType == GameMap.NETHER_PORTAL
                || GameMap.isTrapdoorBlock(blockType)
                || blockType == GameMap.SPAWNER
                || GameMap.isStairsBlock(blockType)
                || GameMap.isSlabBlock(blockType)
                || blockType == GameMap.NETHER_BRICK_FENCE
                || blockType == GameMap.OAK_FENCE
                || blockType == GameMap.BIRCH_FENCE
                || blockType == GameMap.COBBLESTONE_WALL
                || blockType == GameMap.IRON_BARS
                || blockType == GameMap.GLASS
                || blockType == GameMap.WHITE_CARPET
                || blockType == GameMap.LADDER
                || GameMap.isDoorBlock(blockType)
                || GameMap.isRedstoneComponent(blockType)
                || blockType == GameMap.END_CRYSTAL
                || blockType == GameMap.RED_BED
                || blockType == GameMap.RED_BED_HEAD;
    }

    //围栏除了连相邻围栏，也会连真正占满一格的不透明方块；窗格和墙边的栏杆因此能接上
    private static boolean fenceNeighbor(int blockType) {
        return GameMap.isFencePostBlock(blockType)
                || (blockType != GameMap.AIR && !isSeeThrough(blockType));
    }

    //石墙的侧面：连着完整方块时和柱子一样高，连着围栏/石墙时矮两格像素
    private int wallArmHeight(int blockType) {
        if (blockType != GameMap.AIR && !isSeeThrough(blockType)) return blockSize;
        return Math.max(2, blockSize * 14 / 16);
    }

    private void drawWallPart(Graphics g, BufferedImage img, int x1, int y1, int x2, int y2) {
        g.drawImage(img, x1, y1, x2, y2, 0, 0, img.getWidth(), img.getHeight(), null);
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

        if (blockType == GameMap.LADDER) {
            BufferedImage[] arr = Textures.BLOCK_IMAGES.get(blockType);
            if (arr != null && arr[layer] != null) {
                g.drawImage(arr[layer], screenX, screenY, null);
            }
            drawLayerHighlight(g, screenX, screenY, layer, blockType, frontLayer);
            return;
        }

        if (GameMap.isDoorBlock(blockType)) {
            drawDoor(g, x, y, layer, blockType, screenX, screenY);
            drawLayerHighlight(g, screenX, screenY, layer, blockType, frontLayer);
            return;
        }

        if (GameMap.isPressurePlateBlock(blockType)) {
            drawPressurePlate(g, x, y, layer, blockType, screenX, screenY);
            drawLayerHighlight(g, screenX, screenY, layer, blockType, frontLayer);
            return;
        }

        if (GameMap.isButtonBlock(blockType)) {
            drawButton(g, x, y, layer, blockType, screenX, screenY);
            drawLayerHighlight(g, screenX, screenY, layer, blockType, frontLayer);
            return;
        }

        if (blockType == GameMap.LEVER) {
            drawLever(g, x, y, layer, screenX, screenY);
            drawLayerHighlight(g, screenX, screenY, layer, blockType, frontLayer);
            return;
        }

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

        //地毯：只有 1 个原版像素高，而且没有碰撞体积
        if (blockType == GameMap.WHITE_CARPET) {
            BufferedImage[] arr = Textures.BLOCK_IMAGES.get(blockType);
            if (arr != null && arr[layer] != null) {
                BufferedImage img = arr[layer];
                int h = Math.max(1, Math.round(blockSize / 16.0f));
                g.drawImage(img, screenX, screenY + blockSize - h,
                        screenX + blockSize, screenY + blockSize,
                        0, 0, img.getWidth(), img.getHeight(), null);
            }
            return;
        }

        //作物：按阶段换图，贴着格子下沿画
        if (isCrop(blockType)) {
            int stage = map.getCropStage(x, y, layer);

            if (stage < 0) stage = 0;
            if (stage > 7) stage = 7;

            BufferedImage img;
            if (blockType == GameMap.WHEAT) {
                img = Textures.WHEAT_STAGES[stage];
            } else {
                //胡萝卜和马铃薯原版只有四张看起来不同的阶段图
                int visual = stage <= 1 ? 0 : stage <= 3 ? 1 : stage <= 6 ? 2 : 3;
                img = blockType == GameMap.CARROT_CROP
                        ? Textures.CARROT_STAGES[visual]
                        : Textures.POTATO_STAGES[visual];
            }

            if (img != null) {
                int w = blockSize * 2 / 3;
                g.drawImage(img, screenX + (blockSize - w) / 2, screenY, w, blockSize, null);
            }
            return;
        }

        //活板门：关闭时只画顶部一条侧面，打开时画整张顶面
        if (GameMap.isTrapdoorBlock(blockType)) {
            PlacementPreview.Cell pv = previewAt(x, y, layer);
            boolean open = pv != null ? pv.trapdoorOpen : map.isTrapdoorOpen(x, y, layer);
            BufferedImage img;

            if (open) {
                img = blockType == GameMap.OAK_TRAPDOOR
                        ? Textures.OAK_TRAPDOOR_TOP
                        : blockType == GameMap.BIRCH_TRAPDOOR
                        ? Textures.BIRCH_TRAPDOOR_TOP : Textures.IRON_TRAPDOOR_TOP;
                if (img != null) {
                    g.drawImage(img, screenX, screenY, blockSize, blockSize, null);
                }
            } else {
                img = blockType == GameMap.OAK_TRAPDOOR
                        ? Textures.OAK_TRAPDOOR_SIDE
                        : blockType == GameMap.BIRCH_TRAPDOOR
                        ? Textures.BIRCH_TRAPDOOR_SIDE : Textures.IRON_TRAPDOOR_SIDE;
                if (img != null) {
                    boolean isTop = pv != null ? pv.trapdoorTop : map.isTrapdoorTop(x, y, layer);
                    int sideH = img.getHeight();
                    int sideY = isTop ? screenY : screenY + blockSize - sideH;
                    g.drawImage(img, screenX, sideY, blockSize, sideH, null);
                }
            }
            drawLayerHighlight(g, screenX, screenY, layer, blockType, frontLayer);
            return;
        }

        //楼梯：普通楼梯下半格整格，倒置楼梯上半格整格，另一级占半边
        if (GameMap.isStairsBlock(blockType)) {
            BufferedImage[] arr = Textures.BLOCK_IMAGES.get(blockType);

            if (arr != null && arr[layer] != null) {
                BufferedImage img = arr[layer];
                int halfH = blockSize / 2;
                PlacementPreview.Cell pv = previewAt(x, y, layer);
                boolean flipped = pv != null ? pv.stairsFlipped : map.isStairsFlipped(x, y, layer);
                boolean inverted = pv != null ? pv.stairsInverted : map.isStairsInverted(x, y, layer);
                int stepW = blockSize / 2;
                int stepX = flipped ? screenX : screenX + blockSize - stepW;
                int srcX = flipped ? img.getWidth() / 2 : 0;
                int srcHalfW = img.getWidth() / 2;

                if (!inverted) {
                    //下半格整格
                    g.drawImage(img, screenX, screenY + halfH,
                            screenX + blockSize, screenY + blockSize,
                            0, img.getHeight() / 2, img.getWidth(), img.getHeight(), null);
                    //上半格占半边
                    g.drawImage(img, stepX, screenY, stepX + stepW, screenY + halfH,
                            srcX, 0, srcX + srcHalfW, img.getHeight() / 2, null);
                } else {
                    //上半格整格
                    g.drawImage(img, screenX, screenY,
                            screenX + blockSize, screenY + halfH,
                            0, 0, img.getWidth(), img.getHeight() / 2, null);
                    //下半格占半边
                    g.drawImage(img, stepX, screenY + halfH,
                            stepX + stepW, screenY + blockSize,
                            srcX, img.getHeight() / 2,
                            srcX + srcHalfW, img.getHeight(), null);
                }
            }
            return;
        }

        //半砖：下半砖画下半截，上半砖画上半截，双半砖画整格
        if (GameMap.isSlabBlock(blockType)) {
            BufferedImage[] arr = Textures.BLOCK_IMAGES.get(blockType);

            if (arr != null && arr[layer] != null) {
                BufferedImage img = arr[layer];
                int halfH = blockSize / 2;
                PlacementPreview.Cell pv = previewAt(x, y, layer);
                int state = pv != null ? pv.slabState : map.getSlabState(x, y, layer);

                if (state == GameMap.SLAB_DOUBLE) {
                    g.drawImage(img, screenX, screenY, blockSize, blockSize, null);
                } else if (state == GameMap.SLAB_TOP) {
                    g.drawImage(img, screenX, screenY,
                            screenX + blockSize, screenY + halfH,
                            0, 0, img.getWidth(), img.getHeight() / 2, null);
                } else {
                    g.drawImage(img, screenX, screenY + halfH,
                            screenX + blockSize, screenY + blockSize,
                            0, img.getHeight() / 2, img.getWidth(), img.getHeight(), null);
                }
            }
            return;
        }

        //圆石墙：中间是粗柱子，左右是矮一截的墙面；不是围栏那种细柱加两道横栏
        if (blockType == GameMap.COBBLESTONE_WALL) {
            BufferedImage[] arr = Textures.BLOCK_IMAGES.get(blockType);

            if (arr != null && arr[layer] != null) {
                BufferedImage img = arr[layer];
                int postW = Math.max(2, blockSize / 2);
                int postX = screenX + (blockSize - postW) / 2;

                boolean left = fenceNeighbor(map.getBlock(x - 1, y, layer));
                boolean right = fenceNeighbor(map.getBlock(x + 1, y, layer));

                int leftArmH = wallArmHeight(map.getBlock(x - 1, y, layer));
                int rightArmH = wallArmHeight(map.getBlock(x + 1, y, layer));

                if (left) {
                    drawWallPart(g, img, screenX, screenY + blockSize - leftArmH,
                            screenX + blockSize / 2, screenY + blockSize);
                }
                if (right) {
                    drawWallPart(g, img, screenX + blockSize / 2,
                            screenY + blockSize - rightArmH,
                            screenX + blockSize, screenY + blockSize);
                }

                drawWallPart(g, img, postX, screenY, postX + postW, screenY + blockSize);
            }
            return;
        }

        //围栏：中间一根柱子，左右相邻是围栏、石墙或完整方块时接两条横栏
        if (GameMap.isFencePostBlock(blockType)) {
            BufferedImage[] arr = Textures.BLOCK_IMAGES.get(blockType);

            if (arr != null && arr[layer] != null) {
                BufferedImage img = arr[layer];
                int postW = Math.max(2, blockSize / 4);
                int postX = screenX + (blockSize - postW) / 2;
                int railH = Math.max(2, blockSize * 3 / 16);
                int railY1 = screenY + blockSize * 5 / 16;
                int railY2 = screenY + blockSize * 10 / 16;

                boolean left = fenceNeighbor(map.getBlock(x - 1, y, layer));
                boolean right = fenceNeighbor(map.getBlock(x + 1, y, layer));

                if (left) {
                    g.drawImage(img, screenX, railY1, screenX + blockSize / 2, railY1 + railH,
                            0, 0, img.getWidth(), img.getHeight(), null);
                    g.drawImage(img, screenX, railY2, screenX + blockSize / 2, railY2 + railH,
                            0, 0, img.getWidth(), img.getHeight(), null);
                }
                if (right) {
                    g.drawImage(img, screenX + blockSize / 2, railY1,
                            screenX + blockSize, railY1 + railH,
                            0, 0, img.getWidth(), img.getHeight(), null);
                    g.drawImage(img, screenX + blockSize / 2, railY2,
                            screenX + blockSize, railY2 + railH,
                            0, 0, img.getWidth(), img.getHeight(), null);
                }

                g.drawImage(img, postX, screenY, postW, blockSize, null);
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

        //龙蛋不是完整方块：只画蛋形贴图，不铺满整格，也不画整格阴影/边框
        if (blockType == GameMap.DRAGON_EGG) {
            BufferedImage[] eggs = Textures.BLOCK_IMAGES.get(GameMap.DRAGON_EGG);
            if (eggs != null && eggs[layer] != null) {
                g.drawImage(eggs[layer], screenX, screenY, blockSize, blockSize, null);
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

        //刷怪笼：先画里面的烈焰人和小火星，后面的笼子贴图照常盖上去
        if (blockType == GameMap.SPAWNER) {
            drawSpawnerInner(g, screenX, screenY, x, y, layer);
        }

        //火：用火焰帧贴图铺满这一格，一直跳动画
        if (blockType == GameMap.FIRE || blockType == GameMap.SOUL_FIRE) {
            BufferedImage[] frames = blockType == GameMap.SOUL_FIRE
                    ? Textures.SOUL_FIRE_FRAMES_A : Textures.FIRE_FRAMES_A;

            if (frames != null && frames.length > 0) {
                int frame = (int) ((System.currentTimeMillis() / 90) % frames.length);
                g.drawImage(frames[frame], screenX, screenY, blockSize, blockSize, null);
            }
            return;
        }

        //下界传送门：紫色动画，整格铺满
        if (blockType == GameMap.NETHER_PORTAL) {
            BufferedImage[] frames = Textures.NETHER_PORTAL_FRAMES;

            if (frames != null && frames.length > 0) {
                int frame = (int) ((System.currentTimeMillis() / 50) % frames.length);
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
        ChestState chestState = null;
        boolean leftHalf = false;
        boolean rightHalf = false;
        BufferedImage bedHeadOverride = null;
        BufferedImage bedFootOverride = null;

        //床的方向只在放下时记录一次；这里按记录的方向选外侧床腿，别把两截床接成一条
        PlacementPreview.Cell previewBed = previewAt(x, y, layer);
        int bedDx = previewBed != null ? previewBed.bedPartnerDx : map.getBedPartnerDx(x, y, layer);
        if (bedDx == 0) {
            if (blockType == GameMap.RED_BED_HEAD) {
                if (map.getBlock(x + 1, y, layer) == GameMap.RED_BED) bedDx = 1;
                else if (map.getBlock(x - 1, y, layer) == GameMap.RED_BED) bedDx = -1;
            } else if (blockType == GameMap.RED_BED) {
                if (map.getBlock(x - 1, y, layer) == GameMap.RED_BED_HEAD) bedDx = -1;
                else if (map.getBlock(x + 1, y, layer) == GameMap.RED_BED_HEAD) bedDx = 1;
            }
        }

        if (blockType == GameMap.RED_BED_HEAD && bedDx > 0) {
            bedHeadOverride = Textures.RED_BED_HEAD_WEST;
        } else if (blockType == GameMap.RED_BED && bedDx < 0) {
            bedFootOverride = Textures.RED_BED_FOOT_WEST;
        }

        //箱子分单箱/大箱子左半/大箱子右半，箱体和锁扣分开画
        if (blockType == GameMap.CHEST) {
            chestState = chestStateAt(x, y, layer);
            imgs = Textures.CHEST_BODY_IMAGES != null
                    ? Textures.CHEST_BODY_IMAGES : Textures.BLOCK_IMAGES.get(blockType);

            if (chestState != null && chestState.hasPartner()
                    && chestState.partnerLayer == layer && chestState.partnerY == y
                    && map.getBlock(chestState.partnerX, chestState.partnerY, layer) == GameMap.CHEST) {
                if (chestState.partnerX < x) {
                    imgs = Textures.CHEST_RIGHT_IMAGES;
                    rightHalf = true;
                } else {
                    imgs = Textures.CHEST_LEFT_IMAGES;
                    leftHalf = true;
                }
            }

            if (imgs == null) imgs = Textures.BLOCK_IMAGES.get(blockType);
        } else if (blockType == GameMap.FURNACE && map.isFurnaceLit(x, y)
                && Textures.FURNACE_LIT_IMAGES != null) {
            //正在烧的熔炉换发光的正面
            imgs = Textures.FURNACE_LIT_IMAGES;
        }

        if (imgs != null && imgs[imgLayer] != null) {
            if (blockType == GameMap.CHEST && chestState != null && chestState.lidOpen > 0.001f) {
                int lift = drawOpenChest(g, imgs[imgLayer], screenX, screenY,
                        chestState.lidOpen, leftHalf, rightHalf);
                drawChestLatch(g, screenX, screenY, lift, leftHalf, rightHalf);
            } else {
                BufferedImage blockImg = bedHeadOverride != null ? bedHeadOverride
                        : (bedFootOverride != null ? bedFootOverride : imgs[imgLayer]);

                if (blockType == GameMap.LEAVES || blockType == GameMap.BIRCH_LEAVES) {
                    //叶子每格换个朝向，不然整片一模一样
                    Textures.drawLeafTile(g, blockImg, screenX, screenY, blockSize, x, y);
                } else if (blockImg.getWidth() == blockSize) {
                    //贴图已经缩到格子大小，直接 1:1 贴，省掉每帧缩放
                    g.drawImage(blockImg, screenX, screenY, null);
                } else {
                    g.drawImage(blockImg, screenX, screenY, blockSize, blockSize, null);
                }

                if (blockType == GameMap.CHEST) {
                    drawChestLatch(g, screenX, screenY, 0, leftHalf, rightHalf);
                }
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

        drawLayerHighlight(g, screenX, screenY, layer, blockType, frontLayer);
    }

    //调试模式下的层级高亮描边；自定义渲染的分支也要调用它
    private void drawLayerHighlight(Graphics g, int screenX, int screenY,
                                    int layer, int blockType, boolean frontLayer) {
        if (!frontLayer) return;

        //床的上半截本来就是透明的，再画格子边就会像床旁边飘着一个淡框
        if (blockType == GameMap.RED_BED || blockType == GameMap.RED_BED_HEAD
                || blockType == GameMap.IRON_BARS || blockType == GameMap.END_CRYSTAL) return;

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

    private long chestKey(int x, int y, int layer) {
        return ((long) x << 32) | ((long) (y & 0xFFFF) << 8) | (layer & 0xFF);
    }

    private ChestState chestStateAt(int x, int y, int layer) {
        if (chestStates == null) return null;
        return chestStates.get(chestKey(x, y, layer));
    }

    //掀盖：下半截留在原地，上半截往上提，中间露出的黑洞当箱子内部
    //刷怪笼内部：烈焰人小图在笼子后面转，旁边飘几颗橙红黄的小火星
    private void drawSpawnerInner(Graphics g, int screenX, int screenY,
                                  int x, int y, int layer) {
        int centerX = screenX + blockSize / 2;
        int centerY = screenY + blockSize / 2;

        if (Textures.MOB_BLAZE_HEAD != null) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            int size = Math.max(6, blockSize * 2 / 3);
            double angle = (System.currentTimeMillis() / 1000.0) * 1.4;
            g2.rotate(angle, centerX, centerY);
            g2.drawImage(Textures.MOB_BLAZE_HEAD,
                    centerX - size / 2, centerY - size / 2, size, size, null);
            g2.dispose();
        }

        java.awt.Color[] colors = {
                new java.awt.Color(255, 205, 65),
                new java.awt.Color(255, 130, 35),
                new java.awt.Color(225, 55, 20)
        };
        long now = System.currentTimeMillis();

        for (int i = 0; i < 4; i++) {
            long seed = ((long) x * 73856093)
                    ^ ((long) y * 19349663)
                    ^ ((long) layer * 83492791)
                    ^ ((long) i * 0x9E3779B9L);
            double fx = (seed & 0xffff) / 65535.0;
            double fy = ((seed >>> 16) & 0xffff) / 65535.0;
            double phase = ((now / 1000.0) * (0.35 + i * 0.07) + fy) % 1.0;

            int px = screenX + (int) (blockSize * (0.28 + fx * 0.44));
            int py = screenY + (int) (blockSize * (0.68 - phase * 0.32));
            int size = Math.max(1, blockSize / 16);
            int alpha = (int) (210 * (1.0 - phase));
            java.awt.Color c = colors[(int) ((i + now / 180) % colors.length)];

            g.setColor(new java.awt.Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
            g.fillRect(px, py, size, size);
        }
    }

    private int drawOpenChest(Graphics g, BufferedImage img, int screenX, int screenY,
                              float open, boolean leftHalf, boolean rightHalf) {
        //原版箱盖接缝在 5/16 处
        int split = blockSize * 5 / 16;
        int splitSrc = img.getHeight() * 5 / 16;

        int lift = (int) Math.round(blockSize * 0.45f * open);

        //下半截
        g.drawImage(img,
                screenX, screenY + split, screenX + blockSize, screenY + blockSize,
                0, splitSrc, img.getWidth(), img.getHeight(), null);

        //露出来的箱内阴影；大箱子靠接缝的一侧不缩，两块阴影能接上
        int insetLeft = rightHalf ? 0 : 1;
        int insetRight = leftHalf ? 0 : 1;
        g.setColor(new Color(30, 18, 8));
        g.fillRect(screenX + insetLeft, screenY + split - lift,
                blockSize - insetLeft - insetRight, lift);

        //上半截盖子
        g.drawImage(img,
                screenX, screenY - lift, screenX + blockSize, screenY + split - lift,
                0, 0, img.getWidth(), splitSrc, null);

        return lift;
    }

    //锁扣单独画，整块跟着盖子走；大箱子只在大箱子接缝正中画一个
    private void drawChestLatch(Graphics g, int screenX, int screenY, int lift,
                                boolean leftHalf, boolean rightHalf) {
        if (Textures.CHEST_LATCH_IMAGE == null) return;

        int x = screenX;
        if (leftHalf) x += blockSize / 2;
        else if (rightHalf) x -= blockSize / 2;

        g.drawImage(Textures.CHEST_LATCH_IMAGE,
                x, screenY - lift, blockSize, blockSize, null);
    }

    private void drawDoor(Graphics g, int x, int y, int layer, int blockType,
                          int screenX, int screenY) {
        PlacementPreview.Cell pv = previewAt(x, y, layer);
        boolean top = y < (pv != null ? pv.doorBaseY : map.doorBaseY(x, y, layer));
        BufferedImage img = blockType == GameMap.OAK_DOOR
                ? (top ? Textures.OAK_DOOR_TOP : Textures.OAK_DOOR_BOTTOM)
                : (top ? Textures.IRON_DOOR_TOP : Textures.IRON_DOOR_BOTTOM);
        if (img == null) return;

        boolean open = pv != null ? pv.doorOpen : map.isDoorOpen(x, y, layer);
        if (open) {
            g.drawImage(img, screenX, screenY, blockSize, blockSize, null);
            return;
        }

        //关着时看门轴那一侧的侧面，不再把整张门面压扁；打开时整张门面朝外
        int w = Math.max(2, blockSize * 3 / 16);
        boolean facingLeft = pv != null ? pv.doorFacingLeft : map.isDoorFacingLeft(x, y, layer);
        int dx = facingLeft ? screenX : screenX + blockSize - w;
        int sx = facingLeft ? 0 : blockSize - w;
        g.drawImage(img, dx, screenY, dx + w, screenY + blockSize,
                sx, 0, sx + w, blockSize, null);
    }

    private void drawPressurePlate(Graphics g, int x, int y, int layer, int blockType,
                                   int screenX, int screenY) {
        BufferedImage[] arr = Textures.BLOCK_IMAGES.get(blockType);
        if (arr == null || arr[layer] == null) return;
        double w = blockSize * 14.0 / 16.0;
        PlacementPreview.Cell pv = previewAt(x, y, layer);
        boolean down = pv != null ? pv.plateDown : map.isPlateDown(x, y, layer);
        double h = (down ? 0.5 : 1.0) * blockSize / 16.0;
        double left = screenX + blockSize / 16.0;
        double top = screenY + blockSize - h;
        drawTextureRect(g, arr[layer], left, top, left + w, top + h);
    }

    private void drawButton(Graphics g, int x, int y, int layer, int blockType,
                            int screenX, int screenY) {
        BufferedImage[] arr = Textures.BLOCK_IMAGES.get(blockType);
        if (arr == null || arr[layer] == null) return;
        BufferedImage img = arr[layer];
        PlacementPreview.Cell pv = previewAt(x, y, layer);
        boolean pressed = pv != null ? pv.buttonDown : map.isButtonDown(x, y, layer);
        int orientation = pv != null ? pv.orientation : map.componentOrientation(x, y, layer);

        if (orientation == GameMap.REDSTONE_LEFT) {
            int w = Math.max(1, Math.round(blockSize * (pressed ? 1 : 2) / 16.0f));
            int h = Math.max(2, Math.round(blockSize * 6 / 16.0f));
            int top = screenY + (blockSize - h) / 2;
            drawImageRect(g, img, screenX, top, screenX + w, top + h);
        } else if (orientation == GameMap.REDSTONE_RIGHT) {
            int w = Math.max(1, Math.round(blockSize * (pressed ? 1 : 2) / 16.0f));
            int h = Math.max(2, Math.round(blockSize * 6 / 16.0f));
            int top = screenY + (blockSize - h) / 2;
            drawImageRect(g, img, screenX + blockSize - w, top, screenX + blockSize, top + h);
        } else if (orientation == GameMap.REDSTONE_BACK) {
            int w = Math.max(2, Math.round(blockSize * (pressed ? 5 : 6) / 16.0f));
            int h = w;
            int left = screenX + (blockSize - w) / 2;
            int top = screenY + (blockSize - h) / 2;
            drawImageRect(g, img, left, top, left + w, top + h);
        } else {
            int w = Math.max(2, Math.round(blockSize * 6 / 16.0f));
            int h = Math.max(1, Math.round(blockSize * (pressed ? 1 : 2) / 16.0f));
            int left = screenX + (blockSize - w) / 2;
            drawImageRect(g, img, left, screenY + blockSize - h,
                    left + w, screenY + blockSize);
        }
    }

    private void drawLever(Graphics g, int x, int y, int layer, int screenX, int screenY) {
        BufferedImage[] baseArr = Textures.BLOCK_IMAGES.get(GameMap.COBBLESTONE);
        if (baseArr == null || baseArr[layer] == null) return;
        BufferedImage base = baseArr[layer];
        PlacementPreview.Cell pv = previewAt(x, y, layer);
        int orientation = pv != null ? pv.orientation : map.componentOrientation(x, y, layer);
        boolean on = pv != null ? pv.leverOn : map.isLeverOn(x, y, layer);

        int baseW;
        int baseH;
        int baseX;
        int baseY;
        if (orientation == GameMap.REDSTONE_LEFT || orientation == GameMap.REDSTONE_RIGHT) {
            baseW = Math.max(2, Math.round(blockSize * 3 / 16.0f));
            baseH = Math.max(2, Math.round(blockSize * 6 / 16.0f));
            baseX = orientation == GameMap.REDSTONE_LEFT ? screenX : screenX + blockSize - baseW;
            baseY = screenY + (blockSize - baseH) / 2;
        } else {
            baseW = Math.max(2, Math.round(blockSize * 6 / 16.0f));
            baseH = Math.max(1, Math.round(blockSize * 3 / 16.0f));
            baseX = screenX + (blockSize - baseW) / 2;
            baseY = screenY + blockSize - baseH;
        }
        drawImageRect(g, base, baseX, baseY, baseX + baseW, baseY + baseH);

        BufferedImage stick = Textures.LEVER_STICK;
        if (stick == null) return;

        double pivotX = baseX + baseW / 2.0;
        double pivotY = baseY + baseH / 2.0;
        double angle = (on ? -0.65 : 0.65);
        //左墙：关在右上，拉下在右下；右墙反过来
        if (orientation == GameMap.REDSTONE_LEFT) {
            angle = on ? Math.PI - 0.75 : 0.75;
        } else if (orientation == GameMap.REDSTONE_RIGHT) {
            angle = on ? -(Math.PI - 0.75) : -0.75;
        }
        //只有地面和背面时杆子从底座向上伸
        if (orientation == GameMap.REDSTONE_DOWN || orientation == GameMap.REDSTONE_BACK) {
            pivotY = baseY;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(pivotX, pivotY);
        g2.rotate(angle);
        g2.drawImage(stick, -blockSize / 2, -blockSize, blockSize, blockSize, null);
        g2.dispose();
    }

    private void drawImageRect(Graphics g, BufferedImage img,
                               double x1, double y1, double x2, double y2) {
        drawTextureRect(g, img, x1, y1, x2, y2);
    }

    private void drawTextureRect(Graphics g, BufferedImage img,
                                 double x1, double y1, double x2, double y2) {
        if (img == null || x2 <= x1 || y2 <= y1) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x1, y1);
        g2.scale((x2 - x1) / img.getWidth(), (y2 - y1) / img.getHeight());
        g2.drawImage(img, 0, 0, null);
        g2.dispose();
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
        int shade = BASE[layer] + depthShade;

        if (map.isEnd()) {
            //和原版末地一样，环境光 0.25 兜底；方块光越强，这层压暗越淡
            double level = light / 15.0;
            double blockBrightness = level / (4.0 - 3.0 * level);
            double keep = GameMap.END_AMBIENT_LIGHT
                    + (1.0 - GameMap.END_AMBIENT_LIGHT) * blockBrightness;
            shade += (int) Math.round((1.0 - keep) * 255.0);
        }

        return Math.min(225, shade);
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
