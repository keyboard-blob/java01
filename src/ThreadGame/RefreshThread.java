package ThreadGame;

import java.awt.*;
import java.util.ArrayList;

public class RefreshThread extends Thread {

    public GamePanel panel;
    public GameListener listener;
    int fireCooldown = 0;

    public RefreshThread(GamePanel panel, GameListener listener) {
        this.panel = panel;
        this.listener = listener;
    }

    @Override
    public void run() {
        while (true) {
            if (GameListener.gameOver) {
                panel.repaint();
                try {
                    sleep(200);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                continue;
            }

            if (GameListener.fever&&System.currentTimeMillis()>GameListener.feverEndTime) {
                GameListener.fever=false;
            }

            if (GameListener.firing) {
                fireCooldown--;
                if (fireCooldown<=0) {
                    listener.threads.add(new Ball(listener.enemyImg));
                    if (GameListener.fever){
                        fireCooldown=3+(int)(Math.random()*10);
                    }else {
                        fireCooldown=5+(int)(Math.random()*30);
                    }
                }
            }

            for (int i=listener.threads.size()-1;i>=0;i--) {
                Ball t=listener.threads.get(i);
                t.move();
                if (!GameListener.gameOver&&!GameListener.fever&&!t.isPlayerBullet&&t.hitPlayer(listener.player)) {
                    GameListener.gameOver=true;

                    GameListener.recentScores.addFirst(GameListener.score);
                    GameListener.highScores.add(GameListener.score);
                    GameListener.highScores.sort((a, b) -> b-a);
                    while (GameListener.highScores.size()>5){
                        GameListener.highScores.removeLast();
                    }
                    while (GameListener.recentScores.size()>5){
                        GameListener.recentScores.removeLast();
                    }
                    GameListener.saveScores();
                }else if (GameListener.fever&&!t.isPlayerBullet&&t.hitPlayer(listener.player)){
                    listener.threads.remove(i);
                    listener.booms.add(new long[]{t.x,t.y,System.currentTimeMillis()});
                }
                if (t.dead) {
                    listener.threads.remove(i);
                }
            }

            long now=System.currentTimeMillis();
            for (int i=listener.booms.size()-1;i>=0;i--) {
                if (now-listener.booms.get(i)[2]>100){
                    listener.booms.remove(i);
                }
            }

            listener.player.move();

            ArrayList<Ball> toRemove=new ArrayList<>();
            for (Ball bullet:listener.threads){
                if (!bullet.isPlayerBullet){
                    continue;
                }
                for (Ball enemy:listener.threads){
                    if (enemy.isPlayerBullet){
                        continue;
                    }
                    if (bullet.hit(enemy)) {
                        toRemove.add(bullet);
                        toRemove.add(enemy);
                        listener.booms.add(new long[]{enemy.x,enemy.y,System.currentTimeMillis()});
                        GameListener.score+=GameListener.fever?10:5;
                        if (!GameListener.fever){
                            GameListener.killCount++;
                        }

                        if (!GameListener.fever&&GameListener.killCount>=25) {
                            GameListener.fever=true;
                            GameListener.feverEndTime=System.currentTimeMillis()+10000;
                            GameListener.killCount=0;
                        }

                        break;
                    }
                }
            }
            listener.threads.removeAll(toRemove);

            if (GameListener.firing){
                GamePanel.time+=0.01;
            }

            panel.repaint();

            try {
                sleep(10);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}