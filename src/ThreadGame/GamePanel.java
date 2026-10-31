package ThreadGame;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;

public class GamePanel extends JPanel {

    public GameListener listener;
    public Image bg;
    public static double time=0;
    public static boolean gameStart=false;

    public GamePanel(GameListener listener) {
        this.listener=listener;
        try {
            bg = ImageIO.read(new File("C:\\Users\\Administrator\\Desktop\\编程图片素材\\BHIJJAJGCBJHA-hVfvRrQER1.PNG"));
        } catch (Exception e) {
            System.out.println("背景加载失败：" + e.getMessage());
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (bg!=null) {
            g.drawImage(bg,0,0,800,800,null);
        }else {
            g.setColor(Color.white);
            g.fillRect(0,0,800,800);
        }

        for (Ball t:listener.threads) {
            if (t.img!=null) {
                g.drawImage(t.img,t.x,t.y,t.wide,t.high,null);
            }else {
                g.setColor(Color.black);
                g.fillOval(t.x,t.y,t.wide,t.high);
            }
        }

        if (listener.boomImg!=null) {
            for (long[]b:listener.booms){
                g.drawImage(listener.boomImg,(int) b[0],(int) b[1],60,60,null);
            }
        }

        listener.player.draw(g);

        g.setColor(Color.white);
        g.setFont(new Font("",Font.BOLD,30));
        g.drawString((int)time+"秒",700,40);

        g.setColor(Color.white);
        g.setFont(new Font("",Font.BOLD,30));
        g.drawString("分数："+GameListener.score,20,40);

        if (GameListener.gameOver||!gameStart){
            g.setFont(new Font("微软雅黑",Font.BOLD,18));
            g.setColor(Color.WHITE);
            g.drawString("最高分",20,600);

            for (int i=0;i<GameListener.highScores.size();i++) {
                int s=GameListener.highScores.get(i);
                if (i==0){
                    g.setColor(new Color(255,165,0));
                }else if (i==1){
                    g.setColor(new Color(130,160,160));
                }else if (i == 2){
                    g.setColor(new Color(205,150,30));
                }else{
                    g.setColor(Color.WHITE);
                }
                g.drawString((i+1)+". "+s,20,625+i*25);
            }

            g.setColor(Color.WHITE);
            g.drawString("最近得分",220,600);

            for (int i=0;i<GameListener.recentScores.size();i++) {
                g.setColor(Color.WHITE);
                g.drawString((i+1)+". "+GameListener.recentScores.get(i),220,625+i*25);
            }
        }

        if (GameListener.fever) {
            long remain=GameListener.feverEndTime-System.currentTimeMillis();
            g.setColor(Color.orange);
            g.setFont(new Font("微软雅黑",Font.BOLD,30));
            g.drawString("FEVER! "+(remain/1000)+"s",300,80);
        }

        if (GameListener.gameOver){
            g.setColor(Color.red);
            g.setFont(new Font("",Font.BOLD,60));
            g.drawString("游戏结束",250,370);
            g.setFont(new Font("",Font.BOLD,40));
            g.drawString("最终得分："+GameListener.score,250,440);
            g.setFont(new Font("",Font.BOLD,40));
            g.drawString("游戏时间："+(int)time+"秒",250,510);
        }
        if (!gameStart){
            g.setFont(new Font("",Font.BOLD,60));
            g.drawString("按下空格开始",210,400);
        }
    }
}