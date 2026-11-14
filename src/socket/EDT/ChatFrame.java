package socket.EDT;


import socket.file.FileSendTask;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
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

    private JTextArea chatArea;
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

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane chatScrollPane = new JScrollPane(chatArea);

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
                                if (finalMsg.startsWith("USERS ")) {
                                    String namesSrt = finalMsg.substring(6);
                                    listModel.clear();
                                    listModel.addElement("群聊");
                                    String[] nameList = namesSrt.split(",");
                                    for (String n : nameList) {
                                        if (!n.equals(name)) listModel.addElement(n);
                                    }
                                } else if (finalMsg.startsWith("(群聊消息)")) {
                                    String oldCache = chatHistoryMap.getOrDefault("群聊", "");
                                    chatHistoryMap.put("群聊", oldCache + finalMsg + "\n");
                                    if ("群聊".equals(currentChat)) {
                                        chatArea.append(finalMsg + "\n");
                                        chatArea.setCaretPosition(chatArea.getDocument().getLength());
                                    }
                                } else if (finalMsg.startsWith("(私聊消息)")) {
                                    String content = finalMsg.substring(6);
                                    int idx = content.indexOf(":");
                                    if (idx > -1) {
                                        String sender = content.substring(0, idx);
                                        String oldCache = chatHistoryMap.getOrDefault(sender, "");
                                        chatHistoryMap.put(sender, oldCache + finalMsg + "\n");
                                        if (sender.equals(currentChat)) {
                                            chatArea.append(finalMsg + "\n");
                                            chatArea.setCaretPosition(chatArea.getDocument().getLength());
                                        }
                                    }
                                } else if (finalMsg.startsWith("[FILE]\u0001")) {
                                    String[] parts = finalMsg.split("\u0001");

                                    if (parts.length == 5) {
                                        String senderName = parts[1];
                                        String fileName = parts[2];
                                        String fileSize = parts[3];
                                        String saveFileName = parts[4];
                                        String displayMsg = "(文件) " + senderName + "发送了文件: " + fileName + "(" + fileSize + " 字节)";
                                        String oldCache = chatHistoryMap.getOrDefault(currentChat, "");

                                        chatHistoryMap.put(currentChat, oldCache + displayMsg + "\n");

                                        if (senderName.equals(currentChat) || "群聊".equals(currentChat)) {
                                            chatArea.append(displayMsg + "\n");
                                            chatArea.setCaretPosition(chatArea.getDocument().getLength());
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
                                                                        chatArea.append("(系统) 文件已保存至：" + destFile.getAbsolutePath() + "\n");
                                                                    } else {
                                                                        chatArea.append("(系统) 文件保存失败\n");
                                                                    }
                                                                    chatHistoryMap.put(currentChat, chatArea.getText());
                                                                }
                                                            });
                                                        }
                                                    }).start();
                                                }
                                            }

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
                if (!e.getValueIsAdjusting()) {
                    String selected = userList.getSelectedValue();
                    if (selected == null) return;
                    chatHistoryMap.put(currentChat, chatArea.getText());
                    currentChat = selected;
                    setTitle("聊天室 - " + name + " (当前: " + currentChat + ")");
                    String history = chatHistoryMap.getOrDefault(currentChat, "");
                    chatArea.setText(history);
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
                        chatArea.append("(我) " + msg + "\n");
                    } else {
                        out.println(name + ":@" + currentChat + " " + msg);
                        chatArea.append("(我)" + name + ":" + msg + "\n");
                    }
                    chatHistoryMap.put(currentChat, chatArea.getText());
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
                                    chatArea.append("(系统)成功发送了文件：" + selectedFile.getName() + "\n");
                                    chatHistoryMap.put(currentChat, chatArea.getText());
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
}
