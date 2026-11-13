package socket.EDT;



import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class ChatFrame extends JFrame {
    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendBtn;
    private String name;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private JList<String> userList;
    private DefaultListModel<String> listModel;
    private Map<String,String> chatHistoryMap=new HashMap<>();
    private String currentChat="群聊";

    public ChatFrame(String name, Socket socket, BufferedReader in, PrintWriter out) {
        this.name = name;
        this.socket = socket;
        this.in = in;
        this.out = out;

        setTitle("聊天室 - " + name);
        setSize(new Dimension(500, 400));
        setDefaultCloseOperation(3);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        listModel=new DefaultListModel<>();
        userList=new JList<>(listModel);
        JScrollPane userScrollPane=new JScrollPane(userList);
        userScrollPane.setPreferredSize(new Dimension(150,0));

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane chatScrollPane = new JScrollPane(chatArea);

        JSplitPane splitPane=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,userScrollPane,chatScrollPane);
        splitPane.setDividerLocation(150);
        add(splitPane,BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        sendBtn = new JButton("发送");

        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendBtn, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        Thread receiveThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        final String finalMsg = msg;
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                if (finalMsg.startsWith("USERS ")){
                                    String namesSrt=finalMsg.substring(6);
                                    listModel.clear();
                                    listModel.addElement("群聊");
                                    String[]nameList=namesSrt.split(",");
                                    for (String n:nameList){
                                        if (!n.equals(name))listModel.addElement(n);
                                    }
                                }else if (finalMsg.startsWith("(群聊消息)")){
                                    String oldCache=chatHistoryMap.getOrDefault("群聊","");
                                    chatHistoryMap.put("群聊", oldCache + finalMsg + "\n");
                                    if ("群聊".equals(currentChat)){
                                        chatArea.append(finalMsg+"\n");
                                        chatArea.setCaretPosition(chatArea.getDocument().getLength());
                                    }
                                }
                                else if (finalMsg.startsWith("(私聊消息)")){
                                    String content=finalMsg.substring(6);
                                    int idx=content.indexOf(":");
                                    if (idx>-1){
                                        String sender=content.substring(0,idx);
                                        String oldCache=chatHistoryMap.getOrDefault(sender,"");
                                        chatHistoryMap.put(sender,oldCache+finalMsg+"\n");
                                        if (sender.equals(currentChat)){
                                            chatArea.append(finalMsg+"\n");
                                            chatArea.setCaretPosition(chatArea.getDocument().getLength());
                                        }
                                    }
                                }
                            }
                        });
                    }
                } catch (Exception e) {
                    System.out.println("与服务器断开连接");
                }
            }
        });
        receiveThread.start();

        userList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()){
                    String selected=userList.getSelectedValue();
                    if (selected==null)return;
                    chatHistoryMap.put(currentChat,chatArea.getText());
                    currentChat=selected;
                    setTitle("聊天室 - "+name+" (当前: "+currentChat+")");
                    String history=chatHistoryMap.getOrDefault(currentChat,"");
                    chatArea.setText(history);
                }
            }
        });

        sendBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String msg = inputField.getText();
                if (!msg.isEmpty()) {
                    if ("群聊".equals(currentChat)){
                        out.println(name + ":" + msg);
                        chatArea.append("(我) " + msg + "\n");
                    }else {
                        out.println(name + ":@" + currentChat + " " + msg);
                        chatArea.append("(我)" +name+":"+ msg + "\n");
                    }
                    chatHistoryMap.put(currentChat,chatArea.getText());
                    inputField.setText("");
                }
            }
        });
        inputField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendBtn.doClick();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                out.println("bye");
                try {
                    socket.close();
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
                System.exit(0);
            }
        });

        setVisible(true);
    }
}
