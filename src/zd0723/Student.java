package zd0723;

public class Student {
    public String name;
    public int score;
    public double height;

    public void study(int sco){
        score +=sco;
        System.out.println(name+"正在学习，学分增加了"+sco+"分，现在的学分是"+score);

    }
    public void grow(double taller){
        height +=taller;
        System.out.println(name+"今年增长"+taller+"厘米，当前身高"+height+"厘米");

    }
}
