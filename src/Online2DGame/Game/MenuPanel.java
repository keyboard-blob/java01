package Online2DGame.Game;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

//所有菜单的底子：老版我的世界那样用泥土铺满背景，按钮是方方正正的灰色
public class MenuPanel extends JPanel {

    //泥土背景图，第一次画的时候读进来
    private static BufferedImage dirtTile = null;
    private static boolean dirtTried = false;

    //泥土块画多大、每秒往下滚多少像素
    private static final int TILE = 32;
    private static final double SCROLL_SPEED = 8.0;

    //当前滚动到的位置（0 ~ TILE）
    private double scrollY = 0;
    private javax.swing.Timer scrollTimer = null;

    //按钮的灰色噪点底
    private static BufferedImage buttonTile = null;

    protected MenuPanel() {
        setBackground(new Color(62, 47, 35));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        BufferedImage dirt = dirtTile();

        if (dirt == null) {
            g.setColor(new Color(62, 47, 35));
            g.fillRect(0, 0, getWidth(), getHeight());
            return;
        }

        int offset = (int) Math.round(scrollY);

        for (int y = -TILE + offset; y < getHeight(); y += TILE) {
            for (int x = 0; x < getWidth(); x += TILE) {
                g.drawImage(dirt, x, y, TILE, TILE, null);
            }
        }
    }

    //挂到窗口上就开始滚，离开窗口就停
    @Override
    public void addNotify() {
        super.addNotify();

        if (scrollTimer == null) {
            scrollTimer = new javax.swing.Timer(40, e -> {
                scrollY += SCROLL_SPEED * 0.040;
                if (scrollY >= TILE) scrollY -= TILE;
                repaint();
            });
        }
        scrollTimer.start();
    }

    @Override
    public void removeNotify() {
        if (scrollTimer != null) scrollTimer.stop();
        super.removeNotify();
    }

    private static BufferedImage dirtTile() {
        if (dirtTried) return dirtTile;
        dirtTried = true;

        try {
            BufferedImage src = ImageIO.read(new File("res/blocks/dirt.png"));
            if (src == null) return null;

            //老版菜单的泥土是压暗过的，这里整体乘 0.6
            BufferedImage dark = new BufferedImage(src.getWidth(), src.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);

            for (int y = 0; y < src.getHeight(); y++) {
                for (int x = 0; x < src.getWidth(); x++) {
                    int rgb = src.getRGB(x, y);
                    int r = (int) (((rgb >> 16) & 0xFF) * 0.6);
                    int g = (int) (((rgb >> 8) & 0xFF) * 0.6);
                    int b = (int) ((rgb & 0xFF) * 0.6);
                    dark.setRGB(x, y, (0xFF << 24) | (r << 16) | (g << 8) | b);
                }
            }

            dirtTile = dark;
        } catch (Exception e) {
            dirtTile = null;
        }
        return dirtTile;
    }

    //带一点噪点的灰色按钮底
    private static BufferedImage buttonTile() {
        if (buttonTile != null) return buttonTile;

        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
        java.util.Random r = new java.util.Random(20261121);

        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int v = 106 + r.nextInt(13);
                img.setRGB(x, y, new Color(v, v, v).getRGB());
            }
        }

        buttonTile = img;
        return img;
    }

    //大标题：白字加右下角的黑影子，老版那种
    protected static JLabel title(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();

                String t = getText();
                int x = (getWidth() - fm.stringWidth(t)) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;

                g2.setColor(new Color(0, 0, 0, 190));
                g2.drawString(t, x + 2, y + 2);
                g2.setColor(getForeground());
                g2.drawString(t, x, y);
                g2.dispose();
            }
        };

        label.setFont(new Font("微软雅黑", Font.BOLD, 36));
        label.setForeground(Color.WHITE);
        label.setOpaque(false);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    //菜单里统一的按钮
    protected static JButton button(String text) {
        return button(text, null);
    }

    //两行字的按钮：上面主文字，下面一行小字（小字可以为 null）
    protected static JButton button(String text, String sub) {
        JButton b = new JButton(text) {
            private final String subText = sub;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth();
                int h = getHeight();

                boolean pressed = getModel().isPressed() && getModel().isArmed();
                boolean hover = !pressed && getModel().isRollover();

                //先铺一层带噪点的灰底
                BufferedImage tex = buttonTile();
                for (int y = 0; y < h; y += 16) {
                    for (int x = 0; x < w; x += 16) {
                        g2.drawImage(tex, x, y, null);
                    }
                }

                if (hover) {
                    g2.setColor(new Color(255, 255, 255, 36));
                    g2.fillRect(0, 0, w, h);
                } else if (pressed) {
                    g2.setColor(new Color(0, 0, 0, 70));
                    g2.fillRect(0, 0, w, h);
                }

                //方方正正的立体边框：最外一圈黑，左上亮、右下暗
                g2.setColor(Color.BLACK);
                g2.drawRect(0, 0, w - 1, h - 1);

                g2.setColor(pressed ? new Color(70, 70, 70) : new Color(175, 175, 175));
                g2.drawLine(1, 1, w - 2, 1);
                g2.drawLine(1, 1, 1, h - 2);

                g2.setColor(pressed ? new Color(175, 175, 175) : new Color(60, 60, 60));
                g2.drawLine(1, h - 2, w - 2, h - 2);
                g2.drawLine(w - 2, 1, w - 2, h - 2);

                //文字：白字加右下角影子
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String t = getText();
                int tx = (w - fm.stringWidth(t)) / 2;

                if (subText == null) {
                    int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                    drawTextShadow(g2, t, tx, ty);
                } else {
                    int ty = h / 2 - 4;
                    drawTextShadow(g2, t, tx, ty);

                    Font small = getFont().deriveFont(Font.PLAIN, Math.max(11f, getFont().getSize() - 5f));
                    g2.setFont(small);
                    FontMetrics sm = g2.getFontMetrics();
                    String s = subText;
                    drawShadow(g2, s, (w - sm.stringWidth(s)) / 2, ty + sm.getAscent() + 3,
                            new Color(215, 215, 215));
                }

                g2.dispose();
            }
        };

        b.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setPreferredSize(new Dimension(300, sub == null ? 44 : 56));
        b.setMaximumSize(new Dimension(300, sub == null ? 44 : 56));
        return b;
    }

    //白字 + 影子
    private static void drawTextShadow(Graphics2D g2, String text, int x, int y) {
        drawShadow(g2, text, x, y, Color.WHITE);
    }

    private static void drawShadow(Graphics2D g2, String text, int x, int y, Color color) {
        g2.setColor(new Color(0, 0, 0, 190));
        g2.drawString(text, x + 2, y + 2);
        g2.setColor(color);
        g2.drawString(text, x, y);
    }
}
