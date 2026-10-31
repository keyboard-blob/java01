package Minesweeper;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameListener extends MouseAdapter implements ActionListener {

    public MPanel panel;
    public String name;
    public int x=-1,y=-1,X0,Y0,LINE,SIZE,bomb;

    public GameListener(MPanel panel) {
        this.panel=panel;
    }


    @Override
    public void mousePressed(MouseEvent e) {

        System.out.println("点击");
        x = e.getX();
        y = e.getY();

        if (e.getButton() == MouseEvent.BUTTON1) {
            panel.placePiece(x, y);

        } else if (e.getButton() == MouseEvent.BUTTON3) {
            panel.flag(x, y);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        name = e.getActionCommand();

        if (name.equals("初级")||name.equals("中级")||name.equals("专家")){
            switch (name){
                case "初级":
                    X0=360;
                    Y0=160;
                    LINE=10;
                    SIZE=30;
                    bomb=10;
                    break;
                case "中级":
                    X0=255;
                    Y0=85;
                    LINE=17;
                    SIZE=30;
                    bomb=40;
                    break;
                case "专家":
                    X0=175;
                    Y0=5;
                    LINE=23;
                    SIZE=30;
                    bomb=99;
                    break;
            }
            panel.difficulty(X0,Y0,LINE,SIZE,bomb);
        }
    }
}
