package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;

//设置界面：先把分组搭好，具体选项以后再往里加
public class SettingsPanel extends MenuPanel {

    public SettingsPanel() {
        setLayout(new GridBagLayout());

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = title("设置");
        box.add(title);
        box.add(Box.createVerticalStrut(34));

        box.add(group("画面"));
        box.add(Box.createVerticalStrut(22));
        box.add(group("声音"));
        box.add(Box.createVerticalStrut(22));
        box.add(group("控制"));
        box.add(Box.createVerticalStrut(34));

        JButton back = button("返回");
        back.addActionListener(e -> GameApp.showMainMenu());
        box.add(back);

        add(box);
    }

    //一个分组：标题加一行“暂无”，以后有选项了往这里塞
    private JComponent group(String name) {
        JPanel g = new JPanel();
        g.setOpaque(false);
        g.setLayout(new BoxLayout(g, BoxLayout.Y_AXIS));
        g.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel head = new JLabel(name);
        head.setFont(new Font("微软雅黑", Font.BOLD, 20));
        head.setForeground(Color.WHITE);
        head.setAlignmentX(Component.CENTER_ALIGNMENT);
        g.add(head);

        JLabel note = new JLabel("暂时没有可以调整的项目");
        note.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        note.setForeground(new Color(235, 235, 235));
        note.setAlignmentX(Component.CENTER_ALIGNMENT);
        g.add(note);

        return g;
    }
}
