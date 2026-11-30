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



    @FXML
    private TableView<Habit> habitTable;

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

        dateTimeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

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
                            text.append(time.format(DateTimeFormatter.ofPattern("h:mm a")));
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
                stage.setScene(new Scene(root));
                stage.showAndWait();

                if (controller.isSaved()) {
                    LocalDate date = controller.getSelectedDate();
                    LocalTime time = controller.getSelectedTime();
                    markCompleted( habit, date, time);
                }
            }
            catch (IOException e) {

                e.printStackTrace();
            }
        }
        private void markCompleted(Habit habit, LocalDate date, LocalTime time) {
            DayStatus dayStatus = habit.getDay(date);

        if (dayStatus == null) {
            List<LocalTime> scheduledTimes = habit.getTimesOfWeek().get(date.getDayOfWeek());
            dayStatus = new DayStatus(date, scheduledTimes);

            habit.getHistory().add(dayStatus);
        }

        dayStatus.getCompletions().put(time, true);

        habitTable.refresh();


        // database save goes here
    }


    @FXML
    private void initialize() {

        Map<DayOfWeek, List<LocalTime>> testSchedule = new HashMap<>();

        for (DayOfWeek day : DayOfWeek.values()) {
            testSchedule.put(day, new ArrayList<>());
        }

        testSchedule.get(DayOfWeek.MONDAY)
                .add(LocalTime.of(8, 0));

        Habit testHabit =
                new Habit(
                        "Workout",
                        "Test habit",
                        2,
                        testSchedule
                );

        habitTable.getItems().add(testHabit);

        SetupColumes();
        setupCompletedColumn();

        habitTable.setEditable(true);


        habitTable.setRowFactory(table -> {

            TableRow<Habit> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (!row.isEmpty() && event.getClickCount() == 2) {

                    Habit habit = row.getItem();
                    appState.setSelectedHabit(habit);
                    mainController.showViewHabit();
                }
            });

            return row;
        });
    }
    private void setupCompletedColumn() {

        completedColumn.setCellValueFactory(data -> {

            Habit habit = data.getValue();
            DayStatus dayStatus = habit.getDay(LocalDate.now());

            boolean completed =
                    dayStatus != null
                            && dayStatus.getCompletions().containsValue(true);

            return new SimpleBooleanProperty(completed);
        });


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
        habitTable.setItems(appState.getHabits());
        SetupColumes();
    }
}
