package socket;

import java.io.*;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientHandler implements Runnable{
    private Socket socket;

    public ClientHandler(Socket socket){
        this.socket=socket;
    }

    private static Map<String,PrintWriter> onlineClients=new  ConcurrentHashMap<>();

    @Override
    public void run() {
        PrintWriter out=null;
        String clientName=null;

        try {
            BufferedReader in =new BufferedReader(new InputStreamReader(socket.getInputStream(),"UTF-8"));
            out=new PrintWriter(new OutputStreamWriter(socket.getOutputStream(),"UTF-8"),true);

            clientName = in.readLine();
            if (clientName == null)return;
            onlineClients.put(clientName,out);
            System.out.println("新客户端 " + clientName +" 上线，当前在线人数："+onlineClients.size());

            String clientMsg;
            while (true){
                clientMsg=in.readLine();
                if (clientMsg==null)break;

                System.out.println("收到消息：" + clientMsg);

                if (clientMsg.equals("bye")){
                    System.out.println("客户端结束了对话");
                    break;
                }

                int colonIndex = clientMsg.indexOf(":");
                if (colonIndex == -1) {
                    continue;
                }
                String realMsg = clientMsg.substring(colonIndex + 1);

                if (realMsg.charAt(0)==('@')){
                    int spaceIndex=realMsg.indexOf(" ");

                    if (spaceIndex!=-1){
                        String targetName= realMsg.substring(1,spaceIndex);
                        String privateMsg= realMsg.substring(spaceIndex+1);
                        String name= clientMsg.substring(0,colonIndex+1);

                        PrintWriter pint = onlineClients.get(targetName);
                        if (pint!=null)pint.println("(私聊消息）"+name + privateMsg);

                    }
                }else {
                    for (PrintWriter client : onlineClients.values()) {
                        client.println("(群聊消息)" + clientMsg);
                    }
                }
            }

            in.close();
            socket.close();
        } catch (IOException e) {
            System.out.println("客户端断开");
        }finally {
            if (clientName!=null){
                onlineClients.remove(clientName);
                System.out.println("客户端 "+clientName + " 下线，当前在线人数："+onlineClients.size());
            }
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        System.out.println("服务器已关闭");
    }
}
class UserData {

    private String name;
    private String password;
    private int age;
    private String gender;

    public UserData(String name, String password, int age,String gender){
        this.name = name;
        this.password = password;
        this.age = age;
        this.gender = gender;
    }
}