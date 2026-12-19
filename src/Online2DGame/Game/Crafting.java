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
            new Recipe(new String[]{"MMM", "MMM", "MMM"}, GameMap.BONE_BLOCK, 1, false),
            new Recipe(new String[]{"K"}, GameMap.BONE_MEAL, 9, true),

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
            //不成形的配方只认单个物品
            if (r.shapeless) {
                if (used == 1 && symbol(only) == r.pattern[0].charAt(0)) {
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
