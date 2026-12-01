package habitPop.controller;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;
import habitPop.model.Habit;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class EditHabitController {
    private AppStatus appState;
    private DatabaseManager databaseManager;
    private MainController mainController;

    @FXML
    private TextField nameField;
    @FXML private TextField locationField;
    @FXML private TextArea purposeField;

    @FXML private ToggleGroup priorityGroup;
    @FXML private RadioButton lowPriority;
    @FXML private RadioButton mediumPriority;
    @FXML private RadioButton highPriority;

    @FXML private FlowPane mondayTimes;
    @FXML private FlowPane tuesdayTimes;
    @FXML private FlowPane wednesdayTimes;
    @FXML private FlowPane thursdayTimes;
    @FXML private FlowPane fridayTimes;
    @FXML private FlowPane saturdayTimes;
    @FXML private FlowPane sundayTimes;

    @FXML private CheckBox mondayCheck;
    @FXML private CheckBox tuesdayCheck;
    @FXML private CheckBox wednesdayCheck;
    @FXML private CheckBox thursdayCheck;
    @FXML private CheckBox fridayCheck;
    @FXML private CheckBox saturdayCheck;
    @FXML private CheckBox sundayCheck;

    private Habit habit;
    private final Map<DayOfWeek, List<LocalTime>> timesOfWeek = new EnumMap<>(DayOfWeek.class);



    public void setAppState(AppStatus appState) {this.appState = appState;}
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }
    public void setDatabaseManager(DatabaseManager databaseManager) {this.databaseManager = databaseManager;}

    public void load() {
        habit = appState.getSelectedHabit();

        if (habit == null) {
            return;
        }

        nameField.setText(habit.getName());
        purposeField.setText(habit.getPurpose());
        locationField.setText(databaseManager.getLocationForHabit(habit));

        switch (habit.getPriority()) {
            case 1 ->
                    lowPriority.setSelected(true);
            case 2 ->
                    mediumPriority.setSelected(true);
            case 3 ->
                    highPriority.setSelected(true);
        }

        copySchedule();
        loadSchedule();

    }

    @FXML private void cancel(ActionEvent event) { mainController.showViewHabit(); }
    @FXML private void delete(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/habitpop/DeleteQ.fxml"));

            Parent root = loader.load();

            DeleteQController controller = loader.getController();

            Stage popup = new Stage();

            popup.initModality(Modality.APPLICATION_MODAL);
            popup.initOwner(nameField.getScene().getWindow());

            popup.setScene(new Scene(root));

            popup.showAndWait();

            boolean confirmed = controller.isConfirmed();

            if (confirmed) {
                // delete the habit
            }
        }catch (IOException e) {
                e.printStackTrace();
        }
    }
    @FXML private void saveHabit(ActionEvent event){





    }

    private void copySchedule() {
        timesOfWeek.clear();
        for (DayOfWeek day : DayOfWeek.values()) {
            List<LocalTime> currentTimes = habit.getTimesOfWeek().get(day);

            if (currentTimes == null) {
                timesOfWeek.put(day, new ArrayList<>());
            }
            else {
                timesOfWeek.put(day, new ArrayList<>(currentTimes));
            }
        }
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

        List<LocalTime> times = timesOfWeek.get(day);

        if (times == null) {
            return;
        }

        for (LocalTime time : new ArrayList<>(times)) {
            addTimeChip(container, day, time);
        }
    }


    @FXML
    private void addMondayTime() {
        LocalTime time = openTimePicker();
        if (time == null) { return; }

        addTime(DayOfWeek.MONDAY, mondayTimes, time);
        mondayCheck.setSelected(true);
    }


    @FXML
    private void addTuesdayTime() {
        LocalTime time = openTimePicker();
        if (time == null) { return; }


        addTime(DayOfWeek.TUESDAY, tuesdayTimes, time);
        tuesdayCheck.setSelected(true);
    }


    @FXML
    private void addWednesdayTime() {
        LocalTime time = openTimePicker();
        if (time == null) { return; }

        addTime(DayOfWeek.WEDNESDAY, wednesdayTimes, time);
        wednesdayCheck.setSelected(true);
    }


    @FXML
    private void addThursdayTime() {
        LocalTime time = openTimePicker();
        if (time == null) { return; }


        addTime(DayOfWeek.THURSDAY, thursdayTimes, time );
        thursdayCheck.setSelected(true);
    }


    @FXML
    private void addFridayTime() {
        LocalTime time = openTimePicker();
        if (time == null) { return; }


        addTime(DayOfWeek.FRIDAY, fridayTimes, time);
        fridayCheck.setSelected(true);
    }


    @FXML
    private void addSaturdayTime() {
        LocalTime time = openTimePicker();
        if (time == null) { return; }

        addTime(DayOfWeek.SATURDAY, saturdayTimes, time);
        saturdayCheck.setSelected(true);
    }


    @FXML
    private void addSundayTime() {
        LocalTime time = openTimePicker();
        if (time == null) { return; }

        addTime(DayOfWeek.SUNDAY, sundayTimes, time);
        sundayCheck.setSelected(true);
    }

    private LocalTime openTimePicker() {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/habitpop/AddTime.fxml"));

            Parent root = loader.load();

            AddTimeController controller = loader.getController();

            Stage popup = new Stage();

            popup.setTitle("Add Time");

            popup.initModality(Modality.APPLICATION_MODAL);
            popup.initOwner(nameField.getScene().getWindow());
            popup.setScene(new Scene(root));
            popup.showAndWait();

            return controller.getSelectedTime();

        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void addTime(DayOfWeek day, FlowPane container, LocalTime time) {
        timesOfWeek.get(day).add(time);
        addTimeChip(container, day, time);
    }

    private void addTimeChip(FlowPane container, DayOfWeek day, LocalTime time) {

        HBox chip = new HBox();

        chip.setSpacing(5);
        Label timeLabel = new Label(time.format(DateTimeFormatter.ofPattern("h:mm a")));
        Button removeButton = new Button("×");


        removeButton.setOnAction(event -> {
            // Remove from actual schedule data
            timesOfWeek.get(day).remove(time);
            // Remove visible chip
            container.getChildren().remove(chip);
        });

        chip.getChildren().addAll(timeLabel, removeButton);
        chip.getStyleClass().add("time-chip");
        container.getChildren().add(chip);
    }


}
