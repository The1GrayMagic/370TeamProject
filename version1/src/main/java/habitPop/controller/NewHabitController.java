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
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class NewHabitController {
    private AppStatus appState;
    private DatabaseManager databaseManager;
    private MainController mainController;


    // ---------------- Schedule checkboxes ----------------

    @FXML
    private CheckBox mondayCheck;

    @FXML
    private CheckBox tuesdayCheck;

    @FXML
    private CheckBox wednesdayCheck;

    @FXML
    private CheckBox thursdayCheck;

    @FXML
    private CheckBox fridayCheck;

    @FXML
    private CheckBox saturdayCheck;

    @FXML
    private CheckBox sundayCheck;

    // ---------------- Time containers ----------------

    @FXML
    private FlowPane mondayTimes;

    @FXML
    private FlowPane tuesdayTimes;

    @FXML
    private FlowPane wednesdayTimes;

    @FXML
    private FlowPane thursdayTimes;

    @FXML
    private FlowPane fridayTimes;

    @FXML
    private FlowPane saturdayTimes;

    @FXML
    private FlowPane sundayTimes;

    // --- data
    @FXML
    private TextField habitNameField;
    @FXML
    private TextField locationField;
    @FXML
    private TextField notesField;
    @FXML
    private ToggleGroup priorityGroup;

    // Actual schedule data
    private final Map<DayOfWeek, List<LocalTime>> timesOfWeek = new HashMap<>();


    @FXML
    private void cancel(ActionEvent event) {
      // Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        //stage.close();
        mainController.showHome();

    }

    @FXML private void addHabit(ActionEvent event) {

        String name = habitNameField.getText();
        String location = locationField.getText();
        String notes = notesField.getText();

        RadioButton selectedPriority = (RadioButton) priorityGroup.getSelectedToggle();
        int priority = switch (selectedPriority.getText()) {
            case "Low" -> 1;
            case "Medium" -> 2;
            case "High" -> 3;
            default -> 1;
        };

        if (mondayCheck.isSelected()) {
            if(timesOfWeek.get(DayOfWeek.MONDAY).isEmpty()){
                timesOfWeek.get(DayOfWeek.MONDAY).add(null);
            }
        }

        if (tuesdayCheck.isSelected()) {
            if(timesOfWeek.get(DayOfWeek.TUESDAY).isEmpty()){
                timesOfWeek.get(DayOfWeek.TUESDAY).add(null);
            }
        }
        if (wednesdayCheck.isSelected()) {
            if(timesOfWeek.get(DayOfWeek.WEDNESDAY).isEmpty()){
                timesOfWeek.get(DayOfWeek.WEDNESDAY).add(null);
            }
        }
        if (thursdayCheck.isSelected()) {
            if(timesOfWeek.get(DayOfWeek.THURSDAY).isEmpty()){
                timesOfWeek.get(DayOfWeek.THURSDAY).add(null);
            }
        }
        if (fridayCheck.isSelected()) {
            if(timesOfWeek.get(DayOfWeek.FRIDAY).isEmpty()){
                timesOfWeek.get(DayOfWeek.FRIDAY).add(null);
            }
        }
        if (saturdayCheck.isSelected()) {
            if(timesOfWeek.get(DayOfWeek.SATURDAY).isEmpty()){
                timesOfWeek.get(DayOfWeek.SATURDAY).add(null);
            }
        }
        if (sundayCheck.isSelected()) {
            if(timesOfWeek.get(DayOfWeek.SUNDAY).isEmpty()){
                timesOfWeek.get(DayOfWeek.SUNDAY).add(null);
            }
        }


        Habit habit = new Habit(name, notes, priority,timesOfWeek );

        boolean successful = databaseManager.addHabitAndLocation(habit,location) ;

        if (successful) {
            appState.addHabit(habit);
           // Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            //stage.close();
            mainController.showHome();
        }
    }

    // ---------entire box clickable
    @FXML
    private void toggleMonday(MouseEvent event) {

        // Don't toggle if the user clicked the checkbox itself
        if (event.getTarget() instanceof CheckBox ||
                event.getTarget() instanceof Button) {
            return;
        }

        mondayCheck.setSelected(!mondayCheck.isSelected());
    }

    @FXML
    private void toggleTuesday(MouseEvent event) {

        // Don't toggle if the user clicked the checkbox itself
        if (event.getTarget() instanceof CheckBox ||
                event.getTarget() instanceof Button) {
            return;
        }

        tuesdayCheck.setSelected(!tuesdayCheck.isSelected());
    }

    @FXML
    private void toggleWednesday(MouseEvent event) {

        // Don't toggle if the user clicked the checkbox itself
        if (event.getTarget() instanceof CheckBox ||
                event.getTarget() instanceof Button) {
            return;
        }

        wednesdayCheck.setSelected(!wednesdayCheck.isSelected());
    }

    @FXML
    private void toggleThursday(MouseEvent event) {

        // Don't toggle if the user clicked the checkbox itself
        if (event.getTarget() instanceof CheckBox ||
                event.getTarget() instanceof Button) {
            return;
        }

        thursdayCheck.setSelected(!thursdayCheck.isSelected());
    }

    @FXML
    private void toggleFriday(MouseEvent event) {

        // Don't toggle if the user clicked the checkbox itself
        if (event.getTarget() instanceof CheckBox ||
                event.getTarget() instanceof Button) {
            return;
        }

        fridayCheck.setSelected(!fridayCheck.isSelected());
    }

    @FXML
    private void toggleSaturday(MouseEvent event) {

        // Don't toggle if the user clicked the checkbox itself
        if (event.getTarget() instanceof CheckBox ||
                event.getTarget() instanceof Button) {
            return;
        }

        saturdayCheck.setSelected(!saturdayCheck.isSelected());
    }

    @FXML
    private void toggleSunday(MouseEvent event) {

        // Don't toggle if the user clicked the checkbox itself
        if (event.getTarget() instanceof CheckBox ||
                event.getTarget() instanceof Button) {
            return;
        }

        sundayCheck.setSelected(!sundayCheck.isSelected());
    }


    //----------- add time
    private LocalTime openTimePicker() {

    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/habitpop/AddTime.fxml"));

        Parent root = loader.load();

        AddTimeController controller = loader.getController();

        Stage popup = new Stage();

        popup.setTitle("Add Time");

        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(habitNameField.getScene().getWindow());

        Scene popupScene = new Scene(root);

        popupScene.getStylesheets().add(
                getClass().getResource("/habitpop/css/base.css")
                        .toExternalForm()
        );

// Check if the main application is in dark mode
        Parent mainRoot = habitNameField.getScene().getRoot();

        if (mainRoot.getStyleClass().contains("dark-mode")) {
            root.getStyleClass().add("dark-mode");
        }

        popup.setScene(popupScene);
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



//----------- on Start


    @FXML
    private void initialize() {

        for (DayOfWeek day : DayOfWeek.values()) {
            timesOfWeek.put(day, new ArrayList<>());
        }
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    public void setAppState(AppStatus appState) {
        this.appState = appState;
    }


    public void setDatabaseManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }
}
