package zd0725;
import java.awt.*;
import javax.swing.*;

public class Login {
    public void UI(){
        JFrame jf = new JFrame();
        jf.setSize(420,400);
        jf.setTitle("登录界面");
        jf.setLocationRelativeTo(null);
        jf.setDefaultCloseOperation(3);

        FlowLayout flow = new FlowLayout();
        jf.setLayout(flow);

        ImageIcon image = new ImageIcon("C:\\Users\\Administrator\\Desktop\\BHIEIIBJDEEHC-7pJ4msNy2X.png");
        JLabel jla = new JLabel(image);
        Dimension si = new Dimension(410,250);
        jla.setPreferredSize(si);
        jf.add(jla);

        JLabel user = new JLabel("账号");
        jf.add(user);

        JTextField jtf = new JTextField();
        Dimension dm =new Dimension(360,30);
        jtf.setPreferredSize(dm);
        jf.add(jtf);

        JLabel password = new JLabel("密码");
        jf.add(password);

        JTextField jtf2 = new JTextField(20);
        Dimension dm2 =new Dimension(360,20);
        jtf2.setPreferredSize(dm2);
        jf.add(jtf2);


        JButton jbu = new JButton("登陆");
        jf.add(jbu);


        ButtonListener listener =new ButtonListener();
        jbu.addActionListener(listener);
        listener.userText = jtf;
        listener.passText = jtf2;


        jf.setVisible(true);
    }

    public static void main(String[] args) {
        Login lo = new Login();
        lo.UI();
    }
}
