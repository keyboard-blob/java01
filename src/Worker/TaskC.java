package Worker;

public class TaskC implements Runnable{

    private int id;

    public TaskC(int id){
        this.id=id;
    }

    //任务内容：输出一句话
    @Override
    public void run() {
        System.out.println(Thread.currentThread().getName()+" 执行了C类任务 "+id);
    }
}
