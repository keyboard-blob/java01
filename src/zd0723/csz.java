package zd0723;
import java.util.Random;
import java.util.Scanner;
public class csz {
    public static void main(String[] args){
        Random random = new Random();
        int number = random.nextInt(100) + 1;
        Scanner scanner = new Scanner(System.in);
        int attempts = 0;
        boolean isGuessed = false;

        System.out.println("1~100随机数字已生成，游戏开始");
        while (!isGuessed){
            System.out.println("请输入数字");
            int guess = scanner.nextInt();
            attempts++;
            if (guess < number){
                System.out.println("过小");}
            else if (guess > number){
                System.out.println("过大");}
            else {
                System.out.println("命中！");
                isGuessed = true;}
        }
        scanner.close();
    }
}
