package zd0731;

import java.util.Scanner;

public class Coke {

    public static void main(String[] args) {
        Scanner scanner=new Scanner(System.in);
        double a=scanner.nextDouble();
        int b=scanner.nextInt();
        double x=a/b;

        System.out.printf("%.3f",x);
        System.out.println();
        System.out.println(b*2);
    }
}
