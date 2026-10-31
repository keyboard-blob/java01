package Draw;
//头文件
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.Random;

public class DrawListener implements MouseListener, ActionListener, MouseMotionListener {
    public Graphics gr;

    //声明、定义变量
    public int x1,y1,x2,y2,x3,y3,lX,lY;
    private boolean bol=(true);
    public String name;
    public Color color;
    public Shapes[] shapeArr=new Shapes[1000000];
    public int index = 0;

    public void actionPerformed(ActionEvent e){

        name = e.getActionCommand();
        String cmd = e.getActionCommand();

        if ("全部擦除".equals(cmd)){    //全部涂白
            gr.setColor(Color.white);
            gr.fillRect(0,0,2000,2000);
            gr.setColor(Color.black);
            Arrays.fill(shapeArr, null);
            index=0;
        }
        //切换笔刷颜色
        else if ("红色".equals(cmd)){    //红色
            gr.setColor(Color.red);
        }
        else if ("黑色".equals(cmd)){    //黑色
            gr.setColor(Color.black);
        }
        else if ("绿色".equals(cmd)){    //绿色
            gr.setColor(Color.GREEN);
        }
        else if ("蓝色".equals(cmd)){    //绿色
            gr.setColor(Color.blue);
        }
        else if ("分型三角".equals(cmd)) {
            start();
        }
    }


    //生成分型三角
    public void start(){


        Random random=new Random();

        //定义随机数变量
        int ax=random.nextInt(1000);
        int ay=random.nextInt(800);
        int bx=random.nextInt(1000);
        int by=random.nextInt(800);
        int cx=random.nextInt(1000);
        int cy=random.nextInt(800);
        int dx=random.nextInt(1000);
        int dy=random.nextInt(800);

        int px=0;
        int py=0;

        //随机生成点
        for (int i=0;i<80000;i++) {
            int dice = random.nextInt(4);

            if (dice==0){
                px=(ax+px)/2;
                py=(ay+py)/2;
            }else if(dice==1){
                px=(bx+px)/2;
                py=(by+py)/2;
            }else if(dice==2){
                px=(dx+px)/2;
                py=(dy+py)/2;
            } else {
                px=(cx+px)/2;
                py=(cy+py)/2;
            }

            gr.drawLine(px,py,px,py);
        }

    }
    public void mouseClicked(MouseEvent e){
        int clicks=e.getClickCount();
        if (clicks==1){
            System.out.println(e.getX()+"单击点击"+e.getX());
            //获取点击位置坐标
            x3=e.getX();
            y3=e.getY();

            if("任意三角".equals(name)) {//封闭任意三角形
                gr.drawLine(x1, y1, x3, y3);
                gr.drawLine(x2, y2, x3, y3);
                Shapes shape=new Shapes(color,name,x1,y1,x2,y2,x3,y3);
                shapeArr[index]=shape;
                index++;
                bol=true;
                System.out.println("画线 x:"+x1+"~"+x3+" y:"+y1+"~"+y3);}
            else if ("多边形".equals(name)){    //封闭多边形
                Shapes shape=new Shapes(color,name,x2,y2,x3,y3);
                shapeArr[index]=shape;
                index++;
                gr.drawLine(x2, y2, x3, y3);
                System.out.println("画线 x:"+x3+"~"+x2+" y:"+y3+"~"+y2);
                x2=x3;
                y2=y3;

            }
        }else if (clicks==2&&"多边形".equals(name)){
            System.out.println(e.getX()+"双击点击"+e.getX());
            gr.drawLine(x1, y1, x3, y3);
            Shapes shape=new Shapes(color,name,x1,y1,x3,y3);
            shapeArr[index]=shape;
            index++;
            bol=true;
        }
    }
    public void mousePressed(MouseEvent e){

        if ("曲线".equals(name)) {
            lX=e.getX();
            lY=e.getY();

            return;}
        if (bol){
            //获取按住位置坐标
            x1=e.getX();
            y1=e.getY();
            System.out.println("按住 x:"+x1+" y:"+y1);}else {
            System.out.println("按住");
        }
        if ("多边形".equals(name)) {
            return;
        }
    }
    public void mouseReleased(MouseEvent e){
        if (bol){
            //获取松开位置坐标
            x2=e.getX();
            y2=e.getY();
            System.out.println("松开 x:"+x2+" y:"+y2);}else {
            System.out.println("松开");
        }


        //松开时，根据当前模式选择输出
        if ("矩形".equals(name)){    //矩形

            //画四条线，构成矩形
            gr.drawLine(x1,y1,x1,y2);
            gr.drawLine(x1,y1,x2,y1);
            gr.drawLine(x2,y2,x1,y2);
            gr.drawLine(x2,y2,x2,y1);
            Shapes shape=new Shapes(color,name,x1,y1,x2,y2);
            shapeArr[index]=shape;
            index++;

        }
        else if("直线".equals(name)){    //直线
            //画一条连接按下和松开两点坐标的线
            gr.drawLine(x1,y1,x2,y2);
            Shapes shape=new Shapes(color,name,x1,y1,x2,y2);
            shapeArr[index]=shape;
            index++;

        }else if ("等腰三角".equals(name)){  //三角形

            //画三条线，构成等腰三角形
            gr.drawLine(x1,y2,x2,y2);
            gr.drawLine((x2+x1)/2,y1,x2,y2);
            gr.drawLine((x2+x1)/2,y1,x1,y2);
            Shapes shape=new Shapes(color,name,x1,y1,x2,y2);
            shapeArr[index]=shape;
            index++;

        }else if ("任意三角".equals(name)){    //任意三角形
            gr.drawLine(x1, y1, x2, y2);
            bol=false;
        }
        else if ("多边形".equals(name)){   //多边形
            if (bol){
                Shapes shape=new Shapes(color,name,x1,y1,x2,y2);
                shapeArr[index]=shape;
                index++;
                gr.drawLine(x1, y1, x2, y2);
                bol=false;
            }
        }

        if ("多边形".equals(name)) {
            return;
        }

    }
    public void mouseDragged(MouseEvent e){
        if ("曲线".equals(name)) {
            int x = e.getX();
            int y = e.getY();
            gr.drawLine(x,y,lX,lY);
            Shapes shape=new Shapes(color,name, e.getX(), e.getY(),lX,lY);
            shapeArr[index]=shape;
            index++;
            lX = x;
            lY = y;
        }
    }
    public void mouseMoved(MouseEvent e){}
    public void mouseEntered(MouseEvent e){}
    public void mouseExited(MouseEvent e){}

}
