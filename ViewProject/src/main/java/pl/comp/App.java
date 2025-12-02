package pl.comp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.ResourceBundle;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        Locale locale = new Locale("en");
        ResourceBundle bundle = ResourceBundle.getBundle("i18n.messages", locale);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/pl/comp/main-menu.fxml"));
        loader.setResources(bundle);
        Parent root = loader.load();

        MainController controller = loader.getController();

        controller.setStage(primaryStage);

        Scene scene = new Scene(root, 300, 350);
        primaryStage.setScene(scene);

        controller.updateTexts();

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
