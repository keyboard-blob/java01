package ProCon;

public class Consumer implements Runnable{

    private Buffer buffer;

    public Consumer(Buffer buffer){
        this.buffer=buffer;
    }

    @Override
    public void run() {
        while (true){
            buffer.consume();
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
