
package habitPop.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.prefs.Preferences;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;
import habitPop.model.DayStatus;
import habitPop.model.Habit;
import habitPop.model.UpcomingOccurrence;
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

    private final Preferences preferences =
            Preferences.userRoot().node("habitPop/settings");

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

    public void loadLocations() {

        locationContainer.getChildren().clear();

        Map<String, List<Habit>> groupedHabits =
                databaseManager.getHabitsGroupedByLocation();

        if (groupedHabits.isEmpty()) {
            Label emptyLabel = new Label("No habits found.");
            locationContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Map.Entry<String, List<Habit>> entry :
                groupedHabits.entrySet()) {

            String location = entry.getKey();
            List<Habit> habits = entry.getValue();

            TabPane locationPane = new TabPane();

            locationPane.setPrefWidth(300);
            locationPane.setMinWidth(300);
            locationPane.setPrefHeight(550);
            locationPane.setMaxHeight(Double.MAX_VALUE);

            locationPane.getStyleClass().add("location-tabs");

            locationPane.setTabClosingPolicy(
                    TabPane.TabClosingPolicy.UNAVAILABLE
            );

            Tab locationTab = new Tab(location);

            VBox habitContainer = new VBox(8);

            habitContainer.setAlignment(
                    javafx.geometry.Pos.TOP_LEFT
            );

            habitContainer.setPadding(
                    new javafx.geometry.Insets(15)
            );

            // Load schedules and completion history for each habit.
            for (Habit habit : habits) {

                Map<DayOfWeek, List<LocalTime>> schedule =
                        databaseManager.getHabitSchedule(habit.getId());

                if (schedule != null) {
                    habit.getTimesOfWeek().putAll(schedule);
                }

                List<DayStatus> history =
                        databaseManager.getHabitHistory(habit);

                habit.addPreviousHistory(history);

                // Add each upcoming occurrence separately.
                addUpcomingOccurrences(habit, habitContainer);
            }

            locationTab.setContent(habitContainer);
            locationPane.getTabs().add(locationTab);

            locationContainer.getChildren().add(locationPane);
        }
    }

    private void addUpcomingOccurrences(
            Habit habit,
            VBox habitContainer) {

        LocalDateTime now = LocalDateTime.now();

        boolean showCompleted =
                preferences.getBoolean("showCompleted", true);

        // Look at today and the next six days.
        for (int i = 0; i < 7; i++) {

            LocalDate date = LocalDate.now().plusDays(i);

            DayOfWeek day = date.getDayOfWeek();

            if (habit.getTimesOfWeek() == null) {
                continue;
            }

            List<LocalTime> times =
                    habit.getTimesOfWeek().get(day);

            if (times == null) {
                continue;
            }

            for (LocalTime time : times) {

                // Skip occurrences that have already passed.
                // A null time means All Day.
                if (time != null &&
                        !LocalDateTime.of(date, time).isAfter(now)) {
                    continue;
                }

                UpcomingOccurrence occurrence =
                        new UpcomingOccurrence(habit, date, time);

                // Respect the Show Completed setting.
                if (!showCompleted && isCompleted(occurrence)) {
                    continue;
                }

                addOccurrenceRow(occurrence, habitContainer);
            }
        }
    }

    private void addOccurrenceRow(
            UpcomingOccurrence occurrence,
            VBox habitContainer) {

        HBox row = new HBox(8);

        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        CheckBox checkBox = new CheckBox();

        checkBox.setSelected(isCompleted(occurrence));

        Label habitName = new Label(
                occurrence.getHabit().getName()
        );

        Label dateTime = new Label(
                getDisplayDateTime(occurrence)
        );

        dateTime.getStyleClass().add("progress-week-label");

        // Handle checkbox completion.
        checkBox.setOnAction(event -> {

            boolean completed = checkBox.isSelected();

            boolean saved = databaseManager.saveHabitCompletion(
                    occurrence.getHabit(),
                    occurrence.getDate(),
                    occurrence.getTime(),
                    completed
            );

            if (!saved) {
                checkBox.setSelected(!completed);
                System.out.println("Failed to save completion");
                return;
            }

            boolean showCompleted =
                    preferences.getBoolean("showCompleted", true);

            // Remove completed occurrences if the setting is disabled.
            if (completed && !showCompleted) {
                habitContainer.getChildren().remove(row);
            }
        });

        // Double-click the habit name to open View Habit.
        habitName.setOnMouseClicked(event -> {

            if (event.getClickCount() == 2) {

                appState.setSelectedHabit(
                        occurrence.getHabit()
                );

                mainController.VeiwHabit();
            }
        });

        row.getChildren().addAll(
                checkBox,
                habitName,
                dateTime
        );

        habitContainer.getChildren().add(row);
    }

    private String getDisplayDateTime(
            UpcomingOccurrence occurrence) {

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("EEE, MMM d");

        String timeFormat =
                preferences.get("timeFormat", "12 Hour");

        DateTimeFormatter timeFormatter =
                DateTimeFormatter.ofPattern(
                        timeFormat.equals("24 Hour")
                                ? "HH:mm"
                                : "h:mm a"
                );

        LocalTime time = occurrence.getTime();

        String displayTime = time == null
                ? "All Day"
                : time.format(timeFormatter);

        return occurrence.getDate().format(dateFormatter)
                + " - " + displayTime;
    }

    private boolean isCompleted(
            UpcomingOccurrence occurrence) {

        Habit habit = occurrence.getHabit();

        List<DayStatus> history = habit.getHistory();

        if (history == null) {
            return false;
        }

        for (DayStatus status : history) {

            if (occurrence.getDate().equals(status.getDate())) {

                if (status.getCompletions() == null) {
                    return false;
                }

                return Boolean.TRUE.equals(
                        status.getCompletions().get(
                                occurrence.getTime()
                        )
                );
            }
        }

        return false;
    }
}
