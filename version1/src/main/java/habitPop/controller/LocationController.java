
package habitPop.controller;

import java.util.List;
import java.util.Map;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;
import habitPop.model.Habit;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class LocationController {

    private AppStatus appState;
    private DatabaseManager databaseManager;
    private MainController mainController;

    @FXML
    private HBox locationContainer;

    public void setAppState(AppStatus appState) {
        this.appState = appState;
    }

    public void setDatabaseManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    // Load habits from database and group by location
    public void loadLocations() {

        locationContainer.getChildren().clear();

        Map<String, List<Habit>> groupedHabits =
                databaseManager.getHabitsGroupedByLocation();

        if (groupedHabits.isEmpty()) {

            Label emptyLabel = new Label("No habits found.");

            locationContainer.getChildren().add(emptyLabel);

            return;
        }

        // Create one panel for each location
        for (Map.Entry<String, List<Habit>> entry :
                groupedHabits.entrySet()) {

            String location = entry.getKey();

            List<Habit> habits = entry.getValue();

            TabPane locationPane = new TabPane();

            locationPane.setPrefWidth(200);
            locationPane.setMinWidth(200);
            locationPane.setPrefHeight(550);
            locationPane.setMaxHeight(Double.MAX_VALUE);

            locationPane.getStyleClass().add("location-tabs");

            locationPane.setTabClosingPolicy(
                    TabPane.TabClosingPolicy.UNAVAILABLE
            );

            // Create location tab
            Tab locationTab = new Tab(location);

            // Container for habits
            VBox habitContainer = new VBox(5);

            habitContainer.setAlignment(
                    javafx.geometry.Pos.TOP_LEFT
            );

            habitContainer.setPadding(
                    new javafx.geometry.Insets(15)
            );

            // Add each habit to its location
            for (Habit habit : habits) {

                CheckBox habitCheckBox =
                        new CheckBox(habit.getName());

                habitCheckBox.getStyleClass().add(
                        "habit-checkbox"
                );

                // Display only; completion is managed elsewhere
                habitCheckBox.setMouseTransparent(true);
                habitCheckBox.setFocusTraversable(false);

                habitContainer.getChildren().add(
                        habitCheckBox
                );
            }

            locationTab.setContent(habitContainer);

            locationPane.getTabs().add(locationTab);

            locationContainer.getChildren().add(locationPane);
        }
    }
}
