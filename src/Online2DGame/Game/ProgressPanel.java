package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

//生成、读取、保存世界时的进度界面，跟菜单同一套泥土背景和灰色控件
public class ProgressPanel extends MenuPanel {

    private final JLabel statusLabel;
    private final ProgressBar bar;

    public ProgressPanel(String titleText, String initialStatus) {
        setLayout(new GridBagLayout());

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = title(titleText);
        title.setFont(new Font("微软雅黑", Font.BOLD, 32));
        box.add(title);
        box.add(Box.createVerticalStrut(32));

        statusLabel = new JLabel(initialStatus);
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(statusLabel);
        box.add(Box.createVerticalStrut(18));

        bar = new ProgressBar();
        box.add(bar);
        box.add(Box.createVerticalStrut(16));

        JLabel note = new JLabel("请稍等，不要关闭游戏");
        note.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        note.setForeground(new Color(225, 225, 225));
        note.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(note);

        add(box);
        setProgress(0, initialStatus);
    }

    //进度和当前阶段
    public void setProgress(int percent, String status) {
        bar.setValue(percent);
        if (status != null) statusLabel.setText(status);
    }

    private static class ProgressBar extends JComponent {
        private int value = 0;

        ProgressBar() {
            setPreferredSize(new Dimension(560, 30));
            setMaximumSize(new Dimension(560, 30));
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        void setValue(int v) {
            if (v < 0) v = 0;
            if (v > 100) v = 100;
            value = v;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            int w = getWidth();
            int h = getHeight();
            BufferedImage tex = MenuPanel.buttonTile();

            //黑色外框和暗色槽底
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(45, 45, 45));
            g2.fillRect(2, 2, w - 4, h - 4);

            //已经完成的进度，用菜单按钮的灰色噪点底
            int fillW = (w - 4) * value / 100;
            if (fillW > 0) {
                g2.setClip(2, 2, fillW, h - 4);
                for (int y = 2; y < h - 2; y += 16) {
                    for (int x = 2; x < 2 + fillW; x += 16) {
                        g2.drawImage(tex, x, y, null);
                    }
                }
                g2.setClip(null);
            }

            //内框的立体感
            g2.setColor(new Color(20, 20, 20));
            g2.drawLine(2, 2, w - 3, 2);
            g2.drawLine(2, 2, 2, h - 3);
            g2.setColor(new Color(100, 100, 100));
            g2.drawLine(2, h - 3, w - 3, h - 3);
            g2.drawLine(w - 3, 2, w - 3, h - 3);

            //百分比
            String text = value + "%";
            g2.setFont(new Font("微软雅黑", Font.BOLD, 16));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(text)) / 2;
            int ty = (h + fm.getAscent() - fm.getDescent()) / 2;

            g2.setColor(new Color(0, 0, 0, 190));
            g2.drawString(text, tx + 1, ty + 1);
            g2.setColor(Color.WHITE);
            g2.drawString(text, tx, ty);

            g2.dispose();
        }
    }
}
