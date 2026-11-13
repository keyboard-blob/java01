package socket.file;

import java.io.DataInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class FileReceiveTest {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(9999);
            System.out.println("文件接收服务端已启动，监听 9999 端口...");
            Socket socket = serverSocket.accept();
            System.out.println("客户端连入，准备接收文件");

            DataInputStream dis = new DataInputStream(socket.getInputStream());
            String fileName = dis.readUTF();
            long fileSize = dis.readLong();

            System.out.println("准备接收文件：" + fileName + "，大小：" + fileSize + " 字节");

            String savePath = "C:\\Users\\敦\\Desktop\\" + fileName;
            FileOutputStream fos = new FileOutputStream(savePath);

            byte[] buffer = new byte[4096];
            int totalRead = 0;
            int length;

            while (totalRead < fileSize && (length = dis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
                totalRead += length;
            }

            fos.close();
            System.out.println("文件接收完毕！已保存为 " + savePath);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
