package pl.lodz.p;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SudokuBoardTest {

//    @Test
//    public void testFillBoardIsValid() {
//        SudokuBoard board = new SudokuBoard();
//        board.fillBoard();
//
//        // checking every row if there are any duplicates
//        for (int row = 0; row < 9; row++) {
//            List<Integer> numbers = new ArrayList<>();
//            for (int col = 0; col < 9; col++) {
//                int num = board.getValue(row, col);
//                assertTrue(num >= 1 && num <= 9, "Number has to be between 1 and 9");
//                assertFalse(numbers.contains(num), "The number is not unique in row");
//                numbers.add(num);
//            }
//        }
//
//        // checking every column if there are any duplicates
//        for (int col = 0; col < 9; col++) {
//            List<Integer> numbers = new ArrayList<>();
//            for (int row = 0; row < 9; row++) {
//                int num = board.getValue(row, col);
//                assertFalse(numbers.contains(num), "The number is not unique in column");
//                numbers.add(num);
//            }
//        }
//
//
//        //za duza petla
//        // checking in every block of 3 by 3 cells
//        for (int startRow = 0; startRow < 9; startRow += 3) {
//            for (int startCol = 0; startCol < 9; startCol += 3) {
//                List<Integer> numbers = new ArrayList<>();
//                for (int r = startRow; r < startRow + 3; r++) {
//                    for (int c = startCol; c < startCol + 3; c++) {
//                        int num = board.getValue(r, c);
//                        assertFalse(numbers.contains(num), "The number is not unique in 3 by 3 block");
//                        numbers.add(num);
//                    }
//                }
//            }
//        }
//    }
//
//    @Test
//    public void testFillBoardGeneratesUniqueBoards() {
//        SudokuBoard board1 = new SudokuBoard();
//        SudokuBoard board2 = new SudokuBoard();
//
//        board1.fillBoard();
//        board2.fillBoard();
//
//        // generated with ChatGPT
//        boolean different = false;
//
//        for (int row = 0; row < 9 && !different; row++) {
//            for (int col = 0; col < 9; col++) {
//                if (board1.getValue(row, col) != board2.getValue(row, col)) {
//                    different = true;
//                    break;
//                }
//            }
//        }
//        assertTrue(different, "Two boards were not unique");
//    }
}