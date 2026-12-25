import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;// arraylist to store all the tiles with MINES
import java.util.Random;// to place mines in random tiles
import javax.swing.*;

public class Minesweeper { // constructor
    private class MineTile extends JButton{ // extends is used to inherit the properties of jbutton
        int r;
        int c;

        public MineTile(int r, int c){
            this.r = r;
            this.c = c;

        }
    }

    int tileSize = 70;
    int numRows = 8;
    int numCols = numRows;
    int boardWidth = numCols* tileSize;
    int boardHt = numRows* tileSize;

    int mineCount = 7;

    // To create Game window
    JFrame frame = new JFrame("Minesweeper"); //title of our window
    JLabel textLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();
    JButton restart = new JButton();

    MineTile[][] board = new MineTile[numRows][numCols]; //2d array of mine tile
    ArrayList<MineTile> mineList;
    Random random = new Random();

    int tilesClicked = 0;
    boolean gameOver = false;


    Minesweeper(){//constructor
//       frame.setVisible(true);
       frame.setSize(boardWidth, boardHt);
       frame.setLocationRelativeTo(null);// will open the window at centre of our screen
       frame.setResizable(false);
       frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       frame.setLayout(new BorderLayout());

       textLabel.setFont(new Font("Arial", Font.BOLD, 20));
       textLabel.setHorizontalAlignment(JLabel.CENTER);
       textLabel.setText("Minesweeper");
       textLabel.setOpaque(true);

       textPanel.setLayout(new BorderLayout());
       textPanel.add(textLabel);
       frame.add(textPanel, BorderLayout.NORTH);

       textPanel.add(restart,BorderLayout.SOUTH);
       restart.setText("Restart");
       restart.addActionListener(e -> restartGame());

       boardPanel.setLayout(new GridLayout(numRows, numCols));//8x8
        boardPanel.setBackground(Color.green);
        frame.add(boardPanel);

        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                MineTile tile = new MineTile(r,c);
                board[r][c] = tile;


                tile.setFocusable(false);
                tile.setMargin(new Insets(0,0,0,0));
                tile.setFont(new Font("Arial Unicode MS",Font.PLAIN, 45));
//                tile.setText("1");
                tile.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (gameOver){
                            return;
                        }
                        MineTile tile = (MineTile) e.getSource();

                        //left click
                        if (e.getButton() == MouseEvent.BUTTON1){
                            if (tile.getText().isEmpty()){  //means we havnt opened it
                                if (mineList.contains(tile)){
                                    revealMines();
                                }
                                else {
                                    checkMines(tile.r, tile.c);
                                }
                            }
                        } else if (e.getButton()== MouseEvent.BUTTON3) {
                            if (tile.getText().isEmpty() && tile.isEnabled()){
                                tile.setText("🏴");
                            }
                            else if (tile.getText() == "🏴"){
                                tile.setText("");
                            }

                        }

                    }
                });//click handler
                boardPanel.add(tile);

            }

        }
        frame.setVisible(true);

        setMines();

    }
    void  setMines(){
        mineList = new ArrayList<MineTile>();


//        mineList.add(board[2][2]);
//        mineList.add(board[3][4]);
//        mineList.add(board[6][2]);
//        mineList.add(board[3][5]);
        int mineleft = mineCount;
        while (mineleft > 0){
            int r = random.nextInt(numRows);// 0-7
            int c = random.nextInt(numCols);

            MineTile tile = board[r][c];
            if (!mineList.contains(tile)){
                mineList.add(tile);
                mineleft -= 1;
            }
        }

    }
    void restartGame() {
        gameOver = false;
        tilesClicked = 0;

        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                MineTile tile = board[r][c];

                tile.setText("");
                tile.setEnabled(true);
            }
        }
        setMines();
        textLabel.setText("Minesweeper");
    }
    void revealMines(){
        for (int i = 0; i < mineList.size(); i++) {
            MineTile tile = mineList.get(i);
            tile.setText("💣");

        }
        gameOver = true;
        textLabel.setText(" GAME OVER !");
    }
    void checkMines(int r, int c){//  function to check how many mines are nearby
        if (r < 0 || r >= numRows || c<0 || c>= numCols) {
            return;
        }

        MineTile tile = board[r][c];// to get tile at those co-ordinates
        if (!tile.isEnabled()){
            return;
        }
        tile.setEnabled(false);//disable the button so that we cannot click on it again
        tilesClicked += 1;

        int minesFound = 0;

        //top 3 neighbours
        minesFound += countMine(r-1, c-1);//top left
        minesFound += countMine(r-1, c);//top mid
        minesFound += countMine(r-1, c+1);//top right

        // left n right
        minesFound += countMine(r, c-1);//adjacent left
        minesFound += countMine(r, c+1);//adjacent right

        //lower 3 neighbours
        minesFound += countMine(r+1, c-1);//lower left
        minesFound += countMine(r+1, c);//lower mid
        minesFound += countMine(r+1, c+1);//lower right

        if (minesFound > 0){
            tile.setText(Integer.toString(minesFound));// will set text equal to number of mines found
        }
        else {
            tile.setText("");

            //top 3
            checkMines(r-1, c-1);//top left
            checkMines(r-1,c);//top mid
            checkMines(r-1, c+1);//top right

            //left n right
            checkMines(r, c-1);// left
            checkMines(r,c+1);//right

            //lower 3
            checkMines(r+1, c-1);//lower left
            checkMines(r+1,c);//l mid
            checkMines(r+1, c+1);//l left



        }
        if (tilesClicked == numRows* numCols - mineList.size()){
            gameOver = true;
            textLabel.setText(" Mines Cleared !!");
        }
    }
    int countMine(int r, int c){
        if (r < 0 || r >= numRows || c<0 || c>= numCols) {
            return 0;
        }
        if (mineList.contains(board[r][c])){
            return 1;
        }
        return  0;
    }

}
