package pl.comp;

import pl.comp.exceptions.SudokuSolverException;

import java.io.Serializable;

public interface SudokuSolver extends Serializable {
    void solve(SudokuBoard board) throws SudokuSolverException;
}
