package zd0805;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc=new Scanner(System.in);
        int m=sc.nextInt();
        int t=sc.nextInt();
        int s=sc.nextInt();

        if(t==0){
            System.out.println(0);
            return;
        }

        int e=s/t;
        if(e>=m){
            System.out.println(0);
        }else if(s%t==0){
            System.out.println(m-e);
        }else{
            System.out.println(m-e-1);
        }
    }
}
