package zd0726;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner scan=new Scanner(System.in);

        String i=scan.next();

            int x=3;
            int y=x*2-2;
            int z=1;
            while (z<y){
                int a=y-z;
                while (a>1){
                    System.out.print(" ");
                    a--;
                }
                int b=2*z-1;
                while (b>0) {
                    System.out.print(i);
                    b--;
                }
                System.out.println();
                z++;
            }
        }
    }