package zd0723;

public class Manage {

    public static void main(String[] args) {

        Student zd = new Student();
        zd.score = 85;
        zd.name = "智敦";
        zd.study(5);

        zd.height =178.5;
        zd.grow(1.5);

        Phone zs = new Phone();
        zs.brand = "苹果";
        zs.master = "张三";
        zs.storage = 256.0;
        zs.space(198.6);


        }
    }

