package gomoku;

import javax.swing.*;
import java.awt.*;

public class GameUI {

    public void initUI() {
        JFrame jf = new JFrame();
        jf.setSize(900,800);
        jf.setTitle("五子棋");
        jf.setLocationRelativeTo(null);
        jf.setDefaultCloseOperation(3);
        MPanel gamepanel = new MPanel();
        GameListener listener = new GameListener(gamepanel);
        gamepanel.addMouseListener(listener);
        jf.add(gamepanel,BorderLayout.CENTER);
        Color purple=new Color(200,0,240);
        Color ly=new Color(203,167,13);
        Color y=new Color(180,130,0);
        gamepanel.setBackground(ly);

        String[] name={"单人游戏","双人游戏","悔棋","复盘"};

        JPanel butpanel=new JPanel();
        jf.add(butpanel,BorderLayout.EAST);
        butpanel.setBackground(y);
        butpanel.setPreferredSize(new Dimension(100,0));

        for (int i=0;i<name.length;i++){
            JButton jbt=new JButton(name[i]);
            butpanel.add(jbt);
            jbt.addActionListener(listener);
        }

        jf.setVisible(true);
        gamepanel.addMouseListener(listener);


    }

    public static void main(String[] args) {
        GameUI ui=new GameUI();
        ui.initUI();
    }

}
