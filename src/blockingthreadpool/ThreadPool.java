package blockingthreadpool;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ThreadPool {
    private BlockingQueue<Runnable> blockingQueue;
    private int coreSize;
    private long timeOut;
    private TimeUnit unit;
    private List<WorkerThread> workers = new ArrayList<>(); //正在干活的线程

    public ThreadPool(BlockingQueue<Runnable> blockingQueue, int coreSize, long timeOut, TimeUnit unit) {
        this.blockingQueue = blockingQueue;
        this.coreSize = coreSize;
        this.timeOut = timeOut;
        this.unit = unit;
    }

    //提交任务
    public void execute(Runnable task) {
        synchronized (workers) {
            if (workers.size() < coreSize) {
                //线程没满，直接新建一个线程并开始干活
                WorkerThread worker = new WorkerThread(task);
                workers.add(worker);
                worker.start();
            } else {
                //线程满了，任务丢进队列排队
                blockingQueue.put(task);
            }
        }
    }

    //工作线程
    class WorkerThread extends Thread {
        private Runnable task;

        public WorkerThread(Runnable task) {
            this.task = task;
        }

        @Override
        public void run() {
            //如果有初始任务，或者能从队列里拿到新任务，就一直干
            while (task != null || (task = blockingQueue.poll(timeOut, unit)) != null) {
                try {
                    task.run(); //执行任务
                } catch (Exception e) {
                    e.printStackTrace(); //任务报错不能把工人炸死
                } finally {
                    task = null; //干完清空，准备拿下一个
                }
            }

            //拿不到任务超时了，把自己从名单里移除
            synchronized (workers) {
                workers.remove(this);
                System.out.println(Thread.currentThread().getName() + ":等待超时，退出");
            }
        }
    }

    public static void main(String[] args) {
        //创建一个线程池：核心线程2个，空闲超时2秒，队列容量5
        BlockingQueue<Runnable> queue = new BlockingQueue<>(5);
        ThreadPool pool = new ThreadPool(queue, 2, 2, TimeUnit.SECONDS);

        //连续提交6个任务
        for (int i = 1; i <= 6; i++) {
            int j = i;
            pool.execute(new Runnable() {
                @Override
                public void run(){
                    System.out.println(Thread.currentThread().getName() + " 正在执行任务 " + j);
                    try {
                        //故意让任务执行得慢一点（1秒），方便观察线程复用
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

            });
        }
    }
}