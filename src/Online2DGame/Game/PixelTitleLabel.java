package Online2DGame.Game;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

//像素版主标题：5×7 点阵字母，每个像素块再加石头纹理、黑描边和立体厚度
public class PixelTitleLabel extends JLabel {

    private static final int GLYPH_W = 5;
    private static final int GLYPH_H = 7;
    private static final int SPACE_W = 3;
    private static final int MAIN_CELL = 9;
    private static final int MAIN_GAP = 1;
    private static final int SUB_CELL = 4;
    private static final int SUB_GAP = 1;
    private static final int MAIN_TOP = 44;
    private static final int SUB_TOP = 154;
    private static final int[] MAIN_RAISE = {0, -1, 0, 1, 0, -1, 1, 0, -1, 0, 0};

    private static final Map<Character, String[]> GLYPHS = new HashMap<>();
    private static BufferedImage faceTexture;
    private static BufferedImage sideTexture;
    private static boolean textureTried;

    private final String subtitle;
    private Area mainArea;
    private Area subArea;
    private int cacheWidth = -1;
    private int cacheHeight = -1;

    static {
        put('A', ".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#");
        put('C', ".###.", "#...#", "#....", "#....", "#....", "#...#", ".###.");
        put('D', "####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####.");
        put('E', "#####", "#....", "#....", "####.", "#....", "#....", "#####");
        put('I', "#####", "..#..", "..#..", "..#..", "..#..", "..#..", "#####");
        put('J', "..###", "...#.", "...#.", "...#.", "...#.", "#..#.", ".##..");
        put('K', "#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#");
        put('L', "#....", "#....", "#....", "#....", "#....", "#....", "#####");
        put('N', "#...#", "##..#", "#.#.#", "#.#.#", "#.#.#", "#..##", "#...#");
        put('O', ".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.");
        put('P', "####.", "#...#", "#...#", "####.", "#....", "#....", "#....");
        put('R', "####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#");
        put('T', "#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#..");
        put('V', "#...#", "#...#", "#...#", "#...#", "#...#", ".#.#.", "..#..");
        put('W', "#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#");
    }

    private static void put(char ch, String... rows) {
        GLYPHS.put(ch, rows);
    }

    public PixelTitleLabel(String text, String subtitle) {
        super(text, SwingConstants.CENTER);
        this.subtitle = subtitle == null ? "" : subtitle;
        setForeground(Color.WHITE);
        setOpaque(false);
        setAlignmentX(Component.CENTER_ALIGNMENT);
        setPreferredSize(new Dimension(900, 200));
        setMaximumSize(new Dimension(900, 200));
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (getText() == null || getText().isEmpty()) return;

        if (mainArea == null || cacheWidth != getWidth() || cacheHeight != getHeight()) {
            buildAreas();
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (mainArea != null) {
            drawArea(g2, mainArea, 14, 10f, 8, 10);
        }
        if (subArea != null) {
            drawArea(g2, subArea, 5, 6f, 3, 4);
        }

        g2.dispose();
    }

    private void buildAreas() {
        cacheWidth = getWidth();
        cacheHeight = getHeight();
        int centerX = getWidth() / 2;

        mainArea = buildArea(getText().toUpperCase(java.util.Locale.ROOT),
                MAIN_CELL, MAIN_GAP, MAIN_RAISE, centerX, MAIN_TOP);
        subArea = subtitle.isEmpty() ? null : buildArea(
                subtitle.toUpperCase(java.util.Locale.ROOT),
                SUB_CELL, SUB_GAP, new int[]{0}, centerX, SUB_TOP);
    }

    private Area buildArea(String text, int cell, int gapCells, int[] raiseCells,
                           int centerX, int top) {
        int totalCells = 0;
        for (int i = 0; i < text.length(); i++) {
            totalCells += glyphWidth(text.charAt(i));
            if (i < text.length() - 1) totalCells += gapCells;
        }

        int cursorX = centerX - totalCells * cell / 2;
        Area area = new Area();

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            int width = glyphWidth(ch);
            String[] rows = GLYPHS.get(ch);

            if (rows != null) {
                int rise = raiseCells[i % raiseCells.length] * cell;

                for (int row = 0; row < GLYPH_H; row++) {
                    String line = rows[row];
                    for (int col = 0; col < GLYPH_W; col++) {
                        if (line.charAt(col) != '#') continue;

                        double x = cursorX + col * cell;
                        double y = top + row * cell + rise;
                        area.add(new Area(new Rectangle2D.Double(x, y, cell, cell)));
                    }
                }
            }

            cursorX += (width + gapCells) * cell;
        }

        return area;
    }

    private int glyphWidth(char ch) {
        return ch == ' ' ? SPACE_W : GLYPH_W;
    }

    private void drawArea(Graphics2D g2, Area area, int depth, float outline,
                          int shadowX, int shadowY) {
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fill(translated(area, shadowX, shadowY));

        g2.setPaint(sidePaint());
        for (int d = depth; d >= 1; d--) {
            g2.fill(translated(area, d * 0.65, d));
        }

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(outline, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
        g2.draw(area);

        g2.setPaint(facePaint());
        g2.fill(area);
    }

    private static Area translated(Area area, double dx, double dy) {
        Area out = (Area) area.clone();
        out.transform(AffineTransform.getTranslateInstance(dx, dy));
        return out;
    }

    private static Paint facePaint() {
        loadTexture();
        if (faceTexture == null) return new Color(173, 173, 173);
        return new TexturePaint(faceTexture, new Rectangle2D.Double(0, 0, 30, 30));
    }

    private static Paint sidePaint() {
        loadTexture();
        if (sideTexture == null) return new Color(64, 64, 64);
        return new TexturePaint(sideTexture, new Rectangle2D.Double(0, 0, 30, 30));
    }

    private static void loadTexture() {
        if (textureTried) return;
        textureTried = true;

        try {
            BufferedImage src = ImageIO.read(new File("res/blocks/stone.png"));
            if (src == null) return;

            faceTexture = tone(src, 1.25, 22);
            sideTexture = tone(src, 0.55, 0);
        } catch (Exception e) {
            faceTexture = null;
            sideTexture = null;
        }
    }

    private static BufferedImage tone(BufferedImage src, double factor, int add) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(),
                BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;

                int r = Math.min(255, (int) Math.round(((argb >> 16) & 0xFF) * factor + add));
                int g = Math.min(255, (int) Math.round(((argb >> 8) & 0xFF) * factor + add));
                int b = Math.min(255, (int) Math.round((argb & 0xFF) * factor + add));

                out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }

        return out;
    }
}