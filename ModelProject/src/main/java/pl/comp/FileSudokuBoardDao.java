package pl.comp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.DataAccessException;
import pl.comp.exceptions.GameException;
import pl.comp.exceptions.ValidationException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class FileSudokuBoardDao implements Dao<SudokuBoard> {

    private static final Logger logger = LoggerFactory.getLogger(FileSudokuBoardDao.class);
    private final Path directoryPath;
    private static final String FILE_EXTENSION = ".sudoku";
    private boolean closed = false;

    public FileSudokuBoardDao(String directoryPath) {
        this.directoryPath = Paths.get(directoryPath);
        try {
            Files.createDirectories(this.directoryPath);
            logger.info("Directory created or already exists: {}", this.directoryPath);
        } catch (IOException e) {
            logger.error("Cannot create directory: {}", directoryPath, e);
            throw new DataAccessException("file.cannot.create", e, directoryPath);
        }
    }

    @Override
    public SudokuBoard read(String fileName) {
        checkNotClosed();

        if (fileName == null || fileName.trim().isEmpty()) {
            logger.error("File name cannot be null or empty");
            throw new ValidationException("null.argument");
        }

        String fileWithExtension = fileName.endsWith(FILE_EXTENSION) ? fileName : fileName + FILE_EXTENSION;
        Path filePath = directoryPath.resolve(fileWithExtension);

        if (!Files.exists(filePath)) {
            logger.error("File does not exist: {}", filePath);
            throw new DataAccessException("file.not.found", filePath.toString());
        }

        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(filePath))) {
            SudokuBoard board = (SudokuBoard) ois.readObject();
            logger.info("SudokuBoard loaded from file: {}", fileWithExtension);
            return board;
        } catch (IOException | ClassNotFoundException e) {
            logger.error("Error reading SudokuBoard from file: {}", fileName, e);
            throw new DataAccessException("read.error", e, fileName);
        }
    }

    @Override
    public void write(String fileName, SudokuBoard board) {
        checkNotClosed();

        if (fileName == null || fileName.trim().isEmpty()) {
            logger.error("File name cannot be null or empty");
            throw new ValidationException("null.argument");
        }
        if (board == null) {
            logger.error("SudokuBoard cannot be null");
            throw new ValidationException("null.argument");
        }

        String baseName = fileName.replace(FILE_EXTENSION, "");
        String fileWithExtension = baseName + FILE_EXTENSION;
        Path filePath = directoryPath.resolve(fileWithExtension);

        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(filePath))) {
            oos.writeObject(board);
            logger.info("SudokuBoard saved to file: {}", fileWithExtension);
        } catch (IOException e) {
            logger.error("Error writing SudokuBoard to file: {}", fileName, e);
            throw new DataAccessException("write.error", e, fileName);
        }
    }

    @Override
    public List<String> names() {
        checkNotClosed();

        try (var pathStream = Files.list(directoryPath)) {
            List<String> list = pathStream
                    .filter(path -> Files.isRegularFile(path) && !path.getFileName().toString().startsWith("."))
                    .filter(path -> path.toString().endsWith(FILE_EXTENSION))
                    .map(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.substring(0, fileName.length() - FILE_EXTENSION.length());
                    })
                    .sorted()
                    .toList();
            logger.info("Retrieved {} file names from directory", list.size());
            return list;
        } catch (IOException e) {
            logger.error("Error listing SudokuBoard files", e);
            throw new DataAccessException("read.error", e, directoryPath.toString());
        }
    }

    @Override
    public void close() {
        closed = true;
        logger.info("FileSudokuBoardDao is now closed");
    }

    private void checkNotClosed() {
        if (closed) {
            logger.error("Attempted operation on closed FileSudokuBoardDao");
            throw new GameException("dao.closed");
        }
    }

    public String getDirectoryPath() {
        return directoryPath.toString();
    }
}