package socket.GUI;

import javax.swing.*;

//一条消息，要么是文字，要么是图片
public class ChatMessage {
    String text;
    ImageIcon image;
    boolean isImage;

    public ChatMessage(String text) {
        this.text = text;
        this.isImage = false;
    }

    public ChatMessage(ImageIcon image) {
        this.image = image;
        this.isImage = true;
    }
}
