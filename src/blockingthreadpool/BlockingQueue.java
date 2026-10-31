package blockingthreadpool;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BlockingQueue<T> {
    private ReentrantLock lock = new ReentrantLock();
    private Condition full = lock.newCondition();  //生产者等待区（队列满时）
    private Condition empty = lock.newCondition(); //消费者等待区（队列空时）

    private List<T> queue;
    private int maxSize;

    public BlockingQueue(int maxSize) {
        this.maxSize = maxSize;
        queue = new ArrayList<>(maxSize);
    }

    //阻塞添加
    public void put(T task) {
        lock.lock();
        try {
            while (queue.size() == maxSize) {
                System.out.println(Thread.currentThread().getName() + ":队列已满，进入等待…");
                full.await(); //满了，生产者在 full 中等待
            }
            queue.add(task);
            empty.signal();   //放进任务了，叫醒一个消费者
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    //阻塞获取
    public T take() {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                System.out.println(Thread.currentThread().getName() + ":队列已空，进入等待…");
                empty.await(); //空了，消费者在 empty 中等带
            }
            T task = queue.removeFirst();
            full.signal();    //取走了任务，叫醒一个生产者
            return task;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    //带超时的获取
    public T poll(long timeOut, TimeUnit unit) {
        lock.lock();
        try {
            long nanos = unit.toNanos(timeOut); //统一转成纳秒
            while (queue.isEmpty()) {
                System.out.println(Thread.currentThread().getName() + ":队列已空，进入等待…");
                if (nanos <= 0) {
                    return null; //等超时了，直接返回
                }
                nanos = empty.awaitNanos(nanos); //睡眠指定时间，返回剩余时间
            }
            T task = queue.removeFirst();
            full.signal();
            return task;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }
}