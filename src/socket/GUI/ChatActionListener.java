package socket.GUI;

import socket.file.FileSendTask;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

//按钮监听器：发送、发文件、表情三个按钮共用，靠动作命令（actionCommand）区分
public class ChatActionListener implements ActionListener {

    public static final String SEND = "send";
    public static final String FILE = "file";
    public static final String EMOJI = "emoji";

    private final ChatFrame frame;

    public ChatActionListener(ChatFrame frame) {
        this.frame = frame;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        if (command == null) {
            return;
        }
        switch (command) {
            case SEND:
                sendMessage();
                break;
            case FILE:
                sendFile();
                break;
            case EMOJI:
                sendEmoji();
                break;
            default:
                break;
        }
    }

    private void sendMessage() {
        String msg = frame.getInputField().getText();
        if (msg.isEmpty()) {
            return;
        }
        if ("群聊".equals(frame.getCurrentChat())) {
            frame.getOut().println(frame.getUserName() + ":" + msg);
            frame.appendToChatArea("(我) " + msg + "\n");
        } else {
            frame.getOut().println(frame.getUserName() + ":@" + frame.getCurrentChat() + " " + msg);
            frame.appendToChatArea("(我)" + frame.getUserName() + ":" + msg + "\n");
        }
        frame.saveHistory();
        frame.getInputField().setText("");
    }

    //文件传输放后台线程，避免卡住界面（UI）
    private void sendFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(frame);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File selectedFile = chooser.getSelectedFile();
        System.out.println("发送文件: " + selectedFile.getAbsolutePath());
        new Thread(new Runnable() {
            @Override
            public void run() {
                FileSendTask.sendFile("127.0.0.1", 9999, selectedFile, frame.getUserName(), frame.getCurrentChat());
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        frame.appendToChatArea("(系统)成功发送了文件：" + selectedFile.getName() + "\n");
                        frame.saveHistory();
                    }
                });
            }
        }).start();
    }

    private void sendEmoji() {
        String emojiId = JOptionPane.showInputDialog(frame, "输入表情编号:");
        if (emojiId != null && !emojiId.trim().isEmpty()) {
            System.out.println("准备发送表情: " + emojiId);
        }
    }
}
