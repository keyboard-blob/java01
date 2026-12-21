package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.image.BufferedImage;

//跟菜单按钮一个风格的输入框：灰色噪点底、黑边、左上暗右下亮
public class MenuTextField extends JTextField {

    public MenuTextField(String text) {
        super(text);
        setOpaque(false);
        setFont(new Font("微软雅黑", Font.PLAIN, 18));
        setForeground(Color.WHITE);
        setCaretColor(Color.WHITE);
        setSelectionColor(new Color(115, 115, 115));
        setSelectedTextColor(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                SwingUtilities.invokeLater(MenuTextField.this::selectAll);
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        BufferedImage tex = MenuPanel.buttonTile();

        for (int y = 0; y < getHeight(); y += 16) {
            for (int x = 0; x < getWidth(); x += 16) {
                g2.drawImage(tex, x, y, null);
            }
        }

        //输入框比按钮稍微压暗一点，看着像能写字的槽
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();

        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();

        g2.setColor(Color.BLACK);
        g2.drawRect(0, 0, w - 1, h - 1);

        g2.setColor(new Color(45, 45, 45));
        g2.drawLine(1, 1, w - 2, 1);
        g2.drawLine(1, 1, 1, h - 2);

        g2.setColor(new Color(180, 180, 180));
        g2.drawLine(1, h - 2, w - 2, h - 2);
        g2.drawLine(w - 2, 1, w - 2, h - 2);
        g2.dispose();
    }
}
