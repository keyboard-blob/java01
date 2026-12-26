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

    //大箱子的左右两半，分别对齐两格的接缝
    public static BufferedImage[] CHEST_LEFT_IMAGES;
    public static BufferedImage[] CHEST_RIGHT_IMAGES;

    //箱体不带锁扣的贴图，锁扣在渲染时单独画，掀盖时才能整块跟着盖子走
    public static BufferedImage[] CHEST_BODY_IMAGES;
    public static BufferedImage CHEST_LATCH_IMAGE;

    //正在烧的熔炉正面
    public static BufferedImage[] FURNACE_LIT_IMAGES;

    //活板门：关着画侧面薄条，打开画完整顶面
    public static BufferedImage OAK_TRAPDOOR_TOP;
    public static BufferedImage OAK_TRAPDOOR_SIDE;
    public static BufferedImage BIRCH_TRAPDOOR_TOP;
    public static BufferedImage BIRCH_TRAPDOOR_SIDE;
    public static BufferedImage IRON_TRAPDOOR_TOP;
    public static BufferedImage IRON_TRAPDOOR_SIDE;

    private static BufferedImage OAK_TRAPDOOR_SHEET;
    private static BufferedImage BIRCH_TRAPDOOR_SHEET;
    private static BufferedImage IRON_TRAPDOOR_SHEET;

    //梯子、门和红石元件的原版贴图
    public static BufferedImage OAK_DOOR_TOP;
    public static BufferedImage OAK_DOOR_BOTTOM;
    public static BufferedImage IRON_DOOR_TOP;
    public static BufferedImage IRON_DOOR_BOTTOM;
    public static BufferedImage LEVER_STICK;
    private static BufferedImage OAK_DOOR_TOP_SHEET;
    private static BufferedImage OAK_DOOR_BOTTOM_SHEET;
    private static BufferedImage IRON_DOOR_TOP_SHEET;
    private static BufferedImage IRON_DOOR_BOTTOM_SHEET;
    private static BufferedImage LADDER_SHEET;
    private static BufferedImage LEVER_SHEET;

    //下界传送门的紫色动画帧
    public static BufferedImage[] NETHER_PORTAL_FRAMES;
    //铺满屏幕时用的不透明版本，避免原贴图自带半透明边缘
    public static BufferedImage[] NETHER_PORTAL_OPAQUE_FRAMES;

    //工具和材料的图标，快捷栏里画这些
    public static final Map<Integer, BufferedImage> ITEM_IMAGES = new HashMap<>();

    //拉弓的三帧：刚搭箭、拉一半、拉满
    public static BufferedImage[] BOW_PULL = new BufferedImage[3];

    //弩蓄力的三帧，和上膛（存好箭）以后的贴图
    public static BufferedImage[] CROSSBOW_PULL = new BufferedImage[3];
    public static BufferedImage CROSSBOW_LOADED;

    //岩浆的两套动画帧，流动的和静止的
    public static BufferedImage[] LAVA_STILL_FRAMES;
    public static BufferedImage[] LAVA_FLOW_FRAMES;

    //切帧之前的整条动图
    private static BufferedImage LAVA_STILL_SHEET;
    private static BufferedImage LAVA_FLOW_SHEET;

    //小麦八个生长阶段，胡萝卜和马铃薯各四张贴图
    public static final BufferedImage[] WHEAT_STAGES = new BufferedImage[8];
    public static final BufferedImage[] CARROT_STAGES = new BufferedImage[4];
    public static final BufferedImage[] POTATO_STAGES = new BufferedImage[4];

    //草和蕨的贴图是灰度的，原版靠群系染色
    private static final Color PLANT_COLOR = new Color(160, 205, 125);

    //高草和高蕨分上下两截，上面那截单独存
    public static BufferedImage TALL_GRASS_TOP;
    public static BufferedImage LARGE_FERN_TOP;

    //原版实体皮肤
    public static BufferedImage MOB_COW;
    public static BufferedImage MOB_SHEEP;
    public static BufferedImage MOB_SHEEP_WOOL;
    public static BufferedImage MOB_PIG;
    public static BufferedImage MOB_CHICKEN;

    //刷怪笼里面的烈焰人正面，没有侧身贴图就用正面转
    public static BufferedImage MOB_BLAZE_HEAD;

    //攻击冷却用的剑标：正常一把、压黑一把
    public static BufferedImage ATTACK_SWORD;
    public static BufferedImage ATTACK_SWORD_DARK;

    //火焰动画，两条贴图各 32 帧
    public static final BufferedImage[] FIRE = new BufferedImage[2];

    public static BufferedImage[] FIRE_FRAMES_A;
    public static BufferedImage[] FIRE_FRAMES_B;

    private static BufferedImage FIRE_SHEET_A;
    private static BufferedImage FIRE_SHEET_B;

    //灵魂火动画，同样是两条贴图
    public static BufferedImage[] SOUL_FIRE_FRAMES_A;
    public static BufferedImage[] SOUL_FIRE_FRAMES_B;

    private static BufferedImage SOUL_FIRE_SHEET_A;
    private static BufferedImage SOUL_FIRE_SHEET_B;

    //16×512 的传送门动画条
    private static BufferedImage NETHER_PORTAL_SHEET;

    //状态栏图标：心、鸡腿、护甲，空的当底
    public static BufferedImage heartIcon;
    public static BufferedImage heartEmptyIcon;
    public static BufferedImage heartFlashIcon;
    public static BufferedImage foodIcon;
    public static BufferedImage foodHalfIcon;
    public static BufferedImage foodEmptyIcon;
    public static BufferedImage foodFlashIcon;
    public static BufferedImage foodHalfFlashIcon;
    public static BufferedImage foodEmptyFlashIcon;
    public static BufferedImage foodHungerIcon;
    public static BufferedImage foodHungerHalfIcon;
    public static BufferedImage foodHungerEmptyIcon;
    public static BufferedImage foodHungerFlashIcon;
    public static BufferedImage foodHungerHalfFlashIcon;
    public static BufferedImage foodHungerEmptyFlashIcon;

    //状态效果图标
    public static BufferedImage HUNGER_EFFECT_ICON;
    public static BufferedImage FIRE_RESISTANCE_ICON;
    public static BufferedImage RED_BED_HEAD_WEST;
    public static BufferedImage RED_BED_FOOT_WEST;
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

    //最外边那层比基础亮度再稍微亮一点
    private static final double OUTER_BRIGHTEN = 1.08;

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

        OAK_TRAPDOOR_SHEET = loadImage("res/blocks/oak_trapdoor.png");
        BIRCH_TRAPDOOR_SHEET = loadImage("res/blocks/birch_trapdoor.png");
        IRON_TRAPDOOR_SHEET = loadImage("res/blocks/iron_trapdoor.png");
        BLOCK_IMAGES.put(GameMap.OAK_TRAPDOOR, layerImages(OAK_TRAPDOOR_SHEET));
        BLOCK_IMAGES.put(GameMap.BIRCH_TRAPDOOR, layerImages(BIRCH_TRAPDOOR_SHEET));
        BLOCK_IMAGES.put(GameMap.IRON_TRAPDOOR, layerImages(IRON_TRAPDOOR_SHEET));
        ITEM_IMAGES.put(GameMap.OAK_TRAPDOOR, OAK_TRAPDOOR_SHEET);
        ITEM_IMAGES.put(GameMap.BIRCH_TRAPDOOR, BIRCH_TRAPDOOR_SHEET);
        ITEM_IMAGES.put(GameMap.IRON_TRAPDOOR, IRON_TRAPDOOR_SHEET);
        ITEM_IMAGES.put(GameMap.NETHER_BRICK_STAIRS, loadImage("res/items/nether_brick_stairs.png"));
        ITEM_IMAGES.put(GameMap.OAK_STAIRS, loadImage("res/items/oak_stairs.png"));
        ITEM_IMAGES.put(GameMap.BIRCH_STAIRS, loadImage("res/items/birch_stairs.png"));
        ITEM_IMAGES.put(GameMap.COBBLESTONE_STAIRS, loadImage("res/items/cobblestone_stairs.png"));
        ITEM_IMAGES.put(GameMap.DEEPSLATE_STAIRS, loadImage("res/items/deepslate_stairs.png"));
        BufferedImage oakSlabIcon = loadImage("res/items/oak_slab.png");
        BufferedImage birchSlabIcon = loadImage("res/items/birch_slab.png");
        BufferedImage cobbleSlabIcon = loadImage("res/items/cobblestone_slab.png");
        BufferedImage deepSlabIcon = loadImage("res/items/deepslate_slab.png");
        BufferedImage netherSlabIcon = loadImage("res/items/nether_brick_slab.png");
        ITEM_IMAGES.put(GameMap.OAK_SLAB, oakSlabIcon);
        ITEM_IMAGES.put(GameMap.BIRCH_SLAB, birchSlabIcon);
        ITEM_IMAGES.put(GameMap.COBBLESTONE_SLAB, cobbleSlabIcon);
        ITEM_IMAGES.put(GameMap.DEEPSLATE_SLAB, deepSlabIcon);
        ITEM_IMAGES.put(GameMap.NETHER_BRICK_SLAB, netherSlabIcon);
        ITEM_IMAGES.put(GameMap.END_STONE, loadImage("res/blocks/end_stone.png"));
        ITEM_IMAGES.put(GameMap.IRON_BARS, loadImage("res/items/iron_bars.png"));
        ITEM_IMAGES.put(GameMap.END_CRYSTAL, loadImage("res/items/end_crystal.png"));
        ITEM_IMAGES.put(GameMap.NETHER_BRICK_FENCE, loadImage("res/items/nether_brick_fence.png"));
        ITEM_IMAGES.put(GameMap.OAK_FENCE, loadImage("res/items/oak_fence.png"));
        ITEM_IMAGES.put(GameMap.BIRCH_FENCE, loadImage("res/items/birch_fence.png"));
        ITEM_IMAGES.put(GameMap.COBBLESTONE_WALL, loadImage("res/items/cobblestone_wall.png"));
        ITEM_IMAGES.put(GameMap.GLASS, loadImage("res/items/glass.png"));
        ITEM_IMAGES.put(GameMap.WHITE_CARPET, loadImage("res/items/white_carpet.png"));

        //门、梯子、按钮、压力板、拉杆
        OAK_DOOR_TOP_SHEET = loadImage("res/blocks/oak_door_top.png");
        OAK_DOOR_BOTTOM_SHEET = loadImage("res/blocks/oak_door_bottom.png");
        IRON_DOOR_TOP_SHEET = loadImage("res/blocks/iron_door_top.png");
        IRON_DOOR_BOTTOM_SHEET = loadImage("res/blocks/iron_door_bottom.png");
        LADDER_SHEET = loadImage("res/blocks/ladder.png");
        LEVER_SHEET = loadImage("res/blocks/lever.png");
        BufferedImage oakDoorIcon = loadImage("res/items/oak_door.png");
        BufferedImage ironDoorIcon = loadImage("res/items/iron_door.png");
        BLOCK_IMAGES.put(GameMap.LADDER, layerImages(LADDER_SHEET));
        BLOCK_IMAGES.put(GameMap.OAK_DOOR, layerImages(oakDoorIcon));
        BLOCK_IMAGES.put(GameMap.IRON_DOOR, layerImages(ironDoorIcon));
        BLOCK_IMAGES.put(GameMap.OAK_BUTTON, layerImages(loadImage("res/blocks/oak_planks.png")));
        BLOCK_IMAGES.put(GameMap.STONE_BUTTON, layerImages(loadImage("res/blocks/stone.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.LEVER, layerImages(LEVER_SHEET));
        BLOCK_IMAGES.put(GameMap.OAK_PRESSURE_PLATE, layerImages(loadImage("res/blocks/oak_planks.png")));
        BLOCK_IMAGES.put(GameMap.STONE_PRESSURE_PLATE, layerImages(loadImage("res/blocks/stone.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.IRON_PRESSURE_PLATE, layerImages(loadImage("res/blocks/iron_block.png")));
        BLOCK_IMAGES.put(GameMap.GOLD_PRESSURE_PLATE, layerImages(loadImage("res/blocks/gold_block.png")));
        ITEM_IMAGES.put(GameMap.LADDER, loadImage("res/items/ladder.png"));
        ITEM_IMAGES.put(GameMap.OAK_DOOR, oakDoorIcon);
        ITEM_IMAGES.put(GameMap.IRON_DOOR, ironDoorIcon);
        ITEM_IMAGES.put(GameMap.OAK_BUTTON, loadImage("res/items/oak_button.png"));
        ITEM_IMAGES.put(GameMap.STONE_BUTTON, loadImage("res/items/stone_button.png"));
        ITEM_IMAGES.put(GameMap.LEVER, loadImage("res/items/lever.png"));
        ITEM_IMAGES.put(GameMap.OAK_PRESSURE_PLATE, loadImage("res/items/oak_pressure_plate.png"));
        ITEM_IMAGES.put(GameMap.STONE_PRESSURE_PLATE, loadImage("res/items/stone_pressure_plate.png"));
        ITEM_IMAGES.put(GameMap.IRON_PRESSURE_PLATE, loadImage("res/items/iron_pressure_plate.png"));
        ITEM_IMAGES.put(GameMap.GOLD_PRESSURE_PLATE, loadImage("res/items/gold_pressure_plate.png"));
        BLOCK_IMAGES.put(GameMap.SAND, layerImages(loadImage("res/blocks/sand.png")));
        BLOCK_IMAGES.put(GameMap.GRAVEL, layerImages(loadImage("res/blocks/gravel.png")));

        //下界方块
        BLOCK_IMAGES.put(GameMap.SPAWNER, layerImages(loadImage("res/blocks/spawner.png")));
        BLOCK_IMAGES.put(GameMap.NETHERRACK, layerImages(loadImage("res/blocks/netherrack.png")));
        BLOCK_IMAGES.put(GameMap.BLACKSTONE, layerImages(loadImage("res/blocks/blackstone.png")));
        BLOCK_IMAGES.put(GameMap.GILDED_BLACKSTONE, layerImages(loadImage("res/blocks/gilded_blackstone.png")));
        BLOCK_IMAGES.put(GameMap.SOUL_SAND, layerImages(loadImage("res/blocks/soul_sand.png")));
        BLOCK_IMAGES.put(GameMap.SOUL_SOIL, layerImages(loadImage("res/blocks/soul_soil.png")));
        BLOCK_IMAGES.put(GameMap.NETHER_BRICKS, layerImages(loadImage("res/blocks/nether_bricks.png")));
        BLOCK_IMAGES.put(GameMap.NETHER_BRICK_STAIRS, layerImages(loadImage("res/blocks/nether_bricks.png")));
        BLOCK_IMAGES.put(GameMap.OAK_STAIRS, layerImages(loadImage("res/blocks/oak_planks.png")));
        BLOCK_IMAGES.put(GameMap.BIRCH_STAIRS, layerImages(loadImage("res/blocks/birch_planks.png")));
        BLOCK_IMAGES.put(GameMap.COBBLESTONE_STAIRS, layerImages(loadImage("res/blocks/cobblestone.png")));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_STAIRS,
                layerImages(loadImage("res/blocks/deepslate.png"), STONE_SHADES));
        BufferedImage[] oakSlabImg = layerImages(loadImage("res/blocks/oak_planks.png"));
        BufferedImage[] birchSlabImg = layerImages(loadImage("res/blocks/birch_planks.png"));
        BufferedImage[] cobbleSlabImg = layerImages(loadImage("res/blocks/cobblestone.png"));
        BufferedImage[] deepSlabImg = layerImages(loadImage("res/blocks/deepslate.png"), STONE_SHADES);
        BufferedImage[] netherSlabImg = layerImages(loadImage("res/blocks/nether_bricks.png"));
        BLOCK_IMAGES.put(GameMap.OAK_SLAB, oakSlabImg);
        BLOCK_IMAGES.put(GameMap.BIRCH_SLAB, birchSlabImg);
        BLOCK_IMAGES.put(GameMap.COBBLESTONE_SLAB, cobbleSlabImg);
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_SLAB, deepSlabImg);
        BLOCK_IMAGES.put(GameMap.NETHER_BRICK_SLAB, netherSlabImg);
        BLOCK_IMAGES.put(GameMap.END_STONE, layerImages(loadImage("res/blocks/end_stone.png")));
        BLOCK_IMAGES.put(GameMap.IRON_BARS, layerImages(loadImage("res/blocks/iron_bars.png")));
        BLOCK_IMAGES.put(GameMap.END_CRYSTAL, layerImages(loadImage("res/items/end_crystal.png")));
        BLOCK_IMAGES.put(GameMap.DRAGON_EGG, layerImages(loadImage("res/items/dragon_egg.png")));
        BLOCK_IMAGES.put(GameMap.NETHER_BRICK_FENCE, layerImages(loadImage("res/blocks/nether_bricks.png")));
        BLOCK_IMAGES.put(GameMap.OAK_FENCE, layerImages(loadImage("res/blocks/oak_planks.png")));
        BLOCK_IMAGES.put(GameMap.BIRCH_FENCE, layerImages(loadImage("res/blocks/birch_planks.png")));
        BLOCK_IMAGES.put(GameMap.COBBLESTONE_WALL, layerImages(loadImage("res/blocks/cobblestone.png")));
        BLOCK_IMAGES.put(GameMap.GLASS, layerImages(loadImage("res/blocks/glass.png")));
        BLOCK_IMAGES.put(GameMap.WHITE_CARPET, layerImages(loadImage("res/blocks/white_carpet.png")));
        BLOCK_IMAGES.put(GameMap.NETHER_QUARTZ_ORE, layerImages(loadImage("res/blocks/nether_quartz_ore.png")));
        BLOCK_IMAGES.put(GameMap.QUARTZ_BLOCK, layerImages(loadImage("res/blocks/quartz_block.png")));
        BLOCK_IMAGES.put(GameMap.GLOWSTONE, layerImages(loadImage("res/blocks/glowstone.png")));
        BLOCK_IMAGES.put(GameMap.NETHER_GOLD_ORE, layerImages(loadImage("res/blocks/nether_gold_ore.png")));
        BLOCK_IMAGES.put(GameMap.MAGMA_BLOCK, layerImages(loadImage("res/blocks/magma.png")));
        BLOCK_IMAGES.put(GameMap.BEDROCK, layerImages(loadImage("res/blocks/bedrock.png")));
        BLOCK_IMAGES.put(GameMap.CRYING_OBSIDIAN, layerImages(loadImage("res/blocks/crying_obsidian.png")));
        BLOCK_IMAGES.put(GameMap.DRIED_GHAST, layerImages(loadImage("res/blocks/dried_ghast.png")));
        BLOCK_IMAGES.put(GameMap.RED_BED, layerImages(loadImage("res/blocks/red_bed_foot.png")));
        BLOCK_IMAGES.put(GameMap.RED_BED_HEAD, layerImages(loadImage("res/blocks/red_bed_head.png")));
        BLOCK_IMAGES.put(GameMap.TNT, layerImages(loadImage("res/blocks/tnt_side.png")));
        //矿石和石头一样，第一层就压暗，看着像埋在石头里
        //煤炭矿的黑点太密，整张图比石头暗一截，提亮一点补回来
        BLOCK_IMAGES.put(GameMap.COAL_ORE, layerImages(brighten(loadImage("res/blocks/coal_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.COPPER_ORE, layerImages(brighten(loadImage("res/blocks/copper_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.IRON_ORE, layerImages(brighten(loadImage("res/blocks/iron_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.GOLD_ORE, layerImages(brighten(loadImage("res/blocks/gold_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DIAMOND_ORE, layerImages(brighten(loadImage("res/blocks/diamond_ore.png"), 1.5), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.FURNACE, layerImages(loadImage("res/blocks/furnace_front.png")));
        FURNACE_LIT_IMAGES = layerImages(loadImage("res/blocks/furnace_front_on.png"));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE, layerImages(loadImage("res/blocks/deepslate.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_COAL_ORE, layerImages(loadImage("res/blocks/deepslate_coal_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_COPPER_ORE, layerImages(loadImage("res/blocks/deepslate_copper_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_IRON_ORE, layerImages(loadImage("res/blocks/deepslate_iron_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_GOLD_ORE, layerImages(loadImage("res/blocks/deepslate_gold_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.DEEPSLATE_DIAMOND_ORE, layerImages(loadImage("res/blocks/deepslate_diamond_ore.png"), STONE_SHADES));
        BLOCK_IMAGES.put(GameMap.SNOW, layerImages(loadImage("res/blocks/snow.png")));
        BLOCK_IMAGES.put(GameMap.LAVA, layerImages(loadImage("res/blocks/lava_still.png")));

        //原版这两张是竖着排的动画条，先存原图，缩放的时候再切
        TALL_GRASS_TOP = tint(loadImage("res/blocks/tall_grass_top.png"), PLANT_COLOR);
        LARGE_FERN_TOP = tint(loadImage("res/blocks/large_fern_top.png"), PLANT_COLOR);

        LAVA_STILL_SHEET = loadImage("res/blocks/lava_still.png");
        LAVA_FLOW_SHEET = loadImage("res/blocks/lava_flow.png");

        BLOCK_IMAGES.put(GameMap.TORCH, layerImages(loadImage("res/blocks/torch.png")));
        BLOCK_IMAGES.put(GameMap.SAPLING_BLOCK, layerImages(loadImage("res/items/oak_sapling.png")));
        BLOCK_IMAGES.put(GameMap.BONE_BLOCK, layerImages(loadImage("res/blocks/bone_block_side.png")));
        BLOCK_IMAGES.put(GameMap.COBBLESTONE, layerImages(loadImage("res/blocks/cobblestone.png")));
        BLOCK_IMAGES.put(GameMap.OBSIDIAN, layerImages(loadImage("res/blocks/obsidian.png")));
        BLOCK_IMAGES.put(GameMap.BIRCH_WOOD, layerImages(loadImage("res/blocks/birch_log.png")));
        BLOCK_IMAGES.put(GameMap.BIRCH_LEAVES, layerImages(tint(loadImage("res/blocks/birch_leaves.png"), new Color(110, 160, 80))));
        BLOCK_IMAGES.put(GameMap.BIRCH_PLANKS, layerImages(loadImage("res/blocks/birch_planks.png")));
        BLOCK_IMAGES.put(GameMap.BIRCH_SAPLING_BLOCK, layerImages(loadImage("res/blocks/birch_sapling.png")));
        BLOCK_IMAGES.put(GameMap.FARMLAND, layerImages(loadImage("res/blocks/farmland_side_view.png")));
        BLOCK_IMAGES.put(GameMap.DIRT_PATH, layerImages(loadImage("res/blocks/dirt_path_side.png")));
        BLOCK_IMAGES.put(GameMap.FARMLAND_WET, layerImages(loadImage("res/blocks/farmland_wet_side.png")));
        BLOCK_IMAGES.put(GameMap.SHORT_GRASS, layerImages(tint(loadImage("res/blocks/short_grass.png"), PLANT_COLOR)));
        BLOCK_IMAGES.put(GameMap.TALL_GRASS, layerImages(tint(loadImage("res/blocks/tall_grass_bottom.png"), PLANT_COLOR)));
        BLOCK_IMAGES.put(GameMap.FERN, layerImages(tint(loadImage("res/blocks/fern.png"), PLANT_COLOR)));
        BLOCK_IMAGES.put(GameMap.LARGE_FERN, layerImages(tint(loadImage("res/blocks/large_fern_bottom.png"), PLANT_COLOR)));
        for (int i = 0; i < 8; i++) {
            WHEAT_STAGES[i] = brighten(loadImage("res/blocks/wheat_stage" + i + ".png"), 1.45);
        }
        for (int i = 0; i < 4; i++) {
            CARROT_STAGES[i] = brighten(loadImage("res/blocks/carrots_stage" + i + ".png"), 1.45);
            POTATO_STAGES[i] = brighten(loadImage("res/blocks/potatoes_stage" + i + ".png"), 1.45);
        }

        BLOCK_IMAGES.put(GameMap.DANDELION, layerImages(loadImage("res/blocks/dandelion.png")));
        BLOCK_IMAGES.put(GameMap.POPPY, layerImages(loadImage("res/blocks/poppy.png")));
        BLOCK_IMAGES.put(GameMap.BLUE_ORCHID, layerImages(loadImage("res/blocks/blue_orchid.png")));
        BLOCK_IMAGES.put(GameMap.ALLIUM, layerImages(loadImage("res/blocks/allium.png")));
        BLOCK_IMAGES.put(GameMap.AZURE_BLUET, layerImages(loadImage("res/blocks/azure_bluet.png")));
        BLOCK_IMAGES.put(GameMap.RED_TULIP, layerImages(loadImage("res/blocks/red_tulip.png")));
        BLOCK_IMAGES.put(GameMap.ORANGE_TULIP, layerImages(loadImage("res/blocks/orange_tulip.png")));
        BLOCK_IMAGES.put(GameMap.WHITE_TULIP, layerImages(loadImage("res/blocks/white_tulip.png")));
        BLOCK_IMAGES.put(GameMap.PINK_TULIP, layerImages(loadImage("res/blocks/pink_tulip.png")));
        BLOCK_IMAGES.put(GameMap.OXEYE_DAISY, layerImages(loadImage("res/blocks/oxeye_daisy.png")));
        BLOCK_IMAGES.put(GameMap.CORNFLOWER, layerImages(loadImage("res/blocks/cornflower.png")));
        BLOCK_IMAGES.put(GameMap.LILY_OF_THE_VALLEY, layerImages(loadImage("res/blocks/lily_of_the_valley.png")));
        //动物：身体、正面脸、腿都是预先切好的，交给 MobRenderer 自己读
        MOB_COW = loadImage("res/mobs/cow.png");
        MOB_SHEEP = loadImage("res/mobs/sheep.png");
        MOB_SHEEP_WOOL = loadImage("res/mobs/sheep_fur.png");
        MOB_PIG = loadImage("res/mobs/pig.png");
        MOB_CHICKEN = loadImage("res/mobs/chicken.png");
        MOB_BLAZE_HEAD = loadImage("res/mobs/blaze_head.png");

        MobRenderer.load();

        //攻击冷却的剑标目前是 drawAttackIndicator 用多边形现画的，
        //这两张图留着当备选素材，不是死代码
        ATTACK_SWORD = loadImage("res/items/iron_sword.png");
        if (ATTACK_SWORD != null) ATTACK_SWORD_DARK = darken(ATTACK_SWORD, 200);

        FIRE[0] = loadImage("res/blocks/fire_0.png");
        FIRE[1] = loadImage("res/blocks/fire_1.png");

        //16×512 的动画条，缩放阶段再切开
        FIRE_SHEET_A = FIRE[0];
        FIRE_SHEET_B = FIRE[1];

        SOUL_FIRE_SHEET_A = loadImage("res/blocks/soul_fire_0.png");
        SOUL_FIRE_SHEET_B = loadImage("res/blocks/soul_fire_1.png");

        NETHER_PORTAL_SHEET = loadImage("res/blocks/nether_portal.png");

        BLOCK_IMAGES.put(GameMap.WATER, layerImages(translucent(
                tint(loadImage("res/blocks/water_still.png"), new Color(70, 130, 220)), 0.72f)));

        BLOCK_IMAGES.put(GameMap.CRAFTING_TABLE, layerImages(loadImage("res/blocks/crafting_table_front.png")));
        BLOCK_IMAGES.put(GameMap.CHEST, layerImages(loadImage("res/blocks/chest.png")));
        CHEST_BODY_IMAGES = layerImages(loadImage("res/blocks/chest_body.png"));
        CHEST_LEFT_IMAGES = layerImages(loadImage("res/blocks/chest_left.png"));
        CHEST_RIGHT_IMAGES = layerImages(loadImage("res/blocks/chest_right.png"));
        CHEST_LATCH_IMAGE = loadImage("res/blocks/chest_latch.png");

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
        ITEM_IMAGES.put(GameMap.BONE, loadImage("res/items/bone.png"));
        ITEM_IMAGES.put(GameMap.BIRCH_SAPLING, loadImage("res/blocks/birch_sapling.png"));
        ITEM_IMAGES.put(GameMap.wooden_hoe, loadImage("res/items/wooden_hoe.png"));
        ITEM_IMAGES.put(GameMap.stone_hoe, loadImage("res/items/stone_hoe.png"));
        ITEM_IMAGES.put(GameMap.copper_hoe, loadImage("res/items/copper_hoe.png"));
        ITEM_IMAGES.put(GameMap.iron_hoe, loadImage("res/items/iron_hoe.png"));
        ITEM_IMAGES.put(GameMap.gold_hoe, loadImage("res/items/gold_hoe.png"));
        ITEM_IMAGES.put(GameMap.diamond_hoe, loadImage("res/items/diamond_hoe.png"));
        ITEM_IMAGES.put(GameMap.WHEAT_SEEDS, loadImage("res/items/wheat_seeds.png"));
        ITEM_IMAGES.put(GameMap.WHEAT_ITEM, loadImage("res/items/wheat.png"));
        ITEM_IMAGES.put(GameMap.BREAD, loadImage("res/items/bread.png"));
        ITEM_IMAGES.put(GameMap.BEEF, loadImage("res/items/beef.png"));
        ITEM_IMAGES.put(GameMap.LEATHER, loadImage("res/items/leather.png"));
        ITEM_IMAGES.put(GameMap.PORKCHOP, loadImage("res/items/porkchop.png"));
        ITEM_IMAGES.put(GameMap.MUTTON, loadImage("res/items/mutton.png"));
        ITEM_IMAGES.put(GameMap.CHICKEN_MEAT, loadImage("res/items/chicken.png"));
        ITEM_IMAGES.put(GameMap.FEATHER, loadImage("res/items/feather.png"));
        ITEM_IMAGES.put(GameMap.WOOL, loadImage("res/items/white_wool.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_COW, loadImage("res/items/cow_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_SHEEP, loadImage("res/items/sheep_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_PIG, loadImage("res/items/pig_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_CHICKEN, loadImage("res/items/chicken_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_ZOMBIE, loadImage("res/items/zombie_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_SKELETON, loadImage("res/items/skeleton_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_CREEPER, loadImage("res/items/creeper_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_SPIDER, loadImage("res/items/spider_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_PIGLIN, loadImage("res/items/piglin_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_ENDERMAN, loadImage("res/items/enderman_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_WITHER_SKELETON, loadImage("res/items/wither_skeleton_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_SHULKER, loadImage("res/items/shulker_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_BLAZE, loadImage("res/items/blaze_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_GHAST, loadImage("res/items/ghast_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_WITHER, loadImage("res/items/wither_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_ENDER_DRAGON, loadImage("res/items/ender_dragon_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.SPAWN_ZOMBIFIED_PIGLIN, loadImage("res/items/zombified_piglin_spawn_egg.png"));
        ITEM_IMAGES.put(GameMap.BONE_MEAL, loadImage("res/items/bone_meal.png"));
        ITEM_IMAGES.put(GameMap.SHEARS, loadImage("res/items/shears.png"));
        ITEM_IMAGES.put(GameMap.BUCKET, loadImage("res/items/bucket.png"));
        ITEM_IMAGES.put(GameMap.SAPLING, loadImage("res/items/oak_sapling.png"));
        ITEM_IMAGES.put(GameMap.copper_helmet, loadImage("res/items/copper_helmet.png"));
        ITEM_IMAGES.put(GameMap.copper_chestplate, loadImage("res/items/copper_chestplate.png"));
        ITEM_IMAGES.put(GameMap.copper_leggings, loadImage("res/items/copper_leggings.png"));
        ITEM_IMAGES.put(GameMap.copper_boots, loadImage("res/items/copper_boots.png"));
        ITEM_IMAGES.put(GameMap.iron_helmet, loadImage("res/items/iron_helmet.png"));
        ITEM_IMAGES.put(GameMap.iron_chestplate, loadImage("res/items/iron_chestplate.png"));
        ITEM_IMAGES.put(GameMap.iron_leggings, loadImage("res/items/iron_leggings.png"));
        ITEM_IMAGES.put(GameMap.iron_boots, loadImage("res/items/iron_boots.png"));
        ITEM_IMAGES.put(GameMap.gold_helmet, loadImage("res/items/gold_helmet.png"));
        ITEM_IMAGES.put(GameMap.gold_chestplate, loadImage("res/items/gold_chestplate.png"));
        ITEM_IMAGES.put(GameMap.gold_leggings, loadImage("res/items/gold_leggings.png"));
        ITEM_IMAGES.put(GameMap.gold_boots, loadImage("res/items/gold_boots.png"));
        ITEM_IMAGES.put(GameMap.diamond_helmet, loadImage("res/items/diamond_helmet.png"));
        ITEM_IMAGES.put(GameMap.diamond_chestplate, loadImage("res/items/diamond_chestplate.png"));
        ITEM_IMAGES.put(GameMap.diamond_leggings, loadImage("res/items/diamond_leggings.png"));
        ITEM_IMAGES.put(GameMap.diamond_boots, loadImage("res/items/diamond_boots.png"));
        ITEM_IMAGES.put(GameMap.leather_helmet, loadImage("res/items/leather_helmet.png"));
        ITEM_IMAGES.put(GameMap.leather_chestplate, loadImage("res/items/leather_chestplate.png"));
        ITEM_IMAGES.put(GameMap.leather_leggings, loadImage("res/items/leather_leggings.png"));
        ITEM_IMAGES.put(GameMap.leather_boots, loadImage("res/items/leather_boots.png"));
        ITEM_IMAGES.put(GameMap.chainmail_helmet, loadImage("res/items/chainmail_helmet.png"));
        ITEM_IMAGES.put(GameMap.chainmail_chestplate, loadImage("res/items/chainmail_chestplate.png"));
        ITEM_IMAGES.put(GameMap.chainmail_leggings, loadImage("res/items/chainmail_leggings.png"));
        ITEM_IMAGES.put(GameMap.chainmail_boots, loadImage("res/items/chainmail_boots.png"));
        ITEM_IMAGES.put(GameMap.SHIELD, loadImage("res/items/shield.png"));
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

        //生物掉落物
        ITEM_IMAGES.put(GameMap.ROTTEN_FLESH, loadImage("res/items/rotten_flesh.png"));
        ITEM_IMAGES.put(GameMap.GOLD_NUGGET, loadImage("res/items/gold_nugget.png"));
        ITEM_IMAGES.put(GameMap.IRON_NUGGET, loadImage("res/items/iron_nugget.png"));
        ITEM_IMAGES.put(GameMap.COPPER_NUGGET, loadImage("res/items/copper_nugget.png"));
        ITEM_IMAGES.put(GameMap.NETHER_BRICK, loadImage("res/items/nether_brick.png"));
        ITEM_IMAGES.put(GameMap.QUARTZ, loadImage("res/items/quartz.png"));
        ITEM_IMAGES.put(GameMap.GLOWSTONE_DUST, loadImage("res/items/glowstone_dust.png"));
        ITEM_IMAGES.put(GameMap.STRING, loadImage("res/items/string.png"));
        ITEM_IMAGES.put(GameMap.SPIDER_EYE, loadImage("res/items/spider_eye.png"));
        ITEM_IMAGES.put(GameMap.GUNPOWDER, loadImage("res/items/gunpowder.png"));
        ITEM_IMAGES.put(GameMap.ARROW, loadImage("res/items/arrow.png"));
        ITEM_IMAGES.put(GameMap.ENDER_PEARL, loadImage("res/items/ender_pearl.png"));
        ITEM_IMAGES.put(GameMap.BLAZE_ROD, loadImage("res/items/blaze_rod.png"));
        ITEM_IMAGES.put(GameMap.GHAST_TEAR, loadImage("res/items/ghast_tear.png"));
        ITEM_IMAGES.put(GameMap.SHULKER_SHELL, loadImage("res/items/shulker_shell.png"));
        ITEM_IMAGES.put(GameMap.NETHER_STAR, loadImage("res/items/nether_star.png"));
        ITEM_IMAGES.put(GameMap.WITHER_SKULL, loadImage("res/items/wither_skeleton_skull.png"));
        ITEM_IMAGES.put(GameMap.DRAGON_EGG, loadImage("res/items/dragon_egg.png"));
        ITEM_IMAGES.put(GameMap.CARROT, loadImage("res/items/carrot.png"));
        ITEM_IMAGES.put(GameMap.POTATO, loadImage("res/items/potato.png"));
        ITEM_IMAGES.put(GameMap.POISONOUS_POTATO, loadImage("res/items/poisonous_potato.png"));
        ITEM_IMAGES.put(GameMap.BOW, loadImage("res/items/bow.png"));
        ITEM_IMAGES.put(GameMap.CROSSBOW, loadImage("res/items/crossbow_standby.png"));
        ITEM_IMAGES.put(GameMap.FLINT_AND_STEEL, loadImage("res/items/flint_and_steel.png"));
        ITEM_IMAGES.put(GameMap.FLINT, loadImage("res/items/flint.png"));
        ITEM_IMAGES.put(GameMap.COOKED_BEEF, loadImage("res/items/cooked_beef.png"));
        ITEM_IMAGES.put(GameMap.COOKED_PORKCHOP, loadImage("res/items/cooked_porkchop.png"));
        ITEM_IMAGES.put(GameMap.COOKED_MUTTON, loadImage("res/items/cooked_mutton.png"));
        ITEM_IMAGES.put(GameMap.COOKED_CHICKEN, loadImage("res/items/cooked_chicken.png"));
        ITEM_IMAGES.put(GameMap.WATER_BUCKET, loadImage("res/items/water_bucket.png"));
        ITEM_IMAGES.put(GameMap.LAVA_BUCKET, loadImage("res/items/lava_bucket.png"));
        ITEM_IMAGES.put(GameMap.FIRE_CHARGE, loadImage("res/items/fire_charge.png"));
        ITEM_IMAGES.put(GameMap.SPECTRAL_ARROW, loadImage("res/items/spectral_arrow.png"));
        ITEM_IMAGES.put(GameMap.WATER_BOTTLE, loadImage("res/items/water_bottle.png"));
        ITEM_IMAGES.put(GameMap.POTION_FIRE_RESISTANCE, loadImage("res/items/potion_fire_resistance.png"));
        ITEM_IMAGES.put(GameMap.SPLASH_POTION_FIRE_RESISTANCE,
                loadImage("res/items/splash_potion_fire_resistance.png"));
        ITEM_IMAGES.put(GameMap.ENCHANTED_BOOK, loadImage("res/items/enchanted_book.png"));
        ITEM_IMAGES.put(GameMap.GLASS_BOTTLE, loadImage("res/items/glass_bottle.png"));
        ITEM_IMAGES.put(GameMap.DRAGON_BREATH, loadImage("res/items/dragon_breath.png"));
        ITEM_IMAGES.put(GameMap.DRAGON_DEATH_PREVIEW, loadImage("res/items/dragon_death_preview.png"));
        ITEM_IMAGES.put(GameMap.BLAZE_POWDER, loadImage("res/items/blaze_powder.png"));
        ITEM_IMAGES.put(GameMap.ENDER_EYE, loadImage("res/items/ender_eye.png"));
        ITEM_IMAGES.put(GameMap.RED_BED, loadImage("res/items/red_bed.png"));
        ITEM_IMAGES.put(GameMap.TNT, loadImage("res/items/tnt.png"));

        BOW_PULL[0] = loadImage("res/items/bow_pulling_0.png");
        BOW_PULL[1] = loadImage("res/items/bow_pulling_1.png");
        BOW_PULL[2] = loadImage("res/items/bow_pulling_2.png");

        CROSSBOW_PULL[0] = loadImage("res/items/crossbow_pulling_0.png");
        CROSSBOW_PULL[1] = loadImage("res/items/crossbow_pulling_1.png");
        CROSSBOW_PULL[2] = loadImage("res/items/crossbow_pulling_2.png");
        CROSSBOW_LOADED = loadImage("res/items/crossbow_arrow.png");

        heartIcon = loadImage("res/hud/heart_full.png");
        heartEmptyIcon = loadImage("res/hud/heart_container.png");
        heartFlashIcon = loadImage("res/hud/heart_full_blinking.png");
        foodIcon = loadImage("res/hud/food_full.png");
        foodHalfIcon = loadImage("res/hud/food_half.png");
        foodEmptyIcon = loadImage("res/hud/food_empty.png");
        foodFlashIcon = loadImage("res/hud/food_full_blinking.png");
        foodHalfFlashIcon = loadImage("res/hud/food_half_blinking.png");
        foodEmptyFlashIcon = loadImage("res/hud/food_empty_blinking.png");
        foodHungerIcon = loadImage("res/hud/food_full_hunger.png");
        foodHungerHalfIcon = loadImage("res/hud/food_half_hunger.png");
        foodHungerEmptyIcon = loadImage("res/hud/food_empty_hunger.png");
        foodHungerFlashIcon = loadImage("res/hud/food_full_hunger_blinking.png");
        foodHungerHalfFlashIcon = loadImage("res/hud/food_half_hunger_blinking.png");
        foodHungerEmptyFlashIcon = loadImage("res/hud/food_empty_hunger_blinking.png");
        HUNGER_EFFECT_ICON = loadImage("res/gui/hunger_effect.png");
        FIRE_RESISTANCE_ICON = loadImage("res/gui/fire_resistance.png");
        RED_BED_HEAD_WEST = loadImage("res/blocks/red_bed_head_west.png");
        RED_BED_FOOT_WEST = loadImage("res/blocks/red_bed_foot_west.png");

        foodRingThick = makeOutlined(foodIcon, 16, 3, Color.YELLOW);
        foodRingThin = makeOutlined(foodIcon, 16, 2, Color.YELLOW);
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

        //箱子贴图也跟普通方块一样按层压暗、缩放
        scaleLayers(CHEST_BODY_IMAGES, size);
        scaleLayers(CHEST_LEFT_IMAGES, size);
        scaleLayers(CHEST_RIGHT_IMAGES, size);
        if (CHEST_LATCH_IMAGE != null) CHEST_LATCH_IMAGE = scale(CHEST_LATCH_IMAGE, size);
        scaleLayers(FURNACE_LIT_IMAGES, size);

        //裂纹图也要缩放，画的时候才是 1:1
        for (int i = 0; i < breakStages.length; i++) {
            if (breakStages[i] != null) breakStages[i] = scale(breakStages[i], size);
        }

        //水面也是按格子缩放的；它画的时候按流体等级裁高度，不铺满整格
        BufferedImage[] water = BLOCK_IMAGES.get(GameMap.WATER);
        if (water != null) {
            BLOCK_IMAGES.put(GameMap.WATER, water);
        }

        //岩浆的动画条在这里切成帧，尺寸跟格子对齐
        for (int i = 0; i < 8; i++) {
            if (WHEAT_STAGES[i] != null) WHEAT_STAGES[i] = scale(WHEAT_STAGES[i], size);
        }
        for (int i = 0; i < 4; i++) {
            if (CARROT_STAGES[i] != null) CARROT_STAGES[i] = scale(CARROT_STAGES[i], size);
            if (POTATO_STAGES[i] != null) POTATO_STAGES[i] = scale(POTATO_STAGES[i], size);
        }

        OAK_TRAPDOOR_TOP = scale(OAK_TRAPDOOR_SHEET, size);
        BIRCH_TRAPDOOR_TOP = scale(BIRCH_TRAPDOOR_SHEET, size);
        IRON_TRAPDOOR_TOP = scale(IRON_TRAPDOOR_SHEET, size);
        OAK_TRAPDOOR_SIDE = scaleTrapdoorSide(OAK_TRAPDOOR_SHEET, size);
        BIRCH_TRAPDOOR_SIDE = scaleTrapdoorSide(BIRCH_TRAPDOOR_SHEET, size);
        IRON_TRAPDOOR_SIDE = scaleTrapdoorSide(IRON_TRAPDOOR_SHEET, size);

        OAK_DOOR_TOP = scale(OAK_DOOR_TOP_SHEET, size);
        OAK_DOOR_BOTTOM = scale(OAK_DOOR_BOTTOM_SHEET, size);
        IRON_DOOR_TOP = scale(IRON_DOOR_TOP_SHEET, size);
        IRON_DOOR_BOTTOM = scale(IRON_DOOR_BOTTOM_SHEET, size);
        LEVER_STICK = scale(LEVER_SHEET, size);

        //火焰贴图没有 alpha，黑的当透明处理
        FIRE_FRAMES_A = splitFireFrames(FIRE_SHEET_A, size);
        FIRE_FRAMES_B = splitFireFrames(FIRE_SHEET_B, size);
        SOUL_FIRE_FRAMES_A = splitFireFrames(SOUL_FIRE_SHEET_A, size);
        SOUL_FIRE_FRAMES_B = splitFireFrames(SOUL_FIRE_SHEET_B, size);

        if (TALL_GRASS_TOP != null) TALL_GRASS_TOP = scale(TALL_GRASS_TOP, size);
        if (LARGE_FERN_TOP != null) LARGE_FERN_TOP = scale(LARGE_FERN_TOP, size);

        LAVA_STILL_FRAMES = splitFrames(LAVA_STILL_SHEET, size);
        LAVA_FLOW_FRAMES = splitFrames(LAVA_FLOW_SHEET, size);
        NETHER_PORTAL_FRAMES = splitFrames(NETHER_PORTAL_SHEET, size);
        NETHER_PORTAL_OPAQUE_FRAMES = forceOpaqueFrames(NETHER_PORTAL_FRAMES);
    }

    //把一组按层压暗的贴图缩到当前方块大小
    private static void scaleLayers(BufferedImage[] arr, int size) {
        if (arr == null) return;

        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == null) continue;
            if (arr[i].getWidth() == size && arr[i].getHeight() == size) continue;
            arr[i] = scale(arr[i], size);
        }
    }

    //火焰动画条：黑的地方抠成透明，越亮的越不透明
    private static BufferedImage[] splitFireFrames(BufferedImage sheet, int size) {
        if (sheet == null) return null;

        int frameWidth = sheet.getWidth();
        int frames = Math.max(1, sheet.getHeight() / frameWidth);

        BufferedImage[] out = new BufferedImage[frames];

        for (int i = 0; i < frames; i++) {
            BufferedImage frame = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);

            for (int y = 0; y < size; y++) {
                int sy = i * frameWidth + y * frameWidth / size;

                for (int x = 0; x < size; x++) {
                    int sx = x * frameWidth / size;
                    int rgb = sheet.getRGB(sx, sy);

                    int r = (rgb >> 16) & 0xff;
                    int g = (rgb >> 8) & 0xff;
                    int b = rgb & 0xff;

                    int sum = r + g + b;

                    //太黑的当透明，剩下的按亮度给不透明度
                    if (sum < 90) continue;

                    int alpha = Math.min(255, (sum - 90) * 255 / 200);

                    frame.setRGB(x, y, (alpha << 24) | (r << 16) | (g << 8) | b);
                }
            }

            out[i] = frame;
        }

        return out;
    }

    //把竖着排的动画条切成一张张方块大小的小图
    private static BufferedImage[] splitFrames(BufferedImage sheet, int size) {
        if (sheet == null) return null;

        int frameWidth = sheet.getWidth();
        int frames = Math.max(1, sheet.getHeight() / frameWidth);

        BufferedImage[] out = new BufferedImage[frames];

        for (int i = 0; i < frames; i++) {
            BufferedImage frame = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);

            java.awt.Graphics2D g2 = frame.createGraphics();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(sheet, 0, 0, size, size,
                    0, i * frameWidth, frameWidth, (i + 1) * frameWidth, null);
            g2.dispose();

            out[i] = frame;
        }

        return out;
    }
    //活板门关着时只看得到薄薄一条侧面：取原版贴图最下面 3/16 的高度
    private static BufferedImage scaleTrapdoorSide(BufferedImage sheet, int size) {
        if (sheet == null) return null;

        int sourceH = Math.max(1, sheet.getHeight() * 3 / 16);
        int dh = Math.max(1, size * 3 / 16);

        BufferedImage out = new BufferedImage(size, dh, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(sheet, 0, 0, size, dh,
                0, sheet.getHeight() - sourceH, sheet.getWidth(), sheet.getHeight(), null);
        g2.dispose();
        return out;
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
    private static BufferedImage[] forceOpaqueFrames(BufferedImage[] frames) {
        if (frames == null) return null;

        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) {
            BufferedImage src = frames[i];
            if (src == null) continue;

            BufferedImage frame = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < src.getHeight(); y++) {
                for (int x = 0; x < src.getWidth(); x++) {
                    frame.setRGB(x, y, src.getRGB(x, y) | 0xff000000);
                }
            }
            out[i] = frame;
        }

        return out;
    }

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
            if (layer == GameMap.OUTER_LAYER) {
                //最外边那层：拿基础亮度再提亮一点
                arr[layer] = brighten(darken(base, shades[0]), OUTER_BRIGHTEN);
            } else {
                arr[layer] = darken(base, shades[layer]);
            }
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
