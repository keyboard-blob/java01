package Minesweeper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UI {

    public void ui(){
        JFrame jf=new JFrame();
        jf.setSize(1080,750);
        jf.setLocationRelativeTo(null);
        jf.setDefaultCloseOperation(3);
        jf.setTitle("扫雷");
        Color verylightgray=new Color(220,220,220);
        Color lightgray=new Color(200,200,200);
        Color lightgray2=new Color(180,180,180);
        Color purple=new Color(200,0,240);
        Color lpurple=new Color(200,0,200);

        JPanel butpanel=new JPanel();
        butpanel.setPreferredSize(new Dimension(0,40));
        jf.add(butpanel,BorderLayout.NORTH);
        butpanel.setBackground(lightgray);

        JPanel difpanel=new JPanel();
        difpanel.setPreferredSize(new Dimension(80,0));
        jf.add(difpanel,BorderLayout.EAST);
        difpanel.setBackground(lightgray2);

        MPanel gamepanel=new MPanel();
        gamepanel.setBackground(verylightgray);
        jf.add(gamepanel,BorderLayout.CENTER);
        GameListener listener = new GameListener(gamepanel);
        gamepanel.addMouseListener(listener);

        JLabel flagLabel = new JLabel("🚩 " + gamepanel.bomb);
        gamepanel.flagLabel = flagLabel;
        butpanel.add(flagLabel);

        JButton jbt=new JButton("重新开始");
        jbt.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gamepanel.restartGame();
            }
        });
        butpanel.add(jbt);

        String[] name={"初级","中级","专家"};

        for (int i=0;i<name.length;i++){
            JButton jbt2 =new JButton(name[i]);
            difpanel.add(jbt2);
            jbt2.addActionListener(listener);
        }

        JLabel timerLabel = new JLabel("⏱ 0s");
        gamepanel.timerLabel = timerLabel;
        butpanel.add(timerLabel);


        jf.setVisible(true);

    }

    public static void main(String[] args) {
        UI ui=new UI();
        ui.ui();
    }

}
