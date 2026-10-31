package zd0729;

import java.util.Scanner;

public class Perfect {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        int l = scan.nextInt();

        for (long p = 2; ; p++) {
            long m = (1L << p) - 1;
            if (m > l) break;

            boolean P = true;
            for (long i = 2; i * i <= m; i++) {
                if (m % i == 0) {
                    P = false;
                    break;
                }
            }
            if (P) {
                long per = (1L << (p - 1)) * m;
                if (per <= l) {
                    System.out.println(per);
                }
            }
        }
        scan.close();
    }
}
