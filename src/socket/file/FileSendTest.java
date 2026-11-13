package socket.file;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;

public class FileSendTest {
    public static void main(String[] args) {
        File file = new File("C:\\Users\\敦\\Desktop\\常用软件\\730136e97f304b2933eb36688ebf81e8.jpg");
        if (!file.exists()) {
            System.out.println("根本不存在这种文件");
            return;
        }

        try {
            Socket socket = new Socket("127.0.0.1", 9999);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            FileInputStream fis = new FileInputStream(file);

            dos.writeUTF(file.getName());
            dos.writeLong(file.length());
            dos.flush();

            byte[] buffer = new byte[4096];
            int length;
            while ((length = fis.read(buffer)) > 0) dos.write(buffer, 0, length);
            dos.flush();

            System.out.println("文件发送完毕" + file.getName());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
