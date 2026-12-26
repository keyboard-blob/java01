package Online2DGame.Game;

//合成表，图案里 P 木板、S 木棍、L 原木、R 石头
public class Crafting {

    //一条配方：图案、产出、数量，shapeless 表示不用管摆位
    private static class Recipe {
        String[] pattern;
        int output;
        int count;
        boolean shapeless;

        Recipe(String[] pattern, int output, int count, boolean shapeless) {
            this.pattern = pattern;
            this.output = output;
            this.count = count;
            this.shapeless = shapeless;
        }
    }

    private static final Recipe[] RECIPES = {
            new Recipe(new String[]{"L"}, GameMap.PLANKS, 4, true),
            new Recipe(new String[]{"W"}, GameMap.BIRCH_PLANKS, 4, true),
            new Recipe(new String[]{"HHH"}, GameMap.BREAD, 1, false),
            new Recipe(new String[]{"PP", "PP"}, GameMap.CRAFTING_TABLE, 1, false),
            new Recipe(new String[]{"RRR", "R R", "RRR"}, GameMap.FURNACE, 1, false),
            new Recipe(new String[]{"PPP", "P P", "PPP"}, GameMap.CHEST, 1, false),
            new Recipe(new String[]{"PPP", "PPP"}, GameMap.OAK_TRAPDOOR, 2, false),
            new Recipe(new String[]{"PPP", "PPP"}, GameMap.BIRCH_TRAPDOOR, 2, false),
            new Recipe(new String[]{"II", "II"}, GameMap.IRON_TRAPDOOR, 1, false),
            //下界砖块、楼梯、围栏
            new Recipe(new String[]{"NN", "NN"}, GameMap.NETHER_BRICKS, 1, false),
            new Recipe(new String[]{"X  ", "XX ", "XXX"}, GameMap.NETHER_BRICK_STAIRS, 4, false),
            new Recipe(new String[]{"P  ", "PP ", "PPP"}, GameMap.OAK_STAIRS, 4, false),
            new Recipe(new String[]{"P  ", "PP ", "PPP"}, GameMap.BIRCH_STAIRS, 4, false),
            new Recipe(new String[]{"R  ", "RR ", "RRR"}, GameMap.COBBLESTONE_STAIRS, 4, false),
            new Recipe(new String[]{"R  ", "RR ", "RRR"}, GameMap.DEEPSLATE_STAIRS, 4, false),
            new Recipe(new String[]{"PPP"}, GameMap.OAK_SLAB, 6, false),
            new Recipe(new String[]{"PPP"}, GameMap.BIRCH_SLAB, 6, false),
            new Recipe(new String[]{"RRR"}, GameMap.COBBLESTONE_SLAB, 6, false),
            new Recipe(new String[]{"RRR"}, GameMap.DEEPSLATE_SLAB, 6, false),
            new Recipe(new String[]{"XXX"}, GameMap.NETHER_BRICK_SLAB, 6, false),
            new Recipe(new String[]{"XNX", "XNX"}, GameMap.NETHER_BRICK_FENCE, 6, false),
            new Recipe(new String[]{"PSP", "PSP"}, GameMap.OAK_FENCE, 3, false),
            new Recipe(new String[]{"PSP", "PSP"}, GameMap.BIRCH_FENCE, 3, false),
            new Recipe(new String[]{"RRR", "RRR"}, GameMap.COBBLESTONE_WALL, 6, false),
            new Recipe(new String[]{"III", "III"}, GameMap.IRON_BARS, 16, false),
            new Recipe(new String[]{"vv"}, GameMap.WHITE_CARPET, 3, false),
            //梯子、门和红石元件
            new Recipe(new String[]{"S S", "SSS", "S S"}, GameMap.LADDER, 3, false),
            new Recipe(new String[]{"PP", "PP", "PP"}, GameMap.OAK_DOOR, 3, false),
            new Recipe(new String[]{"II", "II", "II"}, GameMap.IRON_DOOR, 3, false),
            new Recipe(new String[]{"P"}, GameMap.OAK_BUTTON, 1, true),
            new Recipe(new String[]{"R"}, GameMap.STONE_BUTTON, 1, true),
            new Recipe(new String[]{"S", "R"}, GameMap.LEVER, 1, false),
            new Recipe(new String[]{"PP"}, GameMap.OAK_PRESSURE_PLATE, 1, false),
            new Recipe(new String[]{"RR"}, GameMap.STONE_PRESSURE_PLATE, 1, false),
            new Recipe(new String[]{"II"}, GameMap.IRON_PRESSURE_PLATE, 1, false),
            new Recipe(new String[]{"GG"}, GameMap.GOLD_PRESSURE_PLATE, 1, false),
            //石英块、萤石
            new Recipe(new String[]{"QQ", "QQ"}, GameMap.QUARTZ_BLOCK, 1, false),
            new Recipe(new String[]{"ZZ", "ZZ"}, GameMap.GLOWSTONE, 1, false),
            new Recipe(new String[]{"C", "S"}, GameMap.TORCH, 4, false),
            new Recipe(new String[]{"PP", " S", " S"}, GameMap.wooden_hoe, 1, false),
            new Recipe(new String[]{"RR", " S", " S"}, GameMap.stone_hoe, 1, false),
            new Recipe(new String[]{"UU", " S", " S"}, GameMap.copper_hoe, 1, false),
            new Recipe(new String[]{"II", " S", " S"}, GameMap.iron_hoe, 1, false),
            new Recipe(new String[]{"GG", " S", " S"}, GameMap.gold_hoe, 1, false),
            new Recipe(new String[]{"DD", " S", " S"}, GameMap.diamond_hoe, 1, false),
            new Recipe(new String[]{"P", "P"}, GameMap.stick, 4, false),

            new Recipe(new String[]{"PPP", " S ", " S "}, GameMap.wooden_pickaxe, 1, false),
            new Recipe(new String[]{"PP ", "PS ", " S "}, GameMap.wooden_axe, 1, false),
            new Recipe(new String[]{" P ", " S ", " S "}, GameMap.wooden_shovel, 1, false),
            new Recipe(new String[]{" P ", " P ", " S "}, GameMap.wooden_sword, 1, false),

            new Recipe(new String[]{"RRR", " S ", " S "}, GameMap.stone_pickaxe, 1, false),
            new Recipe(new String[]{"RR ", "RS ", " S "}, GameMap.stone_axe, 1, false),
            new Recipe(new String[]{" R ", " S ", " S "}, GameMap.stone_shovel, 1, false),
            new Recipe(new String[]{" R ", " R ", " S "}, GameMap.stone_sword, 1, false),

            new Recipe(new String[]{"UUU", " S ", " S "}, GameMap.copper_pickaxe, 1, false),
            new Recipe(new String[]{"UU ", "US ", " S "}, GameMap.copper_axe, 1, false),
            new Recipe(new String[]{" U ", " S ", " S "}, GameMap.copper_shovel, 1, false),
            new Recipe(new String[]{" U ", " U ", " S "}, GameMap.copper_sword, 1, false),

            new Recipe(new String[]{"III", " S ", " S "}, GameMap.iron_pickaxe, 1, false),
            new Recipe(new String[]{"II ", "IS ", " S "}, GameMap.iron_axe, 1, false),
            new Recipe(new String[]{" I ", " S ", " S "}, GameMap.iron_shovel, 1, false),
            new Recipe(new String[]{" I ", " I ", " S "}, GameMap.iron_sword, 1, false),

            new Recipe(new String[]{"GGG", " S ", " S "}, GameMap.gold_pickaxe, 1, false),
            new Recipe(new String[]{"GG ", "GS ", " S "}, GameMap.gold_axe, 1, false),
            new Recipe(new String[]{" G ", " S ", " S "}, GameMap.gold_shovel, 1, false),
            new Recipe(new String[]{" G ", " G ", " S "}, GameMap.gold_sword, 1, false),

            new Recipe(new String[]{"DDD", " S ", " S "}, GameMap.diamond_pickaxe, 1, false),
            new Recipe(new String[]{" I", "I "}, GameMap.SHEARS, 1, false),
            new Recipe(new String[]{"I I", " I "}, GameMap.BUCKET, 1, false),
            new Recipe(new String[]{"B"}, GameMap.BONE_MEAL, 3, true),
            //炽焰粉：一根烈焰棒拆成两份；末影之眼：末影珍珠 + 烈焰粉，不要求摆位
            new Recipe(new String[]{"A"}, GameMap.BLAZE_POWDER, 2, true),
            new Recipe(new String[]{"eb"}, GameMap.ENDER_EYE, 1, true),
            //红床：三块白羊毛 + 三块木板；TNT：五份火药 + 四份沙子
            new Recipe(new String[]{"vvv", "PPP"}, GameMap.RED_BED, 1, false),
            new Recipe(new String[]{"xsx", "sxs", "xsx"}, GameMap.TNT, 1, false),
            new Recipe(new String[]{"MMM", "MMM", "MMM"}, GameMap.BONE_BLOCK, 1, false),
            new Recipe(new String[]{"K"}, GameMap.BONE_MEAL, 9, true),
            //锭和粒互换
            new Recipe(new String[]{"G"}, GameMap.GOLD_NUGGET, 9, true),
            new Recipe(new String[]{"I"}, GameMap.IRON_NUGGET, 9, true),
            new Recipe(new String[]{"U"}, GameMap.COPPER_NUGGET, 9, true),
            new Recipe(new String[]{"ggg", "ggg", "ggg"}, GameMap.GOLD_INGOT, 1, false),
            new Recipe(new String[]{"iii", "iii", "iii"}, GameMap.IRON_INGOT, 1, false),
            new Recipe(new String[]{"ccc", "ccc", "ccc"}, GameMap.COPPER_INGOT, 1, false),

            new Recipe(new String[]{"III", "I I"}, GameMap.iron_helmet, 1, false),
            new Recipe(new String[]{"I I", "III", "III"}, GameMap.iron_chestplate, 1, false),
            new Recipe(new String[]{"III", "I I", "I I"}, GameMap.iron_leggings, 1, false),
            new Recipe(new String[]{"I I", "I I"}, GameMap.iron_boots, 1, false),
            new Recipe(new String[]{"GGG", "G G"}, GameMap.gold_helmet, 1, false),
            new Recipe(new String[]{"G G", "GGG", "GGG"}, GameMap.gold_chestplate, 1, false),
            new Recipe(new String[]{"GGG", "G G", "G G"}, GameMap.gold_leggings, 1, false),
            new Recipe(new String[]{"G G", "G G"}, GameMap.gold_boots, 1, false),
            new Recipe(new String[]{"DDD", "D D"}, GameMap.diamond_helmet, 1, false),
            new Recipe(new String[]{"D D", "DDD", "DDD"}, GameMap.diamond_chestplate, 1, false),
            new Recipe(new String[]{"DDD", "D D", "D D"}, GameMap.diamond_leggings, 1, false),
            new Recipe(new String[]{"D D", "D D"}, GameMap.diamond_boots, 1, false),
            //盾牌暂时封存，先不放配方（跟弩一样）
            new Recipe(new String[]{"UUU", "U U"}, GameMap.copper_helmet, 1, false),
            new Recipe(new String[]{"U U", "UUU", "UUU"}, GameMap.copper_chestplate, 1, false),
            new Recipe(new String[]{"UUU", "U U", "U U"}, GameMap.copper_leggings, 1, false),
            new Recipe(new String[]{"U U", "U U"}, GameMap.copper_boots, 1, false),
            new Recipe(new String[]{"DD ", "DS ", " S "}, GameMap.diamond_axe, 1, false),
            new Recipe(new String[]{" D ", " S ", " S "}, GameMap.diamond_shovel, 1, false),
            new Recipe(new String[]{" D ", " D ", " S "}, GameMap.diamond_sword, 1, false),

            //弓：三根木棍三根线
            new Recipe(new String[]{" ST", "S T", " ST"}, GameMap.BOW, 1, false),
            //箭：燧石 + 木棍 + 羽毛，一次四支
            new Recipe(new String[]{"F", "S", "E"}, GameMap.ARROW, 4, false),
            //打火石：铁锭 + 燧石（镜像也认）
            new Recipe(new String[]{"IF"}, GameMap.FLINT_AND_STEEL, 1, false),
            //羊毛：四根线
            new Recipe(new String[]{"TT", "TT"}, GameMap.WOOL, 1, false),
            //弩暂时封存，先不放配方
    };

    //合成表里的全部产物，按配方表顺序去重；工作台配方册滚动用
    private static int[] allOutputsCache;

    public static int[] allRecipeOutputs() {
        if (allOutputsCache != null) return allOutputsCache;

        java.util.List<Integer> list = new java.util.ArrayList<>();

        for (Recipe r : RECIPES) {
            if (!list.contains(r.output)) list.add(r.output);
        }

        allOutputsCache = new int[list.size()];
        for (int i = 0; i < list.size(); i++) allOutputsCache[i] = list.get(i);
        return allOutputsCache;
    }

    //一个产物可能有多个配方，也可能一种材料有多个替代品；这里全部展开
    private static final java.util.Map<Integer, RecipeInfo[]> VARIANT_CACHE = new java.util.HashMap<>();

    public static RecipeInfo[] recipesForOutput(int output) {
        RecipeInfo[] cached = VARIANT_CACHE.get(output);
        if (cached != null) return cached;

        java.util.List<RecipeInfo> list = new java.util.ArrayList<>();

        for (Recipe r : RECIPES) {
            if (r.output != output) continue;

            java.util.List<Character> chars = new java.util.ArrayList<>();
            for (String row : r.pattern) {
                for (char c : row.toCharArray()) {
                    if (c != ' ' && !chars.contains(c)) chars.add(c);
                }
            }

            java.util.List<java.util.Map<Character, Integer>> combos = new java.util.ArrayList<>();
            combos.add(new java.util.HashMap<>());

            int wantedPlank = r.output == GameMap.OAK_TRAPDOOR ? GameMap.PLANKS
                    : r.output == GameMap.BIRCH_TRAPDOOR ? GameMap.BIRCH_PLANKS : -1;

            for (char c : chars) {
                int[] types = itemTypesForSymbol(c);
                if (wantedPlank != -1 && c == 'P') types = new int[]{wantedPlank};
                java.util.List<java.util.Map<Character, Integer>> next = new java.util.ArrayList<>();

                for (java.util.Map<Character, Integer> combo : combos) {
                    for (int type : types) {
                        java.util.Map<Character, Integer> copy = new java.util.HashMap<>(combo);
                        copy.put(c, type);
                        next.add(copy);
                    }
                }

                combos = next;
            }

            for (java.util.Map<Character, Integer> combo : combos) {
                list.add(new RecipeInfo(r, combo));
            }
        }

        RecipeInfo[] result = list.toArray(new RecipeInfo[0]);
        VARIANT_CACHE.put(output, result);
        return result;
    }

    //界面展示用的一份具体配方：九宫格里每一格的材料类型和对应的配方字母
    public static class RecipeInfo {
        public final int output;
        public final int count;
        public final boolean shapeless;
        public final int[] cellTypes = new int[9];
        public final char[] cellSymbols = new char[9];

        private RecipeInfo(Recipe r, java.util.Map<Character, Integer> choices) {
            this.output = r.output;
            this.count = r.count;
            this.shapeless = r.shapeless;

            java.util.Arrays.fill(cellTypes, -1);
            java.util.Arrays.fill(cellSymbols, ' ');

            for (int row = 0; row < Math.min(3, r.pattern.length); row++) {
                String line = r.pattern[row];
                for (int col = 0; col < Math.min(3, line.length()); col++) {
                    char c = line.charAt(col);
                    if (c == ' ') continue;

                    int index = row * 3 + col;
                    cellSymbols[index] = c;
                    cellTypes[index] = choices.getOrDefault(c, -1);
                }
            }
        }
    }

    //给自动摆配方用：物品属于哪个配方字母
    public static char symbolOfItem(int type) {
        return symbol(type);
    }

    //一个配方字母能接受的所有物品：圆石/深板岩/石头当同一种，木板/白桦木板也算同一种
    public static int[] itemTypesForSymbol(char c) {
        if (c == 'P') return new int[]{GameMap.PLANKS, GameMap.BIRCH_PLANKS};
        if (c == 'C') return new int[]{GameMap.COAL, GameMap.CHARCOAL};
        if (c == 'R') return new int[]{GameMap.COBBLESTONE, GameMap.DEEPSLATE, GameMap.STONE};

        int type = itemTypeForSymbol(c);
        return type >= 0 ? new int[]{type} : new int[0];
    }

    //配方图案里的字母换成对应的展示物品
    public static int itemTypeForSymbol(char c) {
        switch (c) {
            case 'L': return GameMap.WOOD;
            case 'P': return GameMap.PLANKS;
            case 'S': return GameMap.stick;
            case 'C': return GameMap.COAL;
            case 'U': return GameMap.COPPER_INGOT;
            case 'I': return GameMap.IRON_INGOT;
            case 'G': return GameMap.GOLD_INGOT;
            case 'D': return GameMap.DIAMOND;
            case 'W': return GameMap.BIRCH_WOOD;
            case 'H': return GameMap.WHEAT_ITEM;
            case 'T': return GameMap.STRING;
            case 'B': return GameMap.BONE;
            case 'M': return GameMap.BONE_MEAL;
            case 'K': return GameMap.BONE_BLOCK;
            case 'F': return GameMap.FLINT;
            case 'E': return GameMap.FEATHER;
            case 'R': return GameMap.COBBLESTONE;
            case 'N': return GameMap.NETHER_BRICK;
            case 'X': return GameMap.NETHER_BRICKS;
            case 'Q': return GameMap.QUARTZ;
            case 'Y': return GameMap.QUARTZ_BLOCK;
            case 'Z': return GameMap.GLOWSTONE_DUST;
            case 'O': return GameMap.GLOWSTONE;
            case 'g': return GameMap.GOLD_NUGGET;
            case 'i': return GameMap.IRON_NUGGET;
            case 'c': return GameMap.COPPER_NUGGET;
            case 'A': return GameMap.BLAZE_ROD;
            case 'e': return GameMap.ENDER_PEARL;
            case 'b': return GameMap.BLAZE_POWDER;
            case 'y': return GameMap.ENDER_EYE;
            case 'v': return GameMap.WOOL;
            case 'x': return GameMap.GUNPOWDER;
            case 's': return GameMap.SAND;
            default: return -1;
        }
    }

    //把格子摆的东西拿去比对，能合成就返回产物
    public static ItemStack result(ItemStack[] grid, int size) {
        char[][] cells = new char[size][size];
        int used = 0;
        int only = GameMap.AIR;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                ItemStack s = grid[y * size + x];

                if (s == null || s.type == GameMap.AIR) {
                    cells[y][x] = ' ';
                } else {
                    cells[y][x] = symbol(s.type);
                    used++;
                    only = s.type;
                }
            }
        }

        for (Recipe r : RECIPES) {
            //活板门要看实际木板种类，不能拿桦木木板合成橡木活板门
            if (r.output == GameMap.OAK_TRAPDOOR
                    && !onlyType(grid, GameMap.PLANKS)) continue;
            if (r.output == GameMap.BIRCH_TRAPDOOR
                    && !onlyType(grid, GameMap.BIRCH_PLANKS)) continue;

            //橡木、桦木楼梯/台阶不混木头；圆石和深板岩楼梯/台阶也不混石头
            if ((r.output == GameMap.OAK_STAIRS || r.output == GameMap.OAK_SLAB)
                    && !onlyType(grid, GameMap.PLANKS)) continue;
            if ((r.output == GameMap.BIRCH_STAIRS || r.output == GameMap.BIRCH_SLAB)
                    && !onlyType(grid, GameMap.BIRCH_PLANKS)) continue;
            if ((r.output == GameMap.COBBLESTONE_STAIRS
                    || r.output == GameMap.COBBLESTONE_SLAB)
                    && !onlyType(grid, GameMap.COBBLESTONE)) continue;
            if ((r.output == GameMap.DEEPSLATE_STAIRS || r.output == GameMap.DEEPSLATE_SLAB)
                    && !onlyType(grid, GameMap.DEEPSLATE)) continue;
            if (r.output == GameMap.OAK_FENCE
                    && !onlyPlanks(grid, GameMap.PLANKS)) continue;
            if (r.output == GameMap.BIRCH_FENCE
                    && !onlyPlanks(grid, GameMap.BIRCH_PLANKS)) continue;
            if (r.output == GameMap.COBBLESTONE_WALL
                    && !onlyType(grid, GameMap.COBBLESTONE)) continue;

            //不成形的配方不看摆位，但材料种类和数量必须完全一致
            if (r.shapeless) {
                if (matchesShapeless(r.pattern, cells, used)) {
                    return new ItemStack(r.output, r.count);
                }
                continue;
            }

            //正着摆和左右镜像都应该认，斧头铲子这类才不用死记一边
            if (same(trim(r.pattern), trim(cells))
                    || same(trim(r.pattern), trim(mirror(cells)))) {
                return new ItemStack(r.output, r.count);
            }
        }
        return null;
    }

    private static boolean onlyType(ItemStack[] grid, int type) {
        boolean any = false;
        for (ItemStack s : grid) {
            if (s == null || s.type == GameMap.AIR) continue;
            if (s.type != type) return false;
            any = true;
        }
        return any;
    }

    //围栏配方里除了木板还有木棍；只检查木板必须全是同一种木头
    private static boolean onlyPlanks(ItemStack[] grid, int type) {
        boolean any = false;
        for (ItemStack s : grid) {
            if (s == null || s.type == GameMap.AIR) continue;
            if (s.type != GameMap.PLANKS && s.type != GameMap.BIRCH_PLANKS) continue;
            if (s.type != type) return false;
            any = true;
        }
        return any;
    }

    private static boolean matchesShapeless(String[] pattern, char[][] cells, int used) {
        int[] need = new int[256];
        int required = 0;

        for (String row : pattern) {
            for (char c : row.toCharArray()) {
                if (c == ' ') continue;
                need[c]++;
                required++;
            }
        }

        if (required == 0 || required != used) return false;

        int[] have = new int[256];
        for (char[] row : cells) {
            for (char c : row) {
                if (c != ' ') have[c]++;
            }
        }

        for (int i = 0; i < need.length; i++) {
            if (need[i] != have[i]) return false;
        }
        return true;
    }

    private static char symbol(int type) {
        if (type == GameMap.WOOD) return 'L';
        if (type == GameMap.PLANKS || type == GameMap.BIRCH_PLANKS) return 'P';
        if (type == GameMap.stick) return 'S';
        if (type == GameMap.COAL || type == GameMap.CHARCOAL) return 'C';
        if (type == GameMap.COPPER_INGOT) return 'U';
        if (type == GameMap.IRON_INGOT) return 'I';
        if (type == GameMap.GOLD_INGOT) return 'G';
        if (type == GameMap.DIAMOND) return 'D';
        if (type == GameMap.BIRCH_WOOD) return 'W';

        if (type == GameMap.WHEAT_ITEM) return 'H';
        if (type == GameMap.STRING) return 'T';
        if (type == GameMap.BONE) return 'B';
        if (type == GameMap.BONE_MEAL) return 'M';
        if (type == GameMap.BONE_BLOCK) return 'K';
        if (type == GameMap.FLINT) return 'F';
        if (type == GameMap.FEATHER) return 'E';
        //圆石、石头、板岩在配方里当同一种材料
        if (type == GameMap.STONE || type == GameMap.COBBLESTONE
                || type == GameMap.DEEPSLATE) return 'R';
        if (type == GameMap.NETHER_BRICK) return 'N';
        if (type == GameMap.NETHER_BRICKS) return 'X';
        if (type == GameMap.QUARTZ) return 'Q';
        if (type == GameMap.QUARTZ_BLOCK) return 'Y';
        if (type == GameMap.GLOWSTONE_DUST) return 'Z';
        if (type == GameMap.GLOWSTONE) return 'O';
        if (type == GameMap.GOLD_NUGGET) return 'g';
        if (type == GameMap.IRON_NUGGET) return 'i';
        if (type == GameMap.COPPER_NUGGET) return 'c';
        if (type == GameMap.BLAZE_ROD) return 'A';
        if (type == GameMap.ENDER_PEARL) return 'e';
        if (type == GameMap.BLAZE_POWDER) return 'b';
        if (type == GameMap.ENDER_EYE) return 'y';
        if (type == GameMap.WOOL) return 'v';
        if (type == GameMap.GUNPOWDER) return 'x';
        if (type == GameMap.SAND) return 's';
        return '?';
    }

    //左右翻一下格子，镜像摆法也能匹配
    private static char[][] mirror(char[][] cells) {
        char[][] out = new char[cells.length][];

        for (int y = 0; y < cells.length; y++) {
            out[y] = new char[cells[y].length];

            for (int x = 0; x < cells[y].length; x++) {
                out[y][x] = cells[y][cells[y].length - 1 - x];
            }
        }

        return out;
    }

    //去掉四周的空行空列，2×2 和 3×3 才能对得上
    private static char[][] trim(String[] pattern) {
        char[][] raw = new char[pattern.length][];

        for (int i = 0; i < pattern.length; i++) {
            raw[i] = pattern[i].toCharArray();
        }
        return trim(raw);
    }

    private static char[][] trim(char[][] raw) {
        int top = raw.length;
        int bottom = -1;
        int left = raw[0].length;
        int right = -1;

        for (int y = 0; y < raw.length; y++) {
            for (int x = 0; x < raw[y].length; x++) {
                if (raw[y][x] == ' ') continue;

                if (y < top) top = y;
                if (y > bottom) bottom = y;
                if (x < left) left = x;
                if (x > right) right = x;
            }
        }

        if (bottom < 0) return new char[0][0];

        char[][] out = new char[bottom - top + 1][right - left + 1];
        for (int y = top; y <= bottom; y++) {
            for (int x = left; x <= right; x++) {
                //行有长有短时，缺的那截按空格算，别让数组越界
                out[y - top][x - left] = (x < raw[y].length) ? raw[y][x] : ' ';
            }
        }
        return out;
    }

    private static boolean same(char[][] a, char[][] b) {
        if (a.length != b.length) return false;

        for (int y = 0; y < a.length; y++) {
            if (a[y].length != b[y].length) return false;

            for (int x = 0; x < a[y].length; x++) {
                if (a[y][x] != b[y][x]) return false;
            }
        }
        return true;
    }
}
