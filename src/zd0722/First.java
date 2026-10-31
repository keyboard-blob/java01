package zd0722;

public class First {
    public static void main(String[] args){
       String name = "智敦";
       int age = 18;
       double height = 1.8;
       String numbers = "12345678910";

       System.out.println("名字"+name+" 年龄"+age+" 身高"+height+" 电话"+numbers);

       for (int a=0;a<5;a++) {
           System.out.println("*****");
       }

        for (int b=0;b<6;b++){
            System.out.println("*".repeat(b));
        }

    }
}
