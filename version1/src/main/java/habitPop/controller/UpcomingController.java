package habitPop.controller;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;
import habitPop.model.DayStatus;
import habitPop.model.Habit;
import habitPop.model.UpcomingOccurrence;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.prefs.Preferences;
import javafx.beans.property.SimpleBooleanProperty;

import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javafx.fxml.FXMLLoader;
import javafx.stage.Window;
import javafx.scene.Parent;
import javafx.stage.Popup;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

public class UpcomingController {

    private AppStatus appState;
    private MainController mainController;
    private DatabaseManager databaseManager;


    private final Preferences preferences =
            Preferences.userRoot().node("habitPop/settings");
    @FXML
    private TableColumn<UpcomingOccurrence, Void> actionColumn;

    @FXML
    private TableView<UpcomingOccurrence> habitTable;

    @FXML
    private TableColumn<UpcomingOccurrence, String> nameColumn;

    @FXML
    private TableColumn<UpcomingOccurrence, String> priorityColumn;

    @FXML
    private TableColumn<UpcomingOccurrence, String> dateTimeColumn;

    @FXML
    private TableColumn<UpcomingOccurrence, Boolean> completedColumn;

    @FXML
    private void initialize() {

        nameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getHabit().getName())
        );

        priorityColumn.setCellValueFactory(data -> {
            int priority =
                    data.getValue()
                            .getHabit()
                            .getPriority();
            String text = switch (priority) {
                case 1 -> "Low";
                case 2 -> "Medium";
                case 3 -> "High";
                default -> "Unknown";
            };
            return new SimpleStringProperty(text);
        });

        dateTimeColumn.setCellValueFactory(data -> {

            UpcomingOccurrence occurrence = data.getValue();

            LocalDate date = occurrence.getDate();
            LocalTime time = occurrence.getTime();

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

            String displayTime = time == null
                    ? "All Day"
                    : time.format(timeFormatter);

            return new SimpleStringProperty(
                    date.format(dateFormatter) + " - " + displayTime
            );
        });

        completedColumn.setCellValueFactory(data ->
                new SimpleBooleanProperty(
                        isCompleted(data.getValue())
                )
        );
        completedColumn.setCellFactory(column -> {

            return new TableCell<UpcomingOccurrence, Boolean>() {

                private final CheckBox checkBox =
                        new CheckBox();

                {
                    checkBox.setOnAction(event -> {

                        if (getTableRow() == null || isEmpty()) {
                            return;
                        }

                        UpcomingOccurrence occurrence =
                                getTableRow().getItem();

                        if (occurrence != null) {
                            setCompleted(
                                    occurrence,
                                    checkBox.isSelected()
                            );
                        }
                    });
                }

                @Override
                protected void updateItem(
                        Boolean completed,
                        boolean empty) {

                    super.updateItem(completed, empty);

                    if (empty) {
                        setGraphic(null);
                    }
                    else {

                        checkBox.setSelected(Boolean.TRUE.equals(completed)
                        );

                        setGraphic(checkBox);
                    }
                }
            };
        });
        setupRows();
        setupActionColumn();
    }

    private void setupRows() {

        habitTable.setRowFactory(table -> {
            TableRow<UpcomingOccurrence> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()
                        && event.getClickCount() == 2
                        && appState != null
                        && mainController != null) {
                    UpcomingOccurrence occurrence = row.getItem();
                    Habit habit = occurrence.getHabit();
                    appState.setSelectedHabit(habit);
                    mainController.VeiwHabit();
                }
            });

            return row;
        });
    }
    private LocalDateTime getNextOccurrence(Habit habit) {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next = null;

        for (int i = 0; i < 7; i++) {

            LocalDate date = LocalDate.now().plusDays(i);
            DayOfWeek day = date.getDayOfWeek();
            List<LocalTime> times = habit.getTimesOfWeek().get(day);

            if (times == null) {
                continue;
            }

            for (LocalTime time : times) {

                // null currently means "All Day"
                if (time == null) {
                    continue;
                }

                LocalDateTime occurrence = LocalDateTime.of(date, time);

                if (occurrence.isAfter(now)) {

                    if (next == null
                            || occurrence.isBefore(next)) {

                        next = occurrence;
                    }
                }
            }
        }

        return next;
    }


    private void showCompletionNotification(UpcomingOccurrence occurrence) {

        try {
            System.out.println("Attempting to show notification for: " + occurrence.getHabit().getName());

            var resource = getClass().getResource("/habitpop/Notification.fxml");

            System.out.println("FXML resource: " + resource);

            if (resource == null) {
                throw new RuntimeException("Cannot find notification.fxml!");
            }

            FXMLLoader loader = new FXMLLoader(resource);

            Parent notificationRoot = loader.load();

            NotificationController controller = loader.getController();

            controller.setHabitName(occurrence.getHabit().getName());

            Popup popup = new Popup();
            popup.getContent().add(notificationRoot);
            popup.setAutoHide(true);

            controller.setUndoAction(() -> {
                setCompleted(occurrence, false);
                refreshUpcoming();
                popup.hide();
            });
          /*  popup.setOnHidden(event -> {
                refreshUpcoming();
            });*/
            // Prepare the layout before calculating its dimensions
            notificationRoot.applyCss();
            notificationRoot.autosize();

            Window owner = habitTable.getScene().getWindow();

            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();

            double popupWidth = notificationRoot.prefWidth(-1);
            double popupHeight = notificationRoot.prefHeight(-1);

            double x = bounds.getMaxX() - popupWidth - 25;
            double y = bounds.getMaxY() - popupHeight - 25;

            // Show directly at the bottom-right position
            popup.show(owner, x, y);
            NotificationController.playNotificationSound();
            System.out.println("Notification popup displayed!");

            PauseTransition delay =
                    new PauseTransition(Duration.seconds(3));

            delay.setOnFinished(event -> popup.hide());
            delay.play();

        } catch (Exception e) {
            System.out.println("\n========== NOTIFICATION ERROR ==========");
            System.out.println("Exception type: " + e.getClass().getName());
            System.out.println("Exception message: " + e.getMessage());

            e.printStackTrace(System.out);

            System.out.println("========== END ERROR ==========\n");
        }
    }

    private boolean isCompleted(UpcomingOccurrence occurrence) {

        Habit habit = occurrence.getHabit();

        DayStatus dayStatus = habit.getDay(
                occurrence.getDate()
        );

        if (dayStatus == null) {
            return false;
        }

        return Boolean.TRUE.equals(
                dayStatus.getCompletions().get(
                        occurrence.getTime()
                )
        );
    }

    private void refreshUpcoming() {

        List<UpcomingOccurrence> upcoming = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();

        boolean showCompleted =
                preferences.getBoolean("showCompleted", false);

        for (Habit habit : appState.getHabits()) {
            int daysToShow = appState.isShowTodayOnly() ? 1 : 7;
            for (int i = 0; i < daysToShow; i++) {

                LocalDate date = now.toLocalDate().plusDays(i);

                DayOfWeek day = date.getDayOfWeek();

                List<LocalTime> times =
                        habit.getTimesOfWeek().get(day);

                if (times == null) {
                    continue;
                }

                for (LocalTime time : times) {

                    // Check if the habit is upcoming or all day

                    if (time != null &&
                            !LocalDateTime.of(date, time).isAfter(now)) {
                        continue;
                    }

                    UpcomingOccurrence occurrence =
                            new UpcomingOccurrence(habit, date, time);

                    // Hide completed habits when disabled in Settings
                    if (!showCompleted && isCompleted(occurrence)) {
                        continue;
                    }

                    upcoming.add(occurrence);
                }
            }
        }

        upcoming.sort(
                Comparator.comparing(UpcomingOccurrence::getDate)
        );

        habitTable.setItems(
                FXCollections.observableArrayList(upcoming)
        );
    }

    private void setCompleted(
            UpcomingOccurrence occurrence, boolean completed) {

        Habit habit = occurrence.getHabit();

        // 1. Save to the database
        boolean saved = databaseManager.saveHabitCompletion(
                occurrence.getHabit(),
                occurrence.getDate(),
                occurrence.getTime(),
                completed
        );

        if (!saved) {
            System.out.println("Failed to save completion");
            habitTable.refresh();
            return;
        }

        // 2. Update in-memory completion status
        DayStatus dayStatus = habit.getDay(occurrence.getDate());

        if (dayStatus != null) {
            dayStatus.getCompletions().put(
                    occurrence.getTime(),
                    completed
            );
        } else {
            System.out.println("DayStatus does not exist!");
        }

        //3. read display preference
        boolean showCompleted =
                preferences.getBoolean("showCompleted", false);

        //4.hide completed habit if setting is off
        if(completed && !showCompleted) {
            habitTable.getItems().remove(occurrence);
        }

        //5.refresh table
        habitTable.refresh();

        // 6. Show notification or refresh
        if (completed) {
            showCompletionNotification(occurrence);
        }

    }
    private void setupActionColumn() {

        actionColumn.setCellFactory(column -> {

            return new TableCell<UpcomingOccurrence, Void>() {
                private final Button viewButton = new Button("View");

                {
                    viewButton.setOnAction(event -> {
                        UpcomingOccurrence occurrence = getTableRow().getItem();
                        if (occurrence != null) {
                            appState.setSelectedHabit(occurrence.getHabit());
                            mainController.VeiwHabit();
                        }
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {

                    super.updateItem(item, empty);

                    setGraphic(empty ? null : viewButton);
                }
            };
        });
    }

    public void setAppState(AppStatus appState) { this.appState = appState; }
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }
    public void setDatabaseManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }
    public void loadUpcoming() { refreshUpcoming(); }

}
