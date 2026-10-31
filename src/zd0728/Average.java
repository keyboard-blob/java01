package zd0728;

import java.util.Scanner;    //头文件，声明调用扫描仪

public class Average {
    public static void main(String[] args) {    //主函数
        Scanner scan = new Scanner(System.in);    //创建扫描仪对象
        int n= scan.nextInt();    //用扫描仪赋值n
        int k= scan.nextInt();    //用扫描仪赋值n

        int a1=0;    //可以被k整除的数的总和
        int a2=0;    //不可以被k整除的数的总和
        int b1=0;    //a1的个数
        int b2=0;    //a2的个数

        for (int i=1;i<=n;i++){    //循环次数是整数n的数值
            if (i%k==0){    //如果可以被k整除
                a1+=i;
                b1+=1;
            }
            else {    //如果不能被整除
                a2+=i;
                b2+=1;
            }
        }
        double x=(double) a1/b1;    //A类数的平均数
        double y=(double) a2/b2;    //B类数的平均数

        System.out.printf("%.1f %.1f", x, y);    //输出
    }
}
