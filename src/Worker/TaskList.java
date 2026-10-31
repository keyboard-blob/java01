package Worker;

import java.util.LinkedList;

public class TaskList {

    private LinkedList<Runnable> runnableLinkedList =new LinkedList<>();
    int capacity=20;

    //挂任务
    public synchronized void put(Runnable task){
        while (runnableLinkedList.size()==capacity){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        runnableLinkedList.add(task);
        System.out.println(Thread.currentThread().getName()+" 提交了任务，当前队列数量 "+ runnableLinkedList.size());
        notifyAll();
    }

    //取任务
    public synchronized Runnable take(){
        while (runnableLinkedList.isEmpty()){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        Runnable task = runnableLinkedList.removeFirst();
        System.out.println(Thread.currentThread().getName()+" 取走了任务，当前队列数量 "+ runnableLinkedList.size());
        notifyAll();
        return task;
    }
}
