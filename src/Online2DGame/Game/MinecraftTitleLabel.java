package Online2DGame.Game;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

//主菜单标题：石头纹理、黑色粗描边、往下往右的立体厚度，做成我的世界标志的感觉
public class MinecraftTitleLabel extends JLabel {

    private static final Font MAIN_FONT = new Font("Arial Black", Font.BOLD, 64);
    private static final Font SUB_FONT = new Font("Arial Black", Font.BOLD, 26);
    private static final int[] MAIN_RAISE = {0, -4, 3, -2, 2, -3, 4, -2, 3, -4, 0};

    private static BufferedImage faceTexture;
    private static BufferedImage sideTexture;
    private static boolean textureTried;

    private final String subtitle;

    public MinecraftTitleLabel(String text) {
        this(text, "");
    }

    public MinecraftTitleLabel(String text, String subtitle) {
        super(text, SwingConstants.CENTER);
        this.subtitle = subtitle == null ? "" : subtitle;
        setForeground(Color.WHITE);
        setOpaque(false);
        setAlignmentX(Component.CENTER_ALIGNMENT);
        setPreferredSize(new Dimension(900, 190));
        setMaximumSize(new Dimension(900, 190));
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (getText() == null || getText().isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawWord(g2, getText().toUpperCase(java.util.Locale.ROOT), MAIN_FONT,
                getWidth() / 2, 88, 2, MAIN_RAISE,
                15, 11f, 8, 10);

        if (!subtitle.isEmpty()) {
            drawWord(g2, subtitle.toUpperCase(java.util.Locale.ROOT), SUB_FONT,
                    getWidth() / 2, 157, 2, new int[]{0},
                    5, 7f, 3, 4);
        }

        g2.dispose();
    }

    //画一行石头立体字：阴影、侧面厚度、黑描边、石头字面
    private void drawWord(Graphics2D g2, String text, Font font, int centerX, int baseline,
                          int gap, int[] raise, int depth, float outline,
                          int shadowX, int shadowY) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics(font);

        int totalWidth = 0;
        for (int i = 0; i < text.length(); i++) {
            totalWidth += fm.charWidth(text.charAt(i));
            if (i < text.length() - 1) totalWidth += gap;
        }

        int startX = centerX - totalWidth / 2;
        int x = startX;

        List<Shape> shapes = new ArrayList<>();
        FontRenderContext frc = g2.getFontRenderContext();

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            Shape shape = font.createGlyphVector(frc, String.valueOf(ch))
                    .getOutline(x, baseline + raise[i % raise.length]);
            shapes.add(shape);
            x += fm.charWidth(ch) + gap;
        }

        //投影
        g2.setColor(new Color(0, 0, 0, 170));
        for (Shape shape : shapes) {
            g2.fill(translated(shape, shadowX, shadowY));
        }

        //侧面厚度：从最远一层往近处叠
        g2.setPaint(sidePaint());
        for (int d = depth; d >= 1; d--) {
            double dx = d * 0.65;
            double dy = d;
            for (Shape shape : shapes) {
                g2.fill(translated(shape, dx, dy));
            }
        }

        //黑色粗描边
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(outline, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
        for (Shape shape : shapes) {
            g2.draw(shape);
        }

        //石头纹理字面
        g2.setPaint(facePaint());
        for (Shape shape : shapes) {
            g2.fill(shape);
        }
    }

    private static Shape translated(Shape shape, double dx, double dy) {
        return AffineTransform.getTranslateInstance(dx, dy).createTransformedShape(shape);
    }

    private static Paint facePaint() {
        loadTexture();
        if (faceTexture == null) return new Color(171, 171, 171);
        return new TexturePaint(faceTexture, new java.awt.geom.Rectangle2D.Double(0, 0, 30, 30));
    }

    private static Paint sidePaint() {
        loadTexture();
        if (sideTexture == null) return new Color(64, 64, 64);
        return new TexturePaint(sideTexture, new java.awt.geom.Rectangle2D.Double(0, 0, 30, 30));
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
