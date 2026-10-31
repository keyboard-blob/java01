package zd0729;

import java.util.Scanner;

public class Triangle {
    public static void main(String[] args) {
        Scanner scan=new Scanner(System.in);
        int n= scan.nextInt();
        int j=1;
        while (n>0){
            int i=1;
            while (i<=n){
                if (j<10){
                    System.out.print("0"+(j++));    //不足二位数时先输出一个0
                    i++;
                }
                else {
                    System.out.print((j++));
                    i++;
                }
            }
            n--;
            System.out.println();
        }
    }
}
