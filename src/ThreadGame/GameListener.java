package ThreadGame;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.*;
import java.util.ArrayList;

public class GameListener implements MouseListener, KeyListener {

    public ArrayList<long[]> booms=new ArrayList<>();
    public ArrayList<Ball> threads=new ArrayList<>();
    public static ArrayList<Integer> highScores=new ArrayList<>(),recentScores=new ArrayList<>();
    public Player player=new Player();
    public static boolean firing=false,gameOver=false,fever=false,gamePause=false;
    public static int score=0;
    public Image enemyImg, bulletImg,boomImg;
    public static int killCount=0;
    public static long feverEndTime=0;
    private static final String HIGH_FILE="highscores.txt";
    private static final String RECENT_FILE="recentscores.txt";

    public GameListener(){
        try{
            enemyImg = ImageIO.read(new File("C:\\Users\\Administrator\\Desktop\\编程图片素材\\BHIJJAHJHBICF-zPVz4NLfES (2).PNG"));
            bulletImg = ImageIO.read(new File("C:\\Users\\Administrator\\Desktop\\编程图片素材\\BHIJJAHJHBICF-zPVz4NLfESbbb.PNG"));
            boomImg = ImageIO.read(new File("C:\\Users\\Administrator\\Desktop\\编程图片素材\\BHJAAHIAGIEIF-1yQDVQu87J.PNG"));
        }catch(Exception e){
            System.out.println("图片加载失败："+e.getMessage());
        }
        highScores=loadFromFile(HIGH_FILE);
        recentScores=loadFromFile(RECENT_FILE);
    }

    private static void saveToFile(String path,ArrayList<Integer>list){
        try {
            BufferedWriter bw=new BufferedWriter(new FileWriter(path));
            for (int s:list){
                bw.write(s+"\n");
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("保存失败："+path);
        }
    }

    public static void saveScores(){
        saveToFile(HIGH_FILE,highScores);
        saveToFile(RECENT_FILE,recentScores);
    }

    private static ArrayList<Integer>loadFromFile(String path){
        ArrayList<Integer>list=new ArrayList<>();
        try {
            File f=new File(path);
            if (!f.exists()){
                return list;
        }
            BufferedReader br=new BufferedReader(new  FileReader(f));
            String line;
            while ((line=br.readLine())!=null) {
                if (!line.isEmpty()){
                    list.add(Integer.parseInt(line));
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("读取失败："+path);
        }
        return list;
    }

    private void addBullet(int x,int y) {
        Ball b=new Ball(bulletImg,x,y,-30,10,10);
        b.isPlayerBullet=true;
        threads.add(b);
    }

    private void restart(){
        gameOver=false;
        score=0;
        killCount=0;
        fever=false;
        feverEndTime=0;
        firing=true;

        threads.clear();
        booms.clear();

        player.x=400;
        player.y=700;
        player.up=false;
        player.dw=false;
        player.lf=false;
        player.rt=false;

        GamePanel.time=0;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (GamePanel.gameStart){
            switch (key) {
                case KeyEvent.VK_W:
                    player.up = true;
                    break;
                case KeyEvent.VK_S:
                    player.dw = true;
                    break;
                case KeyEvent.VK_A:
                    player.lf = true;
                    break;
                case KeyEvent.VK_D:
                    player.rt = true;
                    break;
            }
        }
        if (key == KeyEvent.VK_SPACE) {
            if (!GamePanel.gameStart) {
                firing = true;
                GamePanel.gameStart = true;
            }else if (gameOver) {
                restart();
            }else{
                gamePause=!gamePause;
            }
        }
        if (key==KeyEvent.VK_J){
            if (fever){
                addBullet(player.x-10,player.y);
                addBullet(player.x+20,player.y);
                addBullet(player.x+50,player.y);
            } else{
                addBullet(player.x+20,player.y);
            }
        }


    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key=e.getKeyCode();
        if (GamePanel.gameStart){
            switch (key) {
                case KeyEvent.VK_W:
                    player.up=false;
                    break;
                case KeyEvent.VK_S:
                    player.dw=false;
                    break;
                case KeyEvent.VK_A:
                    player.lf=false;
                    break;
                case KeyEvent.VK_D:
                    player.rt=false;
                    break;
            }
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void keyTyped(KeyEvent e) {

    }
}