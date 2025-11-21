package pl.lodz.p;

public enum DifficultyLevel {
    EASY(20),
    MEDIUM(40),
    HARD(60);

    private final int fieldsToRemove;

    DifficultyLevel(int fieldsToRemove) {
        this.fieldsToRemove = fieldsToRemove;
    }

    public void removeFields(SudokuBoard board) {
        int removed = 0;
        while (removed < fieldsToRemove) {
            int row = (int) (Math.random() * 9);
            int col = (int) (Math.random() * 9);

            if (board.get(row, col) != 0) {
                board.set(row, col, 0);
                removed++;
            }
        }
    }

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}