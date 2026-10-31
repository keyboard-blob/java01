package socket;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class SimpleClient {
    public static void main(String[] args) {
        int port = 8888;
        String name;
        String host = "127.0.0.1";
        System.out.print("输入昵称：");
        Scanner console = new Scanner(System.in);
        name=console.nextLine();
        try {
            Socket socket = new Socket(host, port);
            System.out.println("已连接到服务器 " + host + ":" + port);

            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));

            out.println(name);

            Thread thread=new Thread(new Runnable() {

                String msg;
                @Override
                public void run() {
                    try {
                        while ((msg=in.readLine())!=null){
                            System.out.println();
                            System.out.println("\n"+msg);
                            System.out.println();
                            System.out.print(name+"(客户端): ");
                        }
                    } catch (IOException e) {
                        System.out.println("\n与服务器断开连接");
                    }
                }
            });
            thread.start();

            while (true) {
                System.out.print(name+"(客户端): ");
                String msg = console.nextLine();

                if (msg == null || "bye".equalsIgnoreCase(msg)) {
                    out.println("bye");
                    break;
                }
                out.println(name+":"+msg);
                System.out.println();
            }

            in.close();
            out.close();
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("客户端已关闭");
    }
}