package zd0801;

import java.util.Scanner;

import static java.lang.Math.sqrt;

public class triangle {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        double a = scanner.nextDouble();
        double b = scanner.nextDouble();
        double c = scanner.nextDouble();

        double p=0.5*(a+b+c);
        double n=sqrt(p*(p-a)*(p-b)*(p-c));

        System.out.printf("%.1f",n);
        }
}
