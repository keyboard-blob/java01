package zd0802;

import java.util.Scanner;

public class water {
    public static void main(String[] args) {

        Scanner scanner=new Scanner(System.in);
        int h=scanner.nextInt();
        int r=scanner.nextInt();
        double s=(3.14*r*r*h);
        int l=(int)Math.ceil(20000/s);

        System.out.print(l);
    }
}
