package habitPop.controller;

import habitPop.model.Habit;
import habitPop.model.UpcomingOccurrence;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.stage.Stage;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CompletePopupController {

    private Habit habit;

    private LocalDate selectedDate;
    private LocalTime selectedTime;

    private boolean saved = false;

    @FXML
    private Label habitNameLabel;

    @FXML
    private ComboBox<UpcomingOccurrence> timeComboBox;

    public void setHabit(Habit habit) {
        this.habit = habit;
        habitNameLabel.setText(habit.getName());
        loadTimes();
    }


    private void loadTimes() {
        timeComboBox.getItems().clear();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < 7; i++) {
            LocalDate date = today.plusDays(i);
            DayOfWeek day = date.getDayOfWeek();
            List<LocalTime> times = habit.getTimesOfWeek().get(day);

            if (times == null || times.isEmpty()) {
                continue;
            }
            for (LocalTime time : times) {
                timeComboBox.getItems().add(new UpcomingOccurrence(habit, date, time));
            }
        }

        if (!timeComboBox.getItems().isEmpty()) {
            timeComboBox.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void complete() {
        UpcomingOccurrence selected = timeComboBox.getValue();
        if (selected == null) {
            return;
        }
        selectedDate = selected.getDate();
        selectedTime = selected.getTime();
        saved = true;
        closeWindow();
    }

    @FXML
    private void cancel() {
        saved = false;
        closeWindow();
    }


    private void closeWindow() {
        Stage stage = (Stage) timeComboBox.getScene().getWindow();
        stage.close();
    }


    public boolean isSaved() {
        return saved;
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    public LocalTime getSelectedTime() {
        return selectedTime;
    }

    @FXML
    private void initialize() {

        timeComboBox.setCellFactory(list ->
                new ListCell<>() {
                    @Override
                    protected void updateItem(UpcomingOccurrence occurrence, boolean empty) {

                        super.updateItem(occurrence, empty);

                        if (empty || occurrence == null) {
                            setText(null);
                        }
                        else {
                            setText(
                                    occurrence.getDisplayDateTime()
                            );
                        }
                    }
                }
        );

        timeComboBox.setButtonCell(
                new ListCell<>() {
                    @Override
                    protected void updateItem(UpcomingOccurrence occurrence, boolean empty) {
                        super.updateItem(occurrence, empty);

                        if (empty || occurrence == null) {
                            setText(null);
                        }
                        else {
                            setText(occurrence.getDisplayDateTime());
                        }
                    }
                }
        );
    }
}