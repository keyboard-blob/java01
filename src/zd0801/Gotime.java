package zd0801;

import java.util.Scanner;

public class Gotime {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        int s = scanner.nextInt();
        int v = scanner.nextInt();
        int t=10;

        int n=(s+v-1)/v;

        t+=n;

        int o=8*60-t;
        int HH,MM;
        if (o<0) {
            o += 24 * 60;
        }
        HH=o/60;
        MM=o%60;

        System.out.printf("%02d:%02d",HH,MM);
    }
}
