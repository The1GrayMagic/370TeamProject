package habitPop.controller;

import habitPop.model.AppStatus;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ToggleGroup;
import javafx.scene.Parent;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Alert;

import java.util.prefs.Preferences;
import java.util.prefs.BackingStoreException;

public class SettingsController {

    private final Preferences preferences =
            Preferences.userRoot().node("habitPop/settings");
    private AppStatus appState;

    @FXML
    private ToggleButton todayButton;

    @FXML
    private ToggleButton allButton;

    @FXML
    private ToggleGroup habitViewGroup;
    @FXML
    private ToggleGroup themeGroup;

    @FXML
    private ToggleButton lightThemeButton;

    @FXML
    private ToggleButton darkThemeButton;

    @FXML
    private ToggleGroup timeFormatGroup;

    @FXML
    private ToggleGroup weekStartGroup;

    @FXML
    private CheckBox enableNotificationsCheckBox;

    @FXML
    private CheckBox notificationSoundCheckBox;

    @FXML
    private CheckBox showCompletedCheckBox;

    @FXML
    private CheckBox showProgressGraphCheckBox;

    @FXML
    private ComboBox<String> defaultReminderTimeCombo;

    @FXML
    private ComboBox<String> defaultPageCombo;


    @FXML
    private void initialize() {

        defaultPageCombo.getItems().addAll(
                "Home",
                "Location",
                "Priority"
        );

        //defaultPageCombo.setValue("Home");


        defaultReminderTimeCombo.getItems().addAll(
                "12:00 AM",
                "1:00 AM",
                "2:00 AM",
                "3:00 AM",
                "4:00 AM",
                "5:00 AM",
                "6:00 AM",
                "7:00 AM",
                "8:00 AM",
                "9:00 AM",
                "10:00 AM",
                "11:00 AM",
                "12:00 PM",
                "1:00 PM",
                "2:00 PM",
                "3:00 PM",
                "4:00 PM",
                "5:00 PM",
                "6:00 PM",
                "7:00 PM",
                "8:00 PM",
                "9:00 PM",
                "10:00 PM",
                "11:00 PM"
        );

        loadSettings();

        // Match the theme currently being used
        lightThemeButton.sceneProperty().addListener(
                (observable, oldScene, newScene) -> {

                    if (newScene != null) {

                        boolean darkMode = newScene.getRoot()
                                .getStyleClass()
                                .contains("dark-mode");

                        darkThemeButton.setSelected(darkMode);
                        lightThemeButton.setSelected(!darkMode);
                    }
                }
        );
    }


    @FXML
    private void saveSettings() {

        //System.out.println("Save settings");

        Parent root = lightThemeButton.getScene().getRoot();

        preferences.putBoolean(
                "darkMode",
                root.getStyleClass().contains("dark-mode")
        );

        preferences.putBoolean(
                "enableNotifications",
                enableNotificationsCheckBox.isSelected()
        );

        preferences.putBoolean(
                "notificationSound",
                notificationSoundCheckBox.isSelected()
        );

        preferences.putBoolean(
                "showCompleted",
                showCompletedCheckBox.isSelected()
        );

        preferences.putBoolean(
                "showProgressGraph",
                showProgressGraphCheckBox.isSelected()
        );

        if (defaultReminderTimeCombo.getValue() != null) {
            preferences.put(
                    "reminderTime",
                    defaultReminderTimeCombo.getValue()
            );
        }

        if (defaultPageCombo.getValue() != null) {
            preferences.put(
                    "defaultPage",
                    defaultPageCombo.getValue()
            );
        }

        if (timeFormatGroup.getSelectedToggle() != null) {

            ToggleButton selected =
                    (ToggleButton) timeFormatGroup.getSelectedToggle();

            preferences.put("timeFormat", selected.getText());
        }

        if (weekStartGroup.getSelectedToggle() != null) {

            ToggleButton selected =
                    (ToggleButton) weekStartGroup.getSelectedToggle();

            preferences.put("weekStart", selected.getText());
        }

        try {
            appState.setShowTodayOnly(todayButton.isSelected());
            preferences.flush();

            System.out.println("Settings saved successfully");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("HabitPop");
            alert.setHeaderText(null);
            alert.setContentText("Your settings have been saved.");

            Parent dialogRoot = alert.getDialogPane();

            dialogRoot.getStylesheets().add(
                    getClass().getResource("/habitpop/css/base.css")
                            .toExternalForm()
            );

            if (root.getStyleClass().contains("dark-mode")) {
                dialogRoot.getStyleClass().add("dark-mode");
            }

            alert.initOwner(lightThemeButton.getScene().getWindow());
            alert.showAndWait();

        } catch (BackingStoreException e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Unable to save settings.");
            alert.showAndWait();
        }
    }

    // Load previously saved settings

    private void loadSettings() {

        boolean darkMode =
                preferences.getBoolean("darkMode", false);

        darkThemeButton.setSelected(darkMode);
        lightThemeButton.setSelected(!darkMode);

        enableNotificationsCheckBox.setSelected(
                preferences.getBoolean("enableNotifications", true)
        );

        notificationSoundCheckBox.setSelected(
                preferences.getBoolean("notificationSound", true)
        );

        showCompletedCheckBox.setSelected(
                preferences.getBoolean("showCompleted", false)
        );

        showProgressGraphCheckBox.setSelected(
                preferences.getBoolean("showProgressGraph", true)
        );

        defaultReminderTimeCombo.setValue(
                preferences.get("reminderTime", "8:00 AM")
        );

        defaultPageCombo.setValue(
                preferences.get("defaultPage", "Home")
        );

        selectToggle(
                timeFormatGroup,
                preferences.get("timeFormat", "12 Hour")
        );

        selectToggle(
                weekStartGroup,
                preferences.get("weekStart", "Sunday")
        );
    }


    // Restore selected toggle buttons

    private void selectToggle(ToggleGroup group, String value) {

        for (var toggle : group.getToggles()) {

            if (toggle instanceof ToggleButton button
                    && button.getText().equals(value)) {

                group.selectToggle(button);
                break;
            }
        }
    }

    @FXML
    private void enableDarkMode() {
        Parent root = darkThemeButton.getScene().getRoot();

        if(!root.getStyleClass().contains("dark-mode")) {
            root.getStyleClass().add("dark-mode");
        }

        darkThemeButton.setSelected(true);
    }

    @FXML
    private void enableLightMode() {
        Parent root = lightThemeButton.getScene().getRoot();
        root.getStyleClass().remove("dark-mode");
        lightThemeButton.setSelected(true);
    }

    @FXML
    private void showToday() {
        appState.setShowTodayOnly(true);
    }

    @FXML
    private void showAll() {
        appState.setShowTodayOnly(false);
    }

    public void setAppState(AppStatus appState) {
        this.appState = appState;
        habitViewGroup.selectToggle(
                appState.isShowTodayOnly()
                        ? todayButton
                        : allButton
        );

    }
}