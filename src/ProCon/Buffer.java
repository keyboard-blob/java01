package ProCon;

public class Buffer {

    public int[]list=new int[20];
    public int size=0;

    public synchronized void produce(int data){
        while (list.length==size){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        list[size]=data;
        size++;
        System.out.println(Thread.currentThread().getName()+" 生产了 "+data+",库中数据量："+size);
        notifyAll();
    }

    public synchronized int consume(){
        while (0==size){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        size--;
        int data=list[size];
        list[size]=0;
        System.out.println(Thread.currentThread().getName()+" 消费了 "+data+",库中数据量："+size);
        notifyAll();
        return data;
    }

    public static void main(String[] args) {
        Buffer buffer=new Buffer();

        for (int i=0;i<3;i++){
            Producer producer=new Producer(buffer);
            Thread t=new Thread(producer,"生产者"+i);
            t.start();
        }

        for (int i=0;i<3;i++){
            Consumer consumer=new Consumer(buffer);
            Thread t=new Thread(consumer,"消费者"+i);
            t.start();
        }
    }
}
