package zd0728;

import java.util.Scanner;

public class Main{

    public static void main(String[] args) {
        Scanner scan=new Scanner(System.in);
        int l= scan.nextInt();

        int z;
        int all=0;

        int n=0;
        int j;

        for (int i=2;all+i<=l;i++){
            for (j=2;j<i;j++){
                if(i%j==0){
                    break;
                }
            }
            if (j>=i){
                z=i;
                all+=z;
                System.out.println(z);
                n++;
            }
        }
        System.out.print(n);
    }
}