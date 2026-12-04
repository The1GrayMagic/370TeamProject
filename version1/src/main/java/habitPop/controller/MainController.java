package habitPop.controller;

import java.io.IOException;
import java.util.prefs.Preferences;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class MainController {

    private final DatabaseManager databaseManager = new DatabaseManager();
    private final AppStatus appState = new AppStatus();

    private final Preferences preferences =
            Preferences.userRoot().node("habitPop/settings");

    @FXML
    private AnchorPane pageContainer;

    private void setStageToScreenSize() {

        Stage stage = (Stage) pageContainer.getScene().getWindow();

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

        stage.setX(screenBounds.getMinX());
        stage.setY(screenBounds.getMinY());

        stage.setWidth(screenBounds.getWidth());
        stage.setHeight(screenBounds.getHeight());
    }

    private void loadPage(String fileName) {

        try {

            FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/habitpop/" + fileName)
                    );

            Parent page = loader.load();

            Object controller = loader.getController();

            if (controller instanceof HomeController homeController) {

                homeController.setAppState(appState);
                homeController.setDatabaseManager(databaseManager);
                homeController.setMainController(this);

                homeController.loadHome();

            }

            if (controller instanceof NewHabitController newHabitController) {

                newHabitController.setAppState(appState);
                newHabitController.setDatabaseManager(databaseManager);
                newHabitController.setMainController(this);
            }

            if (controller instanceof LocationController locationController) {

                locationController.setAppState(appState);
                locationController.setDatabaseManager(databaseManager);
                locationController.setMainController(this);

                locationController.loadLocations();
            }

            if (controller instanceof PriorityController priorityController) {

                priorityController.setAppState(appState);
                priorityController.setDatabaseManager(databaseManager);
                priorityController.setMainController(this);

                priorityController.load();

            }
            if (controller instanceof ViewHabitController viewController) {

                viewController.setAppState(appState);
                viewController.setDatabaseManager(databaseManager);
                viewController.setMainController(this);

                viewController.load();
            }

            if (controller instanceof EditHabitController editHabitController) {

                editHabitController.setAppState(appState);
                editHabitController.setDatabaseManager(databaseManager);
                editHabitController.setMainController(this);

                editHabitController.load();
            }

            if (controller instanceof SettingsController settingsController) {

                settingsController.setAppState(appState);

            }

            pageContainer.getChildren().setAll(page);

            // Make loaded page fill the AnchorPane
            AnchorPane.setTopAnchor(page, 0.0);
            AnchorPane.setBottomAnchor(page, 0.0);
            AnchorPane.setLeftAnchor(page, 0.0);
            AnchorPane.setRightAnchor(page, 0.0);

        } catch (IOException e) {

            e.printStackTrace();
        }
    }



    @FXML
    void showHome() {
        loadPage("Home.fxml");

    }
     void showNewHabit() {
        loadPage("NewHabit.fxml");
    }


    @FXML
    private void showLocation() {
        loadPage("Location.fxml");
    }

    @FXML
    private void showPriority() {
        loadPage("Priority.fxml");
    }

    @FXML
    private void showSettings() {
        loadPage("Settings.fxml");
    }

    @FXML
    public void showEdit() { loadPage("EditHabit.fxml"); }
    @FXML
    public void VeiwHabit() { loadPage("VeiwHabit.fxml"); }

    @FXML
    private void initialize() {

        appState.setDatabaseManager(databaseManager);
        appState.getHabitFormDB();

        String defaultPage =
                preferences.get("defaultPage", "Home");

        switch (defaultPage) {

            case "Location":
                showLocation();
                break;

            case "Priority":
                showPriority();
                break;

            default:
                showHome();
                break;
        }

        Platform.runLater(this::setStageToScreenSize);
    }

    public void showViewHabit() {VeiwHabit();}


}