package zd0802;

import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int T = scanner.nextInt();
        double pi = 3.141593;
        if (T == 1) {
            System.out.println("I love Luogu!");
        } else if (T == 2) {
            System.out.println(2 + 4 + " " + (10 - 2 - 4));
        } else if (T == 3) {
            System.out.println(14/4);
            System.out.println(14/4*4);
            System.out.print(14-14/4*4);
        } else if (T == 4) {
            double f = 500.0/3;
            System.out.printf("%.3f",f);
        } else if (T == 5) {
            int i=480/32;
            System.out.print(i);
        } else if (T == 6) {
            double j = Math.sqrt(6*6+9*9);
            System.out.printf("%.4f",j);
        } else if (T == 7) {
            int u=100;
            u+=10;
            System.out.println(u);
            u-=20;
            System.out.println(u);
            u-=u;
            System.out.print(u);
        } else if (T == 8) {
            double m = 5*2*pi;
            double n = 5*5*pi;
            double o = 4.0/3*pi*5*5*5;
            System.out.printf("%.4f\n%.4f\n%.3f",m,n,o);
        } else if (T == 9) {
            int p = (((1+1)*2+1)*2+1)*2;
            System.out.println(p);
        } else if (T == 10) {
            System.out.print("9");
        } else if (T == 11) {
            double s = 100.0/(8-5);
            System.out.printf("%.4f",s);
        } else if (T == 12) {
            System.out.println("13");
            System.out.println("R");
        } else if (T == 13) {
            double s1 = 4.0/3*pi*4*4*4;
            double s2 = 4.0/3*pi*10*10*10;
            int x = (int)Math.floor(Math.pow(s1+s2,1/3.0));
            System.out.println(x);
        } else if (T == 14) {
            double delta = 120 * 120 - 4 * (-1) * (-3500);
            double x1 = (-120 - Math.sqrt(delta)) / (2 * (-1.0));
            double x2 = (-120 + Math.sqrt(delta)) / (2 * (-1.0));
            System.out.println(Math.round(Math.min(x1, x2)));
        }

        scanner.close();
    }
}
