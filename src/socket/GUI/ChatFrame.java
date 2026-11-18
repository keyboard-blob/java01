package socket.GUI;


import socket.file.FileSendTask;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class ChatFrame extends JFrame {

    String host = "127.0.0.1";
    int filePort = 9999;

    private JTextPane chatPane;
    private JTextField inputField;
    private JButton sendBtn;
    private String name;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private JList<String> userList;
    private DefaultListModel<String> listModel;
    private Map<String, String> chatHistoryMap = new HashMap<>();
    private String currentChat = "群聊";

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

        listModel = new DefaultListModel<>();
        userList = new JList<>(listModel);
        JScrollPane userScrollPane = new JScrollPane(userList);
        userScrollPane.setPreferredSize(new Dimension(150, 0));

        chatPane = new JTextPane();
        chatPane.setEditable(false);
        JScrollPane chatScrollPane = new JScrollPane(chatPane);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, userScrollPane, chatScrollPane);
        splitPane.setDividerLocation(150);
        add(splitPane, BorderLayout.CENTER);

        JPanel Panel = new JPanel(new BorderLayout());
        inputField = new JTextField();

        sendBtn = new JButton("发送");
        JButton fileBtn = new JButton("发文件");

        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.add(sendBtn, BorderLayout.EAST);
        bottomPanel.add(fileBtn, BorderLayout.WEST);

        Panel.add(inputField, BorderLayout.CENTER);
        Panel.add(bottomPanel, BorderLayout.EAST);
        add(Panel, BorderLayout.SOUTH);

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
                                processIncomingMessage(finalMsg);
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
                if (!e.getValueIsAdjusting()) {
                    String selected = userList.getSelectedValue();
                    if (selected == null) return;
                    chatHistoryMap.put(currentChat, chatPane.getText());
                    currentChat = selected;
                    setTitle("聊天室 - " + name + " (当前: " + currentChat + ")");
                    String history = chatHistoryMap.getOrDefault(currentChat, "");
                    chatPane.setText(history);
                }
            }
        });

        sendBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String msg = inputField.getText();
                if (!msg.isEmpty()) {
                    if ("群聊".equals(currentChat)) {
                        out.println(name + ":" + msg);
                        appendToChatArea("(我) " + msg + "\n");
                    } else {
                        out.println(name + ":@" + currentChat + " " + msg);
                        appendToChatArea("(我)" + name + ":" + msg + "\n");
                    }
                    chatHistoryMap.put(currentChat, chatPane.getText());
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

        fileBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser jFileChooser = new JFileChooser();
                int result = jFileChooser.showOpenDialog(ChatFrame.this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = jFileChooser.getSelectedFile();
                    System.out.println("发送文件: " + selectedFile.getAbsolutePath());
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            FileSendTask.sendFile("127.0.0.1", 9999, selectedFile, name, currentChat);
                            SwingUtilities.invokeLater(new Runnable() {
                                @Override
                                public void run() {
                                    appendToChatArea("(系统)成功发送了文件：" + selectedFile.getName() + "\n");
                                    chatHistoryMap.put(currentChat, chatPane.getText());
                                }
                            });
                        }
                    }).start();
                }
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

    private void processIncomingMessage(String msg) {
        if (msg.startsWith("USERS ")) {
            String namesSrt = msg.substring(6);
            listModel.clear();
            listModel.addElement("群聊");
            String[] nameList = namesSrt.split(",");
            for (String n : nameList) {
                if (!n.equals(name)) listModel.addElement(n);
            }
        } else if (msg.startsWith("(群聊消息)")) {
            String oldCache = chatHistoryMap.getOrDefault("群聊", "");
            chatHistoryMap.put("群聊", oldCache + msg + "\n");
            if ("群聊".equals(currentChat)) {
                appendToChatArea(msg + "\n");
            }
        } else if (msg.startsWith("(私聊消息)")) {
            String content = msg.substring(6);
            int idx = content.indexOf(":");
            if (idx > -1) {
                String sender = content.substring(0, idx);
                String oldCache = chatHistoryMap.getOrDefault(sender, "");
                chatHistoryMap.put(sender, oldCache + msg + "\n");
                if (sender.equals(currentChat)) {
                    appendToChatArea(msg + "\n");
                }
            }
        } else if (msg.startsWith("[FILE]\u0001")) {
            processIncomingFile(msg);
        }
    }

    private void processIncomingFile(String msg) {
        String[] parts = msg.split("\u0001");

        if (parts.length == 5) {
            String senderName = parts[1];
            String fileName = parts[2];
            String fileSize = parts[3];
            String saveFileName = parts[4];
            String displayMsg = "(文件) " + senderName + "发送了文件: " + fileName + "(" + fileSize + " 字节)";
            String oldCache = chatHistoryMap.getOrDefault(currentChat, "");

            chatHistoryMap.put(currentChat, oldCache + displayMsg + "\n");

            if (senderName.equals(currentChat) || "群聊".equals(currentChat)) {
                appendToChatArea(displayMsg + "\n");
            }
            if (!senderName.equals(name)) {
                int choice = JOptionPane.showConfirmDialog(ChatFrame.this, senderName + " 发送了文件: " + fileName + "\n是否接收? ", "文件传输", JOptionPane.YES_NO_OPTION);


                if (choice == JOptionPane.YES_OPTION) {
                    System.out.println("准备开始下载文件: " + saveFileName);

                    JFileChooser saveChooser = new JFileChooser();
                    saveChooser.setSelectedFile(new File(fileName));
                    int saveResult = saveChooser.showSaveDialog(ChatFrame.this);

                    if (saveResult == JFileChooser.APPROVE_OPTION) {
                        File destFile = saveChooser.getSelectedFile();

                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                boolean isDownload = FileSendTask.downloadFile(host, filePort, saveFileName, destFile);

                                SwingUtilities.invokeLater(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (isDownload) {
                                            appendToChatArea("(系统) 文件已保存至：" + destFile.getAbsolutePath() + "\n");
                                        } else {
                                            appendToChatArea("(系统) 文件保存失败\n");
                                        }
                                        chatHistoryMap.put(currentChat, chatPane.getText());
                                    }
                                });
                            }
                        }).start();
                    }
                }

            }

        }
    }

    private void appendToChatArea(String text) {
        try {
            javax.swing.text.Document doc = chatPane.getDocument();
            doc.insertString(doc.getLength(), text, null);
            chatPane.setCaretPosition(doc.getLength());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void appendImageToChatArea(ImageIcon icon){
        StyledDocument doc = chatPane.getStyledDocument();
        SimpleAttributeSet attrs=new SimpleAttributeSet();
        try {
            StyleConstants.setIcon(attrs,icon);
            doc.insertString(doc.getLength(), " ", attrs);
            doc.insertString(doc.getLength(), "\n", null);
            chatPane.setCaretPosition(doc.getLength());
            chatPane.setCaretPosition(doc.getLength());
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String getName() {
        return name;
    }

    public String getCurrentChat() {return currentChat;}
    public PrintWriter getOut() {return out;}
    public JTextField getInputField() {return inputField;}
    public JTextPane getChatPane() {return chatPane;}
    public void saveHistory() {chatHistoryMap.put(currentChat, chatPane.getText());}
    public Map<String, String> getChatHistoryMap() { return chatHistoryMap; }
}
