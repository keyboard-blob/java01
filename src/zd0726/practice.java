package zd0726;

import java.util.Scanner;

public class practice {
    public static void main(String[] args) {
        int[] arr=new int[5];
        Scanner scan=new Scanner(System.in);
        for (int i=0;i< arr.length;i++){
            arr[i] =scan.nextInt();
        }
        for (int j=0;j< arr.length;j++){
            for (int i=0;i< arr.length-1-j;i++){
                if (arr[i]<arr[i+1]){
                    int z=arr[i];
                    arr[i]=arr[i+1];
                    arr[i+1]=z;
                }
            }
        }
        for (int i=0;i< arr.length;i++){
            System.out.print(arr[i]);
        }

    }
}
