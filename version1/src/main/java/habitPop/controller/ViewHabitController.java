package habitPop.controller;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;
import habitPop.model.DayStatus;
import habitPop.model.Habit;
import javafx.beans.Observable;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ViewHabitController {
    private AppStatus appState;
    private DatabaseManager databaseManager;
    private MainController mainController;

    private Habit habit;

    @FXML private Label nameLabel;
    @FXML private Label locationLabel;
    @FXML private Label priorityLabel;
    @FXML private Label purposeLabel;


    @FXML private FlowPane mondayTimes;
    @FXML private FlowPane tuesdayTimes;
    @FXML private FlowPane wednesdayTimes;
    @FXML private FlowPane thursdayTimes;
    @FXML private FlowPane fridayTimes;
    @FXML private FlowPane saturdayTimes;
    @FXML private FlowPane sundayTimes;

    @FXML private GridPane habitProgressGrid;

    // Actual schedule data
    private final Map<DayOfWeek, List<LocalTime>> timesOfWeek = new HashMap<>();

    @FXML
    private void Edit(ActionEvent event) {
        mainController.showEdit();
    }


    private void addTimeChip(FlowPane container, LocalTime time) {

        Label timeLabel = new Label();

        if (time == null) {
            timeLabel.setText("All Day");
        }
        else {
            timeLabel.setText(time.format(DateTimeFormatter.ofPattern("h:mm a"))
            );
        }

        timeLabel.getStyleClass().add("time-chip");
        container.getChildren().add(timeLabel);
    }


    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }
    public void setAppState(AppStatus appState) { this.appState = appState; }
    public void setDatabaseManager(DatabaseManager databaseManager) { this.databaseManager = databaseManager; }

    public void load() {
        habit = appState.getSelectedHabit();
        if (habit == null) {
            return;
        }

        nameLabel.setText(habit.getName());

        purposeLabel.setText(habit.getPurpose());
        locationLabel.setText( databaseManager.getTabName(habit));

        String priority = switch (habit.getPriority()) {
            case 1 -> "Low";
            case 2 -> "Medium";
            case 3 -> "High";
            default -> "Unknown";
        };

        priorityLabel.setText(priority);
        loadSchedule();
        loadHabitProgress();
    }

    private void loadSchedule() {

        loadDay(DayOfWeek.MONDAY, mondayTimes);
        loadDay(DayOfWeek.TUESDAY, tuesdayTimes);
        loadDay(DayOfWeek.WEDNESDAY, wednesdayTimes);
        loadDay(DayOfWeek.THURSDAY, thursdayTimes);
        loadDay(DayOfWeek.FRIDAY, fridayTimes);
        loadDay(DayOfWeek.SATURDAY, saturdayTimes);
        loadDay(DayOfWeek.SUNDAY, sundayTimes);
    }

    private void loadDay(DayOfWeek day, FlowPane container) {

        container.getChildren().clear();
        List<LocalTime> times = habit.getTimesOfWeek().get(day);
        if (times == null) {
            return;
        }
        for (LocalTime time : times) {
            addTimeChip(container, time);
        }
    }

    private void loadHabitProgress() {

        habitProgressGrid.getChildren().clear();

        if (habit == null || habit.getHistory() == null) {
            return;
        }

        List<DayStatus> history = new ArrayList<>(habit.getHistory());

        history.sort(Comparator.comparing(DayStatus::getDate).reversed());

        int row = 0;

        for (DayStatus dayStatus : history) {
            LocalDate date = dayStatus.getDate();
            List<LocalTime> times = habit.getTimesOfWeek().get(date.getDayOfWeek());

            int total = 0;
            int completed = 0;

            if (times != null) {

                total = times.size();

                for (LocalTime time : times) {
                    Boolean value = dayStatus.getCompletions().get(time);

                    if (Boolean.TRUE.equals(value)) {
                        completed++;
                    }
                }
            }
            double percentage = total == 0 ? 0 : (double) completed / total;
            addHistoryRow(date, completed, total, percentage, row);
            row++;
        }
    }
    private void addHistoryRow(LocalDate date, int completed, int total, double percentage, int row) {

        Label dateLabel = new Label(date.format(DateTimeFormatter.ofPattern("EEE, MMM d")));
        Region cell = new Region();

        cell.setMinSize(30, 30);
        cell.setPrefSize(30, 30);

        if (total == 0) {
            cell.setStyle("-fx-background-color: #EEEEEE;" + "-fx-background-radius: 5;");

        }
        else if (percentage == 1.0) {
            cell.setStyle("-fx-background-color: #66BB6A;" + "-fx-background-radius: 5;");

        }
        else if (percentage > 0) {
            cell.setStyle("-fx-background-color: #FFCA28;" + "-fx-background-radius: 5;");

        }
        else {
            cell.setStyle("-fx-background-color: #EF5350;" + "-fx-background-radius: 5;");
        }

        Label percentLabel = new Label(Math.round(percentage * 100) + "%");
        Tooltip.install(cell, new Tooltip(completed + " / " + total + " completed"));

        habitProgressGrid.add(dateLabel, 0, row);
        habitProgressGrid.add(cell, 1, row);
        habitProgressGrid.add(percentLabel, 2, row);
    }

    @FXML private void back(ActionEvent event) { mainController.showHome(); }
}