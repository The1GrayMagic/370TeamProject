package habitPop.model.DataBaseInterface;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import habitPop.model.Habit;
import habitPop.model.Tab;

public class TabDatabase {

    static final String Insert_tab_Sql = """
            INSERT INTO tabs(name)
            VALUES (?)
            """;

    static final String Insert_Tab_Habit_Sql = """
            INSERT INTO habit_tabs(habit_id, tab_id)
            VALUES (?, ?)
            """;

    static final String SELECT_TAB_SQL = """
            SELECT id, name
            FROM tabs
            WHERE name = ?
            """;

    static final String UPDATE_TAB = """
            UPDATE tabs
            SET name = ?
            WHERE id = ?
            """;

    static final String DELETE_TAB = """
            DELETE FROM tabs
            WHERE id = ?;
            """;

    static final String DELETE_TAB_HABIT = """
            DELETE FROM habit_tabs
            WHERE tab_id = ?;
            """;


    public boolean addTab(Tab tab) throws SQLException {
        int id = insertTab(tab);
        return id != -1;
    }

    int insertTab(Tab tab) {

        int test = getTabIdFromDb(tab.getName());

        if (test != -1) {
            return test;
        }

        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(Insert_tab_Sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            statement.setString(1, tab.getName());

            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }

        return -1;
    }

    int getTabIdFromDb(String name) {

        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(SELECT_TAB_SQL)
        ) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    boolean insertHabitTabs(Tab tab) {

        int tabId = getTabIdFromDb(tab.getName());

        if (tabId == -1) {
            return false;
        }

        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(Insert_Tab_Habit_Sql)
        ) {

            List<Habit> habits = tab.getHabitList();

            for (Habit habit : habits) {

                int habitId = habit.getId();

                statement.setInt(1, habitId);
                statement.setInt(2, tabId);

                statement.addBatch();
            }

            statement.executeBatch();

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    boolean changeTabName(String OldName, String NewName) {

        int tabId = getTabIdFromDb(OldName);

        if (tabId == -1) {
            return false;
        }


        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(UPDATE_TAB)
        ) {

            statement.setString(1, NewName);
            statement.setInt(2, tabId);

            statement.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    boolean deleteTab(Tab tab) {

        int tabId = getTabIdFromDb(tab.getName());

        if (tabId == -1) {
            return true; // already doesn't exist
        }

        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statementTabHibit = connection.prepareStatement(DELETE_TAB_HABIT);
                PreparedStatement statementTab = connection.prepareStatement(DELETE_TAB);
        ) {


            statementTabHibit.setInt(1, tabId);
            int relationsDeleted = statementTabHibit.executeUpdate();
            statementTab.setInt(1, tabId);
            int tabsDeleted = statementTab.executeUpdate();
            return tabsDeleted > 0 && relationsDeleted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public Map<String, List<Habit>> getHabitsGroupedByLocation() {

        Map<String, List<Habit>> groupedHabits = new LinkedHashMap<>();

        String sql = """
            SELECT
                tabs.name AS location,
                habits.id,
                habits.name,
                habits.purpose,
                habits.priority
            FROM habits
            LEFT JOIN habit_tabs
                ON habits.id = habit_tabs.habit_id
            LEFT JOIN tabs
                ON habit_tabs.tab_id = tabs.id
            ORDER BY
                CASE WHEN tabs.name IS NULL THEN 1 ELSE 0 END,
                tabs.name COLLATE NOCASE,
                habits.name COLLATE NOCASE
            """;

        try (
            Connection connection = DatabaseConnection.connectToDB();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                String location = result.getString("location");

                if (location == null || location.isBlank()) {
                    location = "No Location";
                }

                Habit habit = new Habit(
                    result.getString("name"),
                    result.getString("purpose"),
                    result.getInt("priority")
                );

                habit.setId(result.getInt("id"));

                groupedHabits
                    .computeIfAbsent(location, key -> new ArrayList<>())
                    .add(habit);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return groupedHabits;
    }

    public boolean updateHabitTab(int habitId, String tabName) {

        if (habitId == -1 || tabName == null || tabName.isBlank()) {
            return false;
        }

        // Find existing tab
        int tabId = getTabIdFromDb(tabName);

        // Create tab if it doesn't exist
        if (tabId == -1) {
            tabId = insertTab(new Tab(tabName));
        }

        if (tabId == -1) {
            return false;
        }

        String deleteSql = """
            DELETE FROM habit_tabs
            WHERE habit_id = ?
            """;

        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement deleteStatement =
                        connection.prepareStatement(deleteSql);
                PreparedStatement insertStatement =
                        connection.prepareStatement(Insert_Tab_Habit_Sql)
        ) {

            connection.setAutoCommit(false);

            try {

                // Remove previous relationships
                deleteStatement.setInt(1, habitId);
                deleteStatement.executeUpdate();

                // Create new relationship
                insertStatement.setInt(1, habitId);
                insertStatement.setInt(2, tabId);
                insertStatement.executeUpdate();

                connection.commit();

                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeHabitFromAllTabs(int habitId) {

        String sql = """
            DELETE FROM habit_tabs
            WHERE habit_id = ?
            """;

        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, habitId);
            statement.executeUpdate();

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public String getTabName(int habitId) {

        String sql = """
            SELECT tabs.name
            FROM tabs
            JOIN habit_tabs
                ON tabs.id = habit_tabs.tab_id
            WHERE habit_tabs.habit_id = ?
            """;

        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, habitId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getString("name");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "No Location";
    }
}