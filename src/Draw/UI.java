package Draw;

import javax.swing.*;
import java.awt.*;

public class UI {

    public void initUI(){
        JFrame jf=new JFrame();
        jf.setSize(1000,800);
        jf.setTitle("画图工具");
        jf.setLocationRelativeTo(null);
        jf.setDefaultCloseOperation(3);

        JPanel njpanel=new JPanel();
        njpanel.setBackground(Color.cyan);
        njpanel.setPreferredSize(new Dimension(0,40));
        jf.add(njpanel,BorderLayout.NORTH);

        MPanel drawPanel = new MPanel();
        drawPanel.setBackground(Color.white);
        jf.add(drawPanel,BorderLayout.CENTER);


        DrawListener listener=new DrawListener();

        String[] name={"黑色","红色","绿色","蓝色","任意三角","等腰三角","多边形","矩形","直线","曲线","分型三角","全部擦除"};

        for (int i=0;i<name.length;i++){
            JButton jbt=new JButton(name[i]);
            njpanel.add(jbt);
            jbt.addActionListener(listener);
        }

        jf.setVisible(true);

        Graphics g=drawPanel.getGraphics();
        drawPanel.addMouseListener(listener);
        drawPanel.addMouseMotionListener(listener);
        listener.gr=g;
        drawPanel.shapeArr = listener.shapeArr;
    }

    public static void main(String[] args) {
        UI ui=new UI();
        ui.initUI();
    }
}
