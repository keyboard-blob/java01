package gomoku;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class MPanel extends JPanel {

    public int X0=45,Y0=35,LINE=15,SIZE=50,Ps=44,Pr=Ps/2,cut=1,step=0;
    public int[][]board= new int[LINE][LINE];
    public int[] rexArr=new int[LINE*LINE];
    public int[] reyArr=new int[LINE*LINE];
    public HashMap<String,Integer>hm=new HashMap<>();
    public boolean game=false,ifoneplayer=false;
    public Timer reviewTimer;
    Color purple=new Color(200,0,240);
    Color lpurple=new Color(200,0,200);

    public MPanel(){
        hm.put("1",20);
        hm.put("11",200);
        hm.put("111",2000);
        hm.put("1111",3000);

        hm.put("2",20);
        hm.put("22",200);
        hm.put("222",2000);
        hm.put("2222",3000);

        hm.put("12",10);
        hm.put("112",100);
        hm.put("1112",1000);
        hm.put("11112",2000);

        hm.put("21",10);
        hm.put("221",100);
        hm.put("2221",1000);
        hm.put("22221",2000);
    }

    public void back() {
        if (!game) {
            return;
        }
        if (step <= 0) {
            return;
        }

        int lastStep = step - 1;
        int col = rexArr[lastStep];
        int row = reyArr[lastStep];

        board[row][col] = 0;

        rexArr[lastStep] = 0;
        reyArr[lastStep] = 0;

        if (step <= 0) {
            cut = 1;
        } else {
            cut = (step % 2 == 1) ? 1 : 2;
        }
        step--;
        repaint();
    }

    public void startGame() {
        if (reviewTimer != null && reviewTimer.isRunning()) {
            reviewTimer.stop();
        }
        for (int i=0;i<LINE;i++) {
            for (int j=0;j<LINE;j++) {
                board[i][j]=0;
            }
        }
        for (int i=0;i<LINE*LINE;i++) {
            rexArr[i]=0;
            reyArr[i]=0;
        }
        step=0;
        cut=1;
        game=true;
        repaint();
    }

    public void placePiece(int x,int y) {

        if (!game) {
            return;
        }

        int col = (x - X0 + SIZE / 2) / SIZE;
        int row = (y - Y0 + SIZE / 2) / SIZE;

        if (board[row][col] == 1 || board[row][col] == 2) {
            return;
        }

        board[row][col] = cut;
        repaint();

        rexArr[step] = col;
        reyArr[step] = row;
        step++;

        if (checkWin(row, col, cut)) {

            if (cut == 1) {
                JOptionPane.showMessageDialog(this, "黑棋获胜！");
                game = false;
            } else {
                JOptionPane.showMessageDialog(this, "白棋获胜！");
                game = false;
            }
            return;
        }

        if (cut == 1) {
            cut = 2;
        } else {
            cut = 1;
        }
        if (ifoneplayer && cut == 2 && game) {
            AI();
        }

    }
    public boolean checkWin(int row,int col,int color) {

        int[][] directions={
                {0,1},
                {1,0},
                {1,1},
                {1,-1}
        };

        for (int[] dir:directions) {
            int count=1;
            int dr=dir[0];
            int dc=dir[1];

            for (int i=1;i<5;i++){
                int nr=row+dr*i;
                int nc=col+dc*i;
                if (nr<0||nr>=LINE||nc<0||nc>=LINE)break;
                if (board[nr][nc]==color)count++;
                else break;
            }

            for (int i=1;i<5;i++) {
                int nr=row-dr*i;
                int nc=col-dc*i;
                if (nr<0||nr>=LINE||nc<0||nc>=LINE) break;
                if (board[nr][nc]==color)count++;
                else break;
            }

            if (count>=5) {
                return true;
            }
        }
        return false;
    }
    @Override
    public void paint(Graphics g){
        super.paint(g);

        for(int i=0;i<LINE;i++) {
            g.drawLine(X0, Y0+SIZE*i, X0+(LINE-1)*SIZE, Y0+SIZE*i);
            g.drawLine(X0+SIZE*i, Y0,X0+SIZE*i,Y0+(LINE-1)*SIZE);
        }


        // 棋子
        for (int r=0;r<LINE;r++){
            for (int l=0;l<LINE;l++){
                if (board[r][l]==1){
                    g.setColor(Color.black);//黑子
                    g.fillOval(X0+l*SIZE-Pr,Y0+r*SIZE-Pr,Ps,Ps);
                    g.setColor(Color.BLACK);//黑边
                    g.drawOval(X0+l*SIZE-Pr,Y0+r*SIZE-Pr,Ps,Ps);
                } else if (board[r][l]==2){
                    g.setColor(Color.white);//白子
                    g.fillOval(X0+l*SIZE-Pr,Y0+r*SIZE-Pr,Ps,Ps);
                    g.setColor(Color.BLACK);//黑边
                    g.drawOval(X0+l*SIZE-Pr,Y0+r*SIZE-Pr,Ps,Ps);
                }
            }
        }
    }

    public void AI(){
        int[][] chessValue = new int[LINE][LINE];
        for (int i=0;i<LINE;i++){
            for (int j=0;j<LINE;j++){

                if(board[i][j]!=0) continue;

                String code="";
                int color=0;

                //往右
                for (int k=j+1;k<LINE;k++){
                    if(board[i][k]==0) break;
                    if(color==0){color=board[i][k]; code+=board[i][k];
                    }
                    else if(board[i][k]==color){
                        code+=board[i][k];
                    }

                    else {
                        code+=board[i][k]; break;
                    }
                }
                Integer value=hm.get(code);
                if(value!=null) chessValue[i][j]+=value;

                //往左
                code=""; color=0;
                for (int k=j-1;k>=0;k--){
                    if (board[i][k]==0) break;
                    if (color==0){
                        color=board[i][k]; code+=board[i][k];
                    }
                    else if(board[i][k]==color){
                        code+=board[i][k];
                    }
                    else {
                        code+=board[i][k]; break;
                    }
                }
                value=hm.get(code);
                if (value!=null) chessValue[i][j]+=value;

                //往上
                code=""; color=0;
                for (int k=i+1;k<LINE;k++){
                    if (board[k][j]==0) break;
                    if (color==0){
                        color=board[k][j]; code+=board[k][j];
                    }
                    else if (board[k][j]==color){
                        code+=board[k][j];
                    }
                    else {
                        code+=board[k][j]; break;
                    }
                }
                value=hm.get(code);
                if(value!=null) chessValue[i][j]+=value;

                //往下
                code=""; color=0;
                for (int k=i-1;k>=0;k--){
                    if (board[k][j]==0) break;
                    if (color==0){
                        color=board[k][j]; code+=board[k][j];
                    }
                    else if (board[k][j]==color){
                        code+=board[k][j];
                    }
                    else {
                        code+=board[k][j]; break;
                    }
                }
                value=hm.get(code);
                if (value!=null) chessValue[i][j]+=value;

                //右上
                code=""; color=0;
                for (int k=1;i+k<LINE&&j+k<LINE;k++){
                    if (board[i+k][j+k]==0) break;
                    if (color==0){
                        color=board[i+k][j+k]; code+=board[i+k][j+k];
                    }
                    else if (board[i+k][j+k]==color){
                        code+=board[i+k][j+k];
                    }
                    else {
                        code+=board[i+k][j+k]; break;
                    }
                }
                value=hm.get(code);
                if (value!=null) chessValue[i][j]+=value;

                //右下
                code=""; color=0;
                for (int k=1;i-k>=0&&j-k>=0;k++){
                    if (board[i-k][j-k]==0) break;
                    if (color==0){
                        color=board[i-k][j-k]; code+=board[i-k][j-k];
                    }
                    else if (board[i-k][j-k]==color){
                        code+=board[i-k][j-k];
                    }
                    else {
                        code+=board[i-k][j-k]; break;
                    }
                }
                value=hm.get(code);
                if (value!=null) chessValue[i][j]+=value;

                //左上
                code=""; color=0;
                for (int k=1;i-k>=0&&j+k<LINE;k++){
                    if (board[i-k][j+k]==0) break;
                    if (color==0){
                        color=board[i-k][j+k]; code+=board[i-k][j+k];
                    }
                    else if (board[i-k][j+k]==color){
                        code+=board[i-k][j+k];
                    }
                    else {
                        code+=board[i-k][j+k]; break;
                    }
                }
                value=hm.get(code);
                if (value!=null) chessValue[i][j]+=value;

                //左下
                code=""; color=0;
                for (int k=1;i+k<LINE&&j-k>=0;k++){
                    if (board[i+k][j-k]==0) break;
                    if (color==0){
                        color=board[i+k][j-k]; code+=board[i+k][j-k];
                    }
                    else if (board[i+k][j-k]==color){
                        code+=board[i+k][j-k];
                    }
                    else {
                        code+=board[i+k][j-k]; break;
                    }
                }
                value=hm.get(code);
                if( value!=null) chessValue[i][j]+=value;
            }
        }
        int maxScore=-1;
        ArrayList<int[]> bestPositions=new ArrayList<int[]>();
        for (int i=0;i<LINE;i++){
            for (int j=0;j<LINE;j++){
                if (chessValue[i][j]>maxScore){
                    maxScore=chessValue[i][j];
                    bestPositions.clear();
                    bestPositions.add(new int[]{i,j});
                }else if (chessValue[i][j]==maxScore){
                    bestPositions.add(new int[]{i,j});
                }
            }
        }
        int aiRow=-1, aiCol=-1;
        if (!bestPositions.isEmpty()){
            Random rand=new java.util.Random();
            int[] chosen=bestPositions.get(rand.nextInt(bestPositions.size()));
            aiRow=chosen[0];
            aiCol=chosen[1];
        }
        if(aiRow!=-1 && aiCol!=-1){
            board[aiRow][aiCol]=cut;
            repaint();
            rexArr[step]=aiCol;
            reyArr[step]=aiRow;
            step++;
            if(checkWin(aiRow, aiCol, cut)){
                if (cut==1){
                    JOptionPane.showMessageDialog(this, "黑棋获胜！");
                }else {
                    JOptionPane.showMessageDialog(this, "白棋获胜！");
                }
                game=false;
                return;
            }
            cut=(cut==1)?2:1;
        }
    }

    public void review() {
        if (!game) {
            if (reviewTimer != null && reviewTimer.isRunning()) {
                reviewTimer.stop();
            }
            for (int i=0;i<LINE;i++) {
                for (int j=0;j<LINE;j++) {
                    board[i][j]=0;
                }
            }
            cut=1;
            repaint();
            reviewTimer = new Timer(500, new ActionListener() {
                int current=0;
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (current >= step) {
                        reviewTimer.stop();
                        for (int i=0;i<LINE*LINE;i++) {
                            rexArr[i]=0;
                            reyArr[i]=0;
                        }
                        current=0;
                        step=0;
                        return;
                    }
                    int col=rexArr[current];
                    int row=reyArr[current];
                    int color=(current%2==0)?1:2;
                    board[row][col]=color;
                    repaint();
                    current++;
                }
            });
            reviewTimer.setRepeats(true);
            reviewTimer.start();
        }
    }
}