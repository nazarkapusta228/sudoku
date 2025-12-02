package pl.comp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.SudokuDaoException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class FileSudokuBoardDao implements Dao<SudokuBoard> {
    private final Path directoryPath;
    private static final String FILE_EXTENSION = ".sudoku";
    private boolean closed = false;
    private final Logger logger = LoggerFactory.getLogger(FileSudokuBoardDao.class);

    public FileSudokuBoardDao(String directoryPath) {
        this.directoryPath = Paths.get(directoryPath);
        try {
            Files.createDirectories(this.directoryPath);
        } catch (IOException e) {
            logger.error("Cannot create directory: {}", directoryPath, e);
            throw new SudokuDaoException("error.dao.write", e);
        }
    }

    @Override
    public SudokuBoard read(String fileName) {
        checkNotClosed();
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new SudokuDaoException("error.dao.read");
        }

        String fileWithExtension = fileName.endsWith(FILE_EXTENSION) ? fileName : fileName + FILE_EXTENSION;
        Path filePath = directoryPath.resolve(fileWithExtension);

        if (!Files.exists(filePath)) {
            logger.error("File does not exist: {}", filePath);
            throw new SudokuDaoException("error.dao.read");
        }

        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(filePath))) {
            return (SudokuBoard) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            String msg = LocaleManager.getErrorMessage("error.dao.read");
            logger.error(msg + " {}", fileName, e);
            throw new SudokuDaoException("error.dao.read", e);
        }
    }

    @Override
    public void write(String fileName, SudokuBoard board) {
        checkNotClosed();
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new SudokuDaoException("error.dao.write");
        }
        if (board == null) {
            throw new SudokuDaoException("error.dao.write");
        }

        String baseName = fileName.replace(FILE_EXTENSION, "");
        String fileWithExtension = baseName + FILE_EXTENSION;
        Path filePath = directoryPath.resolve(fileWithExtension);

        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(filePath))) {
            oos.writeObject(board);
        } catch (IOException e) {
            String msg = LocaleManager.getErrorMessage("error.dao.write");
            logger.error(msg + " {}", fileName, e);
            throw new SudokuDaoException("error.dao.write", e);
        }
    }

    @Override
    public List<String> names() {
        checkNotClosed();
        try (var pathStream = Files.list(directoryPath)) {
            return pathStream
                    .filter(path -> Files.isRegularFile(path) && !path.getFileName().toString().startsWith("."))
                    .filter(path -> path.toString().endsWith(FILE_EXTENSION))
                    .map(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.substring(0, fileName.length() - FILE_EXTENSION.length());
                    })
                    .sorted()
                    .toList();
        } catch (IOException e) {
            String msg = LocaleManager.getErrorMessage("error.dao.read");
            logger.error(msg, e);
            throw new SudokuDaoException("error.dao.read", e);
        }
    }

    @Override
    public void close() {
        closed = true;
    }

    private void checkNotClosed() {
        if (closed) {
            throw new SudokuDaoException("error.dao.write");
        }
    }

    public String getDirectoryPath() {
        return directoryPath.toString();
    }
}
