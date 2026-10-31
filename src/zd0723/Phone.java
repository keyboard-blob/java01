package zd0723;

public class Phone {
    public double storage;
    public String brand;
    public String master;

    public void space(double occupy){
        storage -=occupy;
        System.out.println(master+"的"+brand+"手机已使用"+occupy+"个g，当前剩余"+storage+"个g");
    }


}
