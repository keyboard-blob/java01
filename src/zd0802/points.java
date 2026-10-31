package zd0802;

import java.util.Scanner;

public class points {
    public static void main(String[] args) {
        Scanner scanner=new Scanner(System.in);
        int a=scanner.nextInt();
        int b=scanner.nextInt();
        int c=scanner.nextInt();

        int n=a/5+b*3/10+c/2;
        System.out.print(n);

    }
}
