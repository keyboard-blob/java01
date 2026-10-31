package HUFF;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.PriorityQueue;

public class Huffman {

    //节点类
    public static class Node implements Comparable<Node>{
        char ch;    //字符
        int wei;    //权重（出现次数）
        Node left,right,parent;    //左子节点、右子节点、父节点

        Node(char ch,int wei){
            this.ch=ch;
            this.wei=wei;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.wei,other.wei);
        }
    }

    //读取文件内容
    public static String read(String file)throws Exception{
        return new String(Files.readAllBytes(Paths.get(file)));
    }

    //自动找权重最小的节点下标,然后建树
    public static Node buildTree(ArrayList<Node> list) {

        if (list.isEmpty()){
            return null;
        }
        //把所有节点放进优先队列
        PriorityQueue<Node>pq=new PriorityQueue<>(list);
        while (pq.size() > 1) {
            //取出最小的两个
            Node left=pq.poll();
            Node right=pq.poll();

            //合并成新节点
            Node parent=new Node('\0',left.wei+right.wei);
            parent.left=left;
            parent.right=right;
            left.parent=parent;
            right.parent=parent;

            //放回队列
            pq.add(parent);
        }
        //返回根
        return pq.poll();
    }

    //编码（递归遍历树，左0右1）
    public static void code(Node node,String code,HashMap<Character,String>map){
        if (node==null){
            return;
        }
        //到头了，存编码
        if (node.left==null&&node.right==null){
            map.put(node.ch,code);
            System.out.println(node.ch+" : "+code);
            return;
        }
        code(node.left,code+"0",map);
        code(node.right,code+"1",map);
    }

    //解码（用树翻译01串）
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
            //到头了就记下字符，回到根节点
            if (curr.left==null&&curr.right==null){
                result.append(curr.ch);
                curr=root;
            }
        }
        return result.toString();
    }

    //解压文件
    public static void decompress(String input,String output)throws Exception{
        byte[]file=Files.readAllBytes(Paths.get(input));
        System.out.println("文件总大小："+file.length+"字节");

        //读取编码表长度和01串长度
        int tableLen=((file[4]&0xFF)<<8)|(file[5]&0xFF);
        int bitLen=((file[6]&0xFF)<<24)|((file[7]&0xFF)<<16)|((file[8]&0xFF)<<8)|(file[9]&0xFF);
        System.out.println("编码表长"+tableLen+"字节");

        //读出编码表
        String tableStr=new String(file,10,tableLen, StandardCharsets.UTF_8);
        System.out.println("编码表："+tableStr);

        //还原反向表
        HashMap<String,Character>reverseMap=new HashMap<>();
        for (String i:tableStr.split("\u0001")){
            String[]parent=i.split("\u0002");
            reverseMap.put(parent[1],parent[0].charAt(0));
        }
        System.out.println("反向表大小："+reverseMap.size());

        //取出压缩数据
        int dataStart=tableLen+10;
        byte[]dataByte=new byte[file.length-dataStart];
        System.arraycopy(file,dataStart,dataByte,0,dataByte.length);
        System.out.println("压缩数据长度："+dataByte.length+"字节");

        //把字节转成01串
        StringBuilder encoded=new StringBuilder();
        for (byte b:dataByte){
            String bits=String.format("%8s",Integer.toBinaryString(b&0xFF)).replace(' ','0');
            encoded.append(bits);
        }
        System.out.println("01串长度"+encoded.length()+"位");

        //根据反向表逐段匹配还原字符
        StringBuilder result=new StringBuilder();
        StringBuilder current=new StringBuilder();
        for (int i=encoded.length()-bitLen;i<encoded.length();i++){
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

    //主函数
    public static void main(String[] args)throws Exception {

        String input = args.length > 0 ? args[0] : "resources/input.txt";
        String outHuff = args.length > 1 ? args[1] : "test.huff";
        String outTxt  = args.length > 2 ? args[2] : "output.txt";

        if (!new java.io.File(input).exists()) {
            System.out.println("找不到输入文件：" + input);
            System.out.println("用法：java HUFF.Huffman <文本文件> [输出 .huff] [解压后 txt]");
            return;
        }

        //先读文件头4个字节，判断是不是压缩文件
        byte[]head=new byte[4];
        FileInputStream fis=new FileInputStream(input);
        int bytesRead=fis.read(head);
        fis.close();

        boolean isCompressed=(bytesRead==4&&head[0]=='H'&&head[1]=='U'&&head[2]=='F'&&head[3]=='F');

        if (isCompressed){
            //是压缩文件，解压
            System.out.println("压缩文件，开始解压");
            decompress(input, outTxt);

        }else {    //不是压缩文件，压缩
            //先统计每个字符出现次数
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

            //把字符和次数变成节点放进列表
            ArrayList<Node>list=new ArrayList<>();
            for (char c:map.keySet()){
                int weight=map.get(c);
                Node node=new Node(c,weight);
                list.add(node);
            }
            Node root=buildTree(list);
            System.out.println("根节点权重："+root.wei);

            //生成编码表
            HashMap<Character,String>codeMap=new HashMap<>();
            System.out.println("哈夫曼编码：");
            code(root,"",codeMap);

            //把原文编码成01串
            System.out.println(test+" 的编码：");
            StringBuilder encoded=new StringBuilder();
            for (int i=0;i<test.length();i++){
                char c=test.charAt(i);
                encoded.append(codeMap.get(c));
            }
            String encodedStr=encoded.toString();
            System.out.println(encodedStr);

            //测试解码
            String decoded=decode(encodedStr,root);
            System.out.println("解码结果："+decoded);
            if (test.equals(decoded)){
                System.out.println("内容正确");
            }else {
                System.out.println("内容错误");
            }

            //计算压缩后大小
            int bitLength=encodedStr.length();
            int Size =(bitLength + 7) / 8;
            System.out.println("压缩后字节数："+Size);

            //拼接编码表字符串
            StringBuilder tableStr=new StringBuilder();
            for (char c:codeMap.keySet()){
                tableStr.append(c).append("\u0002").append(codeMap.get(c)).append("\u0001");
            }

            byte[]tableBYT=tableStr.toString().getBytes(StandardCharsets.UTF_8);
            byte[]dataBYT=new BigInteger(encodedStr,2).toByteArray();

            //写文件头
            ByteArrayOutputStream baos=new ByteArrayOutputStream();
            baos.write('H');
            baos.write('U');
            baos.write('F');
            baos.write('F');

            //写编码表长度（字节）
            baos.write((tableBYT.length>>8));
            baos.write(tableBYT.length);

            //写01串长度（4字节）
            int bitLen=encodedStr.length();
            baos.write((bitLen>>24)&0xFF);
            baos.write((bitLen>>16)&0xFF);
            baos.write((bitLen>>8)&0xFF);
            baos.write(bitLen&0xFF);

            //写编码表和数据
            baos.write(tableBYT);
            baos.write(dataBYT);

            Files.write(Paths.get(outHuff),baos.toByteArray());
            System.out.println("压缩后字节数："+baos.size()+" 字节");
        }
    }
}