package zd0724;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class Login{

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

        jbu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String inputUser = jtf.getText();
                String inputPass = jtf2.getText();

                String AUser = "abc";
                String APass = "123456";

                String BUser = "def";
                String BPass = "654321";

                if (inputUser.equals(AUser) && inputPass.equals(APass)){
                    JOptionPane.showMessageDialog(null,"登录成功！");
                }else if (inputUser.equals(BUser) && inputPass.equals(BPass)){
                    JOptionPane.showMessageDialog(null,"登录成功！");
                }

                else {
                    JOptionPane.showMessageDialog(null,"账号或密码错误，请重新输入");
                }
            }
        });

        jf.setVisible(true);

    }

    public static void main(String[] args) {
        Login lo = new Login();
        lo.UI();
    }

}
