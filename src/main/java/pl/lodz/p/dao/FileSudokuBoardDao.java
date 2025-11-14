package pl.lodz.p.dao;

import pl.lodz.p.SudokuBoard;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

public class FileSudokuBoardDao implements Dao<SudokuBoard>, AutoCloseable {
    private final Path directoryPath;
    private static final String FILE_EXTENSION = ".sudoku";
    private boolean closed = false;

    public FileSudokuBoardDao(String directoryPath) {
        this.directoryPath = Paths.get(directoryPath);
        try {
            Files.createDirectories(this.directoryPath);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create directory: " + directoryPath, e);
        }
    }

    @Override
    public SudokuBoard read(String fileName) {
        checkNotClosed();
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be null or empty");
        }

        String fileWithExtension = fileName.endsWith(FILE_EXTENSION) ? fileName : fileName + FILE_EXTENSION;
        Path filePath = directoryPath.resolve(fileWithExtension);

        if (!Files.exists(filePath)) {
            throw new RuntimeException("File does not exist: " + filePath);
        }

        // Resources are automatically closed with try-with-resources
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(filePath))) {
            return (SudokuBoard) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Error reading SudokuBoard from file: " + fileName, e);
        }
    }

    @Override
    public void write(String fileName, SudokuBoard board) {
        checkNotClosed();
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be null or empty");
        }
        if (board == null) {
            throw new IllegalArgumentException("SudokuBoard cannot be null");
        }

        String baseName = fileName.replace(FILE_EXTENSION, "");
        String fileWithExtension = baseName + FILE_EXTENSION;
        Path filePath = directoryPath.resolve(fileWithExtension);

        // Resources are automatically closed with try-with-resources
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(filePath))) {
            oos.writeObject(board);
        } catch (IOException e) {
            throw new RuntimeException("Error writing SudokuBoard to file: " + fileName, e);
        }
    }

    @Override
    public List<String> names() {
        checkNotClosed();
        // Stream is automatically closed with try-with-resources
        try (var pathStream = Files.list(directoryPath)) {
            return pathStream
                    .filter(path -> Files.isRegularFile(path) && !path.getFileName().toString().startsWith("."))
                    .filter(path -> path.toString().endsWith(FILE_EXTENSION))
                    .map(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.substring(0, fileName.length() - FILE_EXTENSION.length());
                    })
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Error listing SudokuBoard files", e);
        }
    }

    @Override
    public void close() {
        closed = true;
        // No persistent resources to close since we use try-with-resources internally
    }

    private void checkNotClosed() {
        if (closed) {
            throw new IllegalStateException("FileSudokuBoardDao is closed and cannot be used");
        }
    }

    public String getDirectoryPath() {
        return directoryPath.toString();
    }
}