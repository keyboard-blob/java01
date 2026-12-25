package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;

//主界面：单人游戏 / 设置 / 退出
public class MainMenuPanel extends MenuPanel {

    //效果不满意就把这里改成 false，切回原来的字体标题
    private static final boolean USE_PIXEL_TITLE = true;

    public MainMenuPanel() {
        setLayout(new GridBagLayout());

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = USE_PIXEL_TITLE
                ? new PixelTitleLabel(GameApp.GAME_TITLE_EN, GameApp.GAME_EDITION)
                : new MinecraftTitleLabel(GameApp.GAME_TITLE_EN, GameApp.GAME_EDITION);
        box.add(title);
        box.add(Box.createVerticalStrut(16));

        JButton single = button("单人游戏");
        single.addActionListener(e -> GameApp.showWorldList());
        box.add(single);
        box.add(Box.createVerticalStrut(12));

        //临时的下界地形预览入口，后面接传送门后可以删掉
        JButton netherPreview = button("下界预览（临时）");
        netherPreview.addActionListener(e -> GameApp.startNetherPreview());
        box.add(netherPreview);
        box.add(Box.createVerticalStrut(12));

        JButton endPreview = button("末地预览（临时）");
        endPreview.addActionListener(e -> GameApp.startEndPreview());
        box.add(endPreview);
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
