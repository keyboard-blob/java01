package ThreadGame;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;

public class Player {
    public int x=400,y=700,size=50;
    public boolean up,dw,lf,rt;
    public Image img;

    public Player() {
        try {
            img = ImageIO.read(new File("C:\\Users\\Administrator\\Desktop\\编程图片素材\\BHIJJAHJHBICF-zPVz4NLfES aaa.PNG"));
        } catch (Exception e) {
            System.out.println("图片加载失败：" + e.getMessage());
        }
    }

    public void draw(Graphics g) {
        if (img!=null) {
            g.drawImage(img,x,y,size,size,null);
        } else{
            g.setColor(Color.black);
            g.fillRect(x,y,size,size);
        }
    }

    public void move(){
        int speed=GameListener.fever?8:5;

        if (up){
            y-=speed;
        }if (dw){
            y+=speed;
        }if (lf){
            x-=speed;
        }if (rt){
            x+=speed;
        }
    }
}
