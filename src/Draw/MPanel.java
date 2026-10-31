package Draw;

import javax.swing.*;
import java.awt.*;

public class MPanel extends JPanel {
    public Shapes[] shapeArr;

    public void paint(Graphics g) {

        super.paint(g);

        for(int i=0;i<shapeArr.length;i++){
            Shapes shape = shapeArr[i];
            if(shape == null) break;
            shape.drawShape(g);
        }
    }
}