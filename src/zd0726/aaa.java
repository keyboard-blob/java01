package zd0726;

import java.util.Scanner;   //头文件，调用键盘扫描类

public class aaa {    //定义类名
    public static void main(String[] args) {  //主函数
        Scanner scan=new Scanner(System.in);  //创建键盘扫描仪类的对象，用于调用键盘扫描仪类的功能
        int h= scan.nextInt();    //定义题目中需要的，表示数字个数的n的函数

        int[] arr=new int[h];    //定义数组（函数），数组的长度是函数h，也就是题目中表示数字个数的n



        for (int i=0;i< arr.length;i++){    //for循环，循环次数是h
            arr[i] =scan.nextInt();    //输入数组内容，循环数控制了输入的个数，每一个数字用空格隔开
        }

        for (int j=0;j< h;j++){    //嵌套循环，循环执行循环内的循环
            for (int i=0;i< h-j;i++){    //for循环，循环次数由三个变量决定
                if (arr[h-1]>arr[i]){    //一个一个从数组开头到结尾，比较大小，如果结尾数更大，就执行大括号内容
                    arr[h-1]=arr[i];    //将将末尾的数字替换成对比后更小的数字
                }
            }
        }
        System.out.print(arr[h-1]);    //最后输出数组中通过前面代码找出来的最小数字
    }
}
