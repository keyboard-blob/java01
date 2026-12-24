package Online2DGame.Game;

//简单可复现的 2D 值噪声，下界地形用它做起伏和洞壁
final class Noise {

    private Noise() {}

    static double fbm1D(double x, long seed, int octaves) {
        return fbm2D(x, 0.37, seed, octaves);
    }

    static double fbm2D(double x, double y, long seed, int octaves) {
        double sum = 0;
        double amplitude = 0.5;
        double total = 0;
        double frequency = 1;

        for (int i = 0; i < octaves; i++) {
            sum += value2D(x * frequency, y * frequency, seed + i * 1013L) * amplitude;
            total += amplitude;
            amplitude *= 0.5;
            frequency *= 2;
        }

        return total <= 0 ? 0 : sum / total;
    }

    static double value2D(double x, double y, long seed) {
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        double fx = x - x0;
        double fy = y - y0;

        double ux = fx * fx * (3 - 2 * fx);
        double uy = fy * fy * (3 - 2 * fy);

        double a = hash(x0, y0, seed);
        double b = hash(x0 + 1, y0, seed);
        double c = hash(x0, y0 + 1, seed);
        double d = hash(x0 + 1, y0 + 1, seed);

        double top = a + (b - a) * ux;
        double bottom = c + (d - c) * ux;
        return top + (bottom - top) * uy;
    }

    //把坐标和种子搅成一个 0~1 的小数
    private static double hash(int x, int y, long seed) {
        long h = seed;
        h ^= x * 0x9E3779B97F4A7C15L;
        h ^= y * 0xC2B2AE3D27D4EB4FL;
        h ^= h >>> 30;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 27;
        h *= 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return (h >>> 11) * 0x1.0p-53;
    }
}
