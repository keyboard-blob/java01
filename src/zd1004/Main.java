package zd1004;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    public static void main(String[] args) {
        BufferedReader bufferedReader= new BufferedReader(new  InputStreamReader(System.in));

        String word;
        String sentence;
        try {
            word=bufferedReader.readLine().toLowerCase();
            sentence=bufferedReader.readLine().toLowerCase();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        int count=0;
        int firstPos=-1;
        int wordLen=word.length();
        int sentLen=sentence.length();

        int i=0;
        while (i<sentLen){
            while (i<sentLen&&sentence.charAt(i)==' '){
                i++;
            }
            if (i>=sentLen)break;

            int start=i;
            while (i<sentLen&&sentence.charAt(i)!=' '){
                i++;
            }
            int end=i;

            if (end-start==wordLen){
                boolean match=true;
                for (int j=0;j<wordLen;j++){
                    if (word.charAt(j)!=sentence.charAt(start+j)){
                        match=false;
                        break;
                    }
                }
                if (match){
                    count++;
                    if (firstPos==-1){
                        firstPos=start;
                    }
                }
            }
        }
        if (firstPos==-1){
            System.out.println("-1");
            return;
        }
        System.out.println(count+" "+firstPos);
    }
}
