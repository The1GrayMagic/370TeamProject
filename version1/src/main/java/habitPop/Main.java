package habitPop;
//this main starts the program by setting the Scene and starting the db. The sence are in the FXML which define the gui


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.prefs.Preferences;

import java.io.IOException;

public class Main extends Application {

    String StartPage = "/habitpop/MainView.fxml";
    String TestPage = "/habitpop/NewHabit.fxml";


    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(StartPage));

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                getClass().getResource("/habitpop/css/base.css")
                        .toExternalForm()
        );

        Preferences preferences =
                Preferences.userRoot().node("habitPop/settings");

        if (preferences.getBoolean("darkMode", false)) {
            scene.getRoot().getStyleClass().add("dark-mode");
        }

        stage.setScene(scene);
        stage.setTitle("HabitPop");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }


}
