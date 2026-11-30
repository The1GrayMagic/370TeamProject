package habitPop.controller;

import habitPop.model.AppStatus;
import habitPop.model.DataBaseInterface.DatabaseManager;

public class EditHabitController {
    private AppStatus appState;
    private DatabaseManager databaseManager;
    private MainController mainController;

    public void setAppState(AppStatus appState) {this.appState = appState;}
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }
    public void setDatabaseManager(DatabaseManager databaseManager) {this.databaseManager = databaseManager;}

    public void load() {
    }
}
