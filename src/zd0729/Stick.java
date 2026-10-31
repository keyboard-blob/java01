package zd0729;

import java.util.Scanner;

public class Stick {
    public static void main(String[] args) {
        Scanner scan=new Scanner(System.in);

        int g=scan.nextInt();
        int j=1;
        int i=0;
        while (i<1){
            if (g>1){
                g=g/2;
                j++;
            }
            else {
                break;
            }
        }
        System.out.print(j);
    }
}
