package ThreadGame;

import javax.swing.*;
import java.awt.*;

public class GameUI {

    public void initUI() {
        JFrame jf = new JFrame();
        jf.setSize(800, 800);
        jf.setTitle("线程游戏");
        jf.setLocationRelativeTo(null);
        jf.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        GameListener listener = new GameListener();
        GamePanel panel = new GamePanel(listener);
        jf.add(panel);

        jf.addMouseListener(listener);
        jf.addKeyListener(listener);
        jf.setFocusable(true);

        jf.setVisible(true);
        jf.requestFocus();

        RefreshThread thread = new RefreshThread(panel, listener);
        thread.start();
    }

    public static void main(String[] args) {
        GameUI ui=new GameUI();
        ui.initUI();
    }
}