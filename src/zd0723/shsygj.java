package zd0723;
import java.util.Scanner;
public class shsygj {
    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        int choice = 0;
        while (choice != 4){
            System.out.println("生活工具模拟器：");
            System.out.println("1.温度转换器（摄氏<-->华氏");
            System.out.println("2.长度转换器（米<-->厘米");
            System.out.println("3.重量转换器（公斤<-->斤");
            System.out.println("4.退出程序");
            System.out.println("请选择功能（输入数字1~4）：");

            choice = scanner.nextInt();
            if (choice == 1){
                System.out.println("请输入摄氏温度：");
                double c = scanner.nextDouble();
                double f = c * 9/5 + 32;
                System.out.println(c + "°C=" + f + "°F");
            }else if (choice == 2){
                System.out.println("请输入米数：");
                double m = scanner.nextDouble();
                double cm = m * 10;
                System.out.println(m + "米=" + cm + "厘米");
            }else if (choice == 3){
                System.out.println("请输入公斤数：");
                double kg = scanner.nextDouble();
                double jin = kg * 2;
                System.out.println(kg + "公斤=" + jin + "斤");
            }else if (choice == 4){
                System.out.println("再见");
            }else {
                System.out.println("请输入数字1~4");
            }
        }System.out.println();
    }
}
