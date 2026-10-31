package zd0910;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

public class Huffman {

    public static class Node{
        char ch;
        int wei;

        Node left,right,parent;

        Node(char ch,int wei){
            this.ch=ch;
            this.wei=wei;
        }
    }

    public static String read(String file)throws Exception{
        return new String(Files.readAllBytes(Paths.get(file)));
    }

    public static int min(ArrayList<Node>list){
        if (list.isEmpty()){
            return -1;
        }
        int minIndex=0;
        for (int i=0;i<list.size();i++){
            if (list.get(i).wei<list.get(minIndex).wei){
                minIndex=i;
            }
        }
        return minIndex;
    }

    //建树
    public static Node buildTree(ArrayList<Node>list){
        while (list.size()>1){
            int min1=min(list);
            Node left=list.remove(min1);

            int min2=min(list);
            Node right=list.remove(min2);

            Node parent=new Node('\0',left.wei+right.wei);
            parent.left=left;
            parent.right=right;
            left.parent=parent;
            right.parent=parent;

            list.add(parent);
        }
        return list.getFirst();
    }

    //编码
    public static void code(Node node,String code,HashMap<Character,String>map){
        if (node==null){
            return;
        }
        if (node.left==null&&node.right==null){
            map.put(node.ch,code);
            System.out.println(node.ch+" : "+code);
            return;
        }
        code(node.left,code+"0",map);
        code(node.right,code+"1",map);
    }

    //解码
    public static String decode(String code,Node root){
        StringBuilder result=new StringBuilder();
        Node curr=root;
        for (int i=0;i<code.length();i++){
            char bit=code.charAt(i);
            if (bit=='0'){
                curr=curr.left;
            }else {
                curr=curr.right;
            }
            if (curr.left==null&&curr.right==null){
                result.append(curr.ch);
                curr=root;
            }
        }
        return result.toString();
    }

    //直接解码
    public static void decompress(String input,String output)throws Exception{
        byte[]file=Files.readAllBytes(Paths.get(input));
        System.out.println("文件总大小："+file.length+" 字节");

        int tableLen=((file[4]&0xFF)<<8)|(file[5]&0xFF);
        int bitLen=((file[6]&0xFF)<<24)|((file[7]&0xFF)<<16)|((file[8]&0xFF)<<8)|(file[9]&0xFF);
        System.out.println("原始位数：" + bitLen);

        System.out.println("编码表长"+tableLen+"字节");

        String tableStr=new String(file,10,tableLen, StandardCharsets.UTF_8);
        System.out.println("编码表："+tableStr);

        HashMap<String,Character>reverseMap=new HashMap<>();
        for (String i:tableStr.split("\u0001")){
            String[]parent=i.split("\u0002");
            reverseMap.put(parent[1],parent[0].charAt(0));
        }
        System.out.println("反向表大小："+reverseMap.size());

        int dataStart=tableLen+10;
        byte[]dataByte=new byte[file.length-dataStart];
        System.arraycopy(file,dataStart,dataByte,0,dataByte.length);
        System.out.println("压缩数据长度："+dataByte.length+"字节");

//        StringBuilder encoded=new StringBuilder();
//        for (byte b:dataByte){
//            String bits=String.format("%8s",Integer.toBinaryString(b&0xFF)).replace(' ','0');
//            encoded.append(bits);
//        }
        StringBuilder encoded = new StringBuilder();
        for (byte b : dataByte) {
            for (int i = 7; i >= 0; i--) {
                encoded.append(((b >> i) & 1) == 1 ? '1' : '0');
            }
        }
        System.out.println("01串长度"+encoded.length()+"字节");

        StringBuilder result=new StringBuilder();
        StringBuilder current=new StringBuilder();
        for (int i=0;i<bitLen;i++){
            current.append(encoded.charAt(i));
            if (reverseMap.containsKey(current.toString())){
                result.append(reverseMap.get(current.toString()));
                current.setLength(0);
            }
        }
        System.out.println("解码结果长度："+result.length()+" 个字符");
        System.out.println("解码结果前50字："+ result.substring(0,Math.min(50,result.length())));

        Files.writeString(Paths.get(output), result.toString());
        System.out.println("解压完成，已保存："+output);
    }

    //测试
    public static void main(String[] args)throws Exception {

        String input = args.length > 0 ? args[0] : "resources/input.txt";
        String outHuff = args.length > 1 ? args[1] : "test.huff";
        String outTxt  = args.length > 2 ? args[2] : "output.txt";

        if (!new java.io.File(input).exists()) {
            System.out.println("找不到输入文件：" + input);
            System.out.println("用法：java HUFF.Huffman <文本文件> [输出 .huff] [解压后 txt]");
            return;
        }

        byte[]head=new byte[4];
        FileInputStream fis=new FileInputStream(input);
        int bytesRead=fis.read(head);
        fis.close();

        boolean isCompressed=(bytesRead==4&&head[0]=='H'&&head[1]=='U'&&head[2]=='F'&&head[3]=='F');

        if (isCompressed){
            System.out.println("压缩文件，开始解压");
            decompress(input, outTxt);

        }else {
            HashMap<Character,Integer>map=new  HashMap<>();
            String test=read(input);

            for (int i=0;i<test.length();i++){
                char c=test.charAt(i);

                if (map.containsKey(c)){
                    int oldC=map.get(c);
                    int newC=oldC+1;
                    map.put(c,newC);
                }else {
                    map.put(c,1);
                }
            }

            ArrayList<Node>list=new ArrayList<>();
            for (char c:map.keySet()){
                int weight=map.get(c);
                Node node=new Node(c,weight);
                list.add(node);
            }
            Node root=buildTree(list);
            System.out.println("根节点权重："+root.wei);

            HashMap<Character,String>codeMap=new HashMap<>();
            System.out.println("哈夫曼编码：");
            code(root,"",codeMap);

            System.out.println(test+" 的编码：");
            StringBuilder encoded=new StringBuilder();
            for (int i=0;i<test.length();i++){
                char c=test.charAt(i);
                encoded.append(codeMap.get(c));
            }
            String encodedStr=encoded.toString();
            System.out.println(encodedStr);

            String decoded=decode(encodedStr,root);
            System.out.println("解码结果："+decoded);
            if (test.equals(decoded)){
                System.out.println("内容正确");
            }else {
                System.out.println("内容错误");
            }

            int bitLength=encodedStr.length();
            int Size =(bitLength + 7) / 8;
            System.out.println("压缩后字节数："+Size);

            StringBuilder tableStr=new StringBuilder();
            for (char c:codeMap.keySet()){
                tableStr.append(c).append("\u0002").append(codeMap.get(c)).append("\u0001");
            }

            byte[]tableBYT=tableStr.toString().getBytes(StandardCharsets.UTF_8);
//            byte[]dataBYT=new BigInteger(encodedStr,2).toByteArray();
            int bitLenTmp = encodedStr.length();
            int byteLenTmp = (bitLenTmp + 7) / 8;
            byte[] dataBYT = new byte[byteLenTmp];
            for (int i = 0; i < bitLenTmp; i++) {
                if (encodedStr.charAt(i) == '1') {
                    dataBYT[i / 8] |= (1 << (7 - i % 8));
                }
            }

//            ByteArrayOutputStream baos=new ByteArrayOutputStream();
//            baos.write('H');
//            baos.write('U');
//            baos.write('F');
//            baos.write('F');
//            baos.write((tableBYT.length>>8));
//            baos.write(tableBYT.length);
//            baos.write(tableBYT);
//            baos.write(dataBYT);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            baos.write('H');
            baos.write('U');
            baos.write('F');
            baos.write('F');

// 先写编码表长度（2字节）
            baos.write((tableBYT.length >> 8) & 0xFF);
            baos.write(tableBYT.length & 0xFF);

// 再写原始 01 串的位数（4字节）
            int bitLen = encodedStr.length();
            baos.write((bitLen >> 24) & 0xFF);
            baos.write((bitLen >> 16) & 0xFF);
            baos.write((bitLen >> 8) & 0xFF);
            baos.write(bitLen & 0xFF);

// 再写编码表和压缩数据
            baos.write(tableBYT);
            baos.write(dataBYT);

            Files.write(Paths.get(outHuff),baos.toByteArray());
            System.out.println("压缩后字节数："+baos.size()+" 字节");
        }
    }
}
