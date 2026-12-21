package Online2DGame.Game;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

//程序入口：主菜单 -> 存档列表 -> 进游戏
public class GameApp {

    //游戏名，想换就改这一处
    public static final String GAME_TITLE = "方寸世界";

    private static JFrame frame;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameApp::launch);
    }

    public static void launch() {
        frame = new JFrame(GAME_TITLE);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(612, 635);
        frame.setLocationRelativeTo(null);

        //关窗口前把当前世界存一下
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (frame.getContentPane() instanceof GamePanel) {
                    ((GamePanel) frame.getContentPane()).saveQuietly();
                }
            }
        });

        showMainMenu();
        frame.setVisible(true);
    }

    public static void showMainMenu() {
        show(new MainMenuPanel());
    }

    public static void showWorldList() {
        show(new WorldListPanel());
    }

    public static void showSettings() {
        show(new SettingsPanel());
    }

    //新建一个世界并进去
    public static void startNewWorld(String name) {
        GamePanel panel = new GamePanel();
        panel.setSaveInfo(name, System.currentTimeMillis());
        panel.saveQuietly();        // 新世界先落一次盘
        showGame(panel, name);
    }

    //读档进游戏
    public static void loadWorld(String name) {
        GameSave save = SaveManager.read(name);

        if (save == null) {
            JOptionPane.showMessageDialog(frame, "这个存档读不出来了。",
                    "读档失败", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GamePanel panel = new GamePanel(save);
        panel.setSaveInfo(save.name, save.created);
        showGame(panel, save.name);
    }

    private static void showGame(GamePanel panel, String name) {
        frame.setContentPane(panel);
        frame.setTitle(GAME_TITLE + " - " + name);
        frame.revalidate();
        frame.repaint();
        panel.requestFocusInWindow();
    }

    private static void show(JPanel panel) {
        frame.setContentPane(panel);
        frame.setTitle(GAME_TITLE);
        frame.revalidate();
        frame.repaint();
    }
}
