package pl.comp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Locale;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        LocaleManager.setLocale(Locale.ENGLISH);
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/pl/comp/main-menu.fxml"));
        loader.setResources(LocaleManager.getBundle());

        Parent root = loader.load();

        primaryStage.setTitle("Sudoku - Menu");
        primaryStage.setScene(new Scene(root, 300, 350));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}