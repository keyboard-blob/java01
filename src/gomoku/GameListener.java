package gomoku;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameListener extends MouseAdapter implements ActionListener {

    public MPanel panel;
    public String name;
    public int x=-1,y=-1;
    public GameListener(MPanel panel) {
        this.panel=panel;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        System.out.println("点击");
        panel.placePiece(e.getX(), e.getY());
        x=e.getX();
        y=e.getY();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        name=e.getActionCommand();

        switch (name){
            case "单人游戏":
                panel.startGame();
                panel.ifoneplayer=true;
                break;
            case "双人游戏":
                panel.startGame();
            break;
            case "悔棋":
                panel.back();
                break;
            case "复盘":
                panel.review();
                break;
        }
    }
}
