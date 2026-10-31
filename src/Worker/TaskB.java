package Worker;

public class TaskB implements Runnable{

    private int id;

    public TaskB(int id){
        this.id=id;
    }

    //任务内容：输出一句话
    @Override
    public void run() {
        System.out.println(Thread.currentThread().getName()+" 执行了B类任务 "+id);
    }
}
