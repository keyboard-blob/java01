package zd0802;

import java.util.Scanner;

public class fish {
    public static void main(String[] args) {
        Scanner scanner=new Scanner(System.in);
        int a=scanner.nextInt();
        int b=scanner.nextInt();
        int c=scanner.nextInt();
        int d=scanner.nextInt();
        int n=c-a;
        int m=d-b;
        if (m<0){
            n-=1;
            m+=60;
        }

        System.out.print(n+" "+m);
    }
}
