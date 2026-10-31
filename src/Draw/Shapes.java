package Draw;

import java.awt.*;

public class Shapes {
    public int x1,y1,x2,y2,x3,y3;
    public Color color;
    public String name;

    public Shapes(Color color,String name,int x1,int y1,int x2,int y2,int x3,int y3){
        this.color = color;
        this.name = name;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.x3 = x3;
        this.y3 = y3;
    }
    public Shapes(Color color,String name,int x1,int y1,int x2,int y2){
        this.color = color;
        this.name = name;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }



    public void drawShape(Graphics gr) {

        if (color!=null){
            gr.setColor(color);
        } else {
            gr.setColor(Color.BLACK);
        }

        switch (name) {
            case"直线":
                gr.drawLine(x1,y1,x2,y2);
                break;
            case"矩形":
                gr.drawLine(x1,y1,x1,y2);
                gr.drawLine(x1,y1,x2,y1);
                gr.drawLine(x2,y2,x1,y2);
                gr.drawLine(x2,y2,x2,y1);
                break;
            case"等腰三角":
                gr.drawLine(x1,y2,x2,y2);
                gr.drawLine((x2+x1)/2,y1,x2,y2);
                gr.drawLine((x2+x1)/2,y1,x1,y2);
                break;
            case"任意三角":
                gr.drawLine(x1, y1, x2, y2);
                gr.drawLine(x2, y2, x3, y3);
                gr.drawLine(x1, y1, x3, y3);
                System.out.println("x"+x3+",  y"+y3);
                break;
            case"多边形":
                gr.drawLine(x1,y1,x2,y2);
                break;
            case"曲线":
                gr.drawLine(x1,y1,x2,y2);
                break;
        }
    }
}