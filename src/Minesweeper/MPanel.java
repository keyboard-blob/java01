package Minesweeper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MPanel extends JPanel {

    public int X0=360,Y0=160,LINE=10,SIZE=30,bomb=10,flagCount=0;
    public boolean isMinesGenerated=false;
    public int[][]board=new int[LINE][LINE],
            numberMap=new int[LINE][LINE];
    public boolean[][]ifopen=new boolean[LINE][LINE],
            ifFlag=new boolean[LINE][LINE];
    Color verylightgray=new Color(245,245,245);
    Color purple=new Color(200,0,240);
    Color lpurple=new Color(200,0,200);
    Color darkgray3=new Color(50,50,50);
    public boolean isFirstClick=true,gameOver=false;
    public JLabel flagLabel;
    public Timer timer;
    public int seconds=0;
    public JLabel timerLabel;
    public String name;

    public void difficulty(int X0,int Y0,int LINE,int SIZE,int bomb){
        this.X0=X0;
        this.Y0=Y0;
        this.LINE=LINE;
        this.SIZE=SIZE;
        this.bomb=bomb;

        board=new int[LINE][LINE];
        numberMap=new int[LINE][LINE];
        ifopen=new boolean[LINE][LINE];
        ifFlag=new boolean[LINE][LINE];

        isMinesGenerated=false;
        isFirstClick=true;
        flagCount=0;
        gameOver=false;
        if (timer!=null&&timer.isRunning()){
            timer.stop();
        }
        seconds=0;
        if (timerLabel!=null){
            timerLabel.setText("⏱ 0s");
        }
        updateFlagLabel();
        repaint();
    }

    public void autoFlagAllMines() {
        for (int i=0;i<LINE-1;i++) {
            for (int j=0;j<LINE-1;j++) {
                if (board[i][j]==1 && !ifFlag[i][j]) {
                    ifFlag[i][j]=true;
                    flagCount++;
                }
            }
        }
        updateFlagLabel();
    }

    public void openAround(int row,int col) {

        int flagCountAround=0;
        for (int dr=-1;dr<=1;dr++) {
            for (int dc=-1;dc<=1;dc++) {
                if (dr==0&&dc==0) continue;
                int nr=row+dr;
                int nc=col+dc;
                if (nr>=0&&nr<LINE-1&&nc>=0&&nc<LINE-1) {
                    if (ifFlag[nr][nc]) {
                        flagCountAround++;
                    }
                }
            }
        }
        if (flagCountAround != numberMap[row][col]) {
            return;
        }

        for (int dr=-1;dr<=1;dr++) {
            for (int dc=-1;dc<=1;dc++) {
                if (dr==0&&dc==0) continue;
                int nr=row+dr;
                int nc=col+dc;
                if (nr>=0&&nr<LINE-1&&nc>=0&&nc<LINE-1) {
                    if (!ifFlag[nr][nc] && !ifopen[nr][nc]) {
                        openCell(nr, nc);
                    }
                }
            }
        }
        repaint();
    }

    public void startTimer() {
        if (timer != null && timer.isRunning()) {
            return;
        }
        seconds = 0;
        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                seconds++;
                if (timerLabel != null) {
                    timerLabel.setText("⏱ " + seconds + "s");
                }
            }
        });
        timer.start();
    }

    public void revealAllMines() {
        for (int i=0;i<LINE-1;i++) {
            for (int j=0;j<LINE-1;j++) {
                if (board[i][j]==1) {
                    ifopen[i][j]=true;
                }
            }
        }
    }

    public boolean checkWin() {
        for (int i=0;i<LINE-1;i++) {
            for (int j=0;j<LINE-1;j++) {
                if (board[i][j]!=1 && !ifopen[i][j]) {
                    return false;
                }
            }
        }
        return true;
    }

    public void restartGame() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        seconds=0;
        if (timerLabel != null) {
            timerLabel.setText("⏱ 0s");
        }

        for (int i=0;i<LINE;i++){
            for (int j=0;j<LINE;j++){
                board[i][j]=0;
                numberMap[i][j]=0;
                ifopen[i][j]=false;
                ifFlag[i][j]=false;
            }
        }
        isMinesGenerated=false;
        isFirstClick=true;
        flagCount=0;
        gameOver=false;
        updateFlagLabel();
        repaint();
    }

    public void updateFlagLabel() {
        if (flagLabel != null) {
            flagLabel.setText("🚩 " + (bomb - flagCount));
        }
    }

    public void Numbers() {

        for (int i=0;i<LINE;i++){
            for (int j=0;j<LINE;j++){
                if (board[i][j]==1){
                    numberMap[i][j]=-1;
                    continue;
                }
                int count = 0;

                for (int dr=-1;dr<=1;dr++) {
                    for (int dc=-1;dc<=1;dc++) {

                        if (dr==0&&dc==0) continue;

                        int nr=i+dr;
                        int nc=j+dc;

                        if (nr>=0&&nr<LINE&&nc>=0&&nc<LINE) {
                            if (board[nr][nc]==1){
                                count++;
                            }
                        }
                    }
                }
                numberMap[i][j] = count;
            }
        }
    }

    public void openCell(int row, int col) {
        if (row < 0 || row >= LINE || col < 0 || col >= LINE) {
            return;
        }
        if (ifopen[row][col]) {
            return;
        }
        if (gameOver) {
            return;
        }

        if (numberMap[row][col] == -1) {
            ifopen[row][col]=true;
            gameOver=true;
            if (timer != null && timer.isRunning()) {
                timer.stop();
            }
            revealAllMines();
            repaint();
            JOptionPane.showMessageDialog(this, "游戏失败!");
            repaint();
            return;
        }

        if (ifFlag[row][col]) {
            ifFlag[row][col]=false;
            flagCount--;
        }

        ifopen[row][col]=true;
        updateFlagLabel();

        if (numberMap[row][col] == 0) {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) continue;
                    openCell(row + dr, col + dc);
                }
            }
        }
        if (!gameOver&&checkWin()) {
            gameOver=true;
            if (timer != null && timer.isRunning()) {
                timer.stop();
            }
            autoFlagAllMines();
            repaint();
            JOptionPane.showMessageDialog(this, "你赢了！");
            repaint();
        }
    }

    public void placePiece(int x,int y) {

        if (gameOver) {
            return;
        }

        int col=(x-X0)/SIZE;
        int row=(y-Y0)/SIZE;

        if (row < 0 || row >= LINE || col < 0 || col >= LINE) {
            return;
        }

        if (isFirstClick) {
            generateMines(row, col);
            isFirstClick = false;
            Numbers();
            startTimer();
        }

        if (ifopen[row][col] && numberMap[row][col] > 0) {
            openAround(row, col);
            return;
        }

        if (!ifopen[row][col]){
            openCell(row, col);
            repaint();
        }
    }

    public void generateMines(int safeRow,int safeCol){

        if (isMinesGenerated) {
            return;
        }

        for (int i = 0; i < LINE; i++) {
            for (int j = 0; j < LINE; j++) {
                board[i][j] = 0;
            }
        }

        int mineCount=bomb;
        int placed=0;

        while (placed < mineCount) {
            int row = (int) (Math.random() * (LINE-1));
            int col = (int) (Math.random() * (LINE-1));

            boolean isNearSafe = false;
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nr = safeRow + dr;
                    int nc = safeCol + dc;
                    if (row == nr && col == nc) {
                        isNearSafe = true;
                        break;
                    }
                }
            }
            if (isNearSafe) {
                continue;
            }

                if (board[row][col] == 0) {
                board[row][col] = 1;
                placed++;
                    System.out.println("雷 : " + row + ", " + col);
            }
        }
        isMinesGenerated = true;
    }
    public void flag(int x, int y) {
        if (gameOver) {
            return;
        }

        int col=(x-X0)/SIZE;
        int row=(y-Y0)/SIZE;

        if (row<0||row>=LINE-1||col<0||col>=LINE-1) {
            return;
        }

        if (ifopen[row][col]) {
            return;
        }

        if (ifFlag[row][col]) {
            ifFlag[row][col]=false;
            flagCount--;
            updateFlagLabel();
            repaint();
            return;
        }

        if (flagCount >= bomb) {
            return;
        }

        ifFlag[row][col]=true;
        flagCount++;
        updateFlagLabel();
        repaint();
    }

    @Override
    public void paint(Graphics g){
        super.paint(g);

        boolean startgame=true;

        Numbers();

        for (int i=0;i<LINE-1;i++){
            for (int j=0;j<LINE-1;j++){
                g.setColor(verylightgray);
                g.fillRect(X0+j*SIZE,Y0+i*SIZE,SIZE,SIZE);

                int num=numberMap[i][j];
                if (num>0){
                    g.setColor(Color.BLACK);
                    g.setFont(new Font("",Font.BOLD,16));
                    g.drawString(String.valueOf(num),X0+j*SIZE+10,Y0+i*SIZE+20);
                }
                else if (num<0){
                    g.setColor(Color.black);
                    g.setFont(new Font("",Font.BOLD,15));
                    g.drawString("\uD83D\uDCA3",X0+j*SIZE+7,Y0+i*SIZE+23);
                }
            }
        }

        for (int i=0;i<LINE-1;i++){
            for (int j=0;j<LINE-1;j++){
                if (!ifopen[i][j]){
                g.setColor(Color.lightGray);
                g.fillRect(X0+j*SIZE,Y0+i*SIZE,SIZE,SIZE);
                }
                if (ifFlag[i][j]) {
                    g.setColor(Color.RED);
                    g.setFont(new Font("", Font.BOLD, 20));
                    g.drawString("🚩", X0+j*SIZE+6, Y0+i*SIZE+24);
                }
            }
        }

        for (int i=0;i<LINE;i++) {
            g.setColor(Color.BLACK);
            g.drawLine(X0,Y0+SIZE*i,X0+(LINE-1)*SIZE,Y0+SIZE*i);
            g.drawLine(X0+SIZE*i,Y0,X0+SIZE*i,Y0+(LINE-1)*SIZE);
        }
    }
}
