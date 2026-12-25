package Online2DGame.Game;

import java.awt.Color;

//一粒小粒子，撒骨粉的时候用来出效果
public class Particle {

    public double x;
    public double y;
    public double vx;
    public double vy;

    //还能活几帧
    public int life;

    //整条命多长，算淡出用
    public int maxLife;

    public Color color;

    //多大一颗，单位像素
    public int size;

    //画成四棱星还是小方块
    public boolean star;

    //雪花状的小粒子（TNT 黑烟用，别画成四棱星）
    public boolean snowflake;

    //会不会往下落，飘着的就不落
    public boolean gravity = true;

    //带贴图的那种碎屑，没有就画纯色
    public java.awt.image.BufferedImage image;

    public Particle(double x, double y, double vx, double vy, int life, Color color, int size) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.color = color;
        this.size = size;
    }
}