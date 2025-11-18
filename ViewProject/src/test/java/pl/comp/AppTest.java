package pl.comp;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class AppTest
{
    @Test
    void main() {
        App.main(new String[]{});
    }

    @Test
    void testMainPrintsHelloWorld() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            App.main(new String[]{});
            String output = outContent.toString().trim();
            assertEquals("Hello World!", output);
        } finally {
            System.setOut(originalOut);
        }
    }
}
