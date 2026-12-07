package habitPop.controller;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;
import habitPop.model.DayStatus;
import habitPop.model.Habit;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.collections.FXCollections;

import java.util.prefs.Preferences;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HabitALLTableController {

    private AppStatus appState;
    private DatabaseManager databaseManager;
    private MainController mainController;

    private final Preferences preferences =
            Preferences.userRoot().node("habitPop/settings");

    @FXML
    private TableView<Habit> habitTable;
    @FXML
    private TableColumn<Habit, Void> actionColumn;

    @FXML
    private TableColumn<Habit, String> nameColumn;

    @FXML
    private TableColumn<Habit, String> priorityColumn;

    @FXML
    private TableColumn<Habit, String> dateTimeColumn;

    @FXML
    private TableColumn<Habit, Boolean> completedColumn;

    public void setAppState(AppStatus appState) { this.appState = appState; }
    public void setDatabaseManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    private DateTimeFormatter getTimeFormatter() {

        String timeFormat =
                preferences.get("timeFormat", "12 Hour");

        System.out.println("All Habits Time Format: [" + timeFormat + "]");

        if (timeFormat.trim().equalsIgnoreCase("24 Hour")) {
            return DateTimeFormatter.ofPattern("HH:mm");
        }

        return DateTimeFormatter.ofPattern("h:mm a");
    }

    private void SetupColumes(){

        LocalDate today = LocalDate.now();

        //Set the vale based on the key.
        //key is the data which is the habit list
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        priorityColumn.setCellValueFactory(data -> {
            //get text based on which values it is
            String text = switch (data.getValue().getPriority()) {
                case 1 -> "Low";
                case 2 -> "Medium";
                case 3 -> "High";
                default -> "Unknown";
            };
            //return vaule, it is not a string becasue javafx need in a display way
            return new SimpleStringProperty(text);});

        dateTimeColumn.setCellValueFactory(data -> {
            //get data
            Habit habit = data.getValue();
            StringBuilder text = new StringBuilder();

            //get all value put into list
            for (DayOfWeek day : DayOfWeek.values()) {
                List<LocalTime> times = habit.getTimesOfWeek().get(day);
                if (times != null && !times.isEmpty()) {

                    text.append(day).append(": ");
                    for (LocalTime time : times) {
                        //formate time
                        if (time == null) {
                            text.append("All Day");
                        }else {
                            text.append(time.format(getTimeFormatter()));
                            text.append(" ");
                        }
                    }
                    text.append("\n");
                }
            }
            //retrun list and put into colume
            return new SimpleStringProperty(text.toString());
        });

        /*completedColumn.setCellFactory(CheckBoxTableCell.forTableColumn(completedColumn));

        completedColumn.setCellValueFactory(data -> {
                Habit habit = data.getValue(); //get habit
                 //get days of weeks
                //get today if completed
                DayStatus dayStatus = habit.getDay(today);

                boolean completed = dayStatus != null && dayStatus.getCompletions().containsValue(true);

                return new SimpleBooleanProperty(completed);});*/
    }

        private void openCompletePopup(Habit habit) {

            try {

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/habitpop/CompletePopupBox.fxml"));
                Parent root = loader.load();
                CompletePopupController controller = loader.getController();
                controller.setHabit(habit);

                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Complete Habit");
                Scene popupScene = new Scene(root);

                popupScene.getStylesheets().add(
                        getClass().getResource("/habitpop/css/base.css")
                                .toExternalForm()
                );

                Parent mainRoot = habitTable.getScene().getRoot();

                if (mainRoot.getStyleClass().contains("dark-mode")) {
                    root.getStyleClass().add("dark-mode");
                }

                stage.initOwner(habitTable.getScene().getWindow());

                stage.setScene(popupScene);
                stage.showAndWait();

                if (controller.isSaved()) {

                    LocalDate date = controller.getSelectedDate();
                    LocalTime time = controller.getSelectedTime();

                    markCompleted(habit, date, time);

                } else {

                    habitTable.refresh();
                }
            }
            catch (IOException e) {

                e.printStackTrace();
            }
        }
    private void markCompleted(
            Habit habit,
            LocalDate date,
            LocalTime time) {

        boolean saved = databaseManager.saveHabitCompletion(
                habit,
                date,
                time,
                true
        );

        if (!saved) {

            System.out.println("Failed to save completion");

            habitTable.refresh();
            return;
        }

        System.out.println(
                habit.getName() + " completed successfully"
        );

        loadAll();
    }


    @FXML
    private void initialize() {

        SetupColumes();
        setupCompletedColumn();

        habitTable.setEditable(true);


        habitTable.setRowFactory(table -> {

            TableRow<Habit> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (!row.isEmpty() && event.getClickCount() == 2) {

                    Habit habit = row.getItem();
                    appState.setSelectedHabit(habit);
                    mainController.VeiwHabit();
                }
            });

            return row;
        });
    }

    private boolean isCompleted(Habit habit) {

        LocalDate today = LocalDate.now();

        List<LocalTime> times =
                habit.getTimesOfWeek().get(today.getDayOfWeek());

        if (times == null || times.isEmpty()) {
            return false;
        }

        DayStatus dayStatus = habit.getDay(today);

        if (dayStatus == null) {
            return false;
        }

        for (LocalTime time : times) {

            if (!Boolean.TRUE.equals(
                    dayStatus.getCompletions().get(time))) {

                return false;
            }
        }

        return true;
    }

    private void setupCompletedColumn() {

        completedColumn.setCellValueFactory(data ->
                new SimpleBooleanProperty(
                        isCompleted(data.getValue())
                )
        );


        completedColumn.setCellFactory(column ->
                new TableCell<Habit, Boolean>() {

                    private final CheckBox checkBox = new CheckBox();

                    {
                        checkBox.setOnAction(event -> {

                            System.out.println("CHECKBOX CLICKED");

                            int row = getIndex();

                            if (row < 0 ||
                                    row >= getTableView().getItems().size()) {
                                return;
                            }

                            Habit habit =
                                    getTableView()
                                            .getItems()
                                            .get(row);

                            System.out.println(
                                    "Opening popup for: "
                                            + habit.getName()
                            );

                            openCompletePopup(habit);
                        });
                    }

                    @Override
                    protected void updateItem(
                            Boolean completed,
                            boolean empty) {

                        super.updateItem(completed, empty);

                        if (empty) {

                            setGraphic(null);
                            return;
                        }

                        checkBox.setSelected(
                                Boolean.TRUE.equals(completed)
                        );

                        setGraphic(checkBox);
                    }
                }
        );
    }

    public void loadAll() {

        boolean showCompleted =
                preferences.getBoolean("showCompleted", false);

        List<Habit> visibleHabits = new ArrayList<>();

        for (Habit habit : appState.getHabits()) {

            if (!showCompleted && isCompleted(habit)) {
                continue;
            }

            visibleHabits.add(habit);
        }

        habitTable.setItems(
                FXCollections.observableArrayList(visibleHabits)
        );

        SetupColumes();
        setupActionColumn();
        habitTable.refresh();
    }

    private void setupActionColumn() {

        actionColumn.setCellFactory(column -> {

            return new TableCell<Habit, Void>() {

                private final Button viewButton = new Button("View");

                {
                    viewButton.setOnAction(event -> {

                        Habit habit = getTableRow().getItem();

                        if (habit != null) {
                            appState.setSelectedHabit(habit);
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
}
