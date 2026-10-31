package Worker;

import java.util.Random;
import static java.lang.Thread.sleep;

public class Main {

    public static void main(String[] args) {
        TaskList taskList =new TaskList();
        int type;

        //新建3个打工人
        for (int i=0;i<3;i++){
            WorkThread thread=new WorkThread(taskList);
            new  Thread(thread,"牛马"+(i+1)+"号").start();
        }

        //主线程也别闲着
        //开始随机挂三种任务
        Random random=new Random();
        int id=0;
        while (true){
            type=random.nextInt(3);

            if (type==0){
                taskList.put(new TaskA(id++));
            }else if (type==1){
                taskList.put(new TaskB(id++));
            }else {
                taskList.put(new TaskC(id++));
            }

            try {
                sleep(250);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
