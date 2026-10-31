package zd0805;

public class Animal {
    public String name;
    private String sound;

    public void setSound(String s){
        sound=s;
    }

    public void call(){
        System.out.println(name+"发出了"+sound+"的叫声");
    }

    public void eat(){
        System.out.println(name+"吃了食物");
    }
}
