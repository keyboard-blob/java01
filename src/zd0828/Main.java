package zd0828;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner=new Scanner(System.in);
        String pre=scanner.next();
        String post=scanner.next();
        int ans=0;
        for (int i=0;i<pre.length()-1;i++){
            for (int j=1;j<post.length();j++){
                if (pre.charAt(i)==post.charAt(j)&&pre.charAt(i+1)==post.charAt(j-1)){
                    ans++;
                }
            }
        }
        System.out.print((int)Math.pow(2,ans));
    }
}
