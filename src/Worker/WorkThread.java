package Worker;

import static java.lang.Thread.sleep;

public class WorkThread implements Runnable{

    private TaskList taskList;

    public WorkThread(TaskList taskList){
        this.taskList = taskList;
    }

    @Override
    public void run() {
        while (true){
            Runnable task = taskList.take();
            task.run();
            try {
                sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
