package pl.lodz.p;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class SudokuBoard {
    private int[] board = new int[81];

    // public method to set a new value for specific cell
    public void setValue(int row, int col, int value) {
        board[row * 9 + col] = value;
    }

    // public method to get a value from specific cell
    public int getValue(int row, int col) {
        return board[row * 9 + col];
    }

    // public method to fill up the sudoku board properly
    public void fillBoard() {
        filling(0);
    }

    private boolean filling(int index) {
        if (index == 81) {
            return true;
        }

        // from 0 to 80
        int row = index / 9; // number of row in which we are operating
        int col = index % 9; // number of column in which we are operating

        List<Integer> numbers = new ArrayList<>(); // creating a list with int type of values
        for (int n = 1; n <= 9; n++) {
            numbers.add(n); // adding numbers from 1 to 9 to this list
        }
        Collections.shuffle(numbers); // randomizing the order of all numbers in that list

        // copied from YouTube
        for (int num : numbers) {
            if (isValid(row, col, num)) {
                board[index] = num;
                if (filling(index + 1)) {
                    return true;
                }
                board[index] = 0;
            }
        }
        return false;
    }

    private boolean isValid(int row, int col, int num) {

        for (int i = 0; i < 9; i++) {
            if (board[row * 9 + i] == num) {
                return false; // checking if there is the same number in the whole row
            }
            if (board[i * 9 + col] == num) {
                return false; // checking if there is the same number in the whole column
            }
        }

        // generated with ChatGPT
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;

        // checking if there is the same number in the 3 by 3 block in which we are trying to fill in the number
        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if (board[r * 9 + c] == num) {
                    return false;
                }
            }
        }

        return true;
    }



    //zmienic na .toString()
    public void printBoard() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                System.out.print(board[row * 9 + col] + " ");
                if ((col + 1) % 9 == 0) {
                    System.out.println();
                }
            }
        }
    }

}