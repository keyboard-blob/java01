package zd0723;

public class aaa {
    public static void main(String[] args) {
        int x = 9;
        int y = x / 2 + 1;
        int a = 1;

        while (a <= y) {
            int c = y - a;
            while (c > 0) {
                System.out.print(" ");
                c--;
            }
            int b = 2 * a - 1;
            while (b > 0){
                System.out.print("*");
                b--;
            }
            System.out.println();
            a++;
        }
        int b =1;
        while (b <= y - 1) {
            int c = b;
            while (c > 0) {
                System.out.print(" ");
                c--;
            }
            int d = x - 2 * b;
            while (d > 0){
                System.out.print("*");
                d--;
            }
            System.out.println();
            b++;
        }

    }
}
