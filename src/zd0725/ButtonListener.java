package zd0725;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ButtonListener implements ActionListener {
    public String name1="aaa";
    public String password1="666";

    public String name2="zzz";
    public String password2="888";

    public JTextField userText;
    public JTextField passText;


    public void actionPerformed(ActionEvent e){
        String userName =userText.getText();
        String userpass =passText.getText();

        if ((name1.equals(userName) && password1.equals(userpass)) || (name2.equals(userName) && password2.equals(userpass))){
            {
                JOptionPane.showMessageDialog(null, "登录成功！");
            }
        }

        else{
            JOptionPane.showMessageDialog(null,"登录失败");
        }

        }


    }
