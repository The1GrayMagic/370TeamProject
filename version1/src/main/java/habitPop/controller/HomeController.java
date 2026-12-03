package habitPop.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.prefs.Preferences;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;
import habitPop.model.DayStatus;
import habitPop.model.Habit;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class HomeController {

    private final Preferences preferences =
            Preferences.userRoot().node("habitPop/settings");

    @FXML
    private GridPane weeklySection;

    @FXML
    private VBox homeRoot;

    @FXML
    private TableView<?> habitTable;
    private AppStatus appState;
    private DatabaseManager databaseManager;
    private MainController mainController;


    @FXML
    private AnchorPane homeListContainer;

    @FXML
    private GridPane weeklyProgressGrid;

    @FXML
    private javafx.scene.control.ProgressIndicator completionProgress;

    private void applySettings() {

        boolean showProgress =
                preferences.getBoolean("showProgressGraph", true);

        weeklySection.setVisible(showProgress);
        weeklySection.setManaged(showProgress);
    }

    public void loadHome() {
        updateProgressTracker();
        Picker();
        applySettings();
    }


    private void loadSubPage(String fileName) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/habitpop/" + fileName)
            );

            Parent page = loader.load();

            Object controller = loader.getController();

            if (controller instanceof HabitALLTableController allController) {

                allController.setAppState(appState);
                allController.setDatabaseManager(databaseManager);
                allController.setMainController(mainController);

                allController.loadAll();
            }

            if (controller instanceof UpcomingController upController) {

                upController.setAppState(appState);
                upController.setDatabaseManager(databaseManager);
                upController.setMainController(mainController);

                upController.loadUpcoming();

            }

            homeListContainer.getChildren().setAll(page);

            // Make loaded page fill the AnchorPane
            AnchorPane.setTopAnchor(page, 0.0);
            AnchorPane.setBottomAnchor(page, 0.0);
            AnchorPane.setLeftAnchor(page, 0.0);
            AnchorPane.setRightAnchor(page, 0.0);

        } catch (IOException e) {

            e.printStackTrace();
        }
    }





private void updateProgressTracker() {
    if (appState == null || databaseManager == null
            || weeklyProgressGrid == null
            || completionProgress == null) {
        return;
    }

    List<Habit> habits = databaseManager.getAllHabitsWithHistory();

    if (habits == null) {
        habits = new java.util.ArrayList<>();
    }

    appState.setHabits(habits);
    weeklyProgressGrid.getChildren().clear();

    LocalDate today = LocalDate.now();
    LocalDate firstDate = today.minusDays(27);

    double todayProgress = 0;

    // Add weekday headings.
    // The rightmost column always represents today.
    for (int column = 0; column < 7; column++) {
        LocalDate columnDate = today.minusDays(6 - column);

        Label dayLabel = new Label(
                columnDate.getDayOfWeek().toString()
        );

        dayLabel.getStyleClass().add("progress-day-label");
        dayLabel.setMaxWidth(Double.MAX_VALUE);
        dayLabel.setWrapText(true);

        weeklyProgressGrid.add(dayLabel, column + 1, 0);
        GridPane.setHalignment(dayLabel, javafx.geometry.HPos.CENTER);
    }

    // Add the four weeks of progress.
    for (int row = 0; row < 4; row++) {

        LocalDate weekStart = firstDate.plusDays(row * 7);
        LocalDate weekEnd = weekStart.plusDays(6);

        // Add the date range to the left of each row.
        Label weekLabel = new Label(
                weekStart.format(
                        java.time.format.DateTimeFormatter.ofPattern("MM-dd")
                )
                + " – " +
                weekEnd.format(
                        java.time.format.DateTimeFormatter.ofPattern("MM-dd")
                )
        );

        weekLabel.getStyleClass().add("progress-week-label");
        weekLabel.setWrapText(true);
        weekLabel.setMaxWidth(Double.MAX_VALUE);

        weeklyProgressGrid.add(weekLabel, 0, row + 1);
        GridPane.setHalignment(weekLabel, javafx.geometry.HPos.CENTER);
        GridPane.setValignment(weekLabel, javafx.geometry.VPos.CENTER);

        // Add seven days to this row.
        for (int column = 0; column < 7; column++) {

            LocalDate date = weekStart.plusDays(column);

            int totalTasks = 0;
            int completedTasks = 0;

            for (Habit habit : habits) {

                if (habit.getTimesOfWeek() == null) {
                    continue;
                }

                List<java.time.LocalTime> times =
                        habit.getTimesOfWeek().get(date.getDayOfWeek());

                if (times == null || times.isEmpty()) {
                    continue;
                }

                List<DayStatus> history = habit.getHistory();

                for (java.time.LocalTime time : times) {
                    totalTasks++;

                    if (history == null) {
                        continue;
                    }

                    for (DayStatus status : history) {
                        if (date.equals(status.getDate())) {

                            if (status.getCompletions() != null) {
                                Boolean completed =
                                        status.getCompletions().get(time);

                                if (Boolean.TRUE.equals(completed)) {
                                    completedTasks++;
                                }
                            }

                            break;
                        }
                    }
                }
            }

            double percentage = totalTasks == 0
                    ? 0
                    : (double) completedTasks / totalTasks;

            if (date.equals(today)) {
                todayProgress = percentage;
            }

            // Create the progress square.
            Region cell = new Region();

            cell.setMinSize(0, 0);
            cell.setPrefSize(48, 48);
            cell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

            cell.getStyleClass().add("progress-cell");

            if (totalTasks == 0 || percentage == 0) {
                cell.getStyleClass().add("progress-level-0");
            } else if (percentage <= 0.25) {
                cell.getStyleClass().add("progress-level-1");
            } else if (percentage <= 0.50) {
                cell.getStyleClass().add("progress-level-2");
            } else if (percentage <= 0.75) {
                cell.getStyleClass().add("progress-level-3");
            } else {
                cell.getStyleClass().add("progress-level-4");
            }

            String tooltipText = totalTasks == 0
                    ? date + "\nNo habits scheduled"
                    : date + "\n" + completedTasks + " / " + totalTasks
                      + " tasks completed\n"
                      + Math.round(percentage * 100) + "%";

            Tooltip.install(cell, new Tooltip(tooltipText));

            // Offset by one column and one row for the labels.
            weeklyProgressGrid.add(cell, column + 1, row + 1);

            GridPane.setHalignment(cell, javafx.geometry.HPos.CENTER);
            GridPane.setValignment(cell, javafx.geometry.VPos.CENTER);
            GridPane.setHgrow(cell, javafx.scene.layout.Priority.ALWAYS);
            GridPane.setVgrow(cell, javafx.scene.layout.Priority.ALWAYS);
        }
    }

    completionProgress.setProgress(todayProgress);
}



    @FXML
    private void showUpcoming() {
        if (!appState.getHomePageUpcoming()){
            appState.SwitchPageUpcoming();
        }
        loadSubPage("UpcomingTable.fxml");
    }

    @FXML
    private void showAll() {
        if (appState.getHomePageUpcoming()){
            appState.SwitchPageUpcoming();
        }
        loadSubPage("HabitTableAll.fxml");
    }

    @FXML
    private void addHabit() {
        mainController.showNewHabit();
    /*
            try {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/habitpop/NewHabit.fxml")
                );

                Parent root = loader.load();

                NewHabitController controller = loader.getController();
                controller.setAppState(appState);
                controller.setDatabaseManager(databaseManager);


                Stage popup = new Stage();

                popup.initModality(Modality.APPLICATION_MODAL);
                popup.setTitle("New Habit");

                popup.initModality(Modality.APPLICATION_MODAL);

                popup.initOwner(homeRoot.getScene().getWindow());
                popup.setScene(new Scene(root));
                popup.showAndWait();

            } catch (IOException e) {
                e.printStackTrace();
            }*/
    }

    public void setAppState(AppStatus appState) {
    this.appState = appState;

    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }
    public void setDatabaseManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    private void Picker(){
        if (appState.getHomePageUpcoming()){
            showUpcoming();
        }else {
            showAll();
        }

    }

    public void initialize() {
    }



}
