package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.IntConsumer;

//创建世界：起名字、选宽度，不弹系统对话框
public class CreateWorldPanel extends MenuPanel {

    private final JTextField nameField;
    private final SizeSlider widthSlider;
    private final JLabel widthValue;

    public CreateWorldPanel() {
        setLayout(new GridBagLayout());

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = title("创建新的世界");
        title.setFont(new Font("微软雅黑", Font.BOLD, 32));
        box.add(title);
        box.add(Box.createVerticalStrut(24));

        box.add(plainLabel("世界名称"));
        box.add(Box.createVerticalStrut(8));

        nameField = new MenuTextField("新的世界");
        nameField.setPreferredSize(new Dimension(420, 44));
        nameField.setMaximumSize(new Dimension(420, 44));
        nameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(nameField);
        box.add(Box.createVerticalStrut(22));

        box.add(plainLabel("世界宽度"));
        box.add(Box.createVerticalStrut(4));

        widthValue = plainLabel("");
        widthValue.setFont(new Font("微软雅黑", Font.BOLD, 22));
        box.add(widthValue);
        box.add(Box.createVerticalStrut(4));

        widthSlider = new SizeSlider(GameApp.DEFAULT_WORLD_WIDTH, value -> updateWidthValue(value));
        box.add(widthSlider);
        box.add(Box.createVerticalStrut(4));

        JLabel hint = new JLabel("最小 " + GameApp.MIN_WORLD_WIDTH + " 格，最大 "
                + GameApp.MAX_WORLD_WIDTH + " 格；高度固定 " + GameApp.WORLD_HEIGHT + " 格");
        hint.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        hint.setForeground(new Color(225, 225, 225));
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(hint);
        box.add(Box.createVerticalStrut(24));

        JButton create = button("创建世界");
        create.addActionListener(e -> createWorld());
        box.add(create);
        box.add(Box.createVerticalStrut(10));

        JButton back = button("返回");
        back.addActionListener(e -> GameApp.showWorldList());
        box.add(back);

        add(box);
        updateWidthValue(widthSlider.getValue());
    }

    private void updateWidthValue(int value) {
        widthValue.setText(value + " 格");
    }

    private void createWorld() {
        String raw = nameField.getText() == null ? "" : nameField.getText().trim();
        if (raw.isEmpty()) raw = "新的世界";

        if (SaveManager.nameTaken(raw)) {
            StyledDialog.message(this, "名字重复", "已经有叫「" + raw + "」的世界了，换一个名字。");
            return;
        }

        GameApp.startNewWorld(raw, widthSlider.getValue());
    }

    private static JLabel plainLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 18));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    //世界宽度滑块，范围 500~2000，一次跳 100 格
    private static class SizeSlider extends JComponent {
        private static final int STEP = 100;
        private static final int MARGIN = 12;

        private int value;
        private final IntConsumer onChange;

        SizeSlider(int initial, IntConsumer onChange) {
            this.onChange = onChange;
            setValue(initial);

            setPreferredSize(new Dimension(420, 46));
            setMaximumSize(new Dimension(420, 46));
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    updateFromMouse(e.getX());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    updateFromMouse(e.getX());
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);

            addMouseWheelListener(e -> setValue(value - e.getWheelRotation() * STEP));
        }

        int getValue() {
            return value;
        }

        void setValue(int v) {
            int min = GameApp.MIN_WORLD_WIDTH;
            int max = GameApp.MAX_WORLD_WIDTH;

            if (v < min) v = min;
            if (v > max) v = max;
            v = min + ((v - min + STEP / 2) / STEP) * STEP;
            if (v > max) v = max;

            if (v == value) return;

            value = v;
            onChange.accept(value);
            repaint();
        }

        private void updateFromMouse(int mouseX) {
            int usable = Math.max(1, getWidth() - MARGIN * 2);
            double f = (mouseX - MARGIN) / (double) usable;

            if (f < 0) f = 0;
            if (f > 1) f = 1;

            int min = GameApp.MIN_WORLD_WIDTH;
            int max = GameApp.MAX_WORLD_WIDTH;
            int raw = min + (int) Math.round(f * (max - min));

            setValue(raw);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            int w = getWidth();
            int h = getHeight();
            int barH = 10;
            int barY = (h - barH) / 2;
            int usable = w - MARGIN * 2;

            BufferedImage tex = MenuPanel.buttonTile();

            //槽底：黑色边框，里面是暗灰
            g2.setColor(Color.BLACK);
            g2.fillRect(MARGIN - 1, barY - 1, usable + 2, barH + 2);

            g2.setColor(new Color(45, 45, 45));
            g2.fillRect(MARGIN, barY, usable, barH);

            //已经选中的部分：铺同样带噪点的灰色
            int min = GameApp.MIN_WORLD_WIDTH;
            int max = GameApp.MAX_WORLD_WIDTH;
            double f = (value - min) / (double) (max - min);
            int fillW = (int) Math.round(usable * f);

            if (fillW > 0) {
                g2.setClip(MARGIN, barY, fillW, barH);
                for (int y = barY; y < barY + barH; y += 16) {
                    for (int x = MARGIN; x < MARGIN + fillW; x += 16) {
                        g2.drawImage(tex, x, y, null);
                    }
                }
                g2.setClip(null);
            }

            //滑块手柄
            int handleW = 18;
            int handleH = 28;
            int hx = MARGIN + (int) Math.round((usable - handleW) * f);
            int hy = (h - handleH) / 2;

            g2.setClip(hx, hy, handleW, handleH);
            for (int y = 0; y < handleH; y += 16) {
                for (int x = 0; x < handleW; x += 16) {
                    g2.drawImage(tex, hx + x, hy + y, null);
                }
            }
            g2.setClip(null);

            g2.setColor(new Color(255, 255, 255, 36));
            g2.fillRect(hx, hy, handleW, handleH);

            g2.setColor(Color.BLACK);
            g2.drawRect(hx, hy, handleW - 1, handleH - 1);
            g2.setColor(new Color(180, 180, 180));
            g2.drawLine(hx + 1, hy + 1, hx + handleW - 2, hy + 1);
            g2.drawLine(hx + 1, hy + 1, hx + 1, hy + handleH - 2);
            g2.setColor(new Color(55, 55, 55));
            g2.drawLine(hx + 1, hy + handleH - 2, hx + handleW - 2, hy + handleH - 2);
            g2.drawLine(hx + handleW - 2, hy + 1, hx + handleW - 2, hy + handleH - 2);

            g2.dispose();
        }
    }
}
