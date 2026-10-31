package ThreadGame;

import java.awt.Image;
import java.util.Random;

public class Ball {

    private Random random=new Random();
    public int high=50, wide=50, speed, x, y;
    public boolean dead,isPlayerBullet;
    public Image img;

    public Ball(Image img,int x,int y,int speed,int high,int wide){
        this.img=img;
        this.x=x;
        this.y=y;
        this.speed=speed;
        this.high=high;
        this.wide=wide;
    }

    public Ball(Image img){
        this.img=img;
        this.x=random.nextInt(0,750);
        this.y=-high;
        this.speed=random.nextInt(1,4);
    }

    public void move(){
        if (y>=860||y<=-100){
            dead=true;
        }
        y+=speed;
    }

    public boolean hit(Ball other){
        int pad=0;
        return  x+pad<other.x+other.wide-pad
                &&x+wide-pad>other.x+pad
                &&y+pad<other.y+other.high-pad
                &&y+high-pad>other.y+pad;
    }

    public boolean hitPlayer(Player other){
        int pad=5;
        return  x+pad<other.x+other.size-pad
                &&x+wide-pad>other.x+pad
                &&y+pad<other.y+other.size-pad
                &&y+high-pad>other.y+pad;
    }
}