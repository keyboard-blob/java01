package zd0728;

import java.util.Scanner;    //头文件，声明调用扫描仪

public class tree {
    public static void main(String[] args) {    //主函数
        Scanner scan=new Scanner(System.in);    //调用扫描仪
        int Long= scan.nextInt();
        int times= scan.nextInt();

        int[] arr=new int[Long+1];    //创建数组

        for (int i=0;i<times;i++){    //填入消除范围
            int start= scan.nextInt();
            int end= scan.nextInt();

            for (int j=start;j<=end;j++){    //消除范围内的“树”
                arr[j]=1;
            }
        }
        int a=0;
        for (int i=0;i< arr.length;i++){    //总量减去消除区域就是剩余数量
            a+=arr[i];
        }
        System.out.print(arr.length-a);    //输出
    }
}