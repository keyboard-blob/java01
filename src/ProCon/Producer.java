package ProCon;

import static java.lang.Thread.sleep;

public class Producer implements Runnable {

    private Buffer buffer;

    public Producer(Buffer buffer){
        this.buffer=buffer;
    }

    @Override
    public void run() {
        while (true){
            buffer.produce(1);
            try {
                sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
