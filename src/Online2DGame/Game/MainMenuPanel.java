package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;

//主界面：单人游戏 / 设置 / 退出
public class MainMenuPanel extends MenuPanel {

    public MainMenuPanel() {
        setLayout(new GridBagLayout());

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = title(GameApp.GAME_TITLE);
        title.setFont(new Font("微软雅黑", Font.BOLD, 40));
        box.add(title);
        box.add(Box.createVerticalStrut(46));

        JButton single = button("单人游戏");
        single.addActionListener(e -> GameApp.showWorldList());
        box.add(single);
        box.add(Box.createVerticalStrut(12));

        JButton settings = button("设置");
        settings.addActionListener(e -> GameApp.showSettings());
        box.add(settings);
        box.add(Box.createVerticalStrut(12));

        JButton quit = button("退出游戏");
        quit.addActionListener(e -> System.exit(0));
        box.add(quit);

        add(box);
    }
}
