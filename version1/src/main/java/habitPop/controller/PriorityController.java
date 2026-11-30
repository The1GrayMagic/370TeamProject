package habitPop.controller;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;
import habitPop.model.Habit;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class PriorityController {
    private AppStatus appState;
    private DatabaseManager databaseManager;
    private MainController mainController;

    @FXML
    private TableView<Habit> highTable;

    @FXML
    private TableColumn<Habit, String> highNameColumn;

    @FXML
    private TableView<Habit> mediumTable;

    @FXML
    private TableColumn<Habit, String> mediumNameColumn;

    @FXML
    private TableView<Habit> lowTable;

    @FXML
    private TableColumn<Habit, String> lowNameColumn;



    private void setupColumns() {

        highNameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getName()));

        mediumNameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getName()));

        lowNameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getName()));
    }


    private void loadPriorityHabits() {


        List<Habit> highHabits = new ArrayList<>();
        List<Habit> mediumHabits = new ArrayList<>();
        List<Habit> lowHabits = new ArrayList<>();

        for (Habit habit : appState.getHabits()) {

            System.out.println(
                    "Habit: [" + habit.getName()
                            + "] priority = "
                            + habit.getPriority()
            );

            switch (habit.getPriority()) {

                case 1:
                    lowHabits.add(habit);
                    break;

                case 2:
                    mediumHabits.add(habit);
                    break;

                case 3:
                    highHabits.add(habit);
                    break;

                default:
                    System.out.println(
                            "BAD PRIORITY: "
                                    + habit.getPriority()
                    );
            }
        }

        /*
        List<Habit> highHabits = appState.getHabits()
                        .stream()
                        .filter(habit ->
                                habit.getPriority() == 3
                        )
                        .toList();

        List<Habit> mediumHabits = appState.getHabits()
                        .stream()
                        .filter(habit ->
                                habit.getPriority() == 2
                        )
                        .toList();

        List<Habit> lowHabits = appState.getHabits()
                        .stream()
                        .filter(habit ->
                                habit.getPriority() == 1
                        )
                        .toList();
*/

        highTable.setItems(FXCollections.observableArrayList(highHabits));
        mediumTable.setItems(FXCollections.observableArrayList(mediumHabits));
        lowTable.setItems(FXCollections.observableArrayList(lowHabits));
    }


    private void setupRows(TableView<Habit> table) {

        table.setRowFactory(t -> {

            TableRow<Habit> row = new TableRow<>();

            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()
                        && event.getClickCount() == 2
                        && appState != null
                        && mainController != null) {

                    Habit habit = row.getItem();
                    appState.setSelectedHabit(habit);
                    mainController.showViewHabit();
                }
            });

            return row;
        });
    }


    public void setAppState(AppStatus appState) {
        this.appState = appState;
    }


    public void setDatabaseManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;

    }

    public void load() {
        setupColumns();
        setupRows(highTable);
        setupRows(mediumTable);
        setupRows(lowTable);
        loadPriorityHabits();
    }
}
