package habitPop.model.DataBaseInterface;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import habitPop.model.DayStatus;


public class HistoryDatabase {

    static final String Insert_History_Sql = """
        INSERT INTO history(habit_id, date, time, completed)
        VALUES (?, ?, ?, ?)
        """;

    static final String FIND_HISTORY_SQL = """
        SELECT habit_id, date, time, completed
        FROM history
        WHERE habit_id = ?
        """;

    static final String FIND_HISTORY_DAY_SQL = """
        SELECT habit_id, date, time, completed
        FROM history
        WHERE habit_id = ?
        AND date = ?
        """;

    static final String UPDATE_COMPLETED_HISTORY_SQL = """
        UPDATE history
        SET completed = ?
        WHERE habit_id = ?
        AND date = ?
        AND COALESCE(time, '') = ?
        """;


    static final String DELETE_HISTORY_DAY_SQL = """
        DELETE FROM history
        WHERE habit_id = ?
        AND date = ?
        """;

    static final String DELETE_ALL_HISTORY_SQL = """
        DELETE FROM history
        WHERE habit_id = ?
        """;

    boolean insertHistory(List<DayStatus> history, int habitId) {

        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(Insert_History_Sql)
        ) {

            for (DayStatus dayStatus : history) {

                for (Map.Entry<LocalTime, Boolean> entry
                        : dayStatus.getCompletions().entrySet()) {

                    statement.setInt(1, habitId);
                    statement.setString(2, dayStatus.getDate().toString());
                    statement.setString(3, entry.getKey() == null ? "" : entry.getKey().toString());
                    statement.setBoolean(4, entry.getValue());

                    statement.executeUpdate();
                }
            }

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    boolean addDayHabitHistory(int habitId, DayStatus day) {
        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(Insert_History_Sql)
        ) {


            for (Map.Entry<LocalTime, Boolean> entry : day.getCompletions().entrySet()) {

                statement.setInt(1, habitId);
                statement.setString(2, day.getDate().toString());
                statement.setString(3, entry.getKey() == null ? "" : entry.getKey().toString());
                statement.setBoolean(4, entry.getValue());

                statement.executeUpdate();
            }
            return true;


        }catch (SQLException e) {
            e.printStackTrace();
        }


        return false;
    }

    boolean updateHabitHistoryDay(int habitId,DayStatus day ) throws SQLException {
        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(UPDATE_COMPLETED_HISTORY_SQL)
        ) {

            for (Map.Entry<LocalTime, Boolean> entry
                    : day.getCompletions().entrySet()) {

                /*
                 * SQL order:
                 *
                 * completed = ?   -> 1
                 * habit_id = ?    -> 2
                 * date = ?        -> 3
                 * time = ?        -> 4
                 */

                statement.setBoolean(1, entry.getValue());
                statement.setInt(2, habitId);
                statement.setString(3, day.getDate().toString());
                statement.setString(4, entry.getKey() == null ? "" : entry.getKey().toString());

                statement.addBatch();
            }

            statement.executeBatch();

            return true;

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }

    List<DayStatus> getHabitHistory(int habit_id) throws SQLException {
        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(FIND_HISTORY_SQL);
        ) {


        statement.setInt(1, habit_id);
            try (ResultSet result = statement.executeQuery()) {
                List<DayStatus> history = new ArrayList<>();

                 createList(history, result);
                 return history;
           }

        }catch (SQLException e) {
        e.printStackTrace();
        return new ArrayList<>();
    }
    }

    boolean deleteHistoryDay(int habitId, LocalDate date) {

        try (
                Connection connection = DatabaseConnection.connectToDB();
                PreparedStatement statement = connection.prepareStatement(DELETE_HISTORY_DAY_SQL)
        ) {

            statement.setInt(1, habitId);

            statement.setString(2,date.toString());

            int rowsDeleted = statement.executeUpdate();

            return rowsDeleted > 0;

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }

    boolean deleteHabitHistory(int habitId) {

        try (
                Connection connection = DatabaseConnection.connectToDB();

                PreparedStatement statement = connection.prepareStatement(DELETE_ALL_HISTORY_SQL)
        ) {

            statement.setInt(1,  habitId);
            statement.executeUpdate();

            return true;

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }

    void createList(List<DayStatus> history, ResultSet result) throws SQLException {

        while (result.next()) {

            LocalDate date = LocalDate.parse(result.getString("date"));
            String storedTime = result.getString("time");

            LocalTime time =
                    storedTime == null || storedTime.isBlank()
                            ? null
                            : LocalTime.parse(storedTime);
            boolean completed = result.getBoolean("completed");

            DayStatus existingDay = null;

            for (DayStatus dayStatus : history) {
                if (dayStatus.getDate().equals(date)) {
                    existingDay = dayStatus;
                    break;
                }
            }

            if (existingDay != null) {
                existingDay.updateOrAdd(time, completed);
            } else {

                DayStatus newDay = new DayStatus(
                        date,
                        java.util.Collections.singletonList(time)
                );
                newDay.updateInList(time, completed);
                history.add(newDay);
            }
        }
    }
    boolean saveCompletion(
            int habitId,
            LocalDate date,
            LocalTime time,
            boolean completed) {

        String timeValue = time == null ? "" : time.toString();

        String updateSql = """
            UPDATE history
            SET completed = ?
            WHERE habit_id = ?
            AND date = ?
            AND COALESCE(time, '') = ?
            """;

        try (Connection connection = DatabaseConnection.connectToDB()) {

            connection.setAutoCommit(false);

            try (PreparedStatement update =
                         connection.prepareStatement(updateSql);
                 PreparedStatement insert =
                         connection.prepareStatement(Insert_History_Sql)) {

                update.setBoolean(1, completed);
                update.setInt(2, habitId);
                update.setString(3, date.toString());
                update.setString(4, timeValue);

                int rowsUpdated = update.executeUpdate();

                // Insert history if it does not already exist
                if (rowsUpdated == 0) {

                    insert.setInt(1, habitId);
                    insert.setString(2, date.toString());
                    insert.setString(3, timeValue);
                    insert.setBoolean(4, completed);

                    insert.executeUpdate();
                }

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

}