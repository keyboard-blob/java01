package Worker;

public class TaskA implements Runnable{

    private int id;

    public TaskA(int id){
        this.id=id;
    }

    //任务内容：输出一句话
    @Override
    public void run() {
        System.out.println(Thread.currentThread().getName()+" 执行了A类任务 "+id);
    }
}
