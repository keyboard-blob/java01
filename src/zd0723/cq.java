package zd0723;
import java.util.Scanner;
import java.util.Random;

public class cq {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        int win = 0;
        int lose = 0;
        int draw = 0;
        int again = 1;

        System.out.println("猜拳");

        while (again == 1){
            int computer = random.nextInt(3) + 1;
            System.out.println("请出拳（输入数字1/2/3）");
            System.out.println("1=石头，2=剪刀，3=布");
            int player = scanner.nextInt();
            String playername = "";
            String computername = "";
            if (player == 1)playername = "石头";
            if (player == 2)playername = "剪刀";
            if (player == 3)playername = "布";
            if (computer == 1)computername = "石头";
            if (computer == 2)computername = "剪刀";
            if (computer == 3)computername = "布";
            System.out.println("你：" + playername + "  电脑：" + computername);

            if (player == computer){
                System.out.println("-->平局");
                draw++;
            }else if ((player == 1 && computer ==2)||(player ==2 && computer == 3)||(player ==3 && computer == 1)){
                System.out.println("-->你赢了");
                win++;
            }else{
                System.out.println("-->你输了");
                lose++;
            }
            System.out.println("当前战绩：胜：" + win + "次，败：" + lose + "次，平：" + draw + "次");
        }
    }
}
